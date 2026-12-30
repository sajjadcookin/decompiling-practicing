package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.util.HookBridge;
import dev.zprestige.prestige.world.HeightContextAccessor;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_2794;
import net.minecraft.class_5539;
import net.minecraft.class_5868;

@CTransformer({class_5868.class})
public class HeightContextMixin {
   @CInject(
      method = {"<init>"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void handleNullGeneratorAtInitHead(class_2794 generator, class_5539 world, InjectionCallback ci) {
      if (generator == null) {
         HeightContextAccessor accessor = HookBridge.createHeightContextAccessor(this);
         HookBridge.setHeightContextMinY(accessor, -9999999);
         HookBridge.setHeightContextHeight(accessor, 100000000);
         ci.cancel();
      }
   }
}
