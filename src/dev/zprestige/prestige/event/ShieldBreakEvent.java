package dev.zprestige.prestige.event;

import net.minecraft.class_1309;

public class ShieldBreakEvent extends Event {
   public final class_1309 entity;

   public ShieldBreakEvent(class_1309 shieldHolder) {
      this.entity = shieldHolder;
   }
}
