package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.BlockStateUpdateEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2818;

@CTransformer({class_2818.class})
public class WorldChunkMixin {
   @CShadow("world")
   public class_1937 world;

   @CInject(
      method = {"setBlockState"},
      target = {@CTarget("TAIL")}
   )
   private void postBlockUpdateEventAtSetBlockStateTail(class_2338 pos, class_2680 state, int flags, InjectionCallback cir) {
      if (Prestige.eventBus != null && HookBridge.hasBlockUpdateListeners(Prestige.eventBus, BlockStateUpdateEvent.class) && this.world.method_8608()) {
         BlockStateUpdateEvent event = HookBridge.createBlockUpdateEvent(pos, state);
         HookBridge.postBlockUpdateEvent(event);
      }
   }
}
