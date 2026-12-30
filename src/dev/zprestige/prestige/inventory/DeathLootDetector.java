package dev.zprestige.prestige.inventory;

import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2338;

public class DeathLootDetector implements MinecraftAccess {
   public static boolean isLootNearby(class_2338 pos) {
      int lootCount = 0;

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity instanceof class_1542 itemEntity
            && !(itemEntity.method_23318() < pos.method_10264())
            && isValuableLoot(itemEntity.method_6983().method_7909())
            && !(Math.sqrt(itemEntity.method_5707(pos.method_46558())) > 15.0)) {
            lootCount++;
         }
      }

      return lootCount > 3;
   }

   public static boolean isValuableLoot(class_1792 item) {
      return item.equals(class_1802.field_8805)
         || item.equals(class_1802.field_8058)
         || item.equals(class_1802.field_8348)
         || item.equals(class_1802.field_8285)
         || item.equals(class_1802.field_22027)
         || item.equals(class_1802.field_22028)
         || item.equals(class_1802.field_22029)
         || item.equals(class_1802.field_22030)
         || item.equals(class_1802.field_8377)
         || item.equals(class_1802.field_22024)
         || item.equals(class_1802.field_8802)
         || item.equals(class_1802.field_22022)
         || item.equals(class_1802.field_8556)
         || item.equals(class_1802.field_22025)
         || item.equals(class_1802.field_8288)
         || item.equals(class_1802.field_8463)
         || item.equals(class_1802.field_8367)
         || item.equals(class_1802.field_8634)
         || item.equals(class_1802.field_8287)
         || item.equals(class_1802.field_8301)
         || item.equals(class_1802.field_23141)
         || item.equals(class_1802.field_8801);
   }
}
