package dev.zprestige.prestige.world;

import dev.zprestige.prestige.math.HitParticle;
import net.minecraft.block.BlockState;

public abstract class HitParticlePhysics {
   public void updateMotion(HitParticle particle, boolean physics) {
   }

   public boolean isPassable(BlockState state) {
      return state.isAir() || state.isReplaceable() || !state.getFluidState().isEmpty();
   }
}
