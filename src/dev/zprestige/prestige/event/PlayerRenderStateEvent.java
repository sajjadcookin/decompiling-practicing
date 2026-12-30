package dev.zprestige.prestige.event;

import dev.zprestige.prestige.type.EventPhase;
import net.minecraft.class_1297;

public class PlayerRenderStateEvent extends Event {
   public final class_1297 entity;

   public PlayerRenderStateEvent(class_1297 renderedEntity, EventPhase eventPhase) {
      super(eventPhase);
      this.entity = renderedEntity;
   }
}
