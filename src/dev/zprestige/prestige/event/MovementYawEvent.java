package dev.zprestige.prestige.event;

import net.minecraft.class_243;

public class MovementYawEvent extends Event {
   private float yaw;
   private class_243 movementInput;

   public MovementYawEvent(float initialYaw) {
      this.yaw = initialYaw;
   }

   public MovementYawEvent(float initialYaw, class_243 input) {
      this.yaw = initialYaw;
      this.movementInput = input;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setYaw(float value) {
      this.yaw = value;
   }

   public class_243 getMovementInput() {
      return this.movementInput;
   }

   public void setMovementInput(class_243 newInput) {
      this.movementInput = newInput;
   }
}
