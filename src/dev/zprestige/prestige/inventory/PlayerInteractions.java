package dev.zprestige.prestige.inventory;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1802;
import net.minecraft.class_1812;
import net.minecraft.class_3965;
import net.minecraft.class_9334;

public class PlayerInteractions implements MinecraftAccess {
   public static boolean interactBlock(class_3965 hitResult) {
      return interactBlock(hitResult, class_1268.field_5808);
   }

   public static boolean interactBlock(class_3965 hitResult, class_1268 hand) {
      class_1269 result = mc.field_1761.method_2896(mc.field_1724, hand, hitResult);
      if (!mc.field_1724.method_7325()) {
         Prestige.silentRotationManager.setActedThisTick(true);
      }

      if (result.method_23665()) {
         mc.field_1724.method_6104(hand);
         return true;
      } else {
         return false;
      }
   }

   public static void attackEntity(class_1297 target) {
      mc.field_1761.method_2918(mc.field_1724, target);
      mc.field_1724.method_6104(class_1268.field_5808);
      Prestige.silentRotationManager.setActedThisTick(true);
   }

   public static boolean interactItem(class_1268 hand) {
      class_1269 result = mc.field_1761.method_2919(mc.field_1724, hand);
      if (!mc.field_1724.method_7325()) {
         Prestige.silentRotationManager.setActedThisTick(true);
      }

      if (result.method_23665()) {
         mc.field_1724.method_6104(class_1268.field_5808);
         return true;
      } else {
         return false;
      }
   }

   public static void startGliding() {
      mc.field_1724.method_23669();
   }

   public static float getReachDistance(boolean creative) {
      return creative ? 5.0F : 4.5F;
   }

   public static float getReachDistance() {
      return getReachDistance(mc.field_1724.method_68878());
   }

   public static boolean isBlocking() {
      return mc.field_1724.method_6115()
         && (
            mc.field_1724.method_6047().method_7909() == class_1802.field_8255
               || mc.field_1724.method_6079().method_7909() == class_1802.field_8255 && !isHoldingUsableItem()
         );
   }

   public static boolean isHoldingUsableItem() {
      return mc.field_1724.method_6047().method_58694(class_9334.field_50075) != null
         ? true
         : mc.field_1724.method_6047().method_7909() instanceof class_1812
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8543
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8803
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8634
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8287
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8436
            || mc.field_1724.method_6047().method_7909() == class_1802.field_8150;
   }
}
