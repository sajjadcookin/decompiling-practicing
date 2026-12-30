package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.event.EntityAddRemoveEvent;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1297;
import net.minecraft.class_638;
import net.minecraft.class_1297.class_5529;

@CTransformer({class_638.class})
public class ClientWorldMixin {
   @CInject(
      method = {"addEntity"},
      target = {@CTarget("TAIL")}
   )
   private void postEntityAddedEventAtAddEntityTail(class_1297 entity, InjectionCallback ci) {
      if (entity != null) {
         EntityAddRemoveEvent event = HookBridge.createEntityAddedEvent(entity, EventPhase.PRE);
         HookBridge.postEntityAddedEvent(event);
      }
   }

   @CInject(
      method = {"removeEntity"},
      target = {@CTarget("HEAD")}
   )
   private void postEntityRemovedEventAtRemoveEntityHead(int entityId, class_5529 removalReason, InjectionCallback ci) {
      class_638 world = (class_638)this;
      if (world != null) {
         class_1297 entity = world.method_8469(entityId);
         if (entity != null) {
            EntityAddRemoveEvent event = HookBridge.createEntityRemovedEvent(entity, EventPhase.POST);
            HookBridge.postEntityRemovedEvent(event);
         }
      }
   }
}
