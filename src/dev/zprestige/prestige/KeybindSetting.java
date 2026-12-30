package dev.zprestige.prestige;

import dev.zprestige.prestige.annotation.Chainable;
import java.util.function.Predicate;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

public class KeybindSetting extends Setting {
   private boolean holdMode;

   public Integer getValue() {
      return (Integer)super.getValue();
   }

   public KeybindSetting(String settingName, int defaultKey) {
      super(settingName, defaultKey);
   }

   @Chainable
   public boolean isHoldMode() {
      return this.holdMode;
   }

   @Chainable
   public void setHoldMode(boolean hold) {
      this.holdMode = hold;
   }

   public KeybindSetting visibleWhen(Predicate visibilityPredicate) {
      super.setVisibility(visibilityPredicate);
      return this;
   }

   @Chainable
   public KeybindSetting withDescription(String newDescription) {
      super.setDescription(newDescription);
      return this;
   }

   public boolean isPressed() {
      return this.getValue() != -1 && this.getValue() > 9994
         ? GLFW.glfwGetMouseButton(class_310.method_1551().method_22683().method_4490(), 9999 - this.getValue()) == 1
         : GLFW.glfwGetKey(class_310.method_1551().method_22683().method_4490(), this.getValue()) == 1;
   }

   @Override
   public Setting setVisibility(Predicate visibilityPredicate) {
      return this.visibleWhen(visibilityPredicate);
   }

   @Chainable
   @Override
   public Setting setDescription(String newDescription) {
      return this.withDescription(newDescription);
   }
}
