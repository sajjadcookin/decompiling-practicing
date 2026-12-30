package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.data.CameraMatrices;
import dev.zprestige.prestige.data.StorageBlockMarker;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.render.DrawPipeline;
import dev.zprestige.prestige.render.MappedMeshBuilder;
import dev.zprestige.prestige.render.RenderCore;
import dev.zprestige.prestige.render.RenderEvents;
import dev.zprestige.prestige.render.StorageOutlineRenderer;
import dev.zprestige.prestige.type.GlPrimitive;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.ClientChunkManagerAccessor;
import dev.zprestige.prestige.world.ClientChunkMapAccessor;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2589;
import net.minecraft.class_2595;
import net.minecraft.class_2601;
import net.minecraft.class_2608;
import net.minecraft.class_2609;
import net.minecraft.class_2611;
import net.minecraft.class_2614;
import net.minecraft.class_2627;
import net.minecraft.class_2646;
import net.minecraft.class_2818;
import net.minecraft.class_3719;
import net.minecraft.class_408;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class StorageESP extends Module {
   private MultiSetting targets;
   private BoolSetting fill;
   private ColorSetting chestsColor;
   private ColorSetting trappedChestsColor;
   private ColorSetting enderChestsColor;
   private ColorSetting shulkersColor;
   private ColorSetting barrelsColor;
   private ColorSetting hoppersColor;
   private ColorSetting dispensersColor;
   private ColorSetting droppersColor;
   private ColorSetting furnacesColor;
   private ColorSetting brewingStandsColor;
   private static StorageOutlineRenderer outlineRenderer;
   private boolean callbackRegistered = false;
   private List markers = new ArrayList();

   public StorageESP() {
      Bootstrap.pre(this);
      this.hoppersColor.visibleWhen(ignored -> this.targets.isSelected("Hoppers"));
      this.chestsColor.visibleWhen(ignored -> this.targets.isSelected("Chests"));
      this.barrelsColor.visibleWhen(ignored -> this.targets.isSelected("Barrels"));
      this.brewingStandsColor.visibleWhen(ignored -> this.targets.isSelected("Brewing Stands"));
      this.droppersColor.visibleWhen(ignored -> this.targets.isSelected("Droppers"));
      this.dispensersColor.visibleWhen(ignored -> this.targets.isSelected("Dispensers"));
      this.furnacesColor.visibleWhen(ignored -> this.targets.isSelected("Furnaces"));
      this.shulkersColor.visibleWhen(ignored -> this.targets.isSelected("Shulker Boxes"));
      this.trappedChestsColor.visibleWhen(ignored -> this.targets.isSelected("Trapped Chests"));
      this.enderChestsColor.visibleWhen(ignored -> this.targets.isSelected("Ender Chests"));
   }

   @Override
   public void onDisable() {
      this.markers.clear();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         this.markers.clear();
         AtomicReferenceArray loadedChunks = new ClientChunkMapAccessor(new ClientChunkManagerAccessor(mc.field_1687.method_2935()).getChunkMap()).getChunks();

         for (int chunkIndex = 0; chunkIndex < loadedChunks.length(); chunkIndex++) {
            class_2818 chunk = (class_2818)loadedChunks.get(chunkIndex);
            if (chunk != null) {
               for (Entry entry : chunk.method_12214().entrySet()) {
                  class_2586 blockEntity = (class_2586)entry.getValue();
                  if (blockEntity != null) {
                     Color color = this.getStorageColor(blockEntity);
                     if (color != null) {
                        class_2338 pos = (class_2338)entry.getKey();
                        if (pos != null) {
                           int rgb = color.getRGB();
                           int abgrColor = 0xFF000000 | (rgb & 0xFF) << 16 | (rgb >> 8 & 0xFF) << 8 | rgb >> 16 & 0xFF;
                           this.markers.add(new StorageBlockMarker(pos.method_10263(), pos.method_10264(), pos.method_10260(), abgrColor));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (!this.callbackRegistered) {
         RenderEvents.AFTER_HUD_RENDER.register((buffers, context) -> {
            if (this.isEnabled() && this.canRenderOverlay()) {
               getOutlineRenderer().renderOutline(2, 15.0F, this.fill.getValue() ? 0.3F : 0.0F);
            }
         });
         this.callbackRegistered = true;
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null && this.canRenderOverlay()) {
         DrawPipeline maskPipeline = getOutlineRenderer().getMaskDrawMode();
         MappedMeshBuilder meshBuilder = event.renderer.getBuffer(maskPipeline);
         Matrix4f matrix = new Matrix4f();
         boolean anyDrawn = false;
         meshBuilder.beginShape();

         for (StorageBlockMarker marker : this.markers) {
            int abgrColor = marker.abgrColor();
            CameraMatrices camera = event.context;
            double worldX = marker.x();
            double worldY = marker.y();
            double worldZ = marker.z();
            Vector3d minCorner = RenderCore.toCameraRelative(camera, worldX, worldY, worldZ);
            camera = event.context;
            worldX = marker.x() + 1.0F;
            worldY = marker.y() + 1.0F;
            worldZ = marker.z() + 1.0F;
            Vector3d maxCorner = RenderCore.toCameraRelative(camera, worldX, worldY, worldZ);
            float minX = (float)minCorner.x;
            float minY = (float)minCorner.y;
            float minZ = (float)minCorner.z;
            float maxX = (float)maxCorner.x;
            float maxY = (float)maxCorner.y;
            float maxZ = (float)maxCorner.z;
            meshBuilder.appendTransformedPosition(matrix, minX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, minY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, minX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, minZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, maxY, maxZ)
               .appendInt(abgrColor)
               .appendTransformedPosition(matrix, maxX, minY, maxZ)
               .appendInt(abgrColor);
            anyDrawn = true;
         }

         if (anyDrawn) {
            ((MappedMeshBuilder)meshBuilder.generateIndices(GlPrimitive.QUADS)).clearBaseVertex();
         } else {
            meshBuilder.clearBaseVertex();
         }
      }
   }

   private boolean canRenderOverlay() {
      return mc.field_1755 == null || mc.field_1755 instanceof class_408;
   }

   private Color getStorageColor(class_2586 blockEntity) {
      if (blockEntity instanceof class_2646) {
         return this.targets.isSelected("Trapped Chests") ? this.trappedChestsColor.getValue() : null;
      } else if (blockEntity instanceof class_2595) {
         return this.targets.isSelected("Chests") ? this.chestsColor.getValue() : null;
      } else if (blockEntity instanceof class_2611) {
         return this.targets.isSelected("Ender Chests") ? this.enderChestsColor.getValue() : null;
      } else if (blockEntity instanceof class_2627) {
         return this.targets.isSelected("Shulker Boxes") ? this.shulkersColor.getValue() : null;
      } else if (blockEntity instanceof class_3719) {
         return this.targets.isSelected("Barrels") ? this.barrelsColor.getValue() : null;
      } else if (blockEntity instanceof class_2614) {
         return this.targets.isSelected("Hoppers") ? this.hoppersColor.getValue() : null;
      } else if (blockEntity instanceof class_2608) {
         return this.targets.isSelected("Droppers") ? this.droppersColor.getValue() : null;
      } else if (blockEntity instanceof class_2601) {
         return this.targets.isSelected("Dispensers") ? this.dispensersColor.getValue() : null;
      } else if (blockEntity instanceof class_2609) {
         return this.targets.isSelected("Furnaces") ? this.furnacesColor.getValue() : null;
      } else if (blockEntity instanceof class_2589) {
         return this.targets.isSelected("Brewing Stands") ? this.brewingStandsColor.getValue() : null;
      } else {
         return null;
      }
   }

   private static synchronized StorageOutlineRenderer getOutlineRenderer() {
      if (outlineRenderer == null) {
         outlineRenderer = new StorageOutlineRenderer();
      }

      return outlineRenderer;
   }
}
