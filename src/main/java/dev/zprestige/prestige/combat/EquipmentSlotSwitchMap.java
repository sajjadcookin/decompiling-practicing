package dev.zprestige.prestige.combat;

import net.minecraft.entity.EquipmentSlot;

public class EquipmentSlotSwitchMap {
   public static final int[] SWITCH_MAP = new int[EquipmentSlot.values().length];

   static {
      try {
         SWITCH_MAP[EquipmentSlot.HEAD.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         SWITCH_MAP[EquipmentSlot.CHEST.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         SWITCH_MAP[EquipmentSlot.LEGS.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         SWITCH_MAP[EquipmentSlot.FEET.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }
   }
}
