package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_640;
import net.minecraft.class_9334;

public class TargetSelector implements MinecraftAccess {
   public static boolean isPlayer(class_1297 entity) {
      if (entity instanceof class_1657) {
         return true;
      } else if (entity instanceof class_1309 && mc.method_1562() != null) {
         String entityName = entity.method_5477().getString();

         for (class_640 entry : mc.method_1562().method_2880()) {
            if (PositionUtil.getProfileName(entry.method_2966()).equals(entityName)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static class_1657 getClosestEnemy() {
      class_1657 closest = null;

      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player.method_5805()
            && !player.equals(mc.field_1724)
            && !Prestige.friendManager.isFriend(player.method_5477().getString())
            && Prestige.botFilter.isValidTarget(player)
            && (closest == null || mc.field_1724.method_5858(player) < mc.field_1724.method_5858(closest))) {
            closest = player;
         }
      }

      return closest;
   }

   public static class_1657 getClosestEnemyInFov(float maxAngle) {
      class_1657 closest = null;

      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player.method_5805()
            && !player.equals(mc.field_1724)
            && !Prestige.friendManager.isFriend(player.method_5477().getString())
            && Prestige.botFilter.isValidTarget(player)
            && (closest == null || mc.field_1724.method_5858(player) < mc.field_1724.method_5858(closest))
            && !(RotationUtil.getAngleFromPlayerRotation(RotationUtil.getRotationTo(player.method_33571())) > maxAngle)) {
            closest = player;
         }
      }

      return closest;
   }

   public static class_1297 getClosestEntity() {
      class_1297 closest = null;

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity.method_5805()
            && !entity.equals(mc.field_1724)
            && !Prestige.friendManager.isFriend(entity.method_5477().getString())
            && entity.method_5732()
            && Prestige.botFilter.isValidTarget(entity)
            && (closest == null || mc.field_1724.method_5858(entity) < mc.field_1724.method_5858(closest))) {
            closest = entity;
         }
      }

      return closest;
   }

   public static boolean isBlockingWithShield(class_1657 player) {
      return (
            player.method_6047().method_7909() == class_1802.field_8255
               || player.method_6079().method_7909() == class_1802.field_8255 && player.method_6047().method_58694(class_9334.field_50075) == null
         )
         && player.method_6115()
         && !isFacingAway(player);
   }

   private static boolean isFacingAway(class_1657 player) {
      if (mc.field_1724 != null && player != null) {
         class_243 toSelf = PositionUtil.getPlayerPos().method_1020(PositionUtil.getEntityPos(player)).method_1029();
         float yaw = player.method_36454();
         float pitch = player.method_36455();
         return new class_243(
                  -Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)),
                  -Math.sin(Math.toRadians(pitch)),
                  Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch))
               )
               .method_1029()
               .method_1026(toSelf)
            < 0.0;
      } else {
         return false;
      }
   }
}
