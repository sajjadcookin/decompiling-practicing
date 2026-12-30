package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FloatingItemTickEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;

public class TotemAnimation extends Module {
   private IntSetting speed;

   public TotemAnimation() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onFloatingItemTick(FloatingItemTickEvent event) {
      event.setExtraTicks(this.speed.getValue());
   }
}
