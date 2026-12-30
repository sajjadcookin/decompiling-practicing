package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.MethodAccessor;
import net.minecraft.class_11278;
import org.joml.Matrix4f;

public class ProjectionMatrixAccessor {
   private static final MethodAccessor GET_MATRIX_METHOD = MethodAccessor.ofMapped(
      class_11278.class, "getMatrix", Matrix4f.class, new Class[]{float.class, float.class}
   );
   private final class_11278 projectionMatrix;

   public ProjectionMatrixAccessor(class_11278 projection) {
      this.projectionMatrix = projection;
   }

   public Matrix4f getMatrix(float width, float height) {
      try {
         return (Matrix4f)GET_MATRIX_METHOD.invoke(this.projectionMatrix, new Object[]{width, height});
      } catch (Throwable var4) {
         throw new RuntimeException(var4);
      }
   }
}
