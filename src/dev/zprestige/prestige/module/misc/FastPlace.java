package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.ItemUseCooldownAccessor;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1747;

public class FastPlace extends Module {
   private BoolSetting blocksOnly;
   private IntSetting minSpeed;
   private IntSetting maxSpeed;

   public FastPlace() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null) {
         if (!this.blocksOnly.getValue()
            || mc.field_1724.method_6047().method_7909() instanceof class_1747
            || mc.field_1724.method_6079().method_7909() instanceof class_1747) {
            if (this.minSpeed.getValue() > this.maxSpeed.getValue()) {
               this.minSpeed.setValue(this.maxSpeed.getValue());
            }

            ItemUseCooldownAccessor cooldownAccessor = new ItemUseCooldownAccessor(mc);
            cooldownAccessor.setItemUseCooldown(
               Math.min(cooldownAccessor.getItemUseCooldown(), RandomUtil.randomInt(this.minSpeed.getValue(), this.maxSpeed.getValue()))
            );
         }
      }
   }
}
