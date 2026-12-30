package dev.zprestige.prestige.data;

import net.minecraft.class_2338;
import net.minecraft.class_243;

public record PearlCatchAnchorPlan(
   class_2338 anchorPos,
   class_2338 anchorSupportPos,
   class_243 anchorHitVec,
   class_2338 blockerPos,
   class_2338 blockerSupportPos,
   class_243 blockerHitVec,
   boolean anchorExists
) {
}
