package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import net.minecraft.class_1747;
import net.minecraft.class_2338;

public class FastBridge extends Module {
   private boolean sneakForced = false;

   public FastBridge() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         boolean releaseSneak = !(mc.field_1724.method_6047().method_7909() instanceof class_1747)
            && !(mc.field_1724.method_6079().method_7909() instanceof class_1747);
         if (mc.field_1724.method_36455() < 70.0F) {
            releaseSneak = true;
         }

         class_2338 belowPos = class_2338.method_49638(PositionUtil.getPlayerPos()).method_10074();
         if (!mc.field_1687.method_8320(belowPos).method_45474()
            || !mc.field_1687.method_8320(belowPos.method_10074()).method_45474()
            || !mc.field_1687.method_8320(belowPos.method_10074().method_10074()).method_45474()) {
            releaseSneak = true;
         }

         if (releaseSneak) {
            if (this.sneakForced) {
               mc.field_1690.field_1832.method_23481(false);
               this.sneakForced = false;
            }
         } else {
            mc.field_1690.field_1832.method_23481(true);
            this.sneakForced = true;
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.sneakForced) {
         mc.field_1690.field_1832.method_23481(false);
         this.sneakForced = false;
      }
   }
}
