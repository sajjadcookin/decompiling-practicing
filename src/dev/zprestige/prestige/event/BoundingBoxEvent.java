package dev.zprestige.prestige.event;

import net.minecraft.class_1297;
import net.minecraft.class_238;

public class BoundingBoxEvent extends Event {
   private final class_1297 entity;
   private class_238 box;

   public BoundingBoxEvent(class_1297 owner, class_238 originalBox) {
      this.entity = owner;
      this.box = originalBox;
   }

   public class_1297 getEntity() {
      return this.entity;
   }

   public class_238 getBox() {
      return this.box;
   }

   public void setBox(class_238 newBox) {
      this.box = newBox;
   }
}
