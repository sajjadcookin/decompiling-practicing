package dev.zprestige.prestige.inject.hooks;

import dev.zprestige.prestige.ui.mc.Overlay;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_309;

@CTransformer({class_309.class})
public class KeyboardHooks {
   @CInject(
      method = {"onKey"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void key(long window, int action, class_11908 ev, InjectionCallback ci) {
      if (Overlay.onKey(ev.comp_4795(), action)) {
         ci.cancel();
      }
   }

   @CInject(
      method = {"onChar"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void character(long window, class_11905 ev, InjectionCallback ci) {
      if (Overlay.onChar(ev.comp_4793())) {
         ci.cancel();
      }
   }
}
