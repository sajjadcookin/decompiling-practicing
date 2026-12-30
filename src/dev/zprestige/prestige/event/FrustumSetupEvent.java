package dev.zprestige.prestige.event;

import net.minecraft.class_4604;

public class FrustumSetupEvent extends Event {
   private final class_4604 frustum;

   public FrustumSetupEvent(class_4604 capturedFrustum) {
      this.frustum = capturedFrustum;
   }

   public class_4604 getFrustum() {
      return this.frustum;
   }
}
