package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_310;
import net.minecraft.class_9919;

@CTransformer({class_9919.class})
public class InactivityFpsLimiterMixin {
   @CInject(
      method = {"update"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public void keepMaxFpsInClickGuiAtUpdateHead(InjectionCallback cir) {
      class_310 mc = class_310.method_1551();
      if (Prestige.clickGuiScreen != null && mc.field_1755 == Prestige.clickGuiScreen) {
         int maxFps = (Integer)mc.field_1690.method_42524().method_41753();
         cir.setReturnValue(maxFps);
      }
   }
}
