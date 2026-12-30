package dev.zprestige.prestige.math;

import net.minecraft.class_243;

public class WeatherParticle {
   public class_243 pos;
   public class_243 velocity;
   public float age;
   public int maxAge;
   public double phase;
   public float colorBlend;

   public WeatherParticle(class_243 position, class_243 motion, int lifetime) {
      this.pos = position;
      this.velocity = motion;
      this.age = 0.0F;
      this.maxAge = lifetime;
      this.phase = Math.random() * Math.PI * 2.0;
      this.colorBlend = (float)Math.random();
   }

   public void advance(float delta) {
      this.pos = this.pos.method_1019(this.velocity.method_1021(delta));
      this.age += delta;
   }
}
