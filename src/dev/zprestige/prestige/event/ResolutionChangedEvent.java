package dev.zprestige.prestige.event;

import net.minecraft.class_1041;

public class ResolutionChangedEvent extends Event {
   private final class_1041 window;

   public ResolutionChangedEvent(class_1041 gameWindow) {
      this.window = gameWindow;
   }

   public class_1041 getWindow() {
      return this.window;
   }
}
