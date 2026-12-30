package dev.zprestige.prestige.math;

import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.world.HitParticlePhysics;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public class LegacyParticlePhysics extends HitParticlePhysics {
   @Override
   public void updateMotion(HitParticle particle, boolean physicsEnabled) {
      if (physicsEnabled && MinecraftAccess.mc.field_1687 != null) {
         if (!this.isPassable(
            MinecraftAccess.mc
               .field_1687
               .method_8320(class_2338.method_49637(particle.pos.field_1352, particle.pos.field_1351, particle.pos.field_1350 + particle.velocity.field_1350))
         )) {
            particle.velocity = new class_243(particle.velocity.field_1352, particle.velocity.field_1351, particle.velocity.field_1350 * -0.8);
         }

         if (!this.isPassable(
            MinecraftAccess.mc
               .field_1687
               .method_8320(class_2338.method_49637(particle.pos.field_1352, particle.pos.field_1351 + particle.velocity.field_1351, particle.pos.field_1350))
         )) {
            particle.velocity = new class_243(particle.velocity.field_1352 * 0.999F, particle.velocity.field_1351 * -0.6, particle.velocity.field_1350 * 0.999F);
         }

         if (!this.isPassable(
            MinecraftAccess.mc
               .field_1687
               .method_8320(class_2338.method_49637(particle.pos.field_1352 + particle.velocity.field_1352, particle.pos.field_1351, particle.pos.field_1350))
         )) {
            particle.velocity = new class_243(particle.velocity.field_1352 * -0.8, particle.velocity.field_1351, particle.velocity.field_1350);
         }

         this.applyLegacyMotion(particle);
      } else {
         this.applyLegacyMotion(particle);
      }
   }

   private void applyLegacyMotion(HitParticle particle) {
      particle.pos = particle.pos.method_1019(particle.velocity);
      particle.velocity = new class_243(
         particle.velocity.field_1352 / 0.999998F, particle.velocity.field_1351 - 1.5E-6, particle.velocity.field_1350 / 0.999998F
      );
   }
}
