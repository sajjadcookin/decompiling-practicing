package dev.zprestige.prestige.world;

import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1675;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class RaycastUtil implements MinecraftAccess {
   public static class_243 getVisiblePoint(class_2338 pos) {
      class_243[] offsets = new class_243[]{
         new class_243(0.5, 1.0, 0.5),
         new class_243(0.5, 0.5, 0.0),
         new class_243(0.0, 0.5, 0.5),
         new class_243(1.0, 0.5, 0.5),
         new class_243(0.5, 0.5, 1.0),
         new class_243(1.0, 0.0, 1.0),
         new class_243(0.0, 0.0, 1.0),
         new class_243(1.0, 0.0, 0.0),
         new class_243(0.0, 0.0, 0.0),
         new class_243(1.0, 1.0, 1.0),
         new class_243(0.0, 1.0, 1.0),
         new class_243(1.0, 1.0, 0.0),
         new class_243(0.0, 1.0, 0.0)
      };
      class_243 bestPoint = null;

      for (int i = 0; i < offsets.length; i++) {
         class_243 offset = offsets[i];
         if (i > 4) {
            break;
         }

         class_243 point = new class_243(pos.method_10263() + offset.field_1352, pos.method_10264() + offset.field_1351, pos.method_10260() + offset.field_1350);
         if (!(Math.sqrt(mc.field_1724.method_33571().method_1025(point)) > 4.25)) {
            class_239 hitResult = raycastFromEyes(point);
            if (hitResult != null
               && hitResult.method_17784().method_1022(point) < 0.1F
               && class_1675.method_18075(
                     mc.field_1724,
                     mc.field_1724.method_5836(1.0F),
                     point,
                     mc.field_1724.method_5829().method_18804(point.method_1020(PositionUtil.getPlayerPos())).method_1009(1.0, 1.0, 1.0),
                     entity -> !entity.method_7325() && entity.method_5863(),
                     point.method_1022(mc.field_1724.method_5836(1.0F))
                  )
                  == null
               && (bestPoint == null || mc.field_1724.method_33571().method_1022(point) < mc.field_1724.method_33571().method_1022(bestPoint))) {
               if (i == 0) {
                  return point;
               }

               bestPoint = point;
            }
         }
      }

      if (bestPoint != null) {
         return bestPoint;
      } else {
         for (class_243 fallbackOffset : offsets) {
            class_243 fallbackPoint = new class_243(
               pos.method_10263() + fallbackOffset.field_1352, pos.method_10264() + fallbackOffset.field_1351, pos.method_10260() + fallbackOffset.field_1350
            );
            if (!(Math.sqrt(mc.field_1724.method_33571().method_1025(fallbackPoint)) > 4.25)) {
               class_239 fallbackHit = raycastFromEyes(fallbackPoint);
               if (fallbackHit != null
                  && fallbackHit.method_17784().method_1022(fallbackPoint) < 0.1F
                  && class_1675.method_18075(
                        mc.field_1724,
                        mc.field_1724.method_5836(1.0F),
                        fallbackPoint,
                        mc.field_1724.method_5829().method_18804(fallbackPoint.method_1020(PositionUtil.getPlayerPos())).method_1009(1.0, 1.0, 1.0),
                        fallbackEntity -> !fallbackEntity.method_7325() && fallbackEntity.method_5863(),
                        fallbackPoint.method_1022(mc.field_1724.method_5836(1.0F))
                     )
                     == null
                  && (bestPoint == null || mc.field_1724.method_33571().method_1022(fallbackPoint) < mc.field_1724.method_33571().method_1022(bestPoint))) {
                  bestPoint = fallbackPoint;
               }
            }
         }

         return bestPoint;
      }
   }

   public static class_243 getVisibleTopPoint(class_2338 pos) {
      if (mc.field_1724.method_33571().method_10214() < pos.method_10264() + 1.0) {
         return null;
      } else {
         class_243[] offsets = new class_243[]{
            new class_243(0.5, 1.0, 0.5),
            new class_243(0.1, 1.0, 0.1),
            new class_243(0.9, 1.0, 0.1),
            new class_243(0.1, 1.0, 0.9),
            new class_243(0.9, 1.0, 0.9)
         };
         class_243 bestPoint = null;

         for (int i = 0; i < offsets.length; i++) {
            class_243 offset = offsets[i];
            class_243 point = new class_243(
               pos.method_10263() + offset.field_1352, pos.method_10264() + offset.field_1351, pos.method_10260() + offset.field_1350
            );
            if (!(mc.field_1724.method_33571().method_1022(point) > 4.25)) {
               class_239 hitResult = raycastFromEyes(point);
               if (hitResult != null
                  && hitResult.method_17784().method_1022(point) < 0.1F
                  && class_1675.method_18075(
                        mc.field_1724,
                        mc.field_1724.method_5836(1.0F),
                        point,
                        mc.field_1724.method_5829().method_18804(point.method_1020(PositionUtil.getPlayerPos())).method_1009(1.0, 1.0, 1.0),
                        entity -> !entity.method_7325() && entity.method_5863(),
                        point.method_1022(mc.field_1724.method_5836(1.0F))
                     )
                     == null) {
                  if (i == 0) {
                     return point;
                  }

                  if (bestPoint == null || mc.field_1724.method_33571().method_1022(point) < mc.field_1724.method_33571().method_1022(bestPoint)) {
                     bestPoint = point;
                  }
               }
            }
         }

         return bestPoint;
      }
   }

   private static class_239 raycastFromEyes(class_243 target) {
      return mc.field_1687.method_17742(new class_3959(mc.field_1724.method_33571(), target, class_3960.field_17558, class_242.field_1348, mc.field_1724));
   }
}
