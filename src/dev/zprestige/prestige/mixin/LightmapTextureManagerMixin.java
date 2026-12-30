package dev.zprestige.prestige.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.FullBrightEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_10209;
import net.minecraft.class_765;
import net.minecraft.class_9848;

@CTransformer({class_765.class})
public class LightmapTextureManagerMixin {
   @CShadow("glTexture")
   private GpuTexture glTexture;

   @CInject(
      method = {"update"},
      target = {@CTarget(
         value = "INVOKE",
         target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V",
         shift = CTarget.Shift.AFTER
      )},
      cancellable = true
   )
   private void forceFullBrightLightmapAfterProfilerPush(float tickProgress, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasLightmapListeners(Prestige.eventBus, FullBrightEvent.class)) {
         FullBrightEvent event = HookBridge.createLightmapEvent();
         if (HookBridge.postLightmapEvent(event)) {
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.glTexture, class_9848.method_61324(255, 255, 255, 255));
            class_10209.method_64146().method_15407();
            ci.cancel();
         }
      }
   }
}
