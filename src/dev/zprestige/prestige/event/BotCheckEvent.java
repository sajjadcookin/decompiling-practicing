package dev.zprestige.prestige.event;

import net.minecraft.class_1657;

public class BotCheckEvent extends Event {
   private final class_1657 player;

   public BotCheckEvent(class_1657 candidate) {
      this.player = candidate;
   }

   public class_1657 getPlayer() {
      return this.player;
   }
}
