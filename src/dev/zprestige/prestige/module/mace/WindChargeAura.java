package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.module.combat.AutoObbyCrystal;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_8956;

public class WindChargeAura extends Module implements RotationProvider {
   private FloatSetting reach;
   private BoolSetting humanizedAim;
   private FloatSetting maxYaw;
   private BoolSetting inAirOnly;
   private StopWatch attackTimer = new StopWatch();

   public WindChargeAura() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724.method_6115()) {
         return null;
      } else if (this.inAirOnly.getValue() && mc.field_1724.method_24828()) {
         return null;
      } else if (AutoObbyCrystal.sequenceActive) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else {
         boolean onCooldown = !this.attackTimer.hasElapsed(100.0F);
         class_1297 windCharge = this.findClosestWindCharge();
         if (windCharge == null) {
            return null;
         } else {
            class_243 center = windCharge.method_5829().method_1005();
            Rotation aimRotation = Prestige.silentRotationManager.getRotationTowards(center);
            if (this.humanizedAim.getValue() && !aimRotation.isClamped()) {
               aimRotation = RotationUtil.addRandomJitter(aimRotation, center);
            }

            if (aimRotation.getYaw() - mc.field_1724.method_36454() > this.maxYaw.getValue() * 2.0F
               || aimRotation.getYaw() - mc.field_1724.method_36454() < -this.maxYaw.getValue() * 2.0F) {
               return null;
            } else if (!mc.field_1724.method_6057(windCharge)) {
               return null;
            } else if (this.getEyeDistanceToHitbox(windCharge) > this.reach.getValue().floatValue()) {
               return null;
            } else if (onCooldown) {
               return null;
            } else if (aimRotation.isClamped()) {
               return aimRotation;
            } else {
               PlayerInteractions.attackEntity(windCharge);
               this.attackTimer.reset();
               return aimRotation;
            }
         }
      }
   }

   private class_1297 findClosestWindCharge() {
      class_8956 closest = null;
      double closestDistanceSq = Double.MAX_VALUE;

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity instanceof class_8956 windCharge && windCharge.method_5805() && windCharge.method_24921() != mc.field_1724) {
            class_243 center = windCharge.method_5829().method_1005();
            double distanceSq = mc.field_1724.method_5649(center.field_1352, center.field_1351, center.field_1350);
            if (!(Math.sqrt(distanceSq) > 5.0) && distanceSq < closestDistanceSq) {
               closest = windCharge;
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

   private double getEyeDistanceToHitbox(class_1297 entity) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_238 box = entity.method_5829();
      double closestX = class_3532.method_15350(eyePos.field_1352, box.field_1323, box.field_1320);
      double closestY = class_3532.method_15350(eyePos.field_1351, box.field_1322, box.field_1325);
      double closestZ = class_3532.method_15350(eyePos.field_1350, box.field_1321, box.field_1324);
      double deltaX = eyePos.field_1352 - closestX;
      double deltaY = eyePos.field_1351 - closestY;
      double deltaZ = eyePos.field_1350 - closestZ;
      return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
   }
}
