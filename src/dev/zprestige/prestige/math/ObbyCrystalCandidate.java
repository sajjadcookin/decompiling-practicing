package dev.zprestige.prestige.math;

import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;

public final class ObbyCrystalCandidate {
   public class_2338 basePos;
   public class_2338 supportPos;
   public class_2350 placeSide;
   public class_243 hitVec;
   public boolean needsObsidian;
   public boolean hasCrystal;
   public double score;

   public ObbyCrystalCandidate(
      class_2338 base, class_2338 support, class_2350 side, class_243 aimPos, boolean placeObsidian, boolean crystalPresent, double candidateScore
   ) {
      this.basePos = base;
      this.supportPos = support;
      this.placeSide = side;
      this.hitVec = aimPos;
      this.needsObsidian = placeObsidian;
      this.hasCrystal = crystalPresent;
      this.score = candidateScore;
   }
}
