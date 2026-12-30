package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1657;

@CTransformer({class_1657.class})
public class PlayerEntityMixin {
   @CInject(
      method = {"resetTicksSince"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void postAttackCooldownResetEventAtResetTicksSinceHead(InjectionCallback ci) {
      if (HookBridge.postAttackCooldownResetEvent(HookBridge.createAttackCooldownResetEvent())) {
         ci.cancel();
      }
   }
}
