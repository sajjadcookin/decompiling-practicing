package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.AutoAttackEvent;
import dev.zprestige.prestige.event.HandleBlockBreakingEvent;
import dev.zprestige.prestige.event.MouseButtonEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1743;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_239.class_240;

public class SilentAim extends Module implements RotationProvider {
   private BoolSetting playerOnly;
   private BoolSetting weaponOnly;
   private BoolSetting continuousTracking;
   private FloatSetting maxYaw;
   private FloatSetting maxPitch;
   private MultiSetting aimPoints;
   private BoolSetting renderDot;
   private FloatSetting dotSize;
   private ColorSetting dotColor;
   private boolean hitPending = false;
   private boolean sendingAttack = false;
   private class_243 lastAimPoint = null;
   private class_1297 pendingTarget = null;
   private static final String[] AIM_POINT_NAMES = new String[]{"Head", "Neck", "Body", "Arms", "Thighs", "Legs", "Feet"};
   private static final double[] AIM_POINT_HEIGHTS = new double[]{0.95, 0.85, 0.7, 0.65, 0.35, 0.2, 0.05};

   public SilentAim() {
      Bootstrap.pre(this);
      this.dotColor.visibleWhen(ignored -> this.renderDot.getValue());
      this.dotSize.visibleWhen(ignored -> this.renderDot.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal, Gamemode.Mace);
   }

   private boolean isKillAuraActive() {
      return KillAura.instance != null && KillAura.instance.isEnabled();
   }

   private boolean exceedsAngleLimits(Rotation rotation) {
      return Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) > this.maxYaw.getValue()
         || Math.abs(rotation.getPitch() - mc.field_1724.method_36455()) > this.maxPitch.getValue();
   }

   private class_1297 findTarget() {
      class_1297 candidate = (class_1297)(this.playerOnly.getValue() ? TargetSelector.getClosestEnemy() : TargetSelector.getClosestEntity());
      return candidate != null
            && candidate.method_5805()
            && !(mc.field_1724.method_5739(candidate) > 3.0F)
            && mc.field_1724.method_6057(candidate)
            && !BlockUtil.isCobwebInLineOfSight(candidate)
         ? candidate
         : null;
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (mc.field_1755 == null && mc.method_1569() && event.getPhase() == EventPhase.PRE) {
         if (this.sendingAttack) {
            event.setSkipPost(true);
         } else if (!this.isKillAuraActive()
            && (
               InventoryUtil.isSword(mc.field_1724.method_6047())
                  || mc.field_1724.method_6047().method_7909() instanceof class_1743
                  || InventoryUtil.isMace(mc.field_1724.method_6047())
                  || !this.weaponOnly.getValue()
            )) {
            class_239 crosshairHit = mc.field_1765;
            if (crosshairHit != null
               && (
                  crosshairHit.method_17783() == class_240.field_1333
                     || crosshairHit.method_17783() == class_240.field_1332 && InventoryUtil.isSword(mc.field_1724.method_6047())
               )) {
               class_1297 target = this.findTarget();
               if (target != null && !this.exceedsAngleLimits(RotationUtil.getRotationTo(this.getAimPoint(target)))) {
                  this.pendingTarget = target;
                  this.hitPending = true;
                  event.cancel();
               }
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      class_1297 target = this.pendingTarget;
      this.pendingTarget = null;
      if (target != null && !target.method_5805()) {
         target = null;
      }

      if (this.isKillAuraActive()) {
         this.hitPending = false;
         this.lastAimPoint = null;
         return null;
      } else {
         if (this.continuousTracking.getValue()) {
            if (target == null) {
               target = this.findTarget();
            }

            Rotation trackingRotation = target != null ? this.computeAimRotation(target) : null;
            if (trackingRotation != null) {
               this.lastAimPoint = this.getAimPoint(target);
               if (this.hitPending) {
                  this.hitPending = false;
                  this.attackTarget(target);
               }

               return trackingRotation;
            }

            this.lastAimPoint = null;
         }

         if (!this.hitPending) {
            return null;
         } else {
            this.hitPending = false;
            if (target == null) {
               return null;
            } else {
               Rotation hitRotation = this.computeAimRotation(target);
               if (hitRotation == null) {
                  return null;
               } else {
                  this.lastAimPoint = this.getAimPoint(target);
                  this.attackTarget(target);
                  return hitRotation;
               }
            }
         }
      }
   }

   private Rotation computeAimRotation(class_1297 target) {
      if (!InventoryUtil.isSword(mc.field_1724.method_6047())
         && !(mc.field_1724.method_6047().method_7909() instanceof class_1743)
         && !InventoryUtil.isMace(mc.field_1724.method_6047())
         && this.weaponOnly.getValue()) {
         return null;
      } else {
         class_239 crosshairHit = mc.field_1765;
         if (this.continuousTracking.getValue()
            || crosshairHit != null
               && (
                  crosshairHit.method_17783() == class_240.field_1333
                     || crosshairHit.method_17783() == class_240.field_1332 && InventoryUtil.isSword(mc.field_1724.method_6047())
               )) {
            if (target != null
               && target.method_5805()
               && !(mc.field_1724.method_5739(target) > 3.0F)
               && mc.field_1724.method_6057(target)
               && !BlockUtil.isCobwebInLineOfSight(target)) {
               Rotation rotation = RotationUtil.getRotationTo(this.getAimPoint(target));
               return this.exceedsAngleLimits(rotation) ? null : rotation;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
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

   private void attackTarget(class_1297 target) {
      if (target != null) {
         new AutoAttackEvent().post();
         this.sendingAttack = true;
         PlayerInteractions.attackEntity(target);
         this.sendingAttack = false;
      }
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && !this.isKillAuraActive()
         && event.getButton() == 0
         && event.getAction() == 1
         && !Prestige.simulatedClickManager.isSimulated(event.getButton())) {
         class_239 crosshairHit = mc.field_1765;
         if (crosshairHit != null && crosshairHit.method_17783() == class_240.field_1332 && InventoryUtil.isSword(mc.field_1724.method_6047())) {
            class_1297 target = this.findTarget();
            if (target == null) {
               return;
            }

            if (this.exceedsAngleLimits(RotationUtil.getRotationTo(this.getAimPoint(target)))) {
               return;
            }

            this.pendingTarget = target;
            this.hitPending = true;
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onHandleBlockBreaking(HandleBlockBreakingEvent event) {
      if (mc.field_1755 == null && mc.method_1569() && !this.isKillAuraActive()) {
         class_239 crosshairHit = mc.field_1765;
         if (crosshairHit != null && crosshairHit.method_17783() == class_240.field_1332 && InventoryUtil.isSword(mc.field_1724.method_6047())) {
            class_1297 target = this.findTarget();
            if (target == null) {
               return;
            }

            if (this.exceedsAngleLimits(RotationUtil.getRotationTo(this.getAimPoint(target)))) {
               return;
            }

            event.cancel();
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderDot.getValue()) {
         class_243 aimPoint = this.lastAimPoint;
         if (aimPoint != null) {
            float radius = this.dotSize.getValue();
            float minX = (float)(aimPoint.field_1352 - radius);
            float minY = (float)(aimPoint.field_1351 - radius);
            float minZ = (float)(aimPoint.field_1350 - radius);
            float maxX = (float)(aimPoint.field_1352 + radius);
            float maxY = (float)(aimPoint.field_1351 + radius);
            float maxZ = (float)(aimPoint.field_1350 + radius);
            Color fillColor = this.dotColor.getValue();
            Color outlineColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), Math.min(255, fillColor.getAlpha() + 55));
            ShapeRenderer.drawFilledBox(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
            ShapeRenderer.drawBoxOutline(event.context, event.renderer, minX, minY, minZ, maxX, maxY, maxZ, outlineColor);
         }
      }
   }

   @Override
   public void onEnable() {
      this.lastAimPoint = null;
      this.pendingTarget = null;
      this.hitPending = false;
      this.sendingAttack = false;
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.lastAimPoint = null;
      this.pendingTarget = null;
      this.hitPending = false;
      this.sendingAttack = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }
}
