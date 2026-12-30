package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1802;
import org.lwjgl.glfw.GLFW;

public class InstantShield extends Module {
   private KeybindSetting swapKey;
   private BoolSetting fromInventory;
   private boolean swapKeyWasDown = false;
   private int previousSlot = -1;
   private int shieldSlot = -1;
   private int shieldInventorySlot = -1;

   public InstantShield() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (!mc.field_1724.method_5805()) {
            this.resetSlots();
            this.restoreUseKeyState();
         } else {
            if (this.shieldSlot != -1
               && mc.field_1724.method_31548().method_5438(this.shieldSlot).method_7909() != class_1802.field_8255
               && (Prestige.inventorySwapQueue == null || !Prestige.inventorySwapQueue.hasPendingSwaps())) {
               this.resetSlots();
            }

            boolean swapKeyDown = this.swapKey.getValue() != -1 && this.swapKey.isPressed();
            boolean swapKeyPressed = swapKeyDown && !this.swapKeyWasDown;
            boolean swapKeyReleased = !swapKeyDown && this.swapKeyWasDown;
            this.swapKeyWasDown = swapKeyDown;
            if (mc.field_1755 == null) {
               if (this.swapKey.isHoldMode()) {
                  if (swapKeyPressed && this.previousSlot == -1) {
                     this.swapToShield();
                  } else if (swapKeyReleased && this.previousSlot != -1) {
                     this.restorePreviousSlot();
                  }
               } else if (swapKeyPressed) {
                  if (this.previousSlot != -1) {
                     this.restorePreviousSlot();
                  } else {
                     this.swapToShield();
                  }
               }
            }

            if (mc.field_1755 == null && this.shieldInventorySlot != -1 && this.shieldSlot != -1 && InventoryUtil.getSelectedSlot() != this.shieldSlot) {
               InventoryUtil.swapSlot(this.shieldInventorySlot, this.shieldSlot);
               this.resetSlots();
            }

            if (mc.field_1755 == null && this.canBlockWithShield()) {
               mc.field_1690.field_1904.method_23481(true);
            } else {
               this.restoreUseKeyState();
            }
         }
      }
   }

   private void swapToShield() {
      if (mc.field_1724.method_6047().method_7909() != class_1802.field_8255) {
         for (int slot = 0; slot < 9; slot++) {
            if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8255) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               this.shieldSlot = slot;
               this.shieldInventorySlot = -1;
               InventoryUtil.selectSlot(slot);
               return;
            }
         }

         if (this.fromInventory.getValue()) {
            for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
               if (mc.field_1724.method_31548().method_5438(inventorySlot).method_7909() == class_1802.field_8255) {
                  int selectedSlot = InventoryUtil.getSelectedSlot();
                  this.previousSlot = selectedSlot;
                  this.shieldSlot = selectedSlot;
                  this.shieldInventorySlot = inventorySlot;
                  InventoryUtil.swapSlot(inventorySlot, selectedSlot);
                  return;
               }
            }
         }
      }
   }

   private void restorePreviousSlot() {
      if (this.shieldInventorySlot != -1) {
         InventoryUtil.swapSlot(this.shieldInventorySlot, this.shieldSlot);
      } else {
         InventoryUtil.selectSlot(this.previousSlot);
      }

      this.resetSlots();
   }

   private void resetSlots() {
      this.previousSlot = -1;
      this.shieldSlot = -1;
      this.shieldInventorySlot = -1;
   }

   private boolean canBlockWithShield() {
      return mc.field_1724.method_6047().method_7909() == class_1802.field_8255
         ? true
         : mc.field_1724.method_6079().method_7909() == class_1802.field_8255 && !PlayerInteractions.isHoldingUsableItem();
   }

   private void restoreUseKeyState() {
      int keyCode = new KeyBindingAccessor(mc.field_1690.field_1904).getBoundKey().method_1444();
      boolean physicallyPressed;
      if (keyCode < 8) {
         physicallyPressed = GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), keyCode) == 1;
      } else {
         physicallyPressed = GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) == 1;
      }

      mc.field_1690.field_1904.method_23481(physicallyPressed);
   }

   @Override
   public void onDisable() {
      this.restoreUseKeyState();
      this.resetSlots();
      this.swapKeyWasDown = false;
   }
}
