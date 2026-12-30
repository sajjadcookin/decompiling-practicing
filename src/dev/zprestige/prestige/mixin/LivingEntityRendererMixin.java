package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.render.EspShaderManager;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_10042;
import net.minecraft.class_583;
import net.minecraft.class_922;

@CTransformer({class_922.class})
public class LivingEntityRendererMixin {
   @CShadow("model")
   private class_583<?> model;

   @CInject(
      method = {"isVisible"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void forceVisibleForEspAtIsVisibleHead(class_10042 state, InjectionCallback ci) {
      if (EspShaderManager.enabled && EspShaderManager.renderInvisible && this.model != null && HookBridge.isEspModelForVisibility(this.model)) {
         ci.setReturnValue(true);
      }
   }
}
