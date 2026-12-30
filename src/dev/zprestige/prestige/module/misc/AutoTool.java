package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2189;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_3965;
import net.minecraft.class_6880;

public class AutoTool extends Module {
   private int previousSlot = -1;

   public AutoTool() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1765 instanceof class_3965 blockHit) {
         class_2338 blockPos = blockHit.method_17777();
         if (!mc.field_1687.method_8320(blockPos).method_26215()) {
            int toolSlot = this.findBestToolSlot(blockPos);
            if (toolSlot != -1 && mc.field_1690.field_1886.method_1434()) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               InventoryUtil.selectSlot(toolSlot);
            } else {
               InventoryUtil.selectSlot(this.previousSlot);
            }
         }
      }
   }

   private int findBestToolSlot(class_2338 pos) {
      int bestSlot = -1;
      float bestScore = 1.0F;

      for (int slot = 0; slot <= 8; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960() && stack.method_7936() - stack.method_7919() > 10) {
            float efficiencyLevel = class_1890.method_8225(
               (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_9131.method_58273()).get())
                  .method_10223(class_1893.field_9131.method_29177())
                  .get(),
               stack
            );
            float miningSpeed = stack.method_7924(mc.field_1687.method_8320(pos));
            if (mc.field_1687.method_8320(pos).method_26204() instanceof class_2189) {
               return -1;
            }

            if (efficiencyLevel + miningSpeed > bestScore) {
               bestScore = efficiencyLevel + miningSpeed;
               bestSlot = slot;
            }
         }
      }

      return bestSlot;
   }
}
