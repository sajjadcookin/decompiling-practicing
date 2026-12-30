package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.event.KeyEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import net.minecraft.class_310;

@CTransformer({class_309.class})
public class KeyboardMixin {
   @CShadow("client")
   public class_310 client;

   @CInject(
      method = {"onKey"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void postKeyEventAtHead(long window, int action, class_11908 input, InjectionCallback ci) {
      int key = input.method_74228();
      if (key != -1) {
         KeyEvent event = HookBridge.createKeyEvent(key, action);
         if (HookBridge.postKeyEvent(event)) {
            ci.cancel();
         }
      }
   }
}
