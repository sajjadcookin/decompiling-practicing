package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.FullBrightEvent;
import dev.zprestige.prestige.event.HealthIndicatorEvent;
import dev.zprestige.prestige.event.LabelTextEvent;
import dev.zprestige.prestige.event.PlayerRenderStateEvent;
import dev.zprestige.prestige.event.RenderLabelEvent;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_10017;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_897;

@CTransformer({class_897.class})
public abstract class EntityRendererMixin<T extends class_1297, S extends class_10017> {
   @CInject(
      method = {"getAndUpdateRenderState"},
      target = {@CTarget("HEAD")}
   )
   public void applyRenderRotationAtGetAndUpdateRenderStateHead(T entity, float tickDelta) {
      if (entity == class_310.method_1551().field_1724
         && Prestige.eventBus != null
         && Prestige.silentRotationManager != null
         && HookBridge.getRenderStateRotation(Prestige.silentRotationManager) != null
         && HookBridge.hasRenderStatePreListeners(Prestige.eventBus, PlayerRenderStateEvent.class)) {
         HookBridge.postRenderStatePreEvent(HookBridge.createRenderStatePreEvent(entity, EventPhase.PRE));
      }
   }

   @CInject(
      method = {"getAndUpdateRenderState"},
      target = {@CTarget("RETURN")}
   )
   public void restoreRenderRotationAtGetAndUpdateRenderStateReturn(T entity, float tickDelta) {
      if (entity == class_310.method_1551().field_1724
         && Prestige.eventBus != null
         && Prestige.visualRotationManager != null
         && HookBridge.isRenderRotationApplied(Prestige.visualRotationManager)
         && HookBridge.hasRenderStatePostListeners(Prestige.eventBus, PlayerRenderStateEvent.class)) {
         HookBridge.postRenderStatePostEvent(HookBridge.createRenderStatePostEvent(entity, EventPhase.POST));
      }
   }

   @CInject(
      method = {"getSkyLight"},
      target = {@CTarget("RETURN")},
      cancellable = true
   )
   private void forceFullSkyLightAtReturn(T entity, class_2338 pos, InjectionCallback cir) {
      if (Prestige.eventBus != null && HookBridge.hasEntitySkyLightListeners(Prestige.eventBus, FullBrightEvent.class)) {
         FullBrightEvent event = HookBridge.createEntitySkyLightEvent();
         if (HookBridge.postEntitySkyLightEvent(event)) {
            cir.setReturnValue(15);
         }
      }
   }

   @CInject(
      method = {"updateRenderState"},
      target = {@CTarget("RETURN")}
   )
   public void modifyNameLabelAtUpdateRenderStateReturn(T entity, S state, float tickDelta) {
      if (Prestige.eventBus != null && state.field_53337 != null) {
         boolean hasLabelText = HookBridge.hasLabelTextListeners(Prestige.eventBus, LabelTextEvent.class);
         boolean hasHealthIndicators = HookBridge.hasHealthIndicatorListeners(Prestige.eventBus, HealthIndicatorEvent.class);
         boolean hasRenderLabel = HookBridge.hasRenderLabelListeners(Prestige.eventBus, RenderLabelEvent.class);
         if (hasLabelText || hasHealthIndicators || hasRenderLabel) {
            class_2561 originalDisplayName = state.field_53337;
            class_2561 displayName = originalDisplayName;
            if (entity instanceof class_1657 player && entity.method_5805() && (hasLabelText || hasHealthIndicators)) {
               LabelTextEvent labelTextEvent = HookBridge.createLabelTextEvent(entity, originalDisplayName);
               boolean labelTextCancelled = HookBridge.postLabelTextEvent(labelTextEvent);
               displayName = HookBridge.getLabelText(labelTextEvent);
               if (displayName == null) {
                  displayName = originalDisplayName;
               }

               if (!labelTextCancelled) {
                  HealthIndicatorEvent event = HookBridge.createHealthIndicatorEvent(player, "");
                  if (HookBridge.postHealthIndicatorEvent(event)) {
                     displayName = class_2561.method_30163(displayName.getString() + HookBridge.getHealthIndicatorSuffix(event));
                  }
               }
            }

            if (hasRenderLabel) {
               RenderLabelEvent event = HookBridge.createRenderLabelEvent(originalDisplayName, displayName, entity);
               if (HookBridge.postRenderLabelEvent(event)) {
                  state.field_53337 = null;
                  return;
               }
            }

            state.field_53337 = displayName != null && !displayName.getString().isEmpty() ? displayName : null;
         }
      }
   }
}
