package dev.zprestige.prestige.world;

import dev.zprestige.prestige.render.MinecraftAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_2338.class_2339;

public class BlockUtil implements MinecraftAccess {
   private static final class_310 CLIENT = class_310.method_1551();

   public static boolean isCobwebInLineOfSight(class_1297 target) {
      class_243 eyePos = CLIENT.field_1724.method_33571();
      class_243 targetEyePos = target.method_33571();
      class_238 targetBox = target.method_5829();
      class_243 direction = targetEyePos.method_1020(eyePos).method_1029();
      double distance = eyePos.method_1022(targetEyePos);

      for (double traveled = 0.0; traveled < distance; traveled += 0.1) {
         class_243 point = eyePos.method_1019(direction.method_1021(traveled));
         if (targetBox != null && targetBox.method_1006(point)) {
            return false;
         }

         class_2338 blockPos = class_2338.method_49637(point.field_1352, point.field_1351, point.field_1350);
         if (CLIENT.field_1687.method_8320(blockPos).method_26204() == class_2246.field_10343) {
            return true;
         }
      }

      return false;
   }

   public static class_2338 getPlacePos(class_3965 hitResult) {
      return hitResult.method_17777()
         .method_10069(hitResult.method_17780().method_10148(), hitResult.method_17780().method_10164(), hitResult.method_17780().method_10165());
   }

   public static boolean isOf(class_2338 pos, class_2248 block) {
      return getState(pos).method_27852(block);
   }

   public static boolean isClickableHit(class_239 hitResult) {
      return hitResult instanceof class_3965 blockHit && isClickableBlock(blockHit.method_17777());
   }

   public static boolean isClickableBlockHit(class_3965 hitResult) {
      return isClickableBlock(hitResult.method_17777());
   }

   public static boolean isClickableBlock(class_2338 pos) {
      return !CLIENT.field_1687.method_8320(pos).method_45474()
         || CLIENT.field_1687.method_8320(pos).method_27852(class_2246.field_10036)
         || CLIENT.field_1687.method_8320(pos).method_27852(getShortGrass())
         || CLIENT.field_1687.method_8320(pos).method_27852(class_2246.field_10477)
            && (Integer)CLIENT.field_1687.method_8320(pos).method_11654(class_2741.field_12536) == 1;
   }

   public static class_2248 getShortGrass() {
      return class_2246.field_10479;
   }

   public static boolean canPlaceCrystal(class_2338 pos) {
      return (isOf(pos, class_2246.field_10540) || isOf(pos, class_2246.field_9987))
         && isOf(pos.method_10084(), class_2246.field_10124)
         && !hasEntityAt(pos.method_10084());
   }

   public static boolean hasEntityAt(class_2338 pos) {
      class_238 box = new class_238(
         pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1.0, pos.method_10264() + 1.0, pos.method_10260() + 1.0
      );
      return !CLIENT.field_1687.method_8333(null, box, entity -> !(entity instanceof class_1542)).isEmpty();
   }

   public static List getBlocksInRadius(int radius, Predicate filter) {
      ArrayList result = new ArrayList();
      class_2338 center = CLIENT.field_1724.method_24515();
      int centerX = center.method_10263();
      int centerY = center.method_10264();
      int centerZ = center.method_10260();
      class_2339 mutable = new class_2339();

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dy = -radius; dy <= radius; dy++) {
            for (int dz = -radius; dz <= radius; dz++) {
               mutable.method_10103(centerX + dx, centerY + dy, centerZ + dz);
               if (filter.test(mutable)) {
                  result.add(mutable.method_10062());
               }
            }
         }
      }

      return result;
   }

   public static boolean isBlock(class_2338 pos, class_2248 block) {
      return CLIENT.field_1687.method_8320(pos).method_26204() == block;
   }

   public static class_2680 getState(class_2338 pos) {
      return CLIENT.field_1687.method_8320(pos);
   }

   public static int getAnchorCharges(class_2338 pos) {
      class_2680 state = getState(pos);
      return state.method_28498(class_2741.field_23187) ? (Integer)state.method_11654(class_2741.field_23187) : 0;
   }
}
