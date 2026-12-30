package dev.zprestige.prestige.gui;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_1735;
import net.minecraft.class_465;

public class HandledScreenAccessor {
   private final class_465 screen;
   private static final String FOCUSED_SLOT_FIELD = "focusedSlot";

   public HandledScreenAccessor(class_465 handledScreen) {
      this.screen = handledScreen;
   }

   public class_1735 getFocusedSlot() {
      return (class_1735)FieldAccessor.bindMapped(this.screen, "focusedSlot", class_465.class, class_1735.class).get();
   }
}
