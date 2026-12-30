package dev.zprestige.prestige.math;

import net.minecraft.class_243;

public class JumpCircle {
   public class_243 pos;
   public long spawnTime;
   public int lifetimeMs;

   public JumpCircle(class_243 position, int lifetime) {
      this.pos = position;
      this.spawnTime = System.currentTimeMillis();
      this.lifetimeMs = lifetime;
   }
}
