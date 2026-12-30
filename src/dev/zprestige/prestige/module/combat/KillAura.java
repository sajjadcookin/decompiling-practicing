package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.AutoAttackEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2846;
import net.minecraft.class_3532;
import net.minecraft.class_2846.class_2847;

public class KillAura extends Module implements RotationProvider {
   public static KillAura instance;
   private FloatSetting reach;
   private BoolSetting stickyTargeting;
   private BoolSetting humanizedAim;
   private BoolSetting playerOnly;
   private BoolSetting weaponOnly;
   private EnumSetting cooldownMode;
   private RangeSetting cooldownRange;
   private FloatSetting missChance;
   private FloatSetting maxYaw;
   private FloatSetting targetFov;
   private EnumSetting onShielding;
   private MultiSetting aimPoints;
   private BoolSetting renderDot;
   private FloatSetting dotSize;
   private ColorSetting dotColor;
   private StopWatch attackTimer = new StopWatch();
   private StopWatch releaseUseTimer = new StopWatch();
   private class_1297 currentTarget;
   private static final String[] AIM_POINT_NAMES = new String[]{"Head", "Neck", "Chest", "Waist", "Thighs", "Legs"};
   private static final double[] AIM_POINT_HEIGHTS = new double[]{0.95, 0.85, 0.7, 0.55, 0.35, 0.1};

   public KillAura() {
      Bootstrap.pre(this);
      instance = this;
      this.cooldownRange.visibleWhen(ignored -> this.cooldownMode.getValue().equals("Range"));
      this.dotColor.visibleWhen(ignored -> this.renderDot.getValue());
      this.dotSize.visibleWhen(ignored -> this.renderDot.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724.method_6115()) {
         return null;
      } else if (AutoObbyCrystal.sequenceActive) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (!InventoryUtil.isSword(mc.field_1724.method_6047())
         && !(mc.field_1724.method_6047().method_7909() instanceof class_1743)
         && this.weaponOnly.getValue()) {
         return null;
      } else {
         String attackNotReady = this.cooldownMode.getValue();

         float cooldownThreshold = switch (attackNotReady) {
            case "Vanilla" -> 1.0F;
            case "Range" -> this.cooldownRange.randomInRange() / 100.0F;
            default -> this.cooldownRange.getLow() / 100.0F;
         };
         boolean attackNotReady = !this.attackTimer.hasElapsed(100.0F)
            || mc.field_1724.method_7261(0.0F) < cooldownThreshold
            || !mc.field_1724.method_24828() && mc.field_1724.field_6017 <= 0.0;
         if (this.currentTarget != null) {
            if (!this.currentTarget.method_5805()) {
               this.currentTarget = null;
               return null;
            }

            class_243 targetEyePos = this.currentTarget.method_33571();
            if (Math.sqrt(mc.field_1724.method_5649(targetEyePos.field_1352, targetEyePos.field_1351, targetEyePos.field_1350)) > 5.0) {
               this.currentTarget = null;
            }

            Rotation rotationToTarget = RotationUtil.getRotationTo(targetEyePos);
            if (!RotationUtil.isWithinAngle(
               new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455()), rotationToTarget, this.maxYaw.getValue() * 2.0F
            )) {
               this.currentTarget = null;
            }
         }

         if (!this.stickyTargeting.getValue() || this.currentTarget == null) {
            this.currentTarget = this.findTarget(this.playerOnly.getValue(), this.targetFov.getValue());
         }

         if (this.currentTarget == null) {
            return null;
         } else {
            class_243 aimPoint = this.getAimPoint(this.currentTarget);
            Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
            if (this.humanizedAim.getValue() && !rotation.isClamped()) {
               rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
            }

            if (rotation.getYaw() - mc.field_1724.method_36454() > this.maxYaw.getValue() * 2.0F
               || rotation.getYaw() - mc.field_1724.method_36454() < -this.maxYaw.getValue() * 2.0F) {
               return null;
            } else if (!mc.field_1724.method_6057(this.currentTarget)) {
               return null;
            } else if (BlockUtil.isCobwebInLineOfSight(this.currentTarget)) {
               return null;
            } else if (this.getHitboxDistance(this.currentTarget) > this.reach.getValue().floatValue()) {
               return null;
            } else if (attackNotReady) {
               return null;
            } else if (rotation.isClamped()) {
               return rotation;
            } else if (this.missChance.getValue() > 0.0F && RandomUtil.randomFloat(0.0F, 100.0F) < this.missChance.getValue()) {
               this.attackTimer.reset();
               return null;
            } else {
               new AutoAttackEvent().post();
               if (this.currentTarget instanceof class_1657 shieldingPlayer && TargetSelector.isBlockingWithShield(shieldingPlayer)) {
                  String shieldMode = this.onShielding.getValue();
                  if (shieldMode.equals("Skip")) {
                     return null;
                  }

                  if (shieldMode.equals("Prefer Axe") && !(mc.field_1724.method_6047().method_7909() instanceof class_1743)) {
                     int axeSlot = this.findAxeSlot();
                     if (axeSlot != -1) {
                        Prestige.silentSlotManager.spoofSlot(axeSlot);
                     }
                  }
               }

               PlayerInteractions.attackEntity(this.currentTarget);
               this.attackTimer.reset();
               return rotation;
            }
         }
      }
   }

   private int findAxeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() instanceof class_1743) {
            return slot;
         }
      }

      return -1;
   }

   private class_1297 findTarget(boolean onlyPlayers, float maxFov) {
      class_1297 closest = null;
      double closestDistanceSq = Double.MAX_VALUE;
      Rotation playerRotation = new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455());

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity != mc.field_1724
            && entity.method_5805()
            && (!onlyPlayers || TargetSelector.isPlayer(entity))
            && Prestige.botFilter.isValidTarget(entity)
            && (!(entity instanceof class_1657) || !Prestige.friendManager.isFriend(entity.method_5477().getString()))) {
            class_243 eyePos = entity.method_33571();
            double distanceSq = mc.field_1724.method_5649(eyePos.field_1352, eyePos.field_1351, eyePos.field_1350);
            if (!(Math.sqrt(distanceSq) > 5.0)
               && (
                  !(maxFov < 360.0F)
                     || RotationUtil.isWithinAngle(
                        playerRotation, RotationUtil.getRotationToPoint((float)eyePos.field_1352, (float)eyePos.field_1351, (float)eyePos.field_1350), maxFov
                     )
               )
               && distanceSq < closestDistanceSq) {
               closest = entity;
               closestDistanceSq = distanceSq;
            }
         }
      }

      return closest;
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private double getHitboxDistance(class_1297 entity) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_238 box = entity.method_5829();
      double nearestX = class_3532.method_15350(eyePos.field_1352, box.field_1323, box.field_1320);
      double nearestY = class_3532.method_15350(eyePos.field_1351, box.field_1322, box.field_1325);
      double nearestZ = class_3532.method_15350(eyePos.field_1350, box.field_1321, box.field_1324);
      double dx = eyePos.field_1352 - nearestX;
      double dy = eyePos.field_1351 - nearestY;
      double dz = eyePos.field_1350 - nearestZ;
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private class_243 getAimPoint(class_1297 entity) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_238 box = entity.method_5829();
      double boxHeight = box.field_1325 - box.field_1322;
      if (boxHeight <= 0.0) {
         return entity.method_33571();
      } else {
         double nearestX = class_3532.method_15350(eyePos.field_1352, box.field_1323, box.field_1320);
         double nearestZ = class_3532.method_15350(eyePos.field_1350, box.field_1321, box.field_1324);
         double horizontalDistSq = (eyePos.field_1352 - nearestX) * (eyePos.field_1352 - nearestX)
            + (eyePos.field_1350 - nearestZ) * (eyePos.field_1350 - nearestZ);
         double bestDistSq = Double.POSITIVE_INFINITY;
         class_243 bestPoint = null;

         for (int index = 0; index < AIM_POINT_NAMES.length; index++) {
            if (this.aimPoints.isSelected(AIM_POINT_NAMES[index])) {
               double pointY = box.field_1322 + AIM_POINT_HEIGHTS[index] * boxHeight;
               double dy = eyePos.field_1351 - pointY;
               double distSq = horizontalDistSq + dy * dy;
               if (distSq < bestDistSq) {
                  bestDistSq = distSq;
                  bestPoint = new class_243(nearestX, pointY, nearestZ);
               }
            }
         }

         return bestPoint != null ? bestPoint : entity.method_33571();
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2846 actionPacket && actionPacket.method_12363() == class_2847.field_12974) {
         this.releaseUseTimer.reset();
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderDot.getValue()) {
         class_1297 target = this.currentTarget;
         if (target != null && target.method_5805()) {
            class_243 lastPos = PositionUtil.getLastPos(target);
            float tickDelta = Render2D.getTickDelta();
            double eyeHeight = target.method_23320() - target.method_23318();
            double renderX = lastPos.field_1352 + (target.method_23317() - lastPos.field_1352) * tickDelta;
            double renderY = lastPos.field_1351 + (target.method_23318() - lastPos.field_1351) * tickDelta + eyeHeight;
            double renderZ = lastPos.field_1350 + (target.method_23321() - lastPos.field_1350) * tickDelta;
            float radius = this.dotSize.getValue();
            float minX = (float)(renderX - radius);
            float minY = (float)(renderY - radius);
            float minZ = (float)(renderZ - radius);
            float maxX = (float)(renderX + radius);
            float maxY = (float)(renderY + radius);
            float maxZ = (float)(renderZ + radius);
            Color fillColor = this.dotColor.getValue();
            Color outlineColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), Math.min(255, fillColor.getAlpha() + 55));
            ShapeRenderer.drawFilledBox(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
            ShapeRenderer.drawBoxOutline(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, outlineColor);
         }
      }
   }
}
