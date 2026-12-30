package dev.zprestige.prestige.util;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.FrameEvent;

public class FrameDeltaTimer {
   private long lastFrameTime = 0L;
   private long frameTimeMs = 0L;

   public FrameDeltaTimer() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      this.frameTimeMs = System.currentTimeMillis() - this.lastFrameTime;
      this.lastFrameTime = System.currentTimeMillis();
      if ((float)this.frameTimeMs > 30.0F) {
         this.frameTimeMs = 0L;
      }
   }

   public float getAnimationDelta() {
      return (float)this.frameTimeMs * 0.005F;
   }
}
