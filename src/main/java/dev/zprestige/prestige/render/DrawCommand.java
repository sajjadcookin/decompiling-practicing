package dev.zprestige.prestige.render;

import dev.zprestige.prestige.data.DrawBatchKey;
import dev.zprestige.prestige.world.MeshBuilder;

public interface DrawCommand {
   void emitVertices(MeshBuilder var1, float var2);

   DrawBatchKey getBatchKey();
}
