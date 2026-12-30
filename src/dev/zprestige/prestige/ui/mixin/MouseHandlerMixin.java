package dev.zprestige.prestige.ui.mixin;

import dev.zprestige.prestige.ui.mc.Overlay;
import net.minecraft.class_11910;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_312.class})
public abstract class MouseHandlerMixin {
   @Inject(
      method = {"method_1601"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void prestigeui$button(long window, class_11910 info, int action, CallbackInfo ci) {
      if (Overlay.onMouseButton(info.comp_4801(), action)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void prestigeui$scroll(long window, double x, double y, CallbackInfo ci) {
      if (Overlay.onScroll(y)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_1600"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void prestigeui$move(long window, double x, double y, CallbackInfo ci) {
      if (Overlay.onMouseMove()) {
         ci.cancel();
      }
   }
}
