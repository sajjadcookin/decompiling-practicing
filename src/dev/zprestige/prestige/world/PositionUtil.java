package dev.zprestige.prestige.world;

import com.mojang.authlib.GameProfile;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class PositionUtil implements MinecraftAccess {
   public static class_243 getEntityPos(class_1297 entity) {
      return entity.method_73189();
   }

   public static class_243 getPlayerPos() {
      return getEntityPos(mc.field_1724);
   }

   public static String getProfileName(GameProfile profile) {
      return profile.name();
   }

   public static class_243 getLastPos(class_1297 entity) {
      return new class_243(entity.field_6014, entity.field_6036, entity.field_5969);
   }

   public static boolean isPlayerGliding() {
      return isGliding(mc.field_1724);
   }

   public static boolean isGliding(class_1657 player) {
      return player.method_6128();
   }

   public static double getHeightAboveGround(class_1657 player) {
      class_243 pos = getEntityPos(player);
      class_243 below = pos.method_1031(0.0, -256.0, 0.0);
      class_3965 hitResult = mc.field_1687.method_17742(new class_3959(pos, below, class_3960.field_17559, class_242.field_1348, player));
      return hitResult.method_17783() == class_240.field_1332 ? player.method_23318() - hitResult.method_17784().field_1351 : 256.0;
   }
}
