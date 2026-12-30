package dev.zprestige.prestige.world;

import net.minecraft.class_1267;

public class DifficultySwitchMap {
   public static final int[] CASE_BY_ORDINAL = new int[class_1267.values().length];

   static {
      try {
         CASE_BY_ORDINAL[class_1267.field_5801.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         CASE_BY_ORDINAL[class_1267.field_5805.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         CASE_BY_ORDINAL[class_1267.field_5807.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
