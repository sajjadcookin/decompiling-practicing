package dev.zprestige.prestige.inject.hooks;

import dev.zprestige.prestige.ui.mc.Overlay;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;

@CTransformer(
   name = {"com.mojang.blaze3d.systems.RenderSystem"}
)
public class RenderSystemHooks {
   @CInject(
      method = {"flipFrame"},
      target = {@CTarget("HEAD")}
   )
   private static void overlay(InjectionCallback ci) {
      Overlay.render();
   }
}
