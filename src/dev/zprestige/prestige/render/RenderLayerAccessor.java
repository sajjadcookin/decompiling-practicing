package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_12247;
import net.minecraft.class_1921;

public class RenderLayerAccessor {
   private final class_1921 renderLayer;
   private static final String RENDER_SETUP_FIELD = "renderSetup";

   public RenderLayerAccessor(class_1921 layer) {
      this.renderLayer = layer;
   }

   public class_12247 getRenderSetup() {
      return (class_12247)FieldAccessor.bindMapped(this.renderLayer, "renderSetup", class_1921.class, class_12247.class).get();
   }
}
