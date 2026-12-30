package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.HandSwingDurationEvent;
import dev.zprestige.prestige.event.MovementYawEvent;
import dev.zprestige.prestige.event.ShieldBreakEvent;
import dev.zprestige.prestige.event.TravelEvent;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

@CTransformer({class_1309.class})
public abstract class LivingEntityMixin {
   @CInject(
      method = {"travel"},
      target = {@CTarget("HEAD")}
   )
   private void spoofRotationAtTravelHead(class_243 movementInput, InjectionCallback ci) {
      if (class_310.method_1551().field_1724 != null
         && ((class_1309)this).equals(class_310.method_1551().field_1724)
         && Prestige.silentRotationManager != null
         && HookBridge.getTravelPreRotation(Prestige.silentRotationManager) != null) {
         TravelEvent event = HookBridge.createTravelPreEvent(EventPhase.PRE, ((class_1309)this).method_36454(), ((class_1309)this).method_36455());
         if (HookBridge.postTravelPreEvent(event)) {
            TravelEvent.savedYaw = ((class_1309)this).method_36454();
            TravelEvent.savedPitch = ((class_1309)this).method_36455();
            ((class_1309)this).method_36456(event.yaw);
            ((class_1309)this).method_36457(event.pitch);
         }
      }
   }

   @CInject(
      method = {"travel"},
      target = {@CTarget("RETURN")}
   )
   private void restoreRotationAtTravelReturn(class_243 movementInput) {
      if (class_310.method_1551().field_1724 != null
         && ((class_1309)this).equals(class_310.method_1551().field_1724)
         && Prestige.silentRotationManager != null
         && HookBridge.getTravelPostRotation(Prestige.silentRotationManager) != null) {
         TravelEvent event = HookBridge.createTravelPostEvent(EventPhase.POST, ((class_1309)this).method_36454(), ((class_1309)this).method_36455());
         if (HookBridge.postTravelPostEvent(event)) {
            ((class_1309)this).method_36456(TravelEvent.savedYaw);
            ((class_1309)this).method_36457(TravelEvent.savedPitch);
         }
      }
   }

   @CInject(
      method = {"getHandSwingDuration"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void overrideHandSwingDurationAtHead(InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasHandSwingDurationListeners(Prestige.eventBus, HandSwingDurationEvent.class)) {
         HandSwingDurationEvent event = HookBridge.createHandSwingDurationEvent(0);
         if (HookBridge.postHandSwingDurationEvent(event)) {
            ci.setReturnValue(event.duration);
         }
      }
   }

   @CInject(
      method = {"handleStatus"},
      target = {@CTarget("HEAD")}
   )
   private void postShieldBreakEventAtHandleStatusHead(byte status) {
      if (Prestige.eventBus != null && HookBridge.hasShieldBreakListeners(Prestige.eventBus, ShieldBreakEvent.class) && status == 30) {
         HookBridge.postShieldBreakEvent(HookBridge.createShieldBreakEvent((class_1309)this));
      }
   }

   @CInject(
      method = {"jump"},
      target = {@CTarget(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;addVelocityInternal(Lnet/minecraft/util/math/Vec3d;)V"
      )},
      cancellable = true
   )
   private void applyJumpYawBeforeAddVelocityInternal(InjectionCallback ci) {
      class_1309 entity = (class_1309)this;
      if (entity == class_310.method_1551().field_1724
         && Prestige.silentRotationManager != null
         && HookBridge.getJumpRotation(Prestige.silentRotationManager) != null) {
         float yaw = entity.method_36454();
         MovementYawEvent event = HookBridge.createJumpYawEvent(yaw);
         if (HookBridge.postJumpYawEvent(event)) {
            yaw = HookBridge.getJumpYaw(event);
            float yawRadians = yaw * (float) (Math.PI / 180.0);
            entity.method_18799(entity.method_18798().method_1031(-class_3532.method_15374(yawRadians) * 0.2F, 0.0, class_3532.method_15362(yawRadians) * 0.2F));
            entity.field_64356 = true;
            ci.cancel();
         }
      }
   }
}
