package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.render.EntityTypeSet;
import dev.zprestige.prestige.render.EspShaderManager;
import dev.zprestige.prestige.render.PostShader;
import dev.zprestige.prestige.render.RenderEvents;
import dev.zprestige.prestige.type.ShaderMode;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.class_1299;

public class ESP extends Module {
   private EnumSetting mode;
   private MultiSetting targets;
   private BoolSetting menuColor;
   private ColorSetting color;
   private IntSetting quality;
   private IntSetting radius;
   private BoolSetting fill;
   private FloatSetting opacity;
   private FloatSetting rimWidth;
   private FloatSetting lineWidth;
   private FloatSetting haloOpacity;
   private FloatSetting coreBoost;
   private BoolSetting invisible;
   private boolean[] lastSelectedTargets;
   private String lastMode;
   private boolean callbackRegistered = false;
   private Consumer uniformOverride;
   public static final ThreadLocal CURRENT_RENDER_LAYER = new ThreadLocal();

   public ESP() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      boolean[] selected = this.targets.getSelected();
      if (this.lastSelectedTargets == null || !Arrays.equals(selected, this.lastSelectedTargets)) {
         this.updateTargetTypes();
         this.lastSelectedTargets = Arrays.copyOf(selected, selected.length);
      }

      String currentMode = this.mode.getValue();
      if (!currentMode.equals(this.lastMode)) {
         EspShaderManager.setShaderMode(toShaderMode(currentMode));
         this.lastMode = currentMode;
      }

      EspShaderManager.renderInvisible = this.invisible.getValue();
   }

   @Override
   public void onEnable() {
      EspShaderManager.setShaderMode(toShaderMode(this.mode.getValue()));
      this.lastMode = this.mode.getValue();
      if (!this.callbackRegistered) {
         RenderEvents.AFTER_HUD_RENDER.register((buffers, context) -> {
            if (this.isEnabled()) {
               PostShader activeShader = EspShaderManager.getActiveShader();
               if (activeShader != null) {
                  activeShader.setUniformOverride(this.uniformOverride);
               }
            }
         });
         this.callbackRegistered = true;
      }

      EspShaderManager.enabled = true;
      EspShaderManager.renderInvisible = this.invisible.getValue();
   }

   @Override
   public void onDisable() {
      EspShaderManager.enabled = false;
      EspShaderManager.renderInvisible = false;
      PostShader shader = EspShaderManager.getActiveShader();
      if (shader != null) {
         shader.setUniformOverride(null);
      }
   }

   private static ShaderMode toShaderMode(String modeName) {
      return switch (modeName) {
         case "Chams" -> ShaderMode.CHAMS;
         case "Aura" -> ShaderMode.AURA;
         default -> ShaderMode.NORMAL;
      };
   }

   private void updateTargetTypes() {
      EntityTypeSet types = new EntityTypeSet(new class_1299[0]);
      if (this.targets.isSelected("Players")) {
         types.add(class_1299.field_6097);
      }

      if (this.targets.isSelected("Crystals")) {
         types.add(class_1299.field_6110);
      }

      if (this.targets.isSelected("Items")) {
         types.add(class_1299.field_6052);
      }

      if (this.targets.isSelected("Monsters")) {
         types.add(class_1299.field_6051);
         types.add(class_1299.field_6137);
         types.add(class_1299.field_6046);
         types.add(class_1299.field_6079);
         types.add(class_1299.field_6084);
         types.add(class_1299.field_6054);
         types.add(class_1299.field_6071);
         types.add(class_1299.field_6123);
         types.add(class_1299.field_6098);
         types.add(class_1299.field_6145);
         types.add(class_1299.field_6069);
         types.add(class_1299.field_6125);
         types.add(class_1299.field_6078);
         types.add(class_1299.field_6059);
         types.add(class_1299.field_6117);
         types.add(class_1299.field_6090);
         types.add(class_1299.field_6105);
         types.add(class_1299.field_6134);
      }

      if (this.targets.isSelected("Ambient")) {
         types.add(class_1299.field_6108);
      }

      if (this.targets.isSelected("Friendly")) {
         types.add(class_1299.field_6085);
         types.add(class_1299.field_6115);
         types.add(class_1299.field_6093);
         types.add(class_1299.field_6132);
         types.add(class_1299.field_6140);
         types.add(class_1299.field_6081);
         types.add(class_1299.field_6077);
         types.add(class_1299.field_6147);
         types.add(class_1299.field_6047);
         types.add(class_1299.field_6143);
         types.add(class_1299.field_30052);
         types.add(class_1299.field_6146);
         types.add(class_1299.field_38384);
         types.add(class_1299.field_42622);
         types.add(class_1299.field_47754);
      }

      if (this.targets.isSelected("Aquatic")) {
         types.add(class_1299.field_6118);
         types.add(class_1299.field_6086);
         types.add(class_1299.field_6087);
         types.add(class_1299.field_6070);
         types.add(class_1299.field_6073);
         types.add(class_1299.field_6062);
         types.add(class_1299.field_6111);
         types.add(class_1299.field_6114);
         types.add(class_1299.field_28402);
         types.add(class_1299.field_28315);
         types.add(class_1299.field_6113);
         types.add(class_1299.field_37420);
      }

      if (this.targets.isSelected("Nether")) {
         types.add(class_1299.field_6099);
         types.add(class_1299.field_6107);
         types.add(class_1299.field_6102);
         types.add(class_1299.field_22281);
         types.add(class_1299.field_25751);
         types.add(class_1299.field_21973);
         types.add(class_1299.field_23696);
         types.add(class_1299.field_23214);
         types.add(class_1299.field_6076);
      }

      if (this.targets.isSelected("End")) {
         types.add(class_1299.field_6091);
         types.add(class_1299.field_6128);
         types.add(class_1299.field_6109);
      }

      if (this.targets.isSelected("Bosses")) {
         types.add(class_1299.field_6119);
         types.add(class_1299.field_6116);
         types.add(class_1299.field_38095);
      }

      if (this.targets.isSelected("Tameable")) {
         types.add(class_1299.field_6055);
         types.add(class_1299.field_16281);
         types.add(class_1299.field_6104);
         types.add(class_1299.field_6139);
         types.add(class_1299.field_6067);
         types.add(class_1299.field_6057);
         types.add(class_1299.field_6074);
         types.add(class_1299.field_17943);
         types.add(class_1299.field_20346);
         types.add(class_1299.field_6042);
         types.add(class_1299.field_37419);
         types.add(class_1299.field_40116);
      }

      if (this.targets.isSelected("Projectiles")) {
         types.add(class_1299.field_6122);
         types.add(class_1299.field_6135);
         types.add(class_1299.field_6127);
         types.add(class_1299.field_6066);
         types.add(class_1299.field_6049);
         types.add(class_1299.field_6129);
         types.add(class_1299.field_6130);
         types.add(class_1299.field_6068);
         types.add(class_1299.field_6144);
         types.add(class_1299.field_6082);
         types.add(class_1299.field_6064);
      }

      if (this.targets.isSelected("Vehicles")) {
         types.add(class_1299.field_6096);
         types.add(class_1299.field_6126);
         types.add(class_1299.field_6080);
         types.add(class_1299.field_6053);
         types.add(class_1299.field_6058);
         types.add(class_1299.field_6142);
      }

      if (this.targets.isSelected("Decorations")) {
         types.add(class_1299.field_6043);
         types.add(class_1299.field_28401);
         types.add(class_1299.field_6131);
         types.add(class_1299.field_6120);
      }

      EspShaderManager.modelMatchCache.clear();
      EspShaderManager.targetTypes = types;
   }
}
