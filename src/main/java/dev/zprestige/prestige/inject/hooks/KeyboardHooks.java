package dev.zprestige.prestige.inject.hooks;

import dev.zprestige.prestige.ui.mc.Overlay;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.Keyboard;

@CTransformer({Keyboard.class})
public class KeyboardHooks {
   @CInject(
      method = {"onKey"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void key(long window, int action, KeyInput ev, InjectionCallback ci) {
      if (Overlay.onKey(ev.comp_4795(), action)) {
         ci.cancel();
      }
   }

   @CInject(
      method = {"onChar"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void character(long window, CharInput ev, InjectionCallback ci) {
      if (Overlay.onChar(ev.comp_4793())) {
         ci.cancel();
      }
   }
}
