package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_631;
import net.minecraft.class_631.class_3681;

public class ClientChunkManagerAccessor {
   private final class_631 chunkManager;
   private static final String CHUNKS_FIELD = "chunks";

   public ClientChunkManagerAccessor(class_631 manager) {
      this.chunkManager = manager;
   }

   public class_3681 getChunkMap() {
      return (class_3681)FieldAccessor.bindMapped(this.chunkManager, "chunks", class_631.class, class_3681.class).get();
   }
}
