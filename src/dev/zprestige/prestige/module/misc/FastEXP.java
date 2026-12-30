package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_9274;
import net.minecraft.class_239.class_240;
import org.lwjgl.glfw.GLFW;

public class FastEXP extends Module implements RotationProvider {
   private EnumSetting mode;
   private RangeSetting delay;
   private BoolSetting rotateDown;
   private BoolSetting fromInventory;
   private BoolSetting swapBack;
   private StopWatch throwTimer = new StopWatch();
   private int previousSlot = -1;
   private int swappedInventorySlot = -1;

   public FastEXP() {
      Bootstrap.pre(this);
      this.fromInventory.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.swapBack.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.rotateDown.visibleWhen(ignored -> this.mode.getValue().equals("Manual"));
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.isHoldingExpBottle()) {
         event.cancel();
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1755 == null && mc.method_1569()) {
         return this.mode.getValue().equals("Automatic") ? this.runAutomaticMode() : this.runManualMode();
      } else {
         return null;
      }
   }

   private Rotation runManualMode() {
      if (this.isHoldingExpBottle() && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 1) == 1) {
         if (this.throwTimer.hasElapsedRandom(this.delay)) {
            float originalPitch = mc.field_1724.method_36455();
            if (this.rotateDown.getValue()) {
               mc.field_1724.method_36457(90.0F);
            }

            if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1332) {
               PlayerInteractions.interactBlock((class_3965)mc.field_1765);
            }

            PlayerInteractions.interactItem(class_1268.field_5808);
            this.delay.reroll();
            this.throwTimer.reset();
            if (this.rotateDown.getValue()) {
               mc.field_1724.method_36457(originalPitch);
            }
         }

         return this.rotateDown.getValue() ? new Rotation(mc.field_1724.method_36454(), 90.0F) : null;
      } else {
         return null;
      }
   }

   private Rotation runAutomaticMode() {
      if (!this.hasDamagedMendingGear()) {
         this.restorePreviousSlot();
         return null;
      } else if (!this.isHoldingExpBottle()) {
         if (this.previousSlot != -1 && Prestige.inventorySwapQueue != null && Prestige.inventorySwapQueue.hasPendingSwaps()) {
            return null;
         } else if (this.previousSlot != -1) {
            this.restorePreviousSlot();
            return null;
         } else if (!this.throwTimer.hasElapsedRandom(this.delay)) {
            return null;
         } else {
            this.switchToExpBottles();
            this.throwTimer.reset();
            this.delay.reroll();
            return null;
         }
      } else if (!this.throwTimer.hasElapsedRandom(this.delay)) {
         return new Rotation(mc.field_1724.method_36454(), 90.0F);
      } else {
         float originalPitch = mc.field_1724.method_36455();
         mc.field_1724.method_36457(90.0F);
         if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1332) {
            PlayerInteractions.interactBlock((class_3965)mc.field_1765);
         }

         PlayerInteractions.interactItem(class_1268.field_5808);
         mc.field_1724.method_36457(originalPitch);
         this.delay.reroll();
         this.throwTimer.reset();
         return new Rotation(mc.field_1724.method_36454(), 90.0F);
      }
   }

   private boolean switchToExpBottles() {
      int hotbarSlot = this.findHotbarExpSlot();
      if (hotbarSlot != -1) {
         this.previousSlot = InventoryUtil.getSelectedSlot();
         this.swappedInventorySlot = -1;
         InventoryUtil.selectSlot(hotbarSlot);
         return true;
      } else if (!this.fromInventory.getValue()) {
         return false;
      } else {
         int inventorySlot = this.findInventoryExpSlot();
         if (inventorySlot == -1) {
            return false;
         } else {
            int selectedSlot = InventoryUtil.getSelectedSlot();
            this.previousSlot = selectedSlot;
            this.swappedInventorySlot = inventorySlot;
            InventoryUtil.swapSlot(inventorySlot, selectedSlot);
            return true;
         }
      }
   }

   private void restorePreviousSlot() {
      if (this.previousSlot != -1) {
         if (this.swapBack.getValue()) {
            if (this.swappedInventorySlot != -1) {
               InventoryUtil.swapSlot(this.swappedInventorySlot, this.previousSlot);
            } else {
               InventoryUtil.selectSlot(this.previousSlot);
            }
         }

         this.previousSlot = -1;
         this.swappedInventorySlot = -1;
      }
   }

   private int findHotbarExpSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8287) {
            return slot;
         }
      }

      return -1;
   }

   private int findInventoryExpSlot() {
      for (int slot = 9; slot <= 35; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8287) {
            return slot;
         }
      }

      return -1;
   }

   private boolean hasDamagedMendingGear() {
      for (class_1304 armorSlot : class_9274.field_49224) {
         if (needsMending(mc.field_1724.method_6118(armorSlot))) {
            return true;
         }
      }

      return needsMending(mc.field_1724.method_6079());
   }

   private static boolean needsMending(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7986()) {
         for (Entry entry : stack.method_58657().method_57539()) {
            if (((class_6880)entry.getKey()).method_40225(class_1893.field_9101)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isHoldingExpBottle() {
      return mc.field_1724 != null && mc.field_1724.method_6047().method_7909() == class_1802.field_8287;
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      if (this.previousSlot != -1 && mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
         this.restorePreviousSlot();
      }

      this.previousSlot = -1;
      this.swappedInventorySlot = -1;
   }
}
