package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.FieldAccessor;
import dev.zprestige.prestige.reflect.MappedField;
import net.minecraft.class_11228;
import net.minecraft.class_11278;

public class GuiRendererAccessor {
   private static final MappedField PROJECTION_MATRIX_FIELD = FieldAccessor.mappedField(class_11228.class, "guiProjectionMatrix", class_11278.class);
   private final class_11228 guiRenderer;

   public GuiRendererAccessor(class_11228 renderer) {
      this.guiRenderer = renderer;
   }

   public class_11278 getProjectionMatrix() {
      return (class_11278)PROJECTION_MATRIX_FIELD.get(this.guiRenderer);
   }
}
