package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.CartCatchPearlLanding;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.Render2DEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.BlurredRoundedRectShader;
import dev.zprestige.prestige.render.GlTextureHandle;
import dev.zprestige.prestige.render.MsdfFont;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.RoundedRectShader;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.type.CartCatchState;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1684;
import net.minecraft.class_1753;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_408;
import net.minecraft.class_9278;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Matrix4f;

public class CartPearlCatch extends Module implements RotationProvider {
   private FloatSetting scanRange;
   private FloatSetting minDamage;
   private FloatSetting maxSelfDamage;
   private BoolSetting preferXbow;
   private IntSetting switchDelay;
   private BoolSetting silentAim;
   private FloatSetting silentAimFov;
   private BoolSetting render;
   private static final class_1792[] RAIL_ITEMS = new class_1792[]{class_1802.field_8129, class_1802.field_8848, class_1802.field_8211, class_1802.field_8655};
   private CartCatchState state = CartCatchState.IDLE;
   private UUID pearlUuid;
   private Set handledPearls = new HashSet();
   private int cartX;
   private int cartY;
   private int cartZ;
   private class_2338 firePos;
   private boolean useCrossbow;
   private int previousSlot = -1;
   private int delayTicks = 0;
   private int activeTicks = 0;
   private int aimWaitTicks = 0;
   private int pendingCartSlot = -1;
   private boolean holdingUseKey = false;
   private Rotation shotRotation;
   private int shotFlightTicks = -1;
   private static final class_2960 CART_TEXTURE_ID = class_2960.method_60655("minecraft", "textures/item/tnt_minecart.png");
   private static GlTextureHandle cartTexture;

   public CartPearlCatch() {
      Bootstrap.pre(this);
      this.silentAimFov.visibleWhen(ignored -> this.silentAim.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.handledPearls.clear();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.releaseUseKey();
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.resetState();
   }

   private void resetState() {
      this.state = CartCatchState.IDLE;
      this.pearlUuid = null;
      this.firePos = null;
      this.previousSlot = -1;
      this.delayTicks = 0;
      this.activeTicks = 0;
      this.aimWaitTicks = 0;
      this.pendingCartSlot = -1;
      this.shotRotation = null;
      this.shotFlightTicks = -1;
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.handledPearls.clear();
   }

   private void printMessage(String message) {
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("§7[CartPearlCatch] §f" + message), false);
      }
   }

   private void abort(String reason) {
      this.printMessage("aborted: " + reason);
      if (this.pearlUuid != null) {
         this.handledPearls.add(this.pearlUuid);
      }

      this.releaseUseKey();
      this.resetState();
   }

   private void releaseUseKey() {
      if (this.holdingUseKey) {
         this.holdingUseKey = false;
         mc.field_1690.field_1904.method_23481(false);
         if (mc.field_1724 != null && mc.field_1724.method_6115()) {
            mc.field_1761.method_2897(mc.field_1724);
         }
      }
   }

   private CartCatchPearlLanding predictLanding(class_1684 pearl) {
      double posX = pearl.method_23317();
      double posY = pearl.method_23318();
      double posZ = pearl.method_23321();
      class_243 velocity = pearl.method_18798();
      double motionX = velocity.field_1352;
      double motionY = velocity.field_1351;
      double motionZ = velocity.field_1350;

      for (int tick = 1; tick <= 200; tick++) {
         class_243 prevPos = new class_243(posX, posY, posZ);
         posX += motionX;
         posY += motionY;
         posZ += motionZ;
         motionX *= 0.99;
         motionZ *= 0.99;
         motionY = motionY * 0.99 - 0.03;
         class_3965 hit = mc.field_1687
            .method_17742(new class_3959(prevPos, new class_243(posX, posY, posZ), class_3960.field_17559, class_242.field_1348, pearl));
         if (hit != null && hit.method_17783() == class_240.field_1332) {
            return new CartCatchPearlLanding(hit.method_17784(), tick);
         }

         if (posY < -65.0) {
            break;
         }
      }

      return null;
   }

   private class_1684 findTrackedPearl() {
      if (this.pearlUuid != null && mc.field_1687 != null) {
         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684 pearl && entity.method_5667().equals(this.pearlUuid)) {
               return pearl;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private double estimateExplosionDamage(class_243 targetPos, class_243 explosionPos, double power) {
      double explosionDiameter = power * 2.0;
      double distanceRatio = Math.sqrt(targetPos.method_1025(explosionPos)) / explosionDiameter;
      if (distanceRatio > 1.0) {
         return 0.0;
      } else {
         int visibleRays = 0;

         for (double heightOffset : new double[]{0.2, 1.0, 1.7}) {
            class_243 samplePos = targetPos.method_1031(0.0, heightOffset, 0.0);
            class_3965 hit = mc.field_1687.method_17742(new class_3959(explosionPos, samplePos, class_3960.field_17558, class_242.field_1348, mc.field_1724));
            if (hit == null || hit.method_17783() == class_240.field_1333) {
               visibleRays++;
            }
         }

         double impact = (1.0 - distanceRatio) * (visibleRays / 3.0);
         return (impact * impact + impact) / 2.0 * 7.0 * explosionDiameter + 1.0;
      }
   }

   private class_2338 findBestCartPos(class_243 landing) {
      double explosionPower = this.useCrossbow ? 6.4 : 6.25;
      double arrowSpeed = this.useCrossbow ? 3.15 : 3.0;
      class_2338 landingBlock = class_2338.method_49638(landing);
      class_2338 bestPos = null;
      double bestDamage = this.minDamage.getValue().floatValue();

      for (int dx = -4; dx <= 4; dx++) {
         for (int dy = -1; dy <= 2; dy++) {
            for (int dz = -4; dz <= 4; dz++) {
               class_2338 floorPos = landingBlock.method_10069(dx, dy, dz);
               class_2338 railPos = floorPos.method_10084();
               if (!mc.field_1687.method_8320(floorPos).method_45474()
                  && mc.field_1687.method_8320(railPos).method_45474()
                  && this.isInReach(railPos.method_10263() + 0.5, railPos.method_10264() + 0.5, railPos.method_10260() + 0.5)) {
                  class_243 cartCenter = new class_243(railPos.method_10263() + 0.5, railPos.method_10264() + 0.0625, railPos.method_10260() + 0.5);
                  if (!(Prestige.damageCalculator.getTntCartDamage(mc.field_1724, cartCenter, arrowSpeed) > this.maxSelfDamage.getValue().floatValue())) {
                     double damage = this.estimateExplosionDamage(landing, cartCenter, explosionPower);
                     if (damage >= bestDamage) {
                        bestDamage = damage;
                        bestPos = railPos;
                     }
                  }
               }
            }
         }
      }

      return bestPos;
   }

   private int simulateArrowFlight(float yaw, float pitch, float pullProgress) {
      class_243 eyePos = mc.field_1724.method_33571();
      double arrowX = eyePos.field_1352;
      double arrowY = eyePos.field_1351 - 0.1;
      double arrowZ = eyePos.field_1350;
      double yawRad = Math.toRadians(yaw);
      double pitchRad = Math.toRadians(pitch);
      double motionX = -Math.sin(yawRad) * Math.cos(pitchRad);
      double motionY = -Math.sin(pitchRad);
      double motionZ = Math.cos(yawRad) * Math.cos(pitchRad);
      double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
      double speed = Math.min(pullProgress, 1.05F) * 3.0;
      motionX = motionX / length * speed;
      motionY = motionY / length * speed;
      motionZ = motionZ / length * speed;
      motionX += mc.field_1724.method_18798().field_1352;
      motionZ += mc.field_1724.method_18798().field_1350;
      if (!mc.field_1724.method_24828()) {
         motionY += mc.field_1724.method_18798().field_1351;
      }

      class_238 cartBox = new class_238(this.cartX + 0.01, this.cartY + 0.0625, this.cartZ + 0.01, this.cartX + 0.99, this.cartY + 0.7625, this.cartZ + 0.99);
      class_2338 cartBlock = new class_2338(this.cartX, this.cartY, this.cartZ);

      for (int tick = 1; tick <= 60; tick++) {
         class_243 prevPos = new class_243(arrowX, arrowY, arrowZ);
         int substeps = Math.max(1, (int)Math.ceil(Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) / 0.25));

         for (int step = 0; step < substeps; step++) {
            arrowX += motionX / substeps;
            arrowY += motionY / substeps;
            arrowZ += motionZ / substeps;
            if (cartBox.method_1008(arrowX, arrowY, arrowZ)) {
               return tick;
            }
         }

         class_243 nextPos = new class_243(arrowX, arrowY, arrowZ);
         class_3965 hit = mc.field_1687.method_17742(new class_3959(prevPos, nextPos, class_3960.field_17559, class_242.field_1348, mc.field_1724));
         if (hit != null && hit.method_17783() == class_240.field_1332 && !hit.method_17777().equals(cartBlock)) {
            return -1;
         }

         if (arrowY < this.cartY - 3) {
            return -1;
         }

         motionX *= 0.99;
         motionZ *= 0.99;
         motionY = motionY * 0.99 - 0.05;
      }

      return -1;
   }

   private Rotation getAimRotation(class_243 target) {
      class_243 eyePos = mc.field_1724.method_33571();
      double deltaX = target.field_1352 - eyePos.field_1352;
      double deltaY = target.field_1351 - (eyePos.field_1351 - 0.1);
      double deltaZ = target.field_1350 - eyePos.field_1350;
      double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      return distance < 1.0E-6
         ? null
         : new Rotation((float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0), (float)(-Math.toDegrees(Math.asin(deltaY / distance))));
   }

   private boolean solveShot(float pullProgress) {
      class_243 cartCenter = new class_243(this.cartX + 0.5, this.cartY + 0.45, this.cartZ + 0.5);
      double[] heightOffsets = new double[]{0.0, 0.15, 0.3, 0.5, 0.8, 1.2, 1.8, 2.6};

      for (double heightOffset : heightOffsets) {
         Rotation rotation = this.getAimRotation(cartCenter.method_1031(0.0, heightOffset, 0.0));
         if (rotation != null) {
            int flightTicks = this.simulateArrowFlight(rotation.getYaw(), rotation.getPitch(), pullProgress);
            if (flightTicks != -1) {
               this.shotRotation = rotation;
               this.shotFlightTicks = flightTicks;
               return true;
            }
         }
      }

      return false;
   }

   private class_2338 findFireSpot(class_243 target) {
      Rotation rotation = this.getAimRotation(target);
      if (rotation == null) {
         return null;
      } else {
         class_243 eyePos = mc.field_1724.method_33571();
         double arrowX = eyePos.field_1352;
         double arrowY = eyePos.field_1351 - 0.1;
         double arrowZ = eyePos.field_1350;
         double yawRad = Math.toRadians(rotation.getYaw());
         double pitchRad = Math.toRadians(rotation.getPitch());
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

         class_2338 cartBlock = new class_2338(this.cartX, this.cartY, this.cartZ);
         class_238 playerBox = mc.field_1724.method_5829().method_1014(0.3);

         for (int tick = 0; tick < 60; tick++) {
            int substeps = Math.max(1, (int)Math.ceil(Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) / 0.25));

            for (int step = 0; step < substeps; step++) {
               arrowX += motionX / substeps;
               arrowY += motionY / substeps;
               arrowZ += motionZ / substeps;
               class_2338 stepBlock = class_2338.method_49637(arrowX, arrowY, arrowZ);
               if (stepBlock.equals(cartBlock) || stepBlock.equals(cartBlock.method_10084())) {
                  return null;
               }

               if (!playerBox.method_994(new class_238(stepBlock))) {
                  double centerX = stepBlock.method_10263() + 0.5;
                  double bottomY = stepBlock.method_10264();
                  if (this.isInReach(centerX, bottomY, stepBlock.method_10260() + 0.5)
                     && mc.field_1687.method_8320(stepBlock).method_45474()
                     && mc.field_1687.method_8320(stepBlock.method_10074()).method_26206(mc.field_1687, stepBlock.method_10074(), class_2350.field_11036)) {
                     return stepBlock;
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

   private boolean shotPassesThroughFire(float yaw, float pitch) {
      class_243 eyePos = mc.field_1724.method_33571();
      double arrowX = eyePos.field_1352;
      double arrowY = eyePos.field_1351 - 0.1;
      double arrowZ = eyePos.field_1350;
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

      class_238 cartBox = new class_238(this.cartX + 0.01, this.cartY + 0.0625, this.cartZ + 0.01, this.cartX + 0.99, this.cartY + 0.7625, this.cartZ + 0.99);
      class_2338 cartBlock = new class_2338(this.cartX, this.cartY, this.cartZ);
      class_238 fireBox = this.firePos != null ? new class_238(this.firePos) : null;
      boolean ignited = false;

      for (int tick = 0; tick < 60; tick++) {
         class_243 prevPos = new class_243(arrowX, arrowY, arrowZ);
         int substeps = Math.max(1, (int)Math.ceil(Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ) / 0.25));

         for (int step = 0; step < substeps; step++) {
            arrowX += motionX / substeps;
            arrowY += motionY / substeps;
            arrowZ += motionZ / substeps;
            if (!ignited && fireBox != null && fireBox.method_1008(arrowX, arrowY, arrowZ)) {
               ignited = true;
            }

            if (cartBox.method_1008(arrowX, arrowY, arrowZ)) {
               return ignited;
            }
         }

         class_243 nextPos = new class_243(arrowX, arrowY, arrowZ);
         class_3965 hit = mc.field_1687.method_17742(new class_3959(prevPos, nextPos, class_3960.field_17559, class_242.field_1348, mc.field_1724));
         if (hit != null && hit.method_17783() == class_240.field_1332 && !hit.method_17777().equals(cartBlock)) {
            return false;
         }

         if (arrowY < this.cartY - 3) {
            return false;
         }

         motionX *= 0.99;
         motionZ *= 0.99;
         motionY = motionY * 0.99 - 0.05;
      }

      return false;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (this.state == CartCatchState.IDLE) {
            this.scanForPearls();
         } else if (++this.activeTicks > 100) {
            this.abort("timed out");
         } else {
            switch (this.state) {
               case ARMED:
                  class_1684 pearl = this.findTrackedPearl();
                  if (pearl == null) {
                     this.abort("too late — the pearl already landed");
                     return;
                  }

                  int ticksLeft = this.getTicksUntilLanding(pearl);
                  if (this.useCrossbow) {
                     this.solveShot(1.05F);
                     if (ticksLeft <= this.getLeadTicks() + Math.max(this.shotFlightTicks, 0)) {
                        this.state = CartCatchState.SWITCH_RAIL;
                     }
                  } else if (ticksLeft <= this.getLeadTicks() + 20) {
                     this.state = CartCatchState.SWITCH_RAIL;
                  }
                  break;
               case SWITCH_RAIL:
                  int railSlot = this.findRailSlot();
                  if (railSlot == -1) {
                     this.abort("no rail in hotbar");
                     return;
                  }

                  if (!this.isInReach(this.cartX + 0.5, this.cartY + 0.5, this.cartZ + 0.5)) {
                     this.abort("placement out of reach");
                     return;
                  }

                  class_2338 railSupport = new class_2338(this.cartX, this.cartY - 1, this.cartZ);
                  InventoryUtil.selectSlot(railSlot);
                  this.clickBlock(new class_3965(new class_243(this.cartX + 0.5, this.cartY, this.cartZ + 0.5), class_2350.field_11036, railSupport, false));
                  this.delayTicks = this.switchDelay.getValue();
                  this.state = CartCatchState.SWITCH_CART;
                  break;
               case SWITCH_CART:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  Integer cartSlot = this.findTntCartSlot();
                  if (cartSlot == null) {
                     this.abort("no TNT carts");
                     return;
                  }

                  if (mc.field_1724.method_31548().method_5438(cartSlot).method_7909() != class_1802.field_8069) {
                     return;
                  }

                  if (!this.isInReach(this.cartX + 0.5, this.cartY + 0.5, this.cartZ + 0.5)) {
                     this.abort("cart out of reach");
                     return;
                  }

                  InventoryUtil.selectSlot(cartSlot);
                  PlayerInteractions.interactBlock(
                     new class_3965(
                        new class_243(this.cartX + 0.5, this.cartY + 0.125, this.cartZ + 0.5),
                        class_2350.field_11036,
                        new class_2338(this.cartX, this.cartY, this.cartZ),
                        false
                     )
                  );
                  if (this.useCrossbow) {
                     this.delayTicks = this.switchDelay.getValue();
                     this.state = CartCatchState.SWITCH_FIRE;
                  } else {
                     this.state = CartCatchState.SWITCH_BOW;
                  }
                  break;
               case SWITCH_FIRE:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  if (this.firePos == null) {
                     this.firePos = this.findFireSpot(new class_243(this.cartX + 0.5, this.cartY + 0.45, this.cartZ + 0.5));
                     if (this.firePos == null) {
                        this.abort("no fire spot on the shot path");
                        return;
                     }
                  }

                  int flintSlot = this.findFlintAndSteelSlot();
                  if (flintSlot == -1) {
                     this.abort("lost the flint & steel");
                     return;
                  }

                  class_2338 fireSupport = this.firePos.method_10074();
                  InventoryUtil.selectSlot(flintSlot);
                  this.clickBlock(
                     new class_3965(
                        new class_243(fireSupport.method_10263() + 0.5, fireSupport.method_10264() + 1.0, fireSupport.method_10260() + 0.5),
                        class_2350.field_11036,
                        fireSupport,
                        false
                     )
                  );
                  this.delayTicks = this.switchDelay.getValue();
                  this.state = CartCatchState.SWITCH_XBOW;
                  break;
               case SWITCH_XBOW:
                  if (this.delayTicks > 0) {
                     this.delayTicks--;
                     return;
                  }

                  int crossbowSlot = this.findChargedCrossbowSlot();
                  if (crossbowSlot == -1) {
                     this.abort("no charged crossbow");
                     return;
                  }

                  InventoryUtil.selectSlot(crossbowSlot);
                  this.aimWaitTicks = 0;
                  this.state = CartCatchState.FIRE;
                  break;
               case FIRE:
                  Rotation aimRotation = this.getAimRotation(new class_243(this.cartX + 0.5, this.cartY + 0.45, this.cartZ + 0.5));
                  if (aimRotation != null && this.shotPassesThroughFire(aimRotation.getYaw(), aimRotation.getPitch())) {
                     this.shotRotation = aimRotation;
                     int flightTicks = this.simulateArrowFlight(aimRotation.getYaw(), aimRotation.getPitch(), 1.05F);
                     if (flightTicks != -1) {
                        this.shotFlightTicks = flightTicks;
                     }
                  }

                  if (this.shotRotation == null) {
                     this.abort("no firing line through the fire");
                     return;
                  }

                  if (!InventoryUtil.isHolding(class_1802.field_8399)) {
                     int chargedCrossbowSlot = this.findChargedCrossbowSlot();
                     if (chargedCrossbowSlot == -1) {
                        this.abort("crossbow lost its charge");
                        return;
                     }

                     InventoryUtil.selectSlot(chargedCrossbowSlot);
                     return;
                  }

                  if (!this.shouldFireNow()) {
                     return;
                  }

                  Rotation xbowActiveRotation = Prestige.silentRotationManager.getActiveRotation();
                  if (xbowActiveRotation != null && xbowActiveRotation.isClamped() && this.aimWaitTicks++ < 5) {
                     return;
                  }

                  mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.finishCatch();
                  break;
               case SWITCH_BOW:
                  Integer bowSlot = InventoryUtil.findHotbarSlot(class_1802.field_8102);
                  if (bowSlot == null) {
                     this.abort("no bow in hotbar");
                     return;
                  }

                  InventoryUtil.selectSlot(bowSlot);
                  this.state = CartCatchState.USE_BOW;
                  break;
               case USE_BOW:
                  mc.field_1690.field_1904.method_23481(true);
                  mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                  this.holdingUseKey = true;
                  this.state = CartCatchState.CHARGE_WAIT;
                  break;
               case CHARGE_WAIT:
                  if (!mc.field_1690.field_1904.method_1434()) {
                     mc.field_1690.field_1904.method_23481(true);
                  }

                  int useTime = mc.field_1724.method_6048();
                  if (useTime >= 3) {
                     this.solveShot(class_1753.method_7722(useTime));
                  }

                  if (this.shotRotation == null && useTime >= 30) {
                     this.abort("no firing line at the cart");
                     return;
                  }

                  if (this.shotRotation != null && (this.shouldFireNow() || useTime >= 30)) {
                     this.aimWaitTicks = 0;
                     this.state = CartCatchState.RELEASE;
                  }
                  break;
               case RELEASE:
                  if (this.shotRotation == null) {
                     this.abort("no firing line at the cart");
                     return;
                  }

                  if (!this.shouldFireNow() && mc.field_1724.method_6048() < 30) {
                     if (!mc.field_1690.field_1904.method_1434()) {
                        mc.field_1690.field_1904.method_23481(true);
                     }

                     return;
                  }

                  Rotation bowActiveRotation = Prestige.silentRotationManager.getActiveRotation();
                  if (bowActiveRotation != null && bowActiveRotation.isClamped() && this.aimWaitTicks++ < 5) {
                     if (!mc.field_1690.field_1904.method_1434()) {
                        mc.field_1690.field_1904.method_23481(true);
                     }

                     return;
                  }

                  this.holdingUseKey = false;
                  mc.field_1690.field_1904.method_23481(false);
                  if (mc.field_1724.method_6115()) {
                     mc.field_1761.method_2897(mc.field_1724);
                  }

                  this.finishCatch();
            }
         }
      }
   }

   private int getTicksUntilLanding(class_1684 pearl) {
      CartCatchPearlLanding landing = this.predictLanding(pearl);
      return landing != null ? landing.ticksUntilLanding() : 0;
   }

   private int getLeadTicks() {
      int switchTicks = this.switchDelay.getValue();
      return this.useCrossbow ? 3 * switchTicks + 4 : switchTicks + 2;
   }

   private boolean shouldFireNow() {
      if (this.shotFlightTicks < 0) {
         return false;
      } else {
         class_1684 pearl = this.findTrackedPearl();
         if (pearl == null) {
            return true;
         } else {
            CartCatchPearlLanding landing = this.predictLanding(pearl);
            return landing == null || landing.ticksUntilLanding() <= this.shotFlightTicks + 1;
         }
      }
   }

   private void finishCatch() {
      if (this.pearlUuid != null) {
         this.handledPearls.add(this.pearlUuid);
      }

      if (this.previousSlot != -1) {
         InventoryUtil.selectSlot(this.previousSlot);
      }

      this.resetState();
   }

   private void scanForPearls() {
      if (this.findRailSlot() != -1) {
         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684 pearl && !this.handledPearls.contains(pearl.method_5667())) {
               double range = this.scanRange.getValue().floatValue();
               class_243 eyePos = mc.field_1724.method_33571();
               double dx = pearl.method_23317() - eyePos.field_1352;
               double dy = pearl.method_23318() - eyePos.field_1351;
               double dz = pearl.method_23321() - eyePos.field_1350;
               if (!(dx * dx + dy * dy + dz * dz > range * range)
                  && pearl.method_24921() instanceof class_1657 thrower
                  && !thrower.equals(mc.field_1724)
                  && Prestige.botFilter.isValidTarget(thrower)
                  && !Prestige.friendManager.isFriend(thrower.method_5477().getString())) {
                  CartCatchPearlLanding landing = this.predictLanding(pearl);
                  if (landing != null && landing.ticksUntilLanding() <= 100) {
                     boolean canUseCrossbow = this.preferXbow.getValue() && this.findChargedCrossbowSlot() != -1 && this.findFlintAndSteelSlot() != -1;
                     if ((canUseCrossbow || InventoryUtil.findHotbarSlot(class_1802.field_8102) != null) && this.findTntCartSlot() != null) {
                        this.useCrossbow = canUseCrossbow;
                        class_2338 cartPos = this.findBestCartPos(landing.landingPos());
                        if (cartPos != null) {
                           this.pearlUuid = pearl.method_5667();
                           this.cartX = cartPos.method_10263();
                           this.cartY = cartPos.method_10264();
                           this.cartZ = cartPos.method_10260();
                           if (this.solveShot(canUseCrossbow ? 1.05F : 1.0F)) {
                              this.previousSlot = InventoryUtil.getSelectedSlot();
                              this.activeTicks = 0;
                              this.delayTicks = 0;
                              this.state = CartCatchState.ARMED;
                              return;
                           }

                           this.pearlUuid = null;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724 != null && mc.field_1687 != null && this.silentAim.getValue()) {
         if (this.shotRotation == null
            || this.state != CartCatchState.FIRE
               && this.state != CartCatchState.RELEASE
               && this.state != CartCatchState.SWITCH_XBOW
               && this.state != CartCatchState.SWITCH_BOW
               && this.state != CartCatchState.USE_BOW
               && this.state != CartCatchState.CHARGE_WAIT) {
            class_243 aimPoint = null;
            if (this.state == CartCatchState.SWITCH_RAIL || this.state == CartCatchState.SWITCH_CART) {
               aimPoint = new class_243(this.cartX + 0.5, this.cartY + 0.5, this.cartZ + 0.5);
            } else if (this.state == CartCatchState.SWITCH_FIRE && this.firePos != null) {
               aimPoint = this.firePos.method_46558();
            }

            if (aimPoint != null) {
               Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
               if (rotation != null && Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()) {
                  return rotation;
               }
            }

            return null;
         } else {
            return Math.abs(RotationUtil.wrapDegrees(this.shotRotation.getYaw() - mc.field_1724.method_36454())) <= this.silentAimFov.getValue()
               ? this.shotRotation
               : null;
         }
      } else {
         return null;
      }
   }

   @Subscribe
   public void onRender2D(Render2DEvent event) {
      if (this.render.getValue()
         && (mc.field_1755 == null || mc.field_1755 instanceof class_408)
         && mc.field_1687 != null
         && mc.field_1724 != null
         && this.state != CartCatchState.IDLE) {
         if (cartTexture == null) {
            cartTexture = GlTextureHandle.wrapMinecraftTexture(CART_TEXTURE_ID);
         }

         class_1684 pearl = this.findTrackedPearl();
         String etaText = pearl == null ? "!" : String.format("%.1fs", this.getTicksUntilLanding(pearl) / 20.0F);
         class_243 screenPos = Render2D.worldToScreen(new class_243(this.cartX + 0.5, this.cartY + 0.8, this.cartZ + 0.5));
         if (!(screenPos.field_1350 < 0.0) && !(screenPos.field_1350 >= 1.0)) {
            MsdfFont font = Prestige.fontManager.getDefaultFont();
            float lineHeight = font.getLineHeight();
            float iconSize = 16.0F;
            float lineGap = 3.0F;
            float dividerHeight = 0.5F;
            float paddingX = 4.0F;
            float paddingY = 3.0F;
            float cornerRadius = 5.0F;
            float etaWidth = font.getTextWidth(etaText);
            float contentWidth = Math.max(iconSize, etaWidth);
            float contentHeight = iconSize + lineGap + dividerHeight + lineGap + lineHeight;
            float boxWidth = contentWidth + 2.0F * paddingX;
            float boxHeight = contentHeight + 2.0F * paddingY;
            float centerX = (float)screenPos.field_1352;
            float centerY = (float)screenPos.field_1351;
            float boxX = centerX - boxWidth / 2.0F;
            float boxY = centerY - boxHeight / 2.0F;
            Matrix4f matrix = new Matrix4f();
            Color backgroundColor = new Color(14, 14, 14, 200);
            Color dividerColor = new Color(255, 255, 255, 50);
            Color textColor = new Color(255, 255, 255, 255);
            BlurredRoundedRectShader.drawBlurredRect(event.renderer, event.context, matrix, boxX, boxY, boxWidth, boxHeight, 5, cornerRadius);
            RoundedRectShader.drawRoundedRect(event.renderer, event.context, matrix, boxX, boxY, boxWidth, boxHeight, backgroundColor, cornerRadius);
            float iconX = centerX - iconSize / 2.0F;
            float iconY = boxY + paddingY;
            Render2D.drawTexture(iconX, iconY, iconSize, iconSize, matrix, cartTexture, textColor);
            float dividerLeft = boxX + paddingX;
            float dividerRight = boxX + boxWidth - paddingX;
            float dividerY = iconY + iconSize + lineGap;
            ShapeRenderer.drawRect(matrix, dividerLeft, dividerY, dividerRight, dividerY + dividerHeight, dividerColor);
            font.drawText(matrix, etaText, centerX - etaWidth / 2.0F, dividerY + dividerHeight + lineGap, textColor);
         }
      }
   }

   private void clickBlock(class_3965 hit) {
      if (mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit).method_23665()) {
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

   private int findChargedCrossbowSlot() {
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

   private Integer findTntCartSlot() {
      Integer hotbarSlot = InventoryUtil.findHotbarSlot(class_1802.field_8069);
      if (hotbarSlot != null) {
         this.pendingCartSlot = -1;
         return hotbarSlot;
      } else {
         int cartInvSlot = -1;

         for (int slot = 9; slot < 36; slot++) {
            if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8069) {
               cartInvSlot = slot;
               break;
            }
         }

         if (cartInvSlot == -1) {
            return null;
         } else {
            int selectedSlot = InventoryUtil.getSelectedSlot();
            int emptySlot = -1;

            for (int hotbarIndex = 0; hotbarIndex < 9; hotbarIndex++) {
               if (hotbarIndex != selectedSlot && mc.field_1724.method_31548().method_5438(hotbarIndex).method_7960()) {
                  emptySlot = hotbarIndex;
                  break;
               }
            }

            if (emptySlot == -1) {
               return null;
            } else {
               if (this.pendingCartSlot != -1) {
                  if (Prestige.inventorySwapQueue != null && Prestige.inventorySwapQueue.hasPendingSwaps()) {
                     return this.pendingCartSlot;
                  }

                  this.pendingCartSlot = -1;
               }

               InventoryUtil.swapSlot(cartInvSlot, emptySlot);
               this.pendingCartSlot = emptySlot;
               return emptySlot;
            }
         }
      }
   }
}
