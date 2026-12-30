package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_490;
import org.lwjgl.glfw.GLFW;

public class CartRefill extends Module {
   private EnumSetting mode;
   private KeybindSetting refillKey;
   private IntSetting targetSlot;
   private IntSetting delay;
   private StopWatch refillTimer = new StopWatch();

   public CartRefill() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         StopWatch timer = this.refillTimer;
         float delayMs = this.delay.getValue().intValue();
         if (timer.hasElapsed(delayMs) && this.isRefillAllowed()) {
            int hotbarSlot = Math.max(0, Math.min(8, this.targetSlot.getValue() - 1));
            if (mc.field_1724.method_31548().method_5438(hotbarSlot).method_7960()) {
               int cartSlot = this.findTntMinecartSlot();
               if (cartSlot != -1) {
                  InventoryUtil.swapSlot(cartSlot, hotbarSlot);
                  this.refillTimer.reset();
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

   private int findTntMinecartSlot() {
      for (int slot = 9; slot < 36; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960() && stack.method_7909() == class_1802.field_8069) {
            return slot;
         }
      }

      return -1;
   }
}
