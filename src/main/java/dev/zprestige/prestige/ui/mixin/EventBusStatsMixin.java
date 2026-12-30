package dev.zprestige.prestige.ui.mixin;

import dev.zprestige.prestige.engine.EngineState;
import dev.zprestige.prestige.event.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"dev/zprestige/prestige/EventBus"},
   remap = false
)
public abstract class EventBusStatsMixin {
   @Inject(
      method = {"post(Ldev/zprestige/prestige/event/Event;)Z"},
      at = {@At("HEAD")},
      remap = false,
      require = 1
   )
   private void engine$count(Event event, CallbackInfoReturnable<Boolean> cir) {
      if (event != null) {
         EngineState.onEvent(event.getClass());
      }
   }
}
