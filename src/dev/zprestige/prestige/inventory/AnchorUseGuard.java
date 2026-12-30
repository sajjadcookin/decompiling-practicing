package dev.zprestige.prestige.inventory;

import dev.zprestige.prestige.module.combat.AnchorExploder;
import dev.zprestige.prestige.module.combat.AnchorMacro;
import dev.zprestige.prestige.module.combat.AnchorPearlCatch;
import dev.zprestige.prestige.module.combat.AnchorPlacer;
import dev.zprestige.prestige.module.combat.AutoAnchor;
import dev.zprestige.prestige.module.combat.DoubleAnchor;
import dev.zprestige.prestige.module.combat.SafeAnchor;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1753;
import net.minecraft.class_1755;
import net.minecraft.class_1764;
import net.minecraft.class_1771;
import net.minecraft.class_1776;
import net.minecraft.class_1779;
import net.minecraft.class_1787;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1812;
import net.minecraft.class_1819;
import net.minecraft.class_1823;
import net.minecraft.class_1835;
import net.minecraft.class_2246;
import net.minecraft.class_3965;
import net.minecraft.class_9239;
import net.minecraft.class_9334;

public final class AnchorUseGuard implements MinecraftAccess {
   private AnchorUseGuard() {
   }

   public static boolean shouldCancelItemUse() {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         return false;
      } else if (!isAnchorModuleActive()) {
         return false;
      } else if (mc.field_1724.method_6047().method_7909() != class_1802.field_23141 && mc.field_1724.method_6079().method_7909() != class_1802.field_23141) {
         if (!(mc.field_1765 instanceof class_3965 blockHit)) {
            return false;
         } else {
            return mc.field_1687.method_8320(blockHit.method_17777()).method_26204() != class_2246.field_23152
               ? false
               : !isUsableItem(mc.field_1724.method_6047()) && !isUsableItem(mc.field_1724.method_6079());
         }
      } else {
         return true;
      }
   }

   private static boolean isAnchorModuleActive() {
      return AutoAnchor.sequenceActive
         || AnchorExploder.lookingAtAnchor
         || AnchorMacro.acting
         || AnchorPearlCatch.active
         || AnchorPlacer.acting
         || DoubleAnchor.acting
         || SafeAnchor.isCoverPending();
   }

   private static boolean isUsableItem(class_1799 stack) {
      class_1792 item = stack.method_7909();
      return stack.method_58694(class_9334.field_50075) != null
         || item instanceof class_1753
         || item instanceof class_1764
         || item instanceof class_1776
         || item instanceof class_1823
         || item instanceof class_1771
         || item instanceof class_1835
         || item instanceof class_9239
         || item instanceof class_1812
         || item instanceof class_1779
         || item instanceof class_1819
         || item instanceof class_1755
         || item instanceof class_1787;
   }
}
