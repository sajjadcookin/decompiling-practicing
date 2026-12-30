package dev.zprestige.prestige.data;

import net.minecraft.world.World;
import net.minecraft.registry.RegistryKey;

public record DimensionChunkKey(RegistryKey<World> dimension, long chunkPos) {
}
