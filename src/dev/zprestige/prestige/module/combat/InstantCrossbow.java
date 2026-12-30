package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import org.lwjgl.glfw.GLFW;

public class InstantCrossbow extends Module {
   private BoolSetting fromInventory;
   private int previousSlot = -1;
   private int crossbowSlot = -1;
   private int crossbowInventorySlot = -1;

   public InstantCrossbow() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC, Gamemode.Crystal);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.swapToCrossbow();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (!mc.field_1724.method_5805()) {
            this.resetSlots();
            this.restoreUseKeyState();
         } else {
            boolean swapsPending = Prestige.inventorySwapQueue != null && Prestige.inventorySwapQueue.hasPendingSwaps();
            if (this.crossbowSlot != -1 && !swapsPending && mc.field_1724.method_31548().method_5438(this.crossbowSlot).method_7909() != class_1802.field_8399) {
               this.resetSlots();
            }

            if (mc.field_1755 != null) {
               this.restoreUseKeyState();
            } else {
               class_1799 mainHandStack = mc.field_1724.method_6047();
               if (mainHandStack.method_7909() != class_1802.field_8399 && swapsPending && this.crossbowInventorySlot != -1) {
                  this.restoreUseKeyState();
               } else if (mainHandStack.method_7909() != class_1802.field_8399) {
                  this.restoreUseKeyState();
                  if (this.crossbowInventorySlot != -1 && this.crossbowSlot != -1) {
                     InventoryUtil.swapSlot(this.crossbowInventorySlot, this.crossbowSlot);
                  }

                  this.resetSlots();
                  if (this.isEnabled()) {
                     this.toggle();
                  }
               } else if (class_1764.method_7781(mainHandStack)) {
                  this.restoreUseKeyState();
               } else {
                  int pullTime = Math.max(1, class_1764.method_7775(mainHandStack, mc.field_1724));
                  if (mc.field_1724.method_6115() && mc.field_1724.method_6048() >= pullTime) {
                     this.restoreUseKeyState();
                  } else {
                     mc.field_1690.field_1904.method_23481(true);
                  }
               }
            }
         }
      }
   }

   private void swapToCrossbow() {
      if (mc.field_1724.method_6047().method_7909() != class_1802.field_8399) {
         for (int slot = 0; slot < 9; slot++) {
            if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8399) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               this.crossbowSlot = slot;
               this.crossbowInventorySlot = -1;
               InventoryUtil.selectSlot(slot);
               return;
            }
         }

         if (this.fromInventory.getValue()) {
            for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
               if (mc.field_1724.method_31548().method_5438(inventorySlot).method_7909() == class_1802.field_8399) {
                  int selectedSlot = InventoryUtil.getSelectedSlot();
                  this.previousSlot = selectedSlot;
                  this.crossbowSlot = selectedSlot;
                  this.crossbowInventorySlot = inventorySlot;
                  InventoryUtil.swapSlot(inventorySlot, selectedSlot);
                  return;
               }
            }
         }
      }
   }

   private void restorePreviousSlot() {
      if (this.crossbowInventorySlot != -1) {
         InventoryUtil.swapSlot(this.crossbowInventorySlot, this.crossbowSlot);
      } else if (this.previousSlot != -1) {
         InventoryUtil.selectSlot(this.previousSlot);
      }

      this.resetSlots();
   }

   private void resetSlots() {
      this.previousSlot = -1;
      this.crossbowSlot = -1;
      this.crossbowInventorySlot = -1;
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
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1724.method_5805()) {
         this.restorePreviousSlot();
      } else {
         this.resetSlots();
      }

      this.restoreUseKeyState();
   }
}
