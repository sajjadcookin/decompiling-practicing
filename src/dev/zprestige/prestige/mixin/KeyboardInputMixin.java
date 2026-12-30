package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.KeyboardInputTickEvent;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_241;
import net.minecraft.class_310;
import net.minecraft.class_743;
import net.minecraft.class_744;

@CTransformer({class_743.class})
public class KeyboardInputMixin extends class_744 {
   @CInject(
      method = {"tick"},
      target = {@CTarget("HEAD")}
   )
   private void postInputTickPreEventAtTickHead(InjectionCallback ci) {
      KeyboardInputTickEvent event = HookBridge.createInputTickPreEvent(EventPhase.PRE);
      HookBridge.postInputTickPreEvent(event);
   }

   @CInject(
      method = {"tick"},
      target = {@CTarget("RETURN")}
   )
   private void postInputTickPostEventAtTickReturn(InjectionCallback ci) {
      KeyboardInputTickEvent keyboardTickEvent = HookBridge.createInputTickPostEvent(EventPhase.POST);
      HookBridge.postInputTickPostEvent(keyboardTickEvent);
   }

   @CInject(
      method = {"tick"},
      target = {@CTarget("RETURN")}
   )
   private void blockInputDuringSwapAtTickReturn(InjectionCallback ci) {
      if (Prestige.inventorySwapQueue != null) {
         if (HookBridge.shouldBlockMovementInput(Prestige.inventorySwapQueue)) {
            this.field_54155 = HookBridge.createPlayerInput(false, false, false, false, false, false, false);
            this.field_55868 = class_241.field_1340;
         } else if (HookBridge.shouldRestoreSprint(Prestige.inventorySwapQueue) && this.method_20622()) {
            class_310 client = class_310.method_1551();
            if (client.field_1724 != null && !client.field_1724.method_5624()) {
               client.field_1724.method_5728(true);
            }
         }
      }
   }
}
