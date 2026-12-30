package dev.zprestige.prestige.mixin;

import com.mojang.authlib.GameProfile;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1268;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_746;

@CTransformer({class_746.class})
public abstract class ClientPlayerEntityMixin extends class_742 {
   public ClientPlayerEntityMixin(class_638 world, GameProfile profile) {
      super(world, profile);
   }

   @CInject(
      method = {"swingHand"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   private void postSwingHandEventAtHead(class_1268 hand, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasSwingHandListeners(Prestige.eventBus, SwingHandEvent.class)) {
         SwingHandEvent event = HookBridge.createSwingHandPreEvent(EventPhase.PRE);
         if (HookBridge.postSwingHandPreEvent(event)) {
            ci.cancel();
         } else if (!HookBridge.shouldSkipSwingHandPost(event) && HookBridge.postSwingHandPostEvent(HookBridge.createSwingHandPostEvent(EventPhase.POST))) {
            ci.cancel();
         }
      }
   }

   @CInject(
      method = {"sendMovementPackets"},
      target = {@CTarget("HEAD")}
   )
   private void spoofRotationAtSendMovementPacketsHead() {
      SendMovementPacketsEvent.savedYaw = this.method_36454();
      SendMovementPacketsEvent.savedPitch = this.method_36455();
      SendMovementPacketsEvent event = HookBridge.createMovementPacketsPreEvent(
         EventPhase.PRE, SendMovementPacketsEvent.savedYaw, SendMovementPacketsEvent.savedPitch
      );
      boolean changed = HookBridge.postMovementPacketsPreEvent(event);
      Rotation movementOverride = Prestige.silentRotationManager == null ? null : HookBridge.getLockedMovementRotation(Prestige.silentRotationManager);
      if (movementOverride != null) {
         this.method_36456(HookBridge.getLockedRotationYaw(movementOverride));
         this.method_36457(HookBridge.getLockedRotationPitch(movementOverride));
      } else if (changed) {
         this.method_36456(HookBridge.getMovementPacketsYaw(event));
         this.method_36457(HookBridge.getMovementPacketsPitch(event));
      }
   }

   @CInject(
      method = {"sendMovementPackets"},
      target = {@CTarget("RETURN")}
   )
   private void restoreRotationAtSendMovementPacketsReturn() {
      SendMovementPacketsEvent event = HookBridge.createMovementPacketsPostEvent(
         EventPhase.POST, SendMovementPacketsEvent.savedYaw, SendMovementPacketsEvent.savedPitch
      );
      HookBridge.postMovementPacketsPostEvent(event);
      this.method_36456(SendMovementPacketsEvent.savedYaw);
      this.method_36457(SendMovementPacketsEvent.savedPitch);
   }
}
