package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.OverlayMessageEvent;
import dev.zprestige.prestige.event.RenderCrosshairEvent;
import dev.zprestige.prestige.event.RenderScoreboardEvent;
import dev.zprestige.prestige.event.RenderStatusEffectsEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;

@CTransformer({class_329.class})
public class InGameHudMixin {
   @CInject(
      method = {"renderStatusEffectOverlay"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void hideStatusEffectOverlayAtHead(class_332 context, class_9779 tickCounter, InjectionCallback ci) {
      RenderStatusEffectsEvent event = HookBridge.createStatusEffectOverlayEvent();
      if (HookBridge.postStatusEffectOverlayEvent(event)) {
         ci.cancel();
      }
   }

   @CInject(
      method = {"renderCrosshair"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void hideCrosshairAtHead(class_332 context, class_9779 tickCounter, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasCrosshairRenderListeners(Prestige.eventBus, RenderCrosshairEvent.class)) {
         RenderCrosshairEvent event = HookBridge.createCrosshairRenderEvent();
         if (HookBridge.postCrosshairRenderEvent(event)) {
            ci.cancel();
         }
      }
   }

   @CInject(
      method = {"renderScoreboardSidebar"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void hideScoreboardSidebarAtHead(class_332 context, class_9779 counter, InjectionCallback ci) {
      if (Prestige.eventBus != null
         && HookBridge.hasScoreboardRenderListeners(Prestige.eventBus, RenderScoreboardEvent.class)
         && HookBridge.postScoreboardRenderEvent(HookBridge.createScoreboardRenderEvent())) {
         ci.cancel();
      }
   }

   @CInject(
      method = {"renderOverlayMessage"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void hideOverlayMessageAtHead(class_332 context, class_9779 tickCounter, InjectionCallback ci) {
      if (Prestige.eventBus != null
         && HookBridge.hasOverlayMessageListeners(Prestige.eventBus, OverlayMessageEvent.class)
         && HookBridge.postOverlayMessageEvent(HookBridge.createOverlayMessageEvent())) {
         ci.cancel();
      }
   }
}
