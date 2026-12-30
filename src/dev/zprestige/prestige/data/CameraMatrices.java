package dev.zprestige.prestige.data;

import net.minecraft.class_4184;
import org.joml.Matrix4f;

public record CameraMatrices(Matrix4f projection, Matrix4f modelView, class_4184 camera) {
}
