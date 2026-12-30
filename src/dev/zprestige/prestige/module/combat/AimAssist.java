package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public class AimAssist extends Module {
   private EnumSetting mode;
   private EnumSetting target;
   private FloatSetting fov;
   private FloatSetting range;
   private BoolSetting stickyTargeting;
   private BoolSetting throughWalls;
   private BoolSetting onlyOnRotate;
   private BoolSetting stopOnBlockBreak;
   private BoolSetting weaponOnly;
   private BoolSetting crystalOnly;
   private BoolSetting requireLeftClick;
   private BoolSetting requireRightClick;
   private FloatSetting reactionDelay;
   private FloatSetting speed;
   private FloatSetting randomness;
   private BoolSetting smoothen;
   private FloatSetting smoothness;
   private BoolSetting predictMovement;
   private FloatSetting predictMultiply;
   private BoolSetting verticalOnly;
   private BoolSetting stopOnHitbox;
   private class_1297 currentTarget;
   private StopWatch reactionTimer = new StopWatch();
   private float rolledReactionDelay = 0.0F;
   private double[] lastMousePos = new double[]{0.0, 0.0};
   private float smoothedYawDelta = 0.0F;
   private float smoothedPitchDelta = 0.0F;

   public AimAssist() {
      Bootstrap.pre(this);
      this.weaponOnly.visibleWhen(ignored -> this.mode.getValue().equals("Players"));
      this.requireLeftClick.visibleWhen(ignored -> this.mode.getValue().equals("Players"));
      this.predictMultiply.visibleWhen(ignored -> this.predictMovement.getValue() && this.mode.getValue().equals("Players"));
      this.crystalOnly.visibleWhen(ignored -> this.mode.getValue().equals("Crystals"));
      this.verticalOnly.visibleWhen(ignored -> this.mode.getValue().equals("Crystals"));
      this.predictMovement.visibleWhen(ignored -> this.mode.getValue().equals("Players"));
      this.requireRightClick.visibleWhen(ignored -> this.mode.getValue().equals("Crystals"));
      this.smoothness.visibleWhen(ignored -> this.smoothen.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && !AutoObbyCrystal.sequenceActive
         && (
            !this.stopOnBlockBreak.getValue()
               || mc.field_1765 == null
               || mc.field_1765.method_17783() != class_240.field_1332
               || !mc.field_1690.field_1886.method_1434()
         )) {
         if (this.mode.getValue().equals("Players")) {
            if (this.weaponOnly.getValue() && !InventoryUtil.isSword(mc.field_1724.method_6047()) && !(InventoryUtil.getHeldItem() instanceof class_1743)) {
               return;
            }

            if (this.requireLeftClick.getValue() && !mc.field_1690.field_1886.method_1434()) {
               return;
            }
         }

         if (this.mode.getValue().equals("Crystals")) {
            if (this.crystalOnly.getValue() && !InventoryUtil.isHolding(class_1802.field_8301)) {
               return;
            }

            if (this.requireRightClick.getValue() && !mc.field_1690.field_1904.method_1434()) {
               return;
            }
         }

         class_1297 previousTarget = this.currentTarget;
         if (this.currentTarget != null) {
            if (!this.currentTarget.method_5805()) {
               this.currentTarget = null;
            } else {
               class_243 targetEyePos = this.currentTarget.method_33571();
               if (Math.sqrt(mc.field_1724.method_5649(targetEyePos.field_1352, targetEyePos.field_1351, targetEyePos.field_1350))
                  > this.range.getValue().floatValue()) {
                  this.currentTarget = null;
               } else {
                  if (this.fov.getValue() < 360.0F) {
                     Rotation rotationToTarget = RotationUtil.getRotationTo(targetEyePos);
                     if (!RotationUtil.isWithinAngle(
                        new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455()), rotationToTarget, this.fov.getValue()
                     )) {
                        this.currentTarget = null;
                     }
                  }

                  if (this.currentTarget != null && !this.throughWalls.getValue() && !mc.field_1724.method_6057(this.currentTarget)) {
                     this.currentTarget = null;
                  }
               }
            }
         }

         if (!this.stickyTargeting.getValue() || this.currentTarget == null) {
            this.currentTarget = this.findTarget();
         }

         if (this.currentTarget == null || !this.currentTarget.equals(previousTarget)) {
            this.reactionTimer.reset();
            float baseDelay = this.reactionDelay.getValue();
            this.rolledReactionDelay = baseDelay * RandomUtil.randomFloat(0.75F, 1.25F);
            this.smoothedYawDelta = 0.0F;
            this.smoothedPitchDelta = 0.0F;
         }

         if (this.onlyOnRotate.getValue()) {
            double lastMouseX = this.lastMousePos[0];
            double lastMouseY = this.lastMousePos[1];
            this.lastMousePos[0] = mc.field_1729.method_1603();
            this.lastMousePos[1] = mc.field_1729.method_1604();
            if (lastMouseX == this.lastMousePos[0] && lastMouseY == this.lastMousePos[1]) {
               return;
            }
         }

         if (this.reactionTimer.hasElapsed(this.rolledReactionDelay)
            && (
               !this.stopOnHitbox.getValue()
                  || this.currentTarget == null
                  || mc.field_1765 == null
                  || mc.field_1765.method_17783() != class_240.field_1331
                  || !((class_3966)mc.field_1765).method_17782().equals(this.currentTarget)
            )
            && this.currentTarget != null) {
            class_243 aimPos = this.currentTarget.method_33571();
            if (this.currentTarget instanceof class_1511) {
               aimPos = PositionUtil.getEntityPos(this.currentTarget);
            }

            class_243 predictionOffset = new class_243(
                  this.currentTarget.method_23317() - this.currentTarget.field_6014,
                  this.currentTarget.method_23318() - this.currentTarget.field_6036,
                  this.currentTarget.method_23321() - this.currentTarget.field_5969
               )
               .method_1021(this.predictMultiply.getValue().floatValue());
            if (this.predictMovement.getValue() && this.mode.getValue().equals("Players")) {
               aimPos = aimPos.method_1019(predictionOffset);
            }

            Rotation targetRotation = RotationUtil.getRotationTo(aimPos);
            float yawDelta = targetRotation.getYaw() - mc.field_1724.method_36454();
            float pitchDelta = targetRotation.getPitch() - mc.field_1724.method_36455();
            yawDelta = class_3532.method_15393(yawDelta);
            if (!(this.fov.getValue() < 360.0F) || !(Math.abs(yawDelta) > this.fov.getValue() / 2.0F) && !(Math.abs(pitchDelta) > this.fov.getValue() / 2.0F)) {
               float fps = Math.max(mc.method_47599(), 1);
               float maxStep = this.speed.getValue() * 2.0F / fps;
               float jitterFactor = 1.0F - RandomUtil.randomFloat(0.0F, this.randomness.getValue() / 100.0F) * 0.3F;
               maxStep *= jitterFactor;
               float smoothingFactor = Math.min(this.speed.getValue() / 100.0F * 0.15F, 1.0F);
               if (this.smoothen.getValue()) {
                  float glideFactor = Math.max(0.02F, 1.0F - this.smoothness.getValue() / 100.0F);
                  smoothingFactor = Math.max(0.005F, glideFactor * 0.18F);
                  maxStep *= glideFactor;
               }

               this.smoothedYawDelta = this.smoothedYawDelta + (yawDelta - this.smoothedYawDelta) * smoothingFactor;
               this.smoothedPitchDelta = this.smoothedPitchDelta + (pitchDelta - this.smoothedPitchDelta) * smoothingFactor;
               if (!this.mode.getValue().equals("Crystals") || !this.verticalOnly.getValue()) {
                  float yawStep = Math.min(Math.abs(this.smoothedYawDelta), maxStep) * Math.signum(this.smoothedYawDelta);
                  if (Math.abs(yawDelta) <= maxStep) {
                     mc.field_1724.method_36456(targetRotation.getYaw());
                  } else {
                     mc.field_1724.method_36456(mc.field_1724.method_36454() + yawStep);
                  }
               }

               class_238 targetBox = this.currentTarget.method_5829();
               Rotation bottomRotation = RotationUtil.getRotationToPoint(
                  (float)(targetBox.field_1323 + (targetBox.field_1320 - targetBox.field_1323) / 2.0),
                  (float)(targetBox.field_1322 + predictionOffset.method_10214()),
                  (float)(targetBox.field_1321 + (targetBox.field_1324 - targetBox.field_1321) / 2.0)
               );
               Rotation topRotation = RotationUtil.getRotationToPoint(
                  (float)(targetBox.field_1323 + (targetBox.field_1320 - targetBox.field_1323) / 2.0),
                  (float)(targetBox.field_1325 + predictionOffset.method_10214()),
                  (float)(targetBox.field_1321 + (targetBox.field_1324 - targetBox.field_1321) / 2.0)
               );
               float bottomPitch = bottomRotation.getPitch();
               float topPitch = topRotation.getPitch();
               if (mc.field_1724.method_36455() > bottomPitch || mc.field_1724.method_36455() < topPitch) {
                  float pitchStep = Math.min(Math.abs(this.smoothedPitchDelta), maxStep) * Math.signum(this.smoothedPitchDelta);
                  if (Math.abs(pitchDelta) <= maxStep) {
                     mc.field_1724.method_36457(targetRotation.getPitch());
                  } else {
                     mc.field_1724.method_36457(mc.field_1724.method_36455() + pitchStep);
                  }
               }
            }
         }
      }
   }

   private class_1297 findTarget() {
      String priority = this.target.getValue();
      class_1297 bestTarget = null;
      double bestScore = Double.MAX_VALUE;
      Rotation playerRotation = new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455());

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity.method_5805()) {
            boolean isPlayer = TargetSelector.isPlayer(entity);
            if ((isPlayer || entity instanceof class_1511)
               && (!isPlayer || this.mode.getValue().equals("Players"))
               && (!(entity instanceof class_1511) || this.mode.getValue().equals("Crystals"))
               && Prestige.botFilter.isValidTarget(entity)
               && (!(entity instanceof class_1657) || !Prestige.friendManager.isFriend(entity.method_5477().getString()))) {
               class_243 eyePos = entity.method_33571();
               double distanceSq = mc.field_1724.method_5649(eyePos.field_1352, eyePos.field_1351, eyePos.field_1350);
               if (!(Math.sqrt(distanceSq) > this.range.getValue().floatValue())) {
                  Rotation rotation = RotationUtil.getRotationToPoint((float)eyePos.field_1352, (float)eyePos.field_1351, (float)eyePos.field_1350);
                  if ((!(this.fov.getValue() < 360.0F) || RotationUtil.isWithinAngle(playerRotation, rotation, this.fov.getValue()))
                     && (this.throughWalls.getValue() || mc.field_1724.method_6057(entity))) {
                     double score = this.scoreTarget(entity, distanceSq, rotation, priority);
                     if (score < bestScore) {
                        bestTarget = entity;
                        bestScore = score;
                     }
                  }
               }
            }
         }
      }

      return bestTarget;
   }

   private double scoreTarget(class_1297 entity, double distanceSq, Rotation rotation, String priority) {
      switch (priority) {
         case "Crosshair":
            return RotationUtil.getAngleFromPlayerRotation(rotation);
         case "Lowest HP":
            if (entity instanceof class_1657 hpTarget) {
               return (hpTarget.method_6032() + hpTarget.method_6067()) * 1000.0 + distanceSq;
            }

            return distanceSq;
         case "Lowest Armor":
            if (entity instanceof class_1657 armorTarget) {
               return armorTarget.method_6096() * 1000.0 + distanceSq;
            }

            return distanceSq;
         case "Closest":
         default:
            return distanceSq;
      }
   }
}
