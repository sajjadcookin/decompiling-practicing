package dev.zprestige.prestige.world;

import dev.zprestige.prestige.render.MinecraftAccess;
import java.util.Iterator;
import net.minecraft.class_2791;

public class LoadedChunkIterator implements Iterator, MinecraftAccess {
   private final ClientChunkMapAccessor chunkMapAccessor = new ClientChunkMapAccessor(new ClientChunkManagerAccessor(mc.field_1687.method_2935()).getChunkMap());
   private final boolean requireLoadedNeighbours;
   private int nextIndex = 0;
   private class_2791 pendingChunk;

   public LoadedChunkIterator(boolean onlyWithLoadedNeighbours) {
      this.requireLoadedNeighbours = onlyWithLoadedNeighbours;
      this.advance();
   }

   private class_2791 advance() {
      class_2791 current = this.pendingChunk;
      this.pendingChunk = null;

      while (this.nextIndex < this.chunkMapAccessor.getChunks().length()) {
         this.pendingChunk = (class_2791)this.chunkMapAccessor.getChunks().get(this.nextIndex++);
         if (this.pendingChunk != null && (!this.requireLoadedNeighbours || this.hasLoadedNeighbours(this.pendingChunk))) {
            break;
         }
      }

      return current;
   }

   private boolean hasLoadedNeighbours(class_2791 chunk) {
      int chunkX = chunk.method_12004().field_9181;
      int chunkZ = chunk.method_12004().field_9180;
      return mc.field_1687.method_2935().method_12123(chunkX + 1, chunkZ)
         && mc.field_1687.method_2935().method_12123(chunkX - 1, chunkZ)
         && mc.field_1687.method_2935().method_12123(chunkX, chunkZ + 1)
         && mc.field_1687.method_2935().method_12123(chunkX, chunkZ - 1);
   }

   @Override
   public boolean hasNext() {
      return this.pendingChunk != null;
   }

   public class_2791 nextChunk() {
      return this.advance();
   }

   @Override
   public Object next() {
      return this.nextChunk();
   }
}
