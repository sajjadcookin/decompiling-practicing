package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.gui.ClickGuiScreen;
import dev.zprestige.prestige.ui.bridge.Bootstrap;

public class HudEditor extends Module {
   private static HudEditor instance;
   private FloatSetting hudScale;

   public HudEditor() {
      Bootstrap.pre(this);
      instance = this;
   }

   public static float getHudScalePercent() {
      HudEditor editor = instance;
      if (editor == null) {
         return 115.0F;
      } else {
         Float scale = editor.hudScale.getValue();
         return scale == null ? 115.0F : scale;
      }
   }

   @Override
   public void onEnable() {
      if (mc.field_1755 instanceof ClickGuiScreen) {
         Prestige.clickGuiScreen.method_25419();
      }

      mc.method_1507(Prestige.hudEditorScreen);
      this.toggle();
   }

   @Override
   public boolean isPersistent() {
      return false;
   }
}
