package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1282;
import net.minecraft.class_1657;

public class AutoJumpReset extends Module {
   private FloatSetting chance;

   public AutoJumpReset() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null) {
         class_1282 damageSource = mc.field_1724.method_6081();
         if (mc.field_1755 == null
            && !mc.field_1724.method_6039()
            && !mc.field_1724.method_6115()
            && !mc.field_1724.method_5799()
            && damageSource != null
            && damageSource.method_5529() instanceof class_1657
            && mc.field_1724.method_24828()
            && mc.field_1724.field_6235 == mc.field_1724.field_6254
            && !mc.field_1724.method_5809()
            && RandomUtil.RANDOM.nextFloat() <= this.chance.getValue() / 100.0F) {
            JumpKeyPresser.pressJump();
         }
      }
   }

   @Override
   public void onDisable() {
      JumpKeyPresser.cancelPress();
   }
}
