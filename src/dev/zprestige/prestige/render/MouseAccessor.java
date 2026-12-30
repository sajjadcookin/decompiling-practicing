package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.MethodAccessor;
import net.minecraft.class_11910;
import net.minecraft.class_312;

public class MouseAccessor {
   private final class_312 mouse;
   private static final String MOUSE_BUTTON_METHOD = "onMouseButton";

   public MouseAccessor(class_312 mouseHandler) {
      this.mouse = mouseHandler;
   }

   public void invokeMouseButton(long windowHandle, int button, int action, int modifiers) {
      MethodAccessor.bindMapped(this.mouse, "onMouseButton", class_312.class, void.class, new Class[]{long.class, class_11910.class, int.class})
         .invoke(new Object[]{windowHandle, new class_11910(button, modifiers), action});
   }
}
