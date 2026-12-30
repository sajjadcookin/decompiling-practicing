package dev.zprestige.prestige.event;

import net.minecraft.class_1657;

public class HealthIndicatorEvent extends Event {
   private final class_1657 player;
   private String suffix;

   public HealthIndicatorEvent(class_1657 labelledPlayer, String initialSuffix) {
      this.player = labelledPlayer;
      this.suffix = initialSuffix;
   }

   public class_1657 getPlayer() {
      return this.player;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public void setSuffix(String value) {
      this.suffix = value;
   }
}
