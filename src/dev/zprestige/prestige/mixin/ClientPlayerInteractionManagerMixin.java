package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_636;

@CTransformer({class_636.class})
public class ClientPlayerInteractionManagerMixin {
   @CInject(
      method = {"attackEntity"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void postAttackEntityEventAtHead(class_1657 player, class_1297 target, InjectionCallback ci) {
      if (class_310.method_1551().field_1724 != null && player.equals(class_310.method_1551().field_1724)) {
         AttackEntityEvent event = HookBridge.createAttackEntityEvent(target);
         if (HookBridge.postAttackEntityEvent(event)) {
            ci.cancel();
         }
      }
   }
}
