package dev.zprestige.prestige.math;

import net.minecraft.class_243;

public class PearlLandingMarker {
   public class_243 landingPos;
   public float flightSeconds;
   public float alpha;

   public PearlLandingMarker(class_243 landing, float seconds, float opacity) {
      this.landingPos = landing;
      this.flightSeconds = seconds;
      this.alpha = opacity;
   }
}
