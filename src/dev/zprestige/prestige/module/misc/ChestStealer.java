package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import org.lwjgl.glfw.GLFW;

public class ChestStealer extends Module {
   private RangeSetting delay;
   private BoolSetting autoClose;
   private KeybindSetting activateKey;
   private StopWatch stealTimer = new StopWatch();

   public ChestStealer() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1724 != null) {
         if (this.activateKey.getValue() != -1
            && GLFW.glfwGetKey(mc.method_22683().method_4490(), this.activateKey.getValue()) == 1
            && this.stealTimer.hasElapsed(this.delay.getValue())
            && mc.field_1724.field_7512 instanceof class_1707 containerHandler) {
            for (int slotId = 0; slotId < containerHandler.method_7629().method_5439(); slotId++) {
               if (containerHandler.method_7611(slotId).method_7681()) {
                  InventoryUtil.clickContainerSlot(slotId, 0, class_1713.field_7794);
                  this.stealTimer.reset();
                  this.delay.reroll();
                  return;
               }
            }

            if (this.isContainerEmpty(containerHandler) && this.autoClose.getValue()) {
               mc.field_1724.method_7346();
            }
         }
      }
   }

   private boolean isContainerEmpty(class_1707 handler) {
      int containerSlots = handler.method_7629().method_5439() == 90 ? 54 : 27;

      for (int slotId = 0; slotId < containerSlots; slotId++) {
         if (handler.method_7611(slotId).method_7681()) {
            return false;
         }
      }

      return true;
   }
}
