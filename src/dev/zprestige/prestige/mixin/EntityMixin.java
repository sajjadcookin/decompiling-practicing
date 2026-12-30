package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.BoundingBoxEvent;
import dev.zprestige.prestige.event.MovementYawEvent;
import dev.zprestige.prestige.event.VelocityUpdateEvent;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

@CTransformer({class_1297.class})
public abstract class EntityMixin {
   @CInject(
      method = {"updateVelocity"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void applyMovementYawAtUpdateVelocityHead(float speed, class_243 movementInput, InjectionCallback ci) {
      class_1297 entity = (class_1297)this;
      class_310 mc = class_310.method_1551();
      if (entity == mc.field_1724 && Prestige.silentRotationManager != null && HookBridge.getUpdateVelocityRotation(Prestige.silentRotationManager) != null) {
         MovementYawEvent event = HookBridge.createUpdateVelocityEvent(entity.method_36454(), movementInput);
         if (HookBridge.postUpdateVelocityEvent(event)) {
            float yaw = HookBridge.getUpdateVelocityYaw(event);
            class_243 input = HookBridge.getUpdateVelocityInputOrNull(event) != null ? HookBridge.getUpdateVelocityInput(event) : movementInput;
            double inputLengthSq = input.method_1027();
            class_243 vec3d;
            if (inputLengthSq < 1.0E-7) {
               vec3d = class_243.field_1353;
            } else {
               class_243 scaled = (inputLengthSq > 1.0 ? input.method_1029() : input).method_1021(speed);
               float sinYaw = class_3532.method_15374(yaw * (float) (Math.PI / 180.0));
               float cosYaw = class_3532.method_15362(yaw * (float) (Math.PI / 180.0));
               vec3d = HookBridge.createVelocityVector(
                  scaled.field_1352 * cosYaw - scaled.field_1350 * sinYaw, scaled.field_1351, scaled.field_1350 * cosYaw + scaled.field_1352 * sinYaw
               );
            }

            entity.method_18799(entity.method_18798().method_1019(vec3d));
            ci.cancel();
         }
      }
   }

   @CInject(
      method = {"getBoundingBox"},
      target = {@CTarget("RETURN")},
      cancellable = true
   )
   private void overrideBoundingBoxAtReturn(InjectionCallback cir) {
      class_1297 entity = (class_1297)this;
      if (entity != null
         && class_310.method_1551().field_1724 != null
         && Prestige.eventBus != null
         && HookBridge.hasBoundingBoxListeners(Prestige.eventBus, BoundingBoxEvent.class)) {
         class_238 box = (class_238)cir.getReturnValue();
         BoundingBoxEvent event = HookBridge.createBoundingBoxEvent(entity, box);
         if (HookBridge.postBoundingBoxEvent(event)) {
            cir.setReturnValue(HookBridge.getModifiedBoundingBox(event));
         }
      }
   }

   @CInject(
      method = {"setVelocityClient"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public void overrideVelocityAtSetVelocityClientHead(class_243 velocity, InjectionCallback ci) {
      class_1297 entity = (class_1297)this;
      if (entity == class_310.method_1551().field_1724) {
         VelocityUpdateEvent event = HookBridge.createSetVelocityEvent(velocity.field_1352, velocity.field_1351, velocity.field_1350);
         if (HookBridge.postSetVelocityEvent(event)) {
            entity.method_18800(HookBridge.getSetVelocityX(event), HookBridge.getSetVelocityY(event), HookBridge.getSetVelocityZ(event));
            ci.cancel();
         }
      }
   }

   @CInject(
      method = {"getRotationVec"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public void applySilentRotationAtGetRotationVecHead(float tickDelta, InjectionCallback cir) {
      class_310 mc = class_310.method_1551();
      if (mc != null && mc.field_1724 != null && this == mc.field_1724 && Prestige.silentRotationManager != null) {
         Rotation rot = HookBridge.getRotationVecOverride(Prestige.silentRotationManager);
         if (rot != null) {
            cir.setReturnValue(mc.field_1724.method_5631(HookBridge.getRotationVecPitch(rot), HookBridge.getRotationVecYaw(rot)));
         }
      }
   }
}
