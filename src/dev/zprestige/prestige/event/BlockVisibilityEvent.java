package dev.zprestige.prestige.event;

import net.minecraft.class_2248;

public class BlockVisibilityEvent extends Event {
   private final class_2248 block;
   private boolean visible = false;

   public BlockVisibilityEvent(class_2248 queriedBlock) {
      this.block = queriedBlock;
   }

   public class_2248 getBlock() {
      return this.block;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean value) {
      this.visible = value;
   }
}
