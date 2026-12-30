package dev.zprestige.prestige.math;

import net.minecraft.class_243;

public class TrailMark {
   public class_243 pos;
   public long spawnTime;
   public int lifetimeMs;
   public String mode;
   public float yawRadians;
   public boolean leftFoot;
   public class_243 velocity;
   public double randomOffset;
   public float colorBlend;

   public TrailMark(class_243 position, String trailMode, int lifetime, float yawDegrees, boolean left, class_243 motion) {
      this.pos = position;
      this.mode = trailMode;
      this.spawnTime = System.currentTimeMillis();
      this.lifetimeMs = lifetime;
      this.yawRadians = (float)Math.toRadians(yawDegrees);
      this.leftFoot = left;
      this.velocity = motion;
      this.randomOffset = Math.random();
      this.colorBlend = (float)Math.random();
   }
}
