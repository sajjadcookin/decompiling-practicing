package dev.zprestige.prestige.ui.mixin;

import dev.zprestige.prestige.ui.mc.Overlay;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_309.class})
public abstract class KeyboardHandlerMixin {
   @Inject(
      method = {"method_1466"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void prestigeui$key(long window, int action, class_11908 ev, CallbackInfo ci) {
      if (Overlay.onKey(ev.comp_4795(), action)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_1457"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void prestigeui$char(long window, class_11905 ev, CallbackInfo ci) {
      if (Overlay.onChar(ev.comp_4793())) {
         ci.cancel();
      }
   }
}
