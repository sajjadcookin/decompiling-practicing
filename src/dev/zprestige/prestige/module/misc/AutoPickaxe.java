package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import org.lwjgl.glfw.GLFW;

public class AutoPickaxe extends Module {
   private BoolSetting onlyWhenMining;
   private BoolSetting fromInventory;
   private RangeSetting delay;
   private StopWatch actionTimer = new StopWatch();
   private static final class_1792[] PICKAXES = new class_1792[]{
      class_1802.field_22024, class_1802.field_8377, class_1802.field_8403, class_1802.field_8387, class_1802.field_8335, class_1802.field_8647
   };
   private int previousSlot = -1;
   private int swappedInventorySlot = -1;

   public AutoPickaxe() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null && mc.method_1569()) {
         class_2338 belowPos = mc.field_1724.method_24515().method_10074();
         boolean notMining = this.onlyWhenMining.getValue() && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 0) != 1;
         class_239 hitResult = mc.field_1765;
         if (hitResult instanceof class_3965 && ((class_3965)hitResult).method_17777().equals(belowPos) && !notMining) {
            if (!mc.field_1687.method_8320(belowPos).method_45474() && mc.field_1687.method_8320(belowPos).method_26204() != class_2246.field_9987) {
               if (InventoryUtil.isPickaxe(mc.field_1724.method_6047())) {
                  this.resetDelay();
               } else if (this.actionTimer.hasElapsed(this.delay.getValue())) {
                  Integer hotbarSlot = this.findPickaxeSlot(0, 9);
                  if (hotbarSlot != null) {
                     this.previousSlot = InventoryUtil.getSelectedSlot();
                     this.swappedInventorySlot = -1;
                     InventoryUtil.selectSlot(hotbarSlot);
                     this.resetDelay();
                  } else if (this.fromInventory.getValue()) {
                     Integer inventorySlot = this.findPickaxeSlot(9, 36);
                     if (inventorySlot != null) {
                        int selectedSlot = InventoryUtil.getSelectedSlot();
                        this.previousSlot = selectedSlot;
                        this.swappedInventorySlot = inventorySlot;
                        InventoryUtil.swapSlot(inventorySlot, selectedSlot);
                        this.resetDelay();
                     }
                  }
               }
            } else if (!this.trySwapBack()) {
               this.resetDelay();
            }
         } else if (!this.trySwapBack()) {
            this.resetDelay();
         }
      }
   }

   private Integer findPickaxeSlot(int fromSlot, int toSlot) {
      for (class_1792 pickaxe : PICKAXES) {
         for (int slot = fromSlot; slot < toSlot; slot++) {
            if (mc.field_1724.method_31548().method_5438(slot).method_7909() == pickaxe) {
               return slot;
            }
         }
      }

      return null;
   }

   private boolean trySwapBack() {
      if (this.previousSlot == -1) {
         return false;
      } else if (!this.actionTimer.hasElapsedRandom(this.delay)) {
         return true;
      } else {
         if (this.swappedInventorySlot != -1) {
            InventoryUtil.swapSlot(this.swappedInventorySlot, this.previousSlot);
         } else {
            InventoryUtil.selectSlot(this.previousSlot);
         }

         this.previousSlot = -1;
         this.swappedInventorySlot = -1;
         this.resetDelay();
         return true;
      }
   }

   private void resetDelay() {
      this.actionTimer.reset();
      this.delay.reroll();
   }

   @Override
   public void onDisable() {
      this.previousSlot = -1;
      this.swappedInventorySlot = -1;
   }
}
