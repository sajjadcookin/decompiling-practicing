package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.BlockVisibilityEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_2680;

@CTransformer({class_2248.class})
public class BlockMixin {
   @CInject(
      method = {"shouldDrawSide"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public static void overrideShouldDrawSideAtHead(class_2680 state, class_2680 otherState, class_2350 side, InjectionCallback cir) {
      if (Prestige.eventBus != null && HookBridge.hasDrawSideListeners(Prestige.eventBus, BlockVisibilityEvent.class)) {
         BlockVisibilityEvent event = HookBridge.createDrawSideEvent(state.method_26204());
         if (HookBridge.postDrawSideEvent(event)) {
            cir.setReturnValue(HookBridge.shouldDrawSide(event));
         }
      }
   }
}
