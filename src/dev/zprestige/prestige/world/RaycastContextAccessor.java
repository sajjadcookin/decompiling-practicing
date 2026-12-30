package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import dev.zprestige.prestige.reflect.MappedField;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class RaycastContextAccessor {
   private static final MappedField START_FIELD = FieldAccessor.mappedField(class_3959.class, "start", class_243.class);
   private static final MappedField END_FIELD = FieldAccessor.mappedField(class_3959.class, "end", class_243.class);
   private static final MappedField SHAPE_TYPE_FIELD = FieldAccessor.mappedField(class_3959.class, "shapeType", class_3960.class);
   private static final MappedField FLUID_FIELD = FieldAccessor.mappedField(class_3959.class, "fluid", class_242.class);
   private static final MappedField SHAPE_CONTEXT_FIELD = FieldAccessor.mappedField(class_3959.class, "shapeContext", class_3726.class);
   private final class_3959 context;

   public RaycastContextAccessor(class_3959 raycastContext) {
      this.context = raycastContext;
   }

   public void setStart(class_243 start) {
      START_FIELD.set(this.context, start);
   }

   public void setEnd(class_243 end) {
      END_FIELD.set(this.context, end);
   }

   public void setShapeType(class_3960 shapeType) {
      SHAPE_TYPE_FIELD.set(this.context, shapeType);
   }

   public void setFluidHandling(class_242 fluidHandling) {
      FLUID_FIELD.set(this.context, fluidHandling);
   }

   public void setShapeContext(class_3726 shapeContext) {
      SHAPE_CONTEXT_FIELD.set(this.context, shapeContext);
   }

   public void setAll(class_243 start, class_243 end, class_3960 shapeType, class_242 fluidHandling, class_1297 entity) {
      this.setStart(start);
      this.setEnd(end);
      this.setShapeType(shapeType);
      this.setFluidHandling(fluidHandling);
      this.setShapeContext(class_3726.method_16195(entity));
   }
}
