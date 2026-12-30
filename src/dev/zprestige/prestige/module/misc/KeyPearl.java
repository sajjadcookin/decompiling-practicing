package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1268;
import net.minecraft.class_1802;

public class KeyPearl extends Module {
   private RangeSetting delay;
   private StopWatch actionTimer = new StopWatch();
   private int previousSlot = 0;
   private boolean pearlThrown = false;
   private static final long LAST_HOTBAR_SLOT = 4112858187273601032L;

   public KeyPearl() {
      Bootstrap.pre(this);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      this.pearlThrown = false;
      this.resetDelay();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1755 == null && mc.method_1569() && this.actionTimer.hasElapsed(this.delay.getValue())) {
         if (this.pearlThrown) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.toggle();
         } else if (mc.field_1724.method_6047().method_7909() != class_1802.field_8634) {
            int pearlSlot = this.findPearlSlot();
            if (pearlSlot == -1) {
               this.toggle();
            } else {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               InventoryUtil.selectSlot(pearlSlot);
               this.resetDelay();
            }
         } else {
            PlayerInteractions.interactItem(class_1268.field_5808);
            this.pearlThrown = true;
            this.resetDelay();
         }
      }
   }

   private int findPearlSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8634) {
            return slot;
         }
      }

      return -1;
   }

   private void resetDelay() {
      this.delay.reroll();
      this.actionTimer.reset();
   }
}
