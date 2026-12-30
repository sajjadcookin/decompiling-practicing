package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_490;
import org.lwjgl.glfw.GLFW;

public class Refill extends Module {
   private EnumSetting mode;
   private KeybindSetting refillKey;
   private IntSetting threshold;
   private IntSetting delay;
   private StopWatch refillTimer = new StopWatch();

   public Refill() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         StopWatch timer = this.refillTimer;
         float delayMs = this.delay.getValue().intValue();
         if (timer.hasElapsed(delayMs) && this.isRefillAllowed()) {
            for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
               class_1799 stack = mc.field_1724.method_31548().method_5438(hotbarSlot);
               if (!stack.method_7960()
                  && stack.method_7914() > 1
                  && stack.method_7947() < stack.method_7914()
                  && stack.method_7947() <= this.threshold.getValue()) {
                  int sourceSlot = this.findMatchingStackSlot(stack);
                  if (sourceSlot != -1) {
                     int hotbarSlotId = 36 + hotbarSlot;
                     InventoryUtil.clickSlot(sourceSlot, 0, class_1713.field_7790);
                     InventoryUtil.clickSlot(hotbarSlotId, 0, class_1713.field_7790);
                     InventoryUtil.clickSlot(sourceSlot, 0, class_1713.field_7790);
                     this.refillTimer.reset();
                     return;
                  }
               }
            }
         }
      }
   }

   private boolean isRefillAllowed() {
      if (mc.field_1724.field_7512 != mc.field_1724.field_7498) {
         return false;
      } else if (this.mode.getValue().equals("Always")) {
         return mc.field_1755 instanceof class_490;
      } else {
         int keyCode = this.refillKey.getValue();
         return keyCode != -1 && GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) == 1;
      }
   }

   private int findMatchingStackSlot(class_1799 hotbarStack) {
      for (int slot = 9; slot < 36; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960() && stack.method_7909() == hotbarStack.method_7909()) {
            return slot;
         }
      }

      return -1;
   }
}
