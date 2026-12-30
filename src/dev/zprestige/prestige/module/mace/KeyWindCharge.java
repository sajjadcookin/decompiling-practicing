package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public class KeyWindCharge extends Module {
   private EnumSetting mode;
   private RangeSetting delay;
   private StopWatch delayTimer = new StopWatch();
   private int previousSlot = 0;
   private boolean thrown = false;

   public KeyWindCharge() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      this.thrown = false;
      this.restartDelay();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1755 == null && mc.method_1569()) {
         String var2 = this.mode.getValue();
         switch (var2) {
            case "Normal":
               if (!this.delayTimer.hasElapsed(this.delay.getValue())) {
                  return;
               }

               if (this.thrown) {
                  InventoryUtil.selectSlot(this.previousSlot);
                  this.toggle();
                  return;
               }

               if (!isWindCharge(mc.field_1724.method_6047())) {
                  int windChargeSlot = this.findWindChargeSlot();
                  if (windChargeSlot == -1) {
                     this.toggle();
                     return;
                  }

                  this.previousSlot = InventoryUtil.getSelectedSlot();
                  InventoryUtil.selectSlot(windChargeSlot);
                  this.restartDelay();
                  return;
               }

               PlayerInteractions.interactItem(class_1268.field_5808);
               this.thrown = true;
               this.restartDelay();
               break;
            case "Silent":
               InventoryUtil.runWithSlot(this.findWindChargeSlot(), () -> PlayerInteractions.interactItem(class_1268.field_5808), true);
               this.toggle();
         }
      }
   }

   private int findWindChargeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (isWindCharge(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private void restartDelay() {
      this.delay.reroll();
      this.delayTimer.reset();
   }

   public static boolean isWindCharge(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49098);
   }
}
