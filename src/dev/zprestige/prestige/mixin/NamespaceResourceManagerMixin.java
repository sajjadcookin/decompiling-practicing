package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.util.HookBridge;
import java.util.Optional;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_2960;
import net.minecraft.class_3294;

@CTransformer({class_3294.class})
public class NamespaceResourceManagerMixin {
   @CInject(
      method = {"getResource"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public void servePrestigeResourceAtGetResourceHead(class_2960 identifier, InjectionCallback callbackInfoReturnable) {
      if (identifier.method_12836().equals("prestige")) {
         callbackInfoReturnable.setReturnValue(Optional.of(HookBridge.loadNamespaceResource(identifier)));
      }
   }
}
