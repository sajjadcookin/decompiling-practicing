package dev.zprestige.prestige.math;

import dev.zprestige.prestige.reflect.FieldAccessor;
import dev.zprestige.prestige.reflect.MappedField;
import net.minecraft.class_243;

public class Vec3dMutator {
   private static final MappedField X_FIELD = FieldAccessor.mappedField(class_243.class, "x", double.class);
   private static final MappedField Y_FIELD = FieldAccessor.mappedField(class_243.class, "y", double.class);
   private static final MappedField Z_FIELD = FieldAccessor.mappedField(class_243.class, "z", double.class);
   private final class_243 target;

   public Vec3dMutator(class_243 vec) {
      this.target = vec;
   }

   public void set(double x, double y, double z) {
      X_FIELD.setDouble(this.target, x);
      Y_FIELD.setDouble(this.target, y);
      Z_FIELD.setDouble(this.target, z);
   }
}
