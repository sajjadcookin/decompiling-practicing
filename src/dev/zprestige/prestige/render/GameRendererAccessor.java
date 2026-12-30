package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_4603;
import net.minecraft.class_757;

public class GameRendererAccessor {
   private final class_757 gameRenderer;

   public GameRendererAccessor(class_757 renderer) {
      this.gameRenderer = renderer;
   }

   public class_4603 getOverlayRenderer() {
      return (class_4603)FieldAccessor.bindMapped(this.gameRenderer, "overlayRenderer", class_757.class, class_4603.class).get();
   }
}
