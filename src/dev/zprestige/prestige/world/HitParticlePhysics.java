package dev.zprestige.prestige.world;

import dev.zprestige.prestige.math.HitParticle;
import net.minecraft.class_2680;

public abstract class HitParticlePhysics {
   public void updateMotion(HitParticle particle, boolean physics) {
   }

   public boolean isPassable(class_2680 state) {
      return state.method_26215() || state.method_45474() || !state.method_26227().method_15769();
   }
}
