package dev.zprestige.prestige.render;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.CameraMatrices;
import dev.zprestige.prestige.world.PositionUtil;
import java.awt.Color;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4730;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public class Render2D implements MinecraftAccess {
   private static final class_310 client = class_310.method_1551();
   public static class_332 drawContext;
   public static class_4587 matrices;
   public static Matrix4f projectionMatrix = new Matrix4f();
   public static Matrix4f modelViewMatrix = new Matrix4f();
   public static Matrix4f cameraRotationMatrix = new Matrix4f();
   public static BufferSource currentBuffers;
   public static CameraMatrices currentContext;
   private static final int[] viewport = new int[4];
   private static boolean viewportCaptured = false;
   private static final Matrix4f projectionViewScratch = new Matrix4f();
   private static final Matrix4f modelViewScratch = new Matrix4f();
   private static final Vector3f screenPosScratch = new Vector3f();
   private static final Vector4f viewPosScratch = new Vector4f();
   private static long lastFrameIndex = Long.MIN_VALUE;
   private static long frameTimeMillis = 0L;
   private static final Matrix4f matrixScratch = new Matrix4f();
   private static final float[] hsbScratch = new float[3];
   private static int cachedHsbRgb = 1;
   private static final Vector4f radiiScratch = new Vector4f();
   private static final Color TRANSPARENT = new Color(0, 0, 0, 0);
   private static final Color ITEM_BAR_BACKGROUND = new Color(0, 0, 0, 200);
   private static final class_2960 ITEMS_ATLAS = class_1059.field_64467;

   public static void captureViewport() {
      GL11.glGetIntegerv(2978, viewport);
      viewportCaptured = true;
   }

   private static int[] getViewport() {
      if (!viewportCaptured) {
         GL11.glGetIntegerv(2978, viewport);
         viewportCaptured = true;
      }

      return viewport;
   }

   private static long getFrameTimeMillis() {
      long frameIndex = RenderCore.getFrameCount();
      if (frameIndex != lastFrameIndex) {
         lastFrameIndex = frameIndex;
         frameTimeMillis = System.currentTimeMillis();
      }

      return frameTimeMillis;
   }

   public static class_243 worldToScreen(class_243 worldPos) {
      class_4184 camera = client.method_1561().field_4686;
      int windowHeight = client.method_22683().method_4507();
      int[] viewportRect = getViewport();
      Vector3f screenPos = screenPosScratch;
      class_243 cameraPos = camera.method_71156();
      Vector4f viewPos = viewPosScratch.set(
            (float)(worldPos.field_1352 - cameraPos.field_1352),
            (float)(worldPos.field_1351 - cameraPos.field_1351),
            (float)(worldPos.field_1350 - cameraPos.field_1350),
            1.0F
         )
         .mul(cameraRotationMatrix);
      projectionViewScratch.set(projectionMatrix)
         .mul(modelViewScratch.set(modelViewMatrix))
         .project(viewPos.x(), viewPos.y(), viewPos.z(), viewportRect, screenPos);
      return new class_243(screenPos.x / client.method_22683().method_4495(), (windowHeight - screenPos.y) / client.method_22683().method_4495(), screenPos.z);
   }

   private static double interpolate(double current, double previous) {
      return previous + (current - previous) * getTickDelta();
   }

   public static class_243 getInterpolatedPos(class_1297 entity) {
      class_243 lastPos = PositionUtil.getLastPos(entity);
      return new class_243(
         interpolate(entity.method_23317(), lastPos.field_1352),
         interpolate(entity.method_23318(), lastPos.field_1351),
         interpolate(entity.method_23321(), lastPos.field_1350)
      );
   }

   public static Color getWaveColor(Color baseColor, int index, int count) {
      int rgb = baseColor.getRGB();
      if (rgb != cachedHsbRgb) {
         Color.RGBtoHSB(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), hsbScratch);
         cachedHsbRgb = rgb;
      }

      float brightness = 0.5F + 0.5F * Math.abs(((float)(getFrameTimeMillis() % 2000L) / 1000.0F + (float)index / count * 2.0F) % 2.0F - 1.0F);
      return new Color(Color.HSBtoRGB(hsbScratch[0], hsbScratch[1], Math.min(brightness, 1.0F)));
   }

   public static class_243 getCameraEntityPos() {
      return PositionUtil.getEntityPos(client.method_1560());
   }

   public static void drawCircle(Matrix4f matrix, float centerX, float centerY, float radius, Color color) {
      ShapeRenderer.drawCircle(matrix, centerX, centerY, radius, color.getRGB());
   }

   public static void drawCircleOutline(Matrix4f matrix, float centerX, float centerY, float radius, Color color) {
      ShapeRenderer.drawRing(matrix, centerX, centerY, radius, 1.0F, color.getRGB());
   }

   public static void drawRoundedRectOutline(Matrix4f matrix, float x1, float y1, float x2, float y2, Color color, float radius) {
      ShapeRenderer.drawRoundedRectOutline(currentBuffers, currentContext, matrix, x1, y1, x2, y2, color, radius, 0.25F);
   }

   public static void drawRoundedRect(Matrix4f matrix, float x1, float y1, float x2, float y2, Color color, float radius) {
      ShapeRenderer.drawRoundedRect(matrix, x1, y1, x2, y2, color, radiiScratch.set(radius));
   }

   public static void drawRoundedGradientRect(
      Matrix4f matrix,
      float x1,
      float y1,
      float x2,
      float y2,
      float radius,
      Color bottomLeftColor,
      Color bottomRightColor,
      Color topRightColor,
      Color topLeftColor
   ) {
      ShapeRenderer.drawGradientRoundedRect(matrix, x1, y1, x2, y2, bottomLeftColor, bottomRightColor, topRightColor, topLeftColor, radiiScratch.set(radius));
   }

   public static void drawRect(Matrix4f matrix, float x1, float y1, float x2, float y2, Color color) {
      ShapeRenderer.drawRect(matrix, x1, y1, x2, y2, color);
   }

   public static void drawTexture(float drawX, float drawY, float width, float height, Matrix4f matrix, GlTextureHandle texture, Color color) {
      RoundedTextureShader.drawTextureQuad(currentBuffers, currentContext, texture, drawX, drawY, width, height, matrix, color);
   }

   public static void drawTextureRegion(
      float drawX,
      float drawY,
      float width,
      float height,
      float regionU,
      float regionV,
      float regionWidth,
      float regionHeight,
      float radius,
      Matrix4f matrix,
      GlTextureHandle texture,
      Color color
   ) {
      RoundedTextureShader.drawTextureRegion(
         currentBuffers, currentContext, matrix, texture, drawX, drawY, width, height, regionU, regionV, regionWidth, regionHeight, new Vector4f(radius), color
      );
   }

   public static boolean drawItem(class_1799 stack, float itemX, float itemY, float scale, Matrix4f matrix) {
      class_2960 modelId = (class_2960)stack.method_58694(class_9334.field_54199);
      if (modelId == null) {
         modelId = class_7923.field_41178.method_10221(stack.method_7909());
      }

      class_4730 spriteId = new class_4730(ITEMS_ATLAS, class_2960.method_60655(modelId.method_12836(), "item/" + modelId.method_12832()));
      class_1058 sprite = client.method_72703().method_73030(spriteId);
      if (sprite.method_45851().method_45816().method_12832().equals("missingno")) {
         return false;
      } else {
         class_2960 atlasId = sprite.method_45852();
         float minU = sprite.method_4594();
         float maxU = sprite.method_4577();
         float minV = sprite.method_4593();
         float maxV = sprite.method_4575();
         float size = 16.0F * scale;
         drawTextureRegion(
            itemX,
            itemY,
            size,
            size,
            minU * size,
            size - maxV * size,
            (maxU - minU) * size,
            (maxV - minV) * size,
            0.0F,
            matrix,
            GlTextureHandle.wrapMinecraftTexture(atlasId),
            Color.WHITE
         );
         if (stack.method_7947() > 1) {
            String countText = String.valueOf(stack.method_7947());
            Prestige.fontManager
               .getDefaultFont()
               .drawTextScaled(
                  matrix,
                  countText,
                  itemX + size - Prestige.fontManager.getDefaultFont().getTextWidth(countText) * scale,
                  itemY + size - Prestige.fontManager.getDefaultFont().getLineHeight() * scale,
                  scale,
                  Color.WHITE
               );
         }

         if (stack.method_31578()) {
            int barX = (int)(itemX + 2.0F * scale);
            int barY = (int)(itemY + 16.0F * scale);
            float barLeft = barX;
            float barTop = barY;
            drawRoundedRect(matrix, barLeft, barTop, barX + 13.0F * scale, barY + scale, ITEM_BAR_BACKGROUND, 2.0F);
            barLeft = barX;
            barTop = barY;
            drawRoundedRect(matrix, barLeft, barTop, barX + stack.method_31579() * scale, barY + scale, new Color(withFullAlpha(stack.method_31580())), 2.0F);
         }

         return true;
      }
   }

   public static int withFullAlpha(int rgb) {
      return rgb | 0xFF000000;
   }

   public static float getTickDelta() {
      return client.method_61966().method_60637(false);
   }
}
