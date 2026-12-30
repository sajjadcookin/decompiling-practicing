package dev.zprestige.prestige.inventory;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.render.MinecraftAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1293;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_2248;
import net.minecraft.class_490;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public class InventoryUtil implements MinecraftAccess {
   public static boolean isSword(class_1799 stack) {
      return stack.method_7909() == class_1802.field_8802
         || stack.method_7909() == class_1802.field_22022
         || stack.method_7909() == class_1802.field_8371
         || stack.method_7909() == class_1802.field_8845
         || stack.method_7909() == class_1802.field_8528
         || stack.method_7909() == class_1802.field_8091;
   }

   public static boolean isAxe(class_1799 stack) {
      return stack.method_7909() == class_1802.field_8556
         || stack.method_7909() == class_1802.field_22025
         || stack.method_7909() == class_1802.field_8475
         || stack.method_7909() == class_1802.field_8825
         || stack.method_7909() == class_1802.field_8062
         || stack.method_7909() == class_1802.field_8406;
   }

   public static boolean isPickaxe(class_1799 stack) {
      return stack.method_7909() == class_1802.field_8377
         || stack.method_7909() == class_1802.field_22024
         || stack.method_7909() == class_1802.field_8403
         || stack.method_7909() == class_1802.field_8335
         || stack.method_7909() == class_1802.field_8387
         || stack.method_7909() == class_1802.field_8647;
   }

   public static boolean clickSlot(int slotId, int button, class_1713 actionType) {
      if (!(mc.field_1755 instanceof class_490)) {
         mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, slotId, button, actionType, mc.field_1724);
         return false;
      } else {
         mc.field_1761.method_2906(((class_1723)((class_490)mc.field_1755).method_17577()).field_7763, slotId, button, actionType, mc.field_1724);
         return true;
      }
   }

   public static boolean swapSlot(int slotId, int hotbarSlot) {
      boolean inventoryOpen = mc.field_1755 instanceof class_490;
      if (Prestige.inventorySwapQueue == null) {
         clickSlot(slotId, hotbarSlot, class_1713.field_7791);
         return inventoryOpen;
      } else {
         Prestige.inventorySwapQueue.requestSwap(slotId, hotbarSlot);
         return inventoryOpen;
      }
   }

   public static boolean clickContainerSlot(int slotId, int button, class_1713 actionType) {
      if (!(mc.field_1724.field_7512 instanceof class_1707)) {
         return false;
      } else {
         mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, slotId, button, actionType, mc.field_1724);
         return true;
      }
   }

   public static boolean switchToItem(class_1792 item) {
      Integer slot = findHotbarSlot(item);
      if (slot == null) {
         return false;
      } else {
         selectSlot(slot);
         return true;
      }
   }

   public static boolean switchToBlock(class_2248 block) {
      return switchToItem(block.method_8389());
   }

   public static void selectSlot(int slot) {
      if (slot <= 8 && slot >= 0) {
         mc.field_1724.method_31548().method_61496(slot);
      }
   }

   public static void runWithSlot(int slot, Runnable action, boolean switchBack) {
      int previousSlot = getSelectedSlot();
      selectSlot(slot);
      action.run();
      if (switchBack) {
         selectSlot(previousSlot);
      }
   }

   public static boolean runWithItem(class_1792 item, Runnable action, boolean switchBack) {
      Integer slot = findHotbarSlot(item);
      if (slot == null) {
         return false;
      } else {
         runWithSlot(slot, action, switchBack);
         return true;
      }
   }

   public static boolean runWithBlock(class_2248 block, Runnable action, boolean switchBack) {
      return runWithItem(block.method_8389(), action, switchBack);
   }

   public static Integer findHotbarSlot(class_1792 item) {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == item) {
            return slot;
         }
      }

      return null;
   }

   public static Integer findSlotWithOtherItem(class_1792 item) {
      for (int slot = 0; slot <= 8; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_7909() != item && stack.method_7909() != class_1802.field_8162) {
            return slot;
         }
      }

      return null;
   }

   public static Integer findMaceSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (isMace(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return null;
   }

   public static Integer findBlockSlot(class_2248 block) {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == block.method_8389()) {
            return slot;
         }
      }

      return null;
   }

   public static List findInventorySlots(class_1792 item, boolean includeHotbar) {
      ArrayList slots = new ArrayList();

      for (int slot = includeHotbar ? 0 : 9; slot <= 35; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == item) {
            slots.add(slot);
         }
      }

      return slots;
   }

   public static List collectInventorySlots(class_1792 item, boolean includeHotbar) {
      ArrayList slots = new ArrayList();

      for (int slot = includeHotbar ? 0 : 9; slot <= 35; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == item) {
            slots.add(slot);
         }
      }

      return slots;
   }

   public static boolean isHolding(class_1792 item) {
      return mc.field_1724.method_6047().method_7909() == item;
   }

   public static class_1792 getHeldItem() {
      return mc.field_1724.method_6047().method_7909();
   }

   public static boolean isHoldingOffhand(class_1792 item) {
      return mc.field_1724.method_6079().method_7909() == item;
   }

   public static int getSelectedSlot() {
      return mc.field_1724.method_31548().method_67532();
   }

   public static Integer findSplashPotion(int fromSlot, int toSlot, class_6880 effect) {
      for (int slot = fromSlot; slot < toSlot; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_7909() == class_1802.field_8436 && (effect == null || hasEffect(stack, effect))) {
            return slot;
         }
      }

      return null;
   }

   public static boolean hasEffect(class_1799 stack, class_6880 effect) {
      boolean found = false;
      class_1844 contents = (class_1844)stack.method_58694(class_9334.field_49651);
      if (contents == null) {
         return false;
      } else {
         for (class_1293 instance : contents.method_57397()) {
            if (instance.method_5579() == effect) {
               found = true;
            }
         }

         return found;
      }
   }

   public static boolean isMace(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49814);
   }

   public static boolean isWindCharge(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49098);
   }
}
