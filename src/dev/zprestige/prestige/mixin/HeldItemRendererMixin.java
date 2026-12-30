package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.SwingArmEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1306;
import net.minecraft.class_4587;
import net.minecraft.class_759;

@CTransformer({class_759.class})
public abstract class HeldItemRendererMixin {
   @CInject(
      method = {"swingArm"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void postSwingArmEventAtHead(float swingProgress, class_4587 matrixStack, int i, class_1306 arm, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasSwingArmListeners(Prestige.eventBus, SwingArmEvent.class)) {
         SwingArmEvent event = HookBridge.createSwingArmEvent(matrixStack, arm, swingProgress, 1.0F);
         if (HookBridge.postSwingArmEvent(event)) {
            matrixStack.method_22905(2.0F, 2.0F, 2.0F);
            ci.cancel();
         }
      }
   }
}
