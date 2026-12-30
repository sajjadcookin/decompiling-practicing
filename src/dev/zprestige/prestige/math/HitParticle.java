package dev.zprestige.prestige.math;

import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.AnimationMode;
import dev.zprestige.prestige.world.HitParticlePhysics;
import net.minecraft.class_243;

public class HitParticle implements MinecraftAccess {
   private final StopWatch ageTimer = new StopWatch();
   public class_243 origin;
   public class_243 pos;
   public class_243 velocity;
   public class_243 prevPos;
   public final HitParticlePhysics motionModel;
   public final AnimationMode mode;

   public HitParticle(class_243 originPos, class_243 startPos, AnimationMode animationMode) {
      this.origin = originPos;
      this.pos = startPos;
      this.prevPos = startPos;
      this.velocity = new class_243((Math.random() * 0.5 - 0.25) * 0.01, Math.random() * 0.25 * 0.01, (Math.random() * 0.5 - 0.25) * 0.01);
      this.mode = animationMode;
      this.motionModel = this.createMotionModel();
      this.ageTimer.reset();
   }

   private HitParticlePhysics createMotionModel() {
      return (HitParticlePhysics)(switch (this.mode) {
         case LEGACY -> new LegacyParticlePhysics();
         case POP -> new PopParticlePhysics();
      });
   }

   public void update(boolean physicsEnabled) {
      this.prevPos = this.pos;
      this.motionModel.updateMotion(this, physicsEnabled);
   }

   public float getLifeProgress(float lifetimeMs) {
      return Math.min(1.0F, this.ageTimer.getElapsed() / lifetimeMs);
   }

   public class_243 getPrevPos() {
      return this.prevPos;
   }

   public class_243 getPos() {
      return this.pos;
   }

   public class_243 getVelocity() {
      return this.velocity;
   }

   public StopWatch getAgeTimer() {
      return this.ageTimer;
   }

   public AnimationMode getMode() {
      return this.mode;
   }
}
