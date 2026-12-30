package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.PearlTrajectorySimulatedPearl;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.Render2DEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.math.PearlLandingMarker;
import dev.zprestige.prestige.math.UiMath;
import dev.zprestige.prestige.render.BlurredRoundedRectShader;
import dev.zprestige.prestige.render.GlTextureHandle;
import dev.zprestige.prestige.render.MsdfFont;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.RoundedRectShader;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.class_1297;
import net.minecraft.class_1684;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_408;
import org.joml.Matrix4f;

public class PearlTrajectory extends Module {
   private BoolSetting renderLine;
   private BoolSetting themeColor;
   private ColorSetting lineColor;
   private BoolSetting landingTag;
   private FloatSetting tagScale;
   private BoolSetting tagBackground;
   private ColorSetting tagBgColor;
   private static final class_2960 PEARL_TEXTURE_ID = class_2960.method_60655("minecraft", "textures/item/ender_pearl.png");
   private static GlTextureHandle pearlTexture;
   private Map landingMarkers = new HashMap();
   private Map spawnTimes = new HashMap();
   private Map predictedPaths = new HashMap();

   public PearlTrajectory() {
      Bootstrap.pre(this);
      this.lineColor.visibleWhen(ignored -> this.renderLine.getValue() && !this.themeColor.getValue());
      this.themeColor.visibleWhen(ignored -> this.renderLine.getValue());
      this.tagBackground.visibleWhen(ignored -> this.landingTag.getValue());
      this.tagBgColor.visibleWhen(ignored -> this.landingTag.getValue() && this.tagBackground.getValue());
      this.tagScale.visibleWhen(ignored -> this.landingTag.getValue());
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         this.predictedPaths.clear();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684 pearl) {
               this.predictedPaths.put(pearl.method_5628(), this.simulatePearlPath(pearl));
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.predictedPaths.clear();
      this.landingMarkers.clear();
      this.spawnTimes.clear();
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         this.landingMarkers.clear();
         long now = System.currentTimeMillis();
         HashSet activePearlIds = new HashSet();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1684 pearl) {
               int pearlId = pearl.method_5628();
               activePearlIds.add(pearlId);
               this.spawnTimes.putIfAbsent(pearlId, now);
               ArrayList path = (ArrayList)this.predictedPaths.get(pearlId);
               if (path == null) {
                  path = this.simulatePearlPath(pearl);
                  this.predictedPaths.put(pearlId, path);
               }

               if (path.size() >= 2) {
                  float flightSeconds = (path.size() - 1) / 20.0F;
                  float alpha = Math.min(1.0F, (float)(now - (Long)this.spawnTimes.get(pearlId)) / 1000.0F) * Math.min(1.0F, flightSeconds / 1.0F);
                  if (this.renderLine.getValue() && alpha > 0.01F) {
                     Color baseColor = this.themeColor.getValue() ? UiMath.getAccentColor() : this.lineColor.getValue();
                     int lineAlpha = Math.max(0, Math.min(255, (int)(baseColor.getAlpha() * alpha)));
                     Color fadedLineColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), lineAlpha);
                     ShapeRenderer.drawPath(event.context, event.renderer, path, fadedLineColor);
                  }

                  class_243 landingPos = (class_243)path.get(path.size() - 1);
                  this.landingMarkers.put(pearlId, new PearlLandingMarker(landingPos, flightSeconds, alpha));
               }
            }
         }

         this.spawnTimes.keySet().retainAll(activePearlIds);
      }
   }

   @Subscribe
   public void onRender2D(Render2DEvent event) {
      if (this.landingTag.getValue() && this.canRenderOverlay() && !this.landingMarkers.isEmpty()) {
         boolean showBackground = this.tagBackground.getValue();
         Color backgroundColor = showBackground ? this.tagBgColor.getValue() : null;
         MsdfFont font = Prestige.fontManager.getDefaultFont();
         float lineHeight = font.getLineHeight();
         if (pearlTexture == null) {
            pearlTexture = GlTextureHandle.wrapMinecraftTexture(PEARL_TEXTURE_ID);
         }

         float iconSize = 16.0F;
         float spacing = 3.0F;
         float dividerThickness = 0.5F;
         float paddingX = 4.0F;
         float paddingY = 3.0F;
         float cornerRadius = 5.0F;
         Color dividerColor = new Color(255, 255, 255, 50);

         for (PearlLandingMarker marker : this.landingMarkers.values()) {
            if (!(marker.alpha <= 0.01F)) {
               class_243 screenPos = Render2D.worldToScreen(marker.landingPos.method_1031(0.0, 0.6, 0.0));
               if (!(screenPos.field_1350 < 0.0) && !(screenPos.field_1350 >= 1.0)) {
                  String timeText = String.format("%.1fs", marker.flightSeconds);
                  float scale = this.tagScale.getValue();
                  float textWidth = font.getTextWidth(timeText);
                  float contentWidth = Math.max(iconSize, textWidth);
                  float contentHeight = iconSize + spacing + dividerThickness + spacing + lineHeight;
                  float panelWidth = contentWidth + 2.0F * paddingX;
                  float panelHeight = contentHeight + 2.0F * paddingY;
                  float centerX = (float)screenPos.field_1352 / scale;
                  float centerY = (float)screenPos.field_1351 / scale;
                  Matrix4f matrix = new Matrix4f().scale(scale, scale, scale);
                  float panelX = centerX - panelWidth / 2.0F;
                  float panelY = centerY - panelHeight / 2.0F;
                  float alpha = marker.alpha;
                  Color fadedBackground;
                  if (backgroundColor == null) {
                     fadedBackground = null;
                  } else {
                     fadedBackground = scaleAlpha(backgroundColor, alpha);
                  }

                  Color fadedDivider = scaleAlpha(dividerColor, alpha);
                  Color textColor = new Color(255, 255, 255, (int)(255.0F * alpha));
                  if (showBackground) {
                     if (alpha > 0.3F) {
                        BlurredRoundedRectShader.drawBlurredRect(
                           event.renderer, event.context, matrix, panelX, panelY, panelWidth, panelHeight, 5, cornerRadius
                        );
                     }

                     RoundedRectShader.drawRoundedRect(
                        event.renderer, event.context, matrix, panelX, panelY, panelWidth, panelHeight, fadedBackground, cornerRadius
                     );
                  }

                  float iconX = centerX - iconSize / 2.0F;
                  float iconY = panelY + paddingY;
                  Render2D.drawTexture(iconX, iconY, iconSize, iconSize, matrix, pearlTexture, textColor);
                  float dividerLeft = panelX + paddingX;
                  float dividerRight = panelX + panelWidth - paddingX;
                  float dividerY = iconY + iconSize + spacing;
                  ShapeRenderer.drawRect(matrix, dividerLeft, dividerY, dividerRight, dividerY + dividerThickness, fadedDivider);
                  font.drawText(matrix, timeText, centerX - textWidth / 2.0F, dividerY + dividerThickness + spacing, textColor);
               }
            }
         }
      }
   }

   private static Color scaleAlpha(Color color, float factor) {
      int alpha = Math.max(0, Math.min(255, (int)(color.getAlpha() * factor)));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   private ArrayList simulatePearlPath(class_1684 pearl) {
      ArrayList points = new ArrayList();
      PearlTrajectorySimulatedPearl simulated = new PearlTrajectorySimulatedPearl(mc.field_1687, mc.field_1724, class_1802.field_8634.method_7854());
      simulated.method_5814(pearl.method_23317(), pearl.method_23318(), pearl.method_23321());
      simulated.method_18799(pearl.method_18798());
      int steps = 0;

      while (!simulated.landed && steps++ < 400) {
         points.add(new class_243(simulated.method_23317(), simulated.method_23318(), simulated.method_23321()));
         simulated.method_5773();
      }

      if (simulated.landed) {
         points.add(new class_243(simulated.method_23317(), simulated.method_23318(), simulated.method_23321()));
      }

      return points;
   }

   private boolean canRenderOverlay() {
      return mc.field_1755 == null || mc.field_1755 instanceof class_408;
   }
}
