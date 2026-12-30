package dev.zprestige.prestige.data;

import net.minecraft.class_2338;
import net.minecraft.class_243;

public record AnchorCandidate(
   class_2338 anchorPos,
   class_2338 supportPos,
   class_243 hitVec,
   boolean anchorExists,
   int charges,
   double distance,
   boolean sameLevel,
   boolean adjacent,
   int scanIndex,
   double targetDamageEstimate,
   double predictedDamageEstimate,
   double score
) {
}
