package dev.zprestige.prestige.event;

import net.minecraft.class_1297;
import net.minecraft.class_2561;

public class LabelTextEvent extends Event {
   private final class_1297 entity;
   private class_2561 text;

   public LabelTextEvent(class_1297 labelledEntity, class_2561 initialText) {
      this.entity = labelledEntity;
      this.text = initialText;
   }

   public class_1297 getEntity() {
      return this.entity;
   }

   public class_2561 getText() {
      return this.text;
   }

   public void setText(class_2561 newText) {
      this.text = newText;
   }
}
