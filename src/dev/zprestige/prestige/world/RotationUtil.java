package dev.zprestige.prestige.world;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class RotationUtil implements MinecraftAccess {
   public static boolean smoothRotate(Rotation target, float smoothing, float offset, float duration) {
      float currentYaw = mc.field_1724.method_36454();
      float angle = target.getYaw() + offset;
      float amount = Prestige.frameDeltaTimer.getAnimationDelta() * (1.1F - smoothing) * 7.0F / duration;
      amount *= RandomUtil.randomFloat(0.5F, 1.0F);
      float newYaw = interpolate(currentYaw, angle, amount);
      angle = mc.field_1724.method_36455();
      amount = target.getPitch() + offset / 2.0F;
      float pitchStep = Prestige.frameDeltaTimer.getAnimationDelta() * (1.1F - smoothing) * 7.0F / duration;
      pitchStep *= RandomUtil.randomFloat(0.5F, 1.0F);
      applyRotation(new Rotation(newYaw, interpolate(angle, amount, pitchStep)));
      return mc.field_1724.method_36454() - 5.0F < target.getYaw()
         && mc.field_1724.method_36454() + 5.0F > target.getYaw()
         && mc.field_1724.method_36455() - 5.0F < target.getPitch()
         && mc.field_1724.method_36455() + 5.0F > target.getPitch();
   }

   public static boolean smoothRotatePitch(Rotation target, float smoothing, float offset, float duration) {
      float currentPitch = mc.field_1724.method_36455();
      float targetPitch = target.getPitch() + offset / 2.0F;
      float step = Prestige.frameDeltaTimer.getAnimationDelta() * (1.1F - smoothing) * 7.0F / duration;
      step *= RandomUtil.randomFloat(0.5F, 1.0F);
      float newPitch = interpolate(currentPitch, targetPitch, step);
      applyRotation(new Rotation(mc.field_1724.method_36454(), newPitch));
      return mc.field_1724.method_36455() - 1.0F < target.getPitch() && mc.field_1724.method_36455() + 1.0F > target.getPitch();
   }

   public static boolean isWithinAngle(Rotation from, Rotation to, float maxAngle) {
      float yawDiff = Math.abs(Math.abs(to.getYaw()) - Math.abs(from.getYaw()));
      float pitchDiff = Math.abs(to.getPitch() - Math.abs(from.getPitch()));
      return (float)Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff) <= maxAngle;
   }

   public static float getAngleFromPlayerRotation(Rotation rotation) {
      float yawDiff = Math.abs(Math.abs(rotation.getYaw()) - Math.abs(mc.field_1724.method_36454()));
      float pitchDiff = Math.abs(rotation.getPitch() - Math.abs(mc.field_1724.method_36455()));
      return (float)Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
   }

   public static class_239 raycastRotation(Rotation rotation) {
      return mc.field_1687
         .method_17742(
            new class_3959(
               mc.field_1724.method_33571(),
               getDirectionVector(rotation).method_1021(6.0).method_1019(mc.field_1724.method_33571()),
               class_3960.field_17559,
               class_242.field_1348,
               mc.field_1724
            )
         );
   }

   public static class_239 raycastRotationWithRange(Rotation rotation, float range) {
      return mc.field_1687
         .method_17742(
            new class_3959(
               mc.field_1724.method_33571(),
               getDirectionVector(rotation).method_1021(range).method_1019(mc.field_1724.method_33571()),
               class_3960.field_17559,
               class_242.field_1348,
               mc.field_1724
            )
         );
   }

   public static class_243 getDirectionVector(Rotation rotation) {
      float degToRad = (float) (Math.PI / 180.0);
      float pi = (float) Math.PI;
      float yawCos = class_3532.method_15362(-rotation.getYaw() * degToRad - pi);
      float yawSin = class_3532.method_15374(-rotation.getYaw() * degToRad - pi);
      float horizontalScale = -class_3532.method_15362(-rotation.getPitch() * degToRad);
      return new class_243(yawSin * horizontalScale, class_3532.method_15374(-rotation.getPitch() * degToRad), yawCos * horizontalScale).method_1029();
   }

   public static void applyRotation(Rotation rotation) {
      mc.field_1724.method_36456(rotation.getYaw());
      mc.field_1724.method_36457(rotation.getPitch());
   }

   public static Rotation getRotationTo(class_243 target) {
      return getRotationToPoint((float)target.field_1352, (float)target.field_1351, (float)target.field_1350);
   }

   public static Rotation getRotationToPoint(float x, float y, float z) {
      class_243 eyePos = mc.field_1724.method_33571();
      double diffX = x - eyePos.field_1352;
      double diffY = y - eyePos.field_1351;
      double diffZ = z - eyePos.field_1350;
      double horizontalDistance = Math.sqrt(diffX * diffX + diffZ * diffZ);
      float targetYaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
      float targetPitch = (float)(-Math.toDegrees(Math.atan2(diffY, horizontalDistance)));
      float[] current = new float[]{mc.field_1724.method_36454(), mc.field_1724.method_36455()};
      float newYaw = current[0];
      newYaw += wrapDegrees(targetYaw - current[0]);
      return new Rotation(newYaw, current[1] + wrapDegrees(targetPitch - current[1]));
   }

   public static Rotation getLimitedRotationTo(Rotation from, class_243 target, float maxYawStep) {
      return getLimitedRotationToPoint(from.getYaw(), from.getPitch(), (float)target.field_1352, (float)target.field_1351, (float)target.field_1350, maxYawStep);
   }

   public static Rotation addRandomJitter(Rotation rotation, class_243 target) {
      float maxJitter = (float)class_3532.method_15350(0.18 / Math.max(mc.field_1724.method_33571().method_1022(target), 1.0), 0.005, 0.15);
      float yawJitter = RandomUtil.randomFloat(-maxJitter, maxJitter);
      float pitchJitter = RandomUtil.randomFloat(-maxJitter, maxJitter);
      float newPitch = class_3532.method_15363(rotation.getPitch() + pitchJitter, -89.9F, 89.9F);
      Rotation jittered = new Rotation(rotation.getYaw() + yawJitter, newPitch);
      jittered.setClamped(rotation.isClamped());
      return jittered;
   }

   public static Rotation getLimitedRotationToPoint(float fromYaw, float fromPitch, float x, float y, float z, float maxYawStep) {
      class_243 eyePos = mc.field_1724.method_33571();
      double diffX = x - eyePos.field_1352;
      double diffY = y - eyePos.field_1351;
      double diffZ = z - eyePos.field_1350;
      double horizontalDistance = Math.sqrt(diffX * diffX + diffZ * diffZ);
      float targetYaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
      float targetPitch = (float)(-Math.toDegrees(Math.atan2(diffY, horizontalDistance)));
      float yawDelta = wrapDegrees(targetYaw - fromYaw);
      boolean limited = Math.abs(yawDelta) > maxYawStep;
      yawDelta = class_3532.method_15363(yawDelta, -maxYawStep, maxYawStep);
      Rotation result = new Rotation(fromYaw + yawDelta, fromPitch + wrapDegrees(targetPitch - fromPitch));
      result.setClamped(limited);
      return result;
   }

   public static Rotation getEntityRotationTo(class_1297 entity, class_243 target) {
      return getEntityRotationToPoint(entity, (float)target.field_1352, (float)target.field_1351, (float)target.field_1350);
   }

   public static Rotation getEntityRotationToPoint(class_1297 entity, float x, float y, float z) {
      class_243 eyePos = entity.method_33571();
      double diffX = x - eyePos.field_1352;
      double diffY = y - eyePos.field_1351;
      double diffZ = z - eyePos.field_1350;
      double horizontalDistance = Math.sqrt(diffX * diffX + diffZ * diffZ);
      float targetYaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
      float targetPitch = (float)(-Math.toDegrees(Math.atan2(diffY, horizontalDistance)));
      float[] current = new float[]{entity.method_36454(), entity.method_36455()};
      float newYaw = current[0];
      newYaw += wrapDegrees(targetYaw - current[0]);
      return new Rotation(newYaw, current[1] + wrapDegrees(targetPitch - current[1]));
   }

   public static float wrapDegrees(float angle) {
      float wrapped = angle % 360.0F;
      if (wrapped >= 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   public static float interpolate(float from, float to, float delta) {
      return from - (from - to) * clamp(delta, 0.0F, 1.0F);
   }

   private static float clamp(float value, float min, float max) {
      return value < min ? min : Math.min(value, max);
   }
}
