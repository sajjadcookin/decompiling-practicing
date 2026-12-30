package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.EquipmentSlotSwitchMap;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_490;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import org.lwjgl.glfw.GLFW;

public class AutoArmor extends Module {
   private EnumSetting mode;
   private KeybindSetting swapKey;
   private BoolSetting avoidCursed;
   private IntSetting delay;
   private StopWatch swapTimer = new StopWatch();
   private static final class_1304[] ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};

   public AutoArmor() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         StopWatch timer = this.swapTimer;
         float delayMs = this.delay.getValue().intValue();
         if (timer.hasElapsed(delayMs) && this.isSwapAllowed()) {
            for (class_1304 slot : ARMOR_SLOTS) {
               if (this.tryEquipBetterArmor(slot)) {
                  this.swapTimer.reset();
                  return;
               }
            }
         }
      }
   }

   private boolean tryEquipBetterArmor(class_1304 slot) {
      class_1799 equipped = mc.field_1724.method_6118(slot);
      if (slot == class_1304.field_6174 && !equipped.method_7960() && equipped.method_7909() == class_1802.field_8833) {
         return false;
      } else if (!equipped.method_7960() && hasEnchantment(equipped, class_1893.field_9113)) {
         return false;
      } else {
         int equippedScore = equipped.method_7960() ? -1 : getArmorScore(equipped);
         int bestSlotId = -1;
         int bestScore = equippedScore;

         for (int invIndex = 0; invIndex < 36; invIndex++) {
            class_1799 candidate = mc.field_1724.method_31548().method_5438(invIndex);
            if (!candidate.method_7960()
               && getArmorEquipmentSlot(candidate.method_7909()) == slot
               && (!this.avoidCursed.getValue() || !hasEnchantment(candidate, class_1893.field_9113) && !hasEnchantment(candidate, class_1893.field_9109))) {
               int candidateScore = getArmorScore(candidate);
               if (candidateScore > bestScore) {
                  bestScore = candidateScore;
                  bestSlotId = invIndex < 9 ? 36 + invIndex : invIndex;
               }
            }
         }

         if (bestSlotId == -1) {
            return false;
         } else {
            int armorSlotId = getArmorSlotId(slot);
            InventoryUtil.clickSlot(bestSlotId, 0, class_1713.field_7790);
            InventoryUtil.clickSlot(armorSlotId, 0, class_1713.field_7790);
            InventoryUtil.clickSlot(bestSlotId, 0, class_1713.field_7790);
            return true;
         }
      }
   }

   private boolean isSwapAllowed() {
      if (mc.field_1724.field_7512 != mc.field_1724.field_7498) {
         return false;
      } else {
         String var1 = this.mode.getValue();

         return switch (var1) {
            case "Inventory" -> mc.field_1755 instanceof class_490;
            case "Keybind" -> {
               int keyCode = this.swapKey.getValue();
               yield keyCode != -1 && GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) == 1;
            }
            default -> true;
         };
      }
   }

   private static int getArmorSlotId(class_1304 slot) {
      return switch (EquipmentSlotSwitchMap.SWITCH_MAP[slot.ordinal()]) {
         case 1 -> 5;
         case 2 -> 6;
         case 3 -> 7;
         case 4 -> 8;
         default -> -1;
      };
   }

   private static class_1304 getArmorEquipmentSlot(class_1792 item) {
      if (item == class_1802.field_22027
         || item == class_1802.field_8805
         || item == class_1802.field_8743
         || item == class_1802.field_8862
         || item == class_1802.field_8283
         || item == class_1802.field_8267
         || item == class_1802.field_8090) {
         return class_1304.field_6169;
      } else if (item == class_1802.field_22028
         || item == class_1802.field_8058
         || item == class_1802.field_8523
         || item == class_1802.field_8678
         || item == class_1802.field_8873
         || item == class_1802.field_8577) {
         return class_1304.field_6174;
      } else if (item != class_1802.field_22029
         && item != class_1802.field_8348
         && item != class_1802.field_8396
         && item != class_1802.field_8416
         && item != class_1802.field_8218
         && item != class_1802.field_8570) {
         return item != class_1802.field_22030
               && item != class_1802.field_8285
               && item != class_1802.field_8660
               && item != class_1802.field_8753
               && item != class_1802.field_8313
               && item != class_1802.field_8370
            ? null
            : class_1304.field_6166;
      } else {
         return class_1304.field_6172;
      }
   }

   private static int getArmorScore(class_1799 stack) {
      int score = getMaterialScore(stack.method_7909()) * 100;
      score += getEnchantmentLevel(stack, class_1893.field_9111) * 5;
      score += getEnchantmentLevel(stack, class_1893.field_9107) * 3;
      score += getEnchantmentLevel(stack, class_1893.field_9096) * 3;
      score += getEnchantmentLevel(stack, class_1893.field_9095) * 2;
      score += getEnchantmentLevel(stack, class_1893.field_9097) * 2;
      score += getEnchantmentLevel(stack, class_1893.field_9101) * 3;
      score += getEnchantmentLevel(stack, class_1893.field_9119) * 1;
      score += getEnchantmentLevel(stack, class_1893.field_9129) * 3;
      score += getEnchantmentLevel(stack, class_1893.field_9128) * 1;
      score += getEnchantmentLevel(stack, class_1893.field_23071) * 1;
      score += getEnchantmentLevel(stack, class_1893.field_9105) * 1;
      score += getEnchantmentLevel(stack, class_1893.field_9127) * 1;
      return score + getEnchantmentLevel(stack, class_1893.field_38223) * 2;
   }

   private static int getMaterialScore(class_1792 item) {
      if (item == class_1802.field_22027 || item == class_1802.field_22028 || item == class_1802.field_22029 || item == class_1802.field_22030) {
         return 60;
      } else if (item == class_1802.field_8805 || item == class_1802.field_8058 || item == class_1802.field_8348 || item == class_1802.field_8285) {
         return 50;
      } else if (item == class_1802.field_8743
         || item == class_1802.field_8523
         || item == class_1802.field_8396
         || item == class_1802.field_8660
         || item == class_1802.field_8090) {
         return 30;
      } else if (item == class_1802.field_8283 || item == class_1802.field_8873 || item == class_1802.field_8218 || item == class_1802.field_8313) {
         return 20;
      } else if (item != class_1802.field_8862 && item != class_1802.field_8678 && item != class_1802.field_8416 && item != class_1802.field_8753) {
         return item != class_1802.field_8267 && item != class_1802.field_8577 && item != class_1802.field_8570 && item != class_1802.field_8370 ? 0 : 10;
      } else {
         return 15;
      }
   }

   private static boolean hasEnchantment(class_1799 stack, class_5321 enchantment) {
      return getEnchantmentLevel(stack, enchantment) > 0;
   }

   private static int getEnchantmentLevel(class_1799 stack, class_5321 enchantment) {
      if (stack.method_7960()) {
         return 0;
      } else {
         for (Entry entry : stack.method_58657().method_57539()) {
            if (((class_6880)entry.getKey()).method_40225(enchantment)) {
               return entry.getIntValue();
            }
         }

         return 0;
      }
   }
}
