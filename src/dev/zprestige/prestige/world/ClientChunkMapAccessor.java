package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.class_631.class_3681;

public class ClientChunkMapAccessor {
   private final class_3681 chunkMap;
   private static final String CHUNKS_FIELD = "chunks";

   public ClientChunkMapAccessor(class_3681 map) {
      this.chunkMap = map;
   }

   public AtomicReferenceArray getChunks() {
      return (AtomicReferenceArray)FieldAccessor.bindMapped(this.chunkMap, "chunks", class_3681.class, AtomicReferenceArray.class).get();
   }
}
