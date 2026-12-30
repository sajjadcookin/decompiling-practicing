package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.ThreatAssessment;
import dev.zprestige.prestige.type.ThreatType;
import dev.zprestige.prestige.world.BlockUtil;
import java.util.EnumSet;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2741;
import net.minecraft.class_310;

public final class ThreatAssessor {
   private static final class_310 mc = class_310.method_1551();
   public static final ThreatAssessment NO_THREAT = new ThreatAssessment(null, 0.0F, 0.0F);

   private ThreatAssessor() {
   }

   public static ThreatAssessment findBiggestThreat(class_1657 enemy, EnumSet threatTypes, float sensitivity) {
      if (mc.field_1724 != null && mc.field_1687 != null && enemy != null) {
         ThreatAssessment biggest = NO_THREAT;
         if (threatTypes.contains(ThreatType.CRYSTAL)) {
            for (class_1297 entity : mc.field_1687.method_18112()) {
               if (entity instanceof class_1511) {
                  biggest = keepBiggerThreat(
                     biggest,
                     ThreatType.CRYSTAL,
                     (float)Prestige.damageCalculator.getCrystalDamage(mc.field_1724, entity.method_24515().method_46558()),
                     sensitivity
                  );
               }
            }
         }

         if (threatTypes.contains(ThreatType.ANCHOR)) {
            for (class_2338 anchorPos : BlockUtil.getBlocksInRadius(
               5,
               anchorCandidate -> isNearPlayer(enemy, anchorCandidate)
                  && mc.field_1687.method_8320(anchorCandidate).method_26204() == class_2246.field_23152
                  && (Integer)mc.field_1687.method_8320(anchorCandidate).method_11654(class_2741.field_23187) != 0
            )) {
               biggest = keepBiggerThreat(
                  biggest, ThreatType.ANCHOR, (float)Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorPos.method_46558()), sensitivity
               );
            }
         }

         if (threatTypes.contains(ThreatType.OBSIDIAN) && !mc.field_1724.method_24828()) {
            for (class_2338 obsidianPos : BlockUtil.getBlocksInRadius(
               5,
               obsidianCandidate -> obsidianCandidate.method_10264() < mc.field_1724.method_23318()
                  && isNearPlayer(enemy, obsidianCandidate)
                  && mc.field_1687.method_8320(obsidianCandidate).method_26204() == class_2246.field_10540
                  && mc.field_1687.method_8320(obsidianCandidate.method_10084()).method_26204() == class_2246.field_10124
            )) {
               biggest = keepBiggerThreat(
                  biggest,
                  ThreatType.OBSIDIAN,
                  (float)Prestige.damageCalculator.getCrystalDamage(mc.field_1724, obsidianPos.method_10084().method_46558()),
                  sensitivity
               );
            }
         }

         if (threatTypes.contains(ThreatType.MACE)) {
            float maceDamage = getMaceDamage(enemy);
            if (maceDamage > 0.0F) {
               biggest = keepBiggerThreat(biggest, ThreatType.MACE, maceDamage, sensitivity);
            }
         }

         return biggest;
      } else {
         return NO_THREAT;
      }
   }

   public static ThreatAssessment findBiggestThreat(class_1657 enemy, EnumSet threatTypes) {
      return findBiggestThreat(enemy, threatTypes, 1.0F);
   }

   public static float getMaceDamage(class_1657 attacker) {
      return InventoryUtil.isMace(attacker.method_6047()) && !(attacker.field_6017 <= 1.5) && !(attacker.method_23318() <= mc.field_1724.method_23318())
         ? (float)(6.0 + attacker.field_6017 * 5.0)
         : 0.0F;
   }

   private static boolean isNearPlayer(class_1657 player, class_2338 pos) {
      return player.method_5649(pos.method_10263() + 0.5, pos.method_10264() + 0.5, pos.method_10260() + 0.5) < 25.0;
   }

   private static ThreatAssessment keepBiggerThreat(ThreatAssessment current, ThreatType type, float damage, float sensitivity) {
      if (damage <= 0.0F) {
         return current;
      } else {
         float weightedDamage = damage * type.confidence * sensitivity;
         return weightedDamage <= current.weightedDamage ? current : new ThreatAssessment(type, damage, weightedDamage);
      }
   }
}
