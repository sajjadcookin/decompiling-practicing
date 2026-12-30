package dev.zprestige.prestige.event;

import net.minecraft.class_1297;

public class AttackEntityEvent extends Event {
   private final class_1297 target;

   public AttackEntityEvent(class_1297 attacked) {
      this.target = attacked;
   }

   public class_1297 getTarget() {
      return this.target;
   }
}
