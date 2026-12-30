package dev.zprestige.prestige.event;

import net.minecraft.class_2818;

public class ChunkDataEvent extends Event {
   private final class_2818 chunk;

   public ChunkDataEvent(class_2818 loadedChunk) {
      this.chunk = loadedChunk;
   }

   public class_2818 getChunk() {
      return this.chunk;
   }
}
