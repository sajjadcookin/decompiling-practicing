package dev.zprestige.prestige.render;

import dev.zprestige.prestige.type.NotificationType;

public class NotificationTypeSwitchMap {
   public static final int[] SWITCH_MAP = new int[NotificationType.values().length];

   static {
      try {
         SWITCH_MAP[NotificationType.SUCCESS.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         SWITCH_MAP[NotificationType.ERROR.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         SWITCH_MAP[NotificationType.WARNING.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         SWITCH_MAP[NotificationType.INFO.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }
   }
}
