package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.util.HookBridge;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_2672;
import net.minecraft.class_2678;
import net.minecraft.class_2818;
import net.minecraft.class_634;
import net.minecraft.class_638;

@CTransformer({class_634.class})
public class ClientPlayNetworkHandlerMixin {
   @CShadow("world")
   private class_638 world;

   @CInject(
      method = {"onGameJoin"},
      target = {@CTarget("TAIL")}
   )
   private void postGameJoinEventAtTail(class_2678 gameJoinS2CPacket, InjectionCallback ci) {
      if (this.world != null) {
         GameJoinEvent event = HookBridge.createGameJoinEvent();
         HookBridge.postGameJoinEvent(event);
      }
   }

   @CInject(
      method = {"onChunkData"},
      target = {@CTarget("TAIL")}
   )
   private void postChunkDataEventAtTail(class_2672 packet, InjectionCallback info) {
      if (this.world != null) {
         class_2818 chunk = this.world.method_8497(packet.method_11523(), packet.method_11524());
         if (chunk != null) {
            HookBridge.postChunkDataEvent(HookBridge.createChunkDataEvent(chunk));
         }
      }
   }
}
