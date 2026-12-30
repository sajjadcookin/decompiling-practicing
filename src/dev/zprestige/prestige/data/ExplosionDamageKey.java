package dev.zprestige.prestige.data;

import net.minecraft.class_1309;
import net.minecraft.class_2338;

public record ExplosionDamageKey(class_1309 target, double x, double y, double z, boolean predictMovement, class_2338 obsidianPos, boolean ignoreTerrain) {
}
