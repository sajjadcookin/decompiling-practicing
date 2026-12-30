package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.event.ExplosionEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_11749;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_5362;
import net.minecraft.class_6012;
import net.minecraft.class_6880;
import net.minecraft.class_1937.class_7867;

@CTransformer({class_3218.class})
public class ServerWorldMixin {
   @CInject(
      method = {"createExplosion"},
      target = {@CTarget("HEAD")}
   )
   public void postExplosionEventAtCreateExplosionHead(
      class_1297 entity,
      class_1282 damageSource,
      class_5362 behavior,
      double x,
      double y,
      double z,
      float power,
      boolean createFire,
      class_7867 explosionSourceType,
      class_2394 smallParticle,
      class_2394 largeParticle,
      class_6012<class_11749> blockParticles,
      class_6880<class_3414> soundEvent,
      InjectionCallback ci
   ) {
      ExplosionEvent event = HookBridge.createExplosionEvent(power, x, y, z);
      HookBridge.postExplosionEvent(event);
   }
}
