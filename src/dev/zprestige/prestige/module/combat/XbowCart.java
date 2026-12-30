package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.type.XbowCartState;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_9278;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class XbowCart extends Module implements RotationProvider {
   private IntSetting switchDelay;
   private BoolSetting silentAim;
   private FloatSetting silentAimFov;
   private static final class_1792[] RAIL_ITEMS = new class_1792[]{class_1802.field_8129, class_1802.field_8848, class_1802.field_8211, class_1802.field_8655};
   private XbowCartState state = XbowCartState.IDLE;
   private int railX;
   private int railY;
   private int railZ;
   private class_2338 firePos;
   private int previousSlot = -1;
   private int delayTicks = 0;
   private int railRetryTicks = 0;
   private int elapsedTicks = 0;
   private int aimWaitTicks = 0;
   private int pulledCartSlot = -1;
   private Rotation shotRotation;

   public XbowCart() {
      Bootstrap.pre(this);
      this.silentAimFov.visibleWhen(ignored -> this.silentAim.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.previousSlot = InventoryUtil.getSelectedSlot();
      if (this.findLoadedCrossbowSlot() == -1) {
         this.abort();
      } else if (this.findRailSlot() == -1) {
         this.abort();
      } else if (this.findOrPullCartSlot() == null) {
         this.abort();
      } else if (this.findFlintAndSteelSlot() == -1) {
         this.abort();
      } else {
         this.state = XbowCartState.SWITCH_RAIL;
         Prestige.silentRotationManager.addRotationProvider(this);
      }
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.resetState();
   }

   private void resetState() {
      this.state = XbowCartState.IDLE;
      this.firePos = null;
      this.previousSlot = -1;
      this.delayTicks = 0;
      this.railRetryTicks = 0;
      this.elapsedTicks = 0;
      this.aimWaitTicks = 0;
      this.pulledCartSlot = -1;
      this.shotRotation = null;
   }

   private void abort() {
      this.disableSelf();
   }

   private void finishAndSwitchBack() {
      if (this.previousSlot != -1) {
         InventoryUtil.selectSlot(this.previousSlot);
      }

      this.disableSelf();
   }

   private void disableSelf() {
      if (this.isEnabled()) {
         this.toggle();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null && this.state != XbowCartState.IDLE) {
         if (++this.elapsedTicks > 80) {
            this.abort();
         } else {
            switch (this.state) {
               case SWITCH_RAIL:
                  int railSlot = this.findRailSlot();
                  if (railSlot == -1) {
                     this.abort();
                     return;
                  }

                  if (mc.field_1765 instanceof class_3965 crosshairHit && crosshairHit.method_17780() == class_2350.field_11036) {
                     class_2338 basePos = crosshairHit.method_17777();
                     this.railX = basePos.method_10263();
                     this.railY = basePos.method_10264() + 1;
                     this.railZ = basePos.method_10260();
                     if (!mc.field_1687.method_8320(basePos.method_10084()).method_45474()) {
                        this.abort();
                        return;
                     }

                     if (!this.isInReach(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5)) {
                        this.abort();
                        return;
                     }

                     InventoryUtil.selectSlot(railSlot);
                     this.interactBlockAndSwing(
                        new class_3965(new class_243(this.railX + 0.5, basePos.method_10264() + 1.0, this.railZ + 0.5), class_2350.field_11036, basePos, false)
                     );
                     this.delayTicks = this.switchDelay.getValue();
                     this.state = XbowCartState.SWITCH_CART;
                     break;
                  }

                  if (++this.railRetryTicks > 10) {
                     this.abort();
                  }

                  return;
               case SWITCH_CART:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  Integer cartSlot = this.findOrPullCartSlot();
                  if (cartSlot == null) {
                     this.abort();
                     return;
                  }

                  if (mc.field_1724.method_31548().method_5438(cartSlot).method_7909() != class_1802.field_8069) {
                     return;
                  }

                  if (!this.isInReach(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5)) {
                     this.abort();
                     return;
                  }

                  InventoryUtil.selectSlot(cartSlot);
                  PlayerInteractions.interactBlock(
                     new class_3965(
                        new class_243(this.railX + 0.5, this.railY + 0.125, this.railZ + 0.5),
                        class_2350.field_11036,
                        new class_2338(this.railX, this.railY, this.railZ),
                        false
                     )
                  );
                  this.delayTicks = this.switchDelay.getValue();
                  this.state = XbowCartState.SWITCH_FIRE;
                  break;
               case SWITCH_FIRE:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  if (this.firePos == null) {
                     this.firePos = this.findFirePos();
                     if (this.firePos == null) {
                        this.abort();
                        return;
                     }
                  }

                  int flintSlot = this.findFlintAndSteelSlot();
                  if (flintSlot == -1) {
                     this.abort();
                     return;
                  }

                  class_2338 fireBase = this.firePos.method_10074();
                  InventoryUtil.selectSlot(flintSlot);
                  this.interactBlockAndSwing(
                     new class_3965(
                        new class_243(fireBase.method_10263() + 0.5, fireBase.method_10264() + 1.0, fireBase.method_10260() + 0.5),
                        class_2350.field_11036,
                        fireBase,
                        false
                     )
                  );
                  this.delayTicks = this.switchDelay.getValue();
                  this.state = XbowCartState.SWITCH_XBOW;
                  break;
               case SWITCH_XBOW:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  int crossbowSlot = this.findLoadedCrossbowSlot();
                  if (crossbowSlot == -1) {
                     this.abort();
                     return;
                  }

                  InventoryUtil.selectSlot(crossbowSlot);
                  this.aimWaitTicks = 0;
                  this.state = XbowCartState.FIRE;
                  break;
               case FIRE:
                  if (this.shotRotation == null) {
                     this.abort();
                     return;
                  }

                  if (InventoryUtil.isHolding(class_1802.field_8399)) {
                     Rotation activeRotation = Prestige.silentRotationManager.getActiveRotation();
                     if (activeRotation != null && activeRotation.isClamped() && this.aimWaitTicks++ < 5) {
                        return;
                     }

                     mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                     Prestige.silentRotationManager.setActedThisTick(true);
                     this.finishAndSwitchBack();
                  } else {
                     int reselectCrossbowSlot = this.findLoadedCrossbowSlot();
                     if (reselectCrossbowSlot == -1) {
                        this.abort();
                        return;
                     }

                     InventoryUtil.selectSlot(reselectCrossbowSlot);
                  }
            }
         }
      }
   }

   private class_243 getCartAimPoint() {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 cartCenter = new class_243(this.railX + 0.5, this.railY + 0.45, this.railZ + 0.5);
      int flightTicks = (int)Math.ceil(eyePos.method_1022(cartCenter) / 3.15);
      return cartCenter.method_1031(0.0, 0.05 * flightTicks * (flightTicks + 1) / 2.0, 0.0);
   }

   private Rotation computeRotationTo(class_243 target) {
      class_243 eyePos = mc.field_1724.method_33571();
      double dx = target.field_1352 - eyePos.field_1352;
      double dy = target.field_1351 - (eyePos.field_1351 - 0.1);
      double dz = target.field_1350 - eyePos.field_1350;
      double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
      return distance < 1.0E-6 ? null : new Rotation((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0), (float)(-Math.toDegrees(Math.asin(dy / distance))));
   }

   private boolean doesShotIgniteCart(float yaw, float pitch, class_2338 fireBlock) {
      class_243 eyePos = mc.field_1724.method_33571();
      double posX = eyePos.field_1352;
      double posY = eyePos.field_1351 - 0.1;
      double posZ = eyePos.field_1350;
      double yawRad = Math.toRadians(yaw);
      double pitchRad = Math.toRadians(pitch);
      double motionX = -Math.sin(yawRad) * Math.cos(pitchRad);
      double motionY = -Math.sin(pitchRad);
      double motionZ = Math.cos(yawRad) * Math.cos(pitchRad);
      double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
      motionX = motionX / length * 3.15;
      motionY = motionY / length * 3.15;
      motionZ = motionZ / length * 3.15;
      motionX += mc.field_1724.method_18798().field_1352;
      motionZ += mc.field_1724.method_18798().field_1350;
      if (!mc.field_1724.method_24828()) {
         motionY += mc.field_1724.method_18798().field_1351;
      }

      class_238 cartBox = new class_238(this.railX + 0.01, this.railY + 0.0625, this.railZ + 0.01, this.railX + 0.99, this.railY + 0.7625, this.railZ + 0.99);
      class_2338 cartPos = new class_2338(this.railX, this.railY, this.railZ);
      boolean passedFire = false;

      for (int tick = 0; tick < 60; tick++) {
         class_243 tickStart = new class_243(posX, posY, posZ);
         int substeps = Math.max(1, (int)Math.ceil(Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) / 0.25));

         for (int substep = 0; substep < substeps; substep++) {
            posX += motionX / substeps;
            posY += motionY / substeps;
            posZ += motionZ / substeps;
            if (!passedFire && fireBlock != null && new class_238(fireBlock).method_1008(posX, posY, posZ)) {
               passedFire = true;
            }

            if (cartBox.method_1008(posX, posY, posZ)) {
               return passedFire;
            }
         }

         class_243 tickEnd = new class_243(posX, posY, posZ);
         class_3965 blockHit = mc.field_1687.method_17742(new class_3959(tickStart, tickEnd, class_3960.field_17559, class_242.field_1348, mc.field_1724));
         if (blockHit != null && blockHit.method_17783() == class_240.field_1332 && !blockHit.method_17777().equals(cartPos)) {
            return false;
         }

         if (posY < this.railY - 3) {
            return false;
         }

         motionX *= 0.99;
         motionZ *= 0.99;
         motionY = motionY * 0.99 - 0.05;
      }

      return false;
   }

   private class_2338 findFirePos() {
      Rotation aimRotation = this.computeRotationTo(this.getCartAimPoint());
      if (aimRotation == null) {
         return null;
      } else {
         class_243 eyePos = mc.field_1724.method_33571();
         double posX = eyePos.field_1352;
         double posY = eyePos.field_1351 - 0.1;
         double posZ = eyePos.field_1350;
         double yawRad = Math.toRadians(aimRotation.getYaw());
         double pitchRad = Math.toRadians(aimRotation.getPitch());
         double motionX = -Math.sin(yawRad) * Math.cos(pitchRad);
         double motionY = -Math.sin(pitchRad);
         double motionZ = Math.cos(yawRad) * Math.cos(pitchRad);
         double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
         motionX = motionX / length * 3.15;
         motionY = motionY / length * 3.15;
         motionZ = motionZ / length * 3.15;
         motionX += mc.field_1724.method_18798().field_1352;
         motionZ += mc.field_1724.method_18798().field_1350;
         if (!mc.field_1724.method_24828()) {
            motionY += mc.field_1724.method_18798().field_1351;
         }

         class_2338 cartPos = new class_2338(this.railX, this.railY, this.railZ);
         class_238 playerBox = mc.field_1724.method_5829().method_1014(0.3);

         for (int tick = 0; tick < 60; tick++) {
            int substeps = Math.max(1, (int)Math.ceil(Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) / 0.25));

            for (int substep = 0; substep < substeps; substep++) {
               posX += motionX / substeps;
               posY += motionY / substeps;
               posZ += motionZ / substeps;
               class_2338 candidate = class_2338.method_49637(posX, posY, posZ);
               if (candidate.equals(cartPos) || candidate.equals(cartPos.method_10084())) {
                  return null;
               }

               if (!playerBox.method_994(new class_238(candidate))) {
                  double centerX = candidate.method_10263() + 0.5;
                  double baseY = candidate.method_10264();
                  if (this.isInReach(centerX, baseY, candidate.method_10260() + 0.5)
                     && mc.field_1687.method_8320(candidate).method_45474()
                     && mc.field_1687.method_8320(candidate.method_10074()).method_26206(mc.field_1687, candidate.method_10074(), class_2350.field_11036)) {
                     return candidate;
                  }
               }
            }

            motionX *= 0.99;
            motionZ *= 0.99;
            motionY = motionY * 0.99 - 0.05;
         }

         return null;
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724 == null || mc.field_1687 == null || !this.silentAim.getValue()) {
         return null;
      } else if (this.state != XbowCartState.SWITCH_XBOW && this.state != XbowCartState.FIRE) {
         class_243 placeTarget = null;
         if (this.state == XbowCartState.SWITCH_CART) {
            placeTarget = new class_243(this.railX + 0.5, this.railY + 0.5, this.railZ + 0.5);
         } else if (this.state == XbowCartState.SWITCH_FIRE && this.firePos != null) {
            placeTarget = this.firePos.method_46558();
         }

         if (placeTarget != null) {
            Rotation placeRotation = Prestige.silentRotationManager.getRotationTowards(placeTarget);
            if (placeRotation != null
               && Math.abs(RotationUtil.wrapDegrees(placeRotation.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
               return placeRotation;
            }
         }

         return null;
      } else {
         Rotation shotAim = this.computeRotationTo(this.getCartAimPoint());
         if (shotAim != null && this.doesShotIgniteCart(shotAim.getYaw(), shotAim.getPitch(), this.firePos)) {
            this.shotRotation = shotAim;
            if (Math.abs(RotationUtil.wrapDegrees(shotAim.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
               return shotAim;
            }
         }

         return null;
      }
   }

   private void interactBlockAndSwing(class_3965 hitResult) {
      if (mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hitResult).method_23665()) {
         mc.field_1724.method_6104(class_1268.field_5808);
         Prestige.silentRotationManager.setActedThisTick(true);
      }
   }

   private boolean isInReach(double targetX, double targetY, double targetZ) {
      class_243 eyePos = mc.field_1724.method_33571();
      double reach = PlayerInteractions.getReachDistance();
      double dx = targetX - eyePos.field_1352;
      double dy = targetY - eyePos.field_1351;
      double dz = targetZ - eyePos.field_1350;
      return dx * dx + dy * dy + dz * dz <= reach * reach;
   }

   private int findRailSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1792 item = mc.field_1724.method_31548().method_5438(slot).method_7909();

         for (class_1792 railItem : RAIL_ITEMS) {
            if (item == railItem) {
               return slot;
            }
         }
      }

      return -1;
   }

   private int findFlintAndSteelSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8884) {
            return slot;
         }
      }

      return -1;
   }

   private int findLoadedCrossbowSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_7909() == class_1802.field_8399) {
            class_9278 chargedProjectiles = (class_9278)stack.method_58694(class_9334.field_49649);
            if (chargedProjectiles != null) {
               for (class_1799 projectile : chargedProjectiles.method_57437()) {
                  if (projectile.method_7909() == class_1802.field_8107 || projectile.method_7909() == class_1802.field_8236) {
                     return slot;
                  }
               }
            }
         }
      }

      return -1;
   }

   private Integer findOrPullCartSlot() {
      Integer hotbarCartSlot = InventoryUtil.findHotbarSlot(class_1802.field_8069);
      if (hotbarCartSlot != null) {
         this.pulledCartSlot = -1;
         return hotbarCartSlot;
      } else {
         int inventoryCartSlot = -1;

         for (int inventoryIndex = 9; inventoryIndex < 36; inventoryIndex++) {
            if (mc.field_1724.method_31548().method_5438(inventoryIndex).method_7909() == class_1802.field_8069) {
               inventoryCartSlot = inventoryIndex;
               break;
            }
         }

         if (inventoryCartSlot == -1) {
            return null;
         } else {
            int selectedSlot = InventoryUtil.getSelectedSlot();
            int emptyHotbarSlot = -1;

            for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
               if (hotbarIndex != selectedSlot && mc.field_1724.method_31548().method_5438(hotbarIndex).method_7960()) {
                  emptyHotbarSlot = hotbarIndex;
                  break;
               }
            }

            if (emptyHotbarSlot == -1) {
               return null;
            } else {
               if (this.pulledCartSlot != -1) {
                  if (Prestige.inventorySwapQueue != null && Prestige.inventorySwapQueue.hasPendingSwaps()) {
                     return this.pulledCartSlot;
                  }

                  this.pulledCartSlot = -1;
               }

               InventoryUtil.swapSlot(inventoryCartSlot, emptyHotbarSlot);
               this.pulledCartSlot = emptyHotbarSlot;
               return emptyHotbarSlot;
            }
         }
      }
   }
}
