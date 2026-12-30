package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.List;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_490;
import org.lwjgl.glfw.GLFW;

public class AutoLoot extends Module {
   private RangeSetting delay;
   private IntSetting minTotems;
   private IntSetting minPearls;
   private KeybindSetting lootKey;
   private StopWatch dropTimer = new StopWatch();

   public AutoLoot() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1755 instanceof class_490) {
         if (!this.dropTimer.hasElapsed(this.delay.getValue())) {
            return;
         }

         if (this.lootKey.getValue() == -1) {
            return;
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), this.lootKey.getValue()) == 0) {
            return;
         }

         List totemSlots = InventoryUtil.collectInventorySlots(class_1802.field_8288, true);
         List pearlSlots = InventoryUtil.collectInventorySlots(class_1802.field_8634, true);
         if (!totemSlots.isEmpty() && totemSlots.size() > this.minTotems.getValue()) {
            InventoryUtil.clickSlot(totemSlots.get(0) < 9 ? (Integer)totemSlots.get(0) + 36 : (Integer)totemSlots.get(0), 1, class_1713.field_7795);
            this.delay.reroll();
            this.dropTimer.reset();
            return;
         }

         if (!pearlSlots.isEmpty() && pearlSlots.size() > this.minPearls.getValue()) {
            InventoryUtil.clickSlot(pearlSlots.get(0) < 9 ? (Integer)pearlSlots.get(0) + 36 : (Integer)pearlSlots.get(0), 1, class_1713.field_7795);
            this.delay.reroll();
            this.dropTimer.reset();
            return;
         }
      }
   }
}
