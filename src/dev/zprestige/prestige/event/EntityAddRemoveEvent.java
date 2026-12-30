package dev.zprestige.prestige.event;

import dev.zprestige.prestige.type.EventPhase;
import net.minecraft.class_1297;

public class EntityAddRemoveEvent extends Event {
   private final class_1297 entity;

   public EntityAddRemoveEvent(class_1297 changedEntity, EventPhase eventPhase) {
      super(eventPhase);
      this.entity = changedEntity;
   }

   public class_1297 getEntity() {
      return this.entity;
   }
}
