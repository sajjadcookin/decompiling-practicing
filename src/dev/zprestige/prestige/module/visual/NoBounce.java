package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ItemBobbingEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;

public class NoBounce extends Module {
   public NoBounce() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onItemBobbing(ItemBobbingEvent event) {
      event.cancel();
   }
}
