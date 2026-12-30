package dev.zprestige.prestige.event;

import net.minecraft.class_1297;
import net.minecraft.class_2561;

public class RenderLabelEvent extends Event {
   private class_2561 originalText;
   private class_2561 displayText;
   private class_1297 entity;

   public RenderLabelEvent(class_2561 original, class_2561 display) {
      this(original, display, null);
   }

   public RenderLabelEvent(class_2561 original, class_2561 display, class_1297 labelledEntity) {
      this.originalText = original;
      this.displayText = display;
      this.entity = labelledEntity;
   }

   public class_1297 getEntity() {
      return this.entity;
   }

   public void setEntity(class_1297 newEntity) {
      this.entity = newEntity;
   }

   public class_2561 getOriginalText() {
      return this.originalText;
   }

   public void setOriginalText(class_2561 newText) {
      this.originalText = newText;
   }

   public class_2561 getDisplayText() {
      return this.displayText;
   }

   public void setDisplayText(class_2561 newText) {
      this.displayText = newText;
   }
}
