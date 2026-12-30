package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.SkyColorEvent;
import dev.zprestige.prestige.util.HookBridge;
import java.awt.Color;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_12076;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_9975;

@CTransformer({class_9975.class})
public class SkyRenderingMixin {
   @CInject(
      method = {"updateRenderState"},
      target = {@CTarget("TAIL")}
   )
   private void overrideSkyColorAtUpdateRenderStateTail(class_638 world, float tickDelta, class_4184 camera, class_12076 state, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasSkyColorListeners(Prestige.eventBus, SkyColorEvent.class)) {
         int skyPacked = state.field_63097;
         Color initialSky = HookBridge.createSkyColor(skyPacked >> 16 & 0xFF, skyPacked >> 8 & 0xFF, skyPacked & 0xFF);
         int hzPacked = state.field_63095;
         Color initialHorizon = HookBridge.createHorizonColor(hzPacked >> 16 & 0xFF, hzPacked >> 8 & 0xFF, hzPacked & 0xFF);
         SkyColorEvent event = HookBridge.createSkyColorEvent(initialSky, initialHorizon);
         if (HookBridge.postSkyColorEvent(event)) {
            if (HookBridge.getSkyColorOrNull(event) != null) {
               Color skyColor = HookBridge.getSkyColor(event);
               state.field_63097 = 0xFF000000 | (skyColor.getRed() & 0xFF) << 16 | (skyColor.getGreen() & 0xFF) << 8 | skyColor.getBlue() & 0xFF;
            }

            if (HookBridge.getHorizonColorOrNull(event) != null) {
               Color horizonColor = HookBridge.getHorizonColor(event);
               int origAlpha = hzPacked >> 24 & 0xFF;
               state.field_63095 = origAlpha << 24
                  | (horizonColor.getRed() & 0xFF) << 16
                  | (horizonColor.getGreen() & 0xFF) << 8
                  | horizonColor.getBlue() & 0xFF;
            }
         }
      }
   }
}
