package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;

public class Sprint extends Module {
   public Sprint() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.player.forwardSpeed > 0.0F) {
         mc.options.sprintKey.setPressed(true);
      }
   }
}
