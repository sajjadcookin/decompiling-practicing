package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.HealthIndicatorEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_124;
import net.minecraft.class_1657;

public class HealthIndicators extends Module {
   public HealthIndicators() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onHealthIndicator(HealthIndicatorEvent event) {
      float health = (float)Math.ceil(this.getTotalHealth(event.getPlayer()));
      event.setSuffix(" | " + this.getHealthColor(health) + health + class_124.field_1070 + " | ");
      event.cancel();
   }

   private class_124 getHealthColor(float health) {
      if (health <= 5.0F) {
         return class_124.field_1061;
      } else if (health <= 10.0F) {
         return class_124.field_1065;
      } else if (health <= 15.0F) {
         return class_124.field_1054;
      } else {
         return health <= 20.0F ? class_124.field_1060 : class_124.field_1077;
      }
   }

   private float getTotalHealth(class_1657 player) {
      return player.method_6032() + player.method_6067();
   }
}
