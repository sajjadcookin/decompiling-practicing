package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1294;

public class AutoPot extends Module {
   private EnumSetting mode;
   private FloatSetting health;
   private FloatSetting pitch;
   private StopWatch throwTimer = new StopWatch();

   public AutoPot() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.UHC);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1755 == null && mc.method_1569()) {
         boolean autoMode = this.mode.getValue().equals("Auto");
         if (autoMode && mc.field_1724.method_6032() > this.health.getValue()) {
            this.throwTimer.reset();
         } else if (this.throwTimer.hasElapsed(300.0F)) {
            if (autoMode) {
               Integer potionSlot = InventoryUtil.findSplashPotion(0, 9, class_1294.field_5915);
               if (potionSlot == null) {
                  return;
               }

               InventoryUtil.runWithSlot(potionSlot, () -> {
                  float previousPitch = mc.field_1724.method_36455();
                  mc.field_1724.method_36457(this.pitch.getValue() - 1.0F + RandomUtil.RANDOM.nextFloat());
                  PlayerInteractions.interactItem(class_1268.field_5808);
                  mc.field_1724.method_36457(previousPitch);
               }, true);
               this.throwTimer.reset();
            } else {
               float originalPitch = mc.field_1724.method_36455();
               mc.field_1724.method_36457(this.pitch.getValue() - 1.0F + RandomUtil.RANDOM.nextFloat());
               PlayerInteractions.interactItem(class_1268.field_5808);
               mc.field_1724.method_36457(originalPitch);
               this.throwTimer.reset();
            }
         }
      }
   }
}
