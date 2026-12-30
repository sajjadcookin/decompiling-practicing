package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.AuraCartPlacement;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1701;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2885;
import net.minecraft.class_3532;
import net.minecraft.class_3965;

public class CartAura extends Module implements RotationProvider {
   private RangeSetting reactionDelay;
   private FloatSetting swapDelay;
   private BoolSetting swapBack;
   private FloatSetting swapBackDelay;
   private RangeSetting attackDelay;
   private FloatSetting targetFov;
   private BoolSetting humanizedAim;
   private StopWatch reactionTimer = new StopWatch();
   private StopWatch swapTimer = new StopWatch();
   private StopWatch swapBackTimer = new StopWatch();
   private StopWatch attackTimer = new StopWatch();
   private List ownCartPlacements = new ArrayList();
   private class_1701 target;
   private int previousSlot = -1;
   private int swapStage = 0;

   public CartAura() {
      Bootstrap.pre(this);
      this.swapBackDelay.visibleWhen(ignored -> this.swapBack.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket
         && (interactPacket.method_12546().equals(class_1268.field_5808) ? mc.field_1724.method_6047() : mc.field_1724.method_6079()).method_7909()
            == class_1802.field_8069) {
         class_3965 hitResult = interactPacket.method_12543();
         long now = System.currentTimeMillis();
         this.ownCartPlacements.add(new AuraCartPlacement(hitResult.method_17777(), now));
         this.ownCartPlacements.add(new AuraCartPlacement(BlockUtil.getPlacePos(hitResult), now));
      }
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.ownCartPlacements.clear();
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.resetState();
         return null;
      } else if (this.swapStage == 2) {
         if (this.swapBackTimer.hasElapsed(this.swapBackDelay.getValue())) {
            this.restorePreviousSlot();
         }

         return null;
      } else if (mc.field_1724.method_6115()) {
         return null;
      } else if (AutoObbyCrystal.sequenceActive) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else {
         if (this.target != null) {
            class_243 targetCenter = this.getBoxCenter(this.target);
            if (!this.target.method_5805()
               || this.isOwnCart(this.target)
               || Math.sqrt(mc.field_1724.method_5649(targetCenter.field_1352, targetCenter.field_1351, targetCenter.field_1350)) > 5.0) {
               this.target = null;
            }
         }

         if (this.target == null) {
            this.target = this.findTarget(this.targetFov.getValue());
            if (this.target != null) {
               this.reactionDelay.reroll();
               this.reactionTimer.reset();
            }
         }

         if (this.target == null) {
            if (this.swapStage == 1) {
               this.restorePreviousSlot();
            }

            return null;
         } else {
            class_243 aimPoint = this.getBoxCenter(this.target);
            Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
            if (this.humanizedAim.getValue() && !rotation.isClamped()) {
               rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
            }

            if (!mc.field_1724.method_6057(this.target)) {
               return null;
            } else if (this.getDistanceToBox(this.target) > 3.0) {
               return null;
            } else if (!this.reactionTimer.hasElapsedRandom(this.reactionDelay)) {
               return rotation;
            } else {
               if (this.swapStage == 1) {
                  if (!this.swapTimer.hasElapsed(this.swapDelay.getValue())) {
                     return rotation;
                  }

                  if (!InventoryUtil.isSword(mc.field_1724.method_6047())) {
                     this.restorePreviousSlot();
                     return rotation;
                  }
               } else if (!InventoryUtil.isSword(mc.field_1724.method_6047())) {
                  int swordSlot = this.findSwordSlot();
                  if (swordSlot == -1) {
                     return null;
                  }

                  this.previousSlot = InventoryUtil.getSelectedSlot();
                  InventoryUtil.selectSlot(swordSlot);
                  this.swapStage = 1;
                  this.swapTimer.reset();
                  return rotation;
               }

               if (!this.attackTimer.hasElapsedRandom(this.attackDelay)) {
                  return rotation;
               } else if (rotation.isClamped()) {
                  return rotation;
               } else {
                  PlayerInteractions.attackEntity(this.target);
                  this.attackTimer.reset();
                  this.attackDelay.reroll();
                  if (this.swapStage == 1) {
                     if (this.swapBack.getValue()) {
                        this.swapStage = 2;
                        this.swapBackTimer.reset();
                     } else {
                        this.previousSlot = -1;
                        this.swapStage = 0;
                     }
                  }

                  return rotation;
               }
            }
         }
      }
   }

   private class_1701 findTarget(float fov) {
      if (mc.field_1687 == null) {
         return null;
      } else {
         long now = System.currentTimeMillis();
         this.ownCartPlacements.removeIf(placement -> now - ((AuraCartPlacement)placement).time() > 5000L);
         class_1701 bestCart = null;
         double bestDistSq = Double.MAX_VALUE;
         Rotation viewRotation = new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455());

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1701 cart && cart.method_5805() && !this.isOwnCart(cart)) {
               class_243 center = this.getBoxCenter(cart);
               double distSq = mc.field_1724.method_5649(center.field_1352, center.field_1351, center.field_1350);
               if (!(Math.sqrt(distSq) > 5.0)
                  && (
                     !(fov < 360.0F)
                        || RotationUtil.isWithinAngle(
                           viewRotation, RotationUtil.getRotationToPoint((float)center.field_1352, (float)center.field_1351, (float)center.field_1350), fov
                        )
                  )
                  && distSq < bestDistSq) {
                  bestCart = cart;
                  bestDistSq = distSq;
               }
            }
         }

         return bestCart;
      }
   }

   private boolean isOwnCart(class_1701 cart) {
      class_243 cartPos = PositionUtil.getEntityPos(cart);
      long now = System.currentTimeMillis();

      for (AuraCartPlacement placement : this.ownCartPlacements) {
         if (now - placement.time() <= 5000L && cartPos.method_24802(placement.pos().method_46558(), 1.5)) {
            return true;
         }
      }

      return false;
   }

   private int findSwordSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isSword(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private class_243 getBoxCenter(class_1297 entity) {
      return entity.method_5829().method_1005();
   }

   private double getDistanceToBox(class_1297 entity) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_238 box = entity.method_5829();
      double closestX = class_3532.method_15350(eyePos.field_1352, box.field_1323, box.field_1320);
      double closestY = class_3532.method_15350(eyePos.field_1351, box.field_1322, box.field_1325);
      double closestZ = class_3532.method_15350(eyePos.field_1350, box.field_1321, box.field_1324);
      double dx = eyePos.field_1352 - closestX;
      double dy = eyePos.field_1351 - closestY;
      double dz = eyePos.field_1350 - closestZ;
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private void restorePreviousSlot() {
      if (this.previousSlot != -1) {
         Prestige.silentRotationManager.scheduleSlotSwitch(this.previousSlot);
         this.previousSlot = -1;
      }

      this.swapStage = 0;
   }

   private void resetState() {
      this.target = null;
      this.ownCartPlacements.clear();
      this.previousSlot = -1;
      this.swapStage = 0;
   }

   @Override
   public void onEnable() {
      this.resetState();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.restorePreviousSlot();
      this.target = null;
      this.ownCartPlacements.clear();
   }
}
