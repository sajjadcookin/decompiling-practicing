package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_238;

public class Parkour extends Module {
   private RangeSetting distance;

   public Parkour() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1724.method_24828()
         && !mc.field_1690.field_1903.method_1434()
         && !mc.field_1724.method_5715()
         && !mc.field_1690.field_1832.method_1434()) {
         class_238 edgeBox = mc.field_1724
            .method_5829()
            .method_989(0.0, -0.5, 0.0)
            .method_1009(-this.distance.randomInRange() / 100.0, 0.0, -this.distance.randomInRange() / 100.0);
         if (!mc.field_1687.method_20812(mc.field_1724, edgeBox).iterator().hasNext()) {
            JumpKeyPresser.pressJump();
         }
      }
   }
}
