package dev.zprestige.prestige.math;

import net.minecraft.class_243;

public final class MotionState {
   public class_243 pos;
   public class_243 velocity;
   public boolean onGround;

   public MotionState(class_243 position, class_243 motion, boolean grounded) {
      this.pos = position;
      this.velocity = motion;
      this.onGround = grounded;
   }
}
