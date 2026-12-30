package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1297.class_5529;

public class CrystalOptimizer extends Module {
   public CrystalOptimizer() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      class_1297 target = event.getTarget();
      if (target instanceof class_1511 && mc.field_1724 != null) {
         if (mc.field_1724.method_6112(class_1294.field_5911) != null) {
            return;
         }

         target.method_5650(class_5529.field_26998);
         target.method_31745(class_5529.field_26998);
         target.method_36209();
      }
   }
}
