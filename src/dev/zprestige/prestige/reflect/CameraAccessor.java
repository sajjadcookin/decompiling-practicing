package dev.zprestige.prestige.reflect;

import net.minecraft.class_4184;

public class CameraAccessor {
   private static final MethodAccessor SET_POS = MethodAccessor.ofMapped(
      class_4184.class, "setPos", void.class, new Class[]{double.class, double.class, double.class}
   );
   private static final MethodAccessor SET_ROTATION = MethodAccessor.ofMapped(
      class_4184.class, "setRotation", void.class, new Class[]{float.class, float.class}
   );
   private final class_4184 camera;

   public CameraAccessor(class_4184 targetCamera) {
      this.camera = targetCamera;
   }

   public void setPos(double x, double y, double z) {
      try {
         SET_POS.invoke(this.camera, new Object[]{x, y, z});
      } catch (Throwable var8) {
         throw new RuntimeException(var8);
      }
   }

   public void setRotation(float yaw, float pitch) {
      try {
         SET_ROTATION.invoke(this.camera, new Object[]{yaw, pitch});
      } catch (Throwable var4) {
         throw new RuntimeException(var4);
      }
   }
}
