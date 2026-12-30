package dev.zprestige.prestige.render;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_304;
import net.minecraft.class_3675.class_306;

public class KeyBindingAccessor {
   private final class_304 keyBinding;
   private static final String BOUND_KEY_FIELD = "boundKey";

   public KeyBindingAccessor(class_304 binding) {
      this.keyBinding = binding;
   }

   public class_306 getBoundKey() {
      return (class_306)FieldAccessor.bindMapped(this.keyBinding, "boundKey", class_304.class, class_306.class).get();
   }
}
