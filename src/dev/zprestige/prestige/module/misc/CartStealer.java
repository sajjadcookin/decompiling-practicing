package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1713;
import net.minecraft.class_1733;
import net.minecraft.class_1735;
import net.minecraft.class_1802;
import org.lwjgl.glfw.GLFW;

public class CartStealer extends Module {
   private RangeSetting delay;
   private BoolSetting autoClose;
   private KeybindSetting activateKey;
   private StopWatch stealTimer = new StopWatch();

   public CartStealer() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Cart);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1724 != null && mc.field_1761 != null) {
         if ((this.activateKey.getValue() == -1 || GLFW.glfwGetKey(mc.method_22683().method_4490(), this.activateKey.getValue()) == 1)
            && this.stealTimer.hasElapsedRandom(this.delay)
            && mc.field_1724.field_7512 instanceof class_1733 shulkerHandler) {
            if (this.countEmptyPlayerSlots(shulkerHandler) <= 1) {
               if (this.autoClose.getValue()) {
                  mc.field_1724.method_7346();
               }
            } else {
               for (int slotId = 0; slotId < 27; slotId++) {
                  class_1735 slot = shulkerHandler.method_7611(slotId);
                  if (slot.method_7681() && slot.method_7677().method_31574(class_1802.field_8069)) {
                     mc.field_1761.method_2906(shulkerHandler.field_7763, slotId, 0, class_1713.field_7794, mc.field_1724);
                     this.stealTimer.reset();
                     this.delay.reroll();
                     return;
                  }
               }

               if (this.autoClose.getValue()) {
                  mc.field_1724.method_7346();
               }
            }
         }
      }
   }

   private int countEmptyPlayerSlots(class_1733 handler) {
      int emptySlots = 0;

      for (int slotId = 27; slotId < 63; slotId++) {
         if (!handler.method_7611(slotId).method_7681()) {
            emptySlots++;
         }
      }

      return emptySlots;
   }
}
