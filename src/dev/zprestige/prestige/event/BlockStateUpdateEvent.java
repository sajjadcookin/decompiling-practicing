package dev.zprestige.prestige.event;

import net.minecraft.class_2338;
import net.minecraft.class_2680;

public class BlockStateUpdateEvent extends Event {
   private final class_2338 pos;
   private final class_2680 state;

   public BlockStateUpdateEvent(class_2338 blockPos, class_2680 newState) {
      this.pos = blockPos;
      this.state = newState;
   }

   public class_2338 getPos() {
      return this.pos;
   }

   public class_2680 getState() {
      return this.state;
   }
}
