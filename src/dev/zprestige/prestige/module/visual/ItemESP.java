package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.FrustumSetupEvent;
import dev.zprestige.prestige.event.Render2DEvent;
import dev.zprestige.prestige.inventory.ItemEspLabel;
import dev.zprestige.prestige.render.BlurredRoundedRectShader;
import dev.zprestige.prestige.render.MsdfFont;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.RoundedRectShader;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_408;
import net.minecraft.class_4604;
import org.joml.Matrix4f;

public class ItemESP extends Module {
   private FloatSetting scale;
   private IntSetting limit;
   private FloatSetting maxDistance;
   private BoolSetting background;
   private ColorSetting backgroundColor;
   private class_4604 frustum;
   private Map labels = new LinkedHashMap();
   private static final String COUNT_SEPARATOR = " x";

   public ItemESP() {
      Bootstrap.pre(this);
      this.backgroundColor.visibleWhen(ignored -> this.background.getValue());
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         float maxDistanceSq = this.maxDistance.getValue() * this.maxDistance.getValue();
         ArrayList entries = new ArrayList();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1542 itemEntity && !(itemEntity.method_5858(mc.field_1724) > maxDistanceSq)) {
               class_1799 stack = itemEntity.method_6983();
               if (stack != null && !stack.method_7960()) {
                  ItemEspLabel espLabel = new ItemEspLabel();
                  espLabel.stack = stack;
                  String itemName = stack.method_7964().getString();
                  espLabel.label = stack.method_7947() > 1 ? itemName + " x" + stack.method_7947() : itemName;
                  entries.add(Map.entry(itemEntity, espLabel));
               }
            }
         }

         entries.sort(
            (first, second) -> Float.compare(
               mc.field_1724.method_5739((class_1297)((Entry)second).getKey()), mc.field_1724.method_5739((class_1297)((Entry)first).getKey())
            )
         );
         this.labels = new LinkedHashMap();

         for (Entry entry : entries) {
            this.labels.put((class_1542)entry.getKey(), (ItemEspLabel)entry.getValue());
         }
      } else {
         this.labels = new LinkedHashMap();
      }
   }

   @Override
   public void onDisable() {
      this.labels = new LinkedHashMap();
   }

   @Subscribe
   public void onRender2D(Render2DEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null && this.canRenderOverlay()) {
         float contentHeight = 10.0F;
         int maxLabels = this.limit.getValue();
         boolean showBackground = this.background.getValue();
         Color panelColor = showBackground ? this.backgroundColor.getValue() : null;
         MsdfFont font = Prestige.fontManager.getDefaultFont();
         float lineHeight = font.getLineHeight();
         int drawnCount = 0;

         for (Entry entry : this.labels.entrySet()) {
            if (drawnCount >= maxLabels) {
               break;
            }

            class_1542 itemEntity = (class_1542)entry.getKey();
            ItemEspLabel espLabel = (ItemEspLabel)entry.getValue();
            if (!itemEntity.method_31481() && (this.frustum == null || this.frustum.method_23093(itemEntity.method_5829()))) {
               float distance = mc.field_1724.method_5739(itemEntity);
               class_243 screenPos = Render2D.worldToScreen(
                  Render2D.getInterpolatedPos(itemEntity).method_1031(0.0, itemEntity.method_17682() + 0.4 * (1.0F + distance / 12.0F), 0.0)
               );
               if (!(screenPos.field_1350 < 0.0) && !(screenPos.field_1350 >= 1.0)) {
                  drawnCount++;
                  float labelScale = this.scale.getValue() - distance / 500.0F;
                  if (labelScale < 0.15F) {
                     labelScale = 0.15F;
                  }

                  float textWidth = font.getTextWidth(espLabel.label);
                  float paddingX = 5.0F;
                  float paddingY = 2.0F;
                  float cornerRadius = 4.0F;
                  float centerX = (float)screenPos.field_1352 / labelScale;
                  float centerY = (float)screenPos.field_1351 / labelScale;
                  Matrix4f matrix = new Matrix4f().scale(labelScale, labelScale, labelScale);
                  float panelWidth = textWidth + 2.0F * paddingX;
                  float panelHeight = contentHeight + 2.0F * paddingY;
                  float panelX = centerX - panelWidth / 2.0F;
                  float panelY = centerY - paddingY;
                  if (showBackground) {
                     BlurredRoundedRectShader.drawBlurredRect(event.renderer, event.context, matrix, panelX, panelY, panelWidth, panelHeight, 5, cornerRadius);
                     RoundedRectShader.drawRoundedRect(event.renderer, event.context, matrix, panelX, panelY, panelWidth, panelHeight, panelColor, cornerRadius);
                  }

                  float textX = centerX - textWidth / 2.0F;
                  float textY = centerY + (contentHeight - lineHeight) / 2.0F;
                  font.drawText(matrix, espLabel.label, textX, textY, Color.WHITE);
               }
            }
         }
      }
   }

   @Subscribe
   public void onFrustumSetup(FrustumSetupEvent event) {
      this.frustum = event.getFrustum();
   }

   private boolean canRenderOverlay() {
      return mc.field_1755 == null || mc.field_1755 instanceof class_408;
   }
}
