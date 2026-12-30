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
      if (mc.field_1724 != null && mc.field_1724.field_6250 > 0.0F) {
         mc.field_1690.field_1867.method_23481(true);
      }
   }
}
