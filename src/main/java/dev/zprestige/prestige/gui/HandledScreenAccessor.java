package dev.zprestige.prestige.gui;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public class HandledScreenAccessor {
   private final HandledScreen screen;
   private static final String FOCUSED_SLOT_FIELD = "focusedSlot";

   public HandledScreenAccessor(HandledScreen handledScreen) {
      this.screen = handledScreen;
   }

   public Slot getFocusedSlot() {
      return (Slot)FieldAccessor.bindMapped(this.screen, "focusedSlot", HandledScreen.class, Slot.class).get();
   }
}
