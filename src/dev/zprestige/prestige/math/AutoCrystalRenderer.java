package dev.zprestige.prestige.math;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.module.combat.AutoCrystal;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.ShapeRenderer;
import java.awt.Color;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239.class_240;

public class AutoCrystalRenderer {
   private AutoCrystal module;
   private class_2338 targetPos;
   private class_238 renderBox;
   private float alpha = 0.0F;
   public long frameDelta = 0L;
   public long lastFrameTime;

   public AutoCrystalRenderer(AutoCrystal autoCrystal) {
      this.module = autoCrystal;
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.module.render.getValue()) {
         this.frameDelta = System.currentTimeMillis() - this.lastFrameTime;
         this.lastFrameTime = System.currentTimeMillis();
         float step = (float)this.frameDelta * 0.005F;
         if (!(step > 1.0F) && this.targetPos != null) {
            if (this.module.isEnabled()
               && MinecraftAccess.mc.field_1724.method_6047().method_31574(class_1802.field_8301)
               && MinecraftAccess.mc.field_1765 != null
               && MinecraftAccess.mc.field_1765.method_17783() == class_240.field_1332) {
               this.alpha = UiMath.approach(this.alpha, this.module.color.getValue().getAlpha() / 255.0F, step);
            } else {
               this.alpha = UiMath.approach(this.alpha, 0.0F, step);
            }

            if (this.alpha <= 0.01F) {
               this.targetPos = null;
               return;
            }

            if (this.renderBox == null) {
               this.renderBox = new class_238(this.targetPos);
            }

            this.renderBox = this.renderBox
               .method_989(
                  (this.targetPos.method_10263() - this.renderBox.field_1323) * 0.05F,
                  (this.targetPos.method_10264() - this.renderBox.field_1322) * 0.05F,
                  (this.targetPos.method_10260() - this.renderBox.field_1321) * 0.05F
               );
            Color fillColor = new Color(
               this.module.color.getValue().getRed(),
               this.module.color.getValue().getGreen(),
               this.module.color.getValue().getBlue(),
               (int)(this.alpha / 4.0F * 255.0F)
            );
            Color outlineColor = new Color(
               this.module.color.getValue().getRed(),
               this.module.color.getValue().getGreen(),
               this.module.color.getValue().getBlue(),
               (int)(this.alpha * 255.0F)
            );
            ShapeRenderer.drawFilledBox(
               event.context,
               event.renderer,
               (float)this.renderBox.field_1323,
               (float)this.renderBox.field_1322,
               (float)this.renderBox.field_1321,
               (float)this.renderBox.field_1320,
               (float)this.renderBox.field_1325,
               (float)this.renderBox.field_1324,
               fillColor
            );
            ShapeRenderer.drawBoxOutline(
               event.context,
               event.renderer,
               (float)this.renderBox.field_1323,
               (float)this.renderBox.field_1322,
               (float)this.renderBox.field_1321,
               (float)this.renderBox.field_1320,
               (float)this.renderBox.field_1325,
               (float)this.renderBox.field_1324,
               outlineColor
            );
         }
      }
   }

   public void setTargetPos(class_2338 pos) {
      this.targetPos = pos;
   }

   public class_2338 getTargetPos() {
      return this.targetPos;
   }

   public void reset() {
      this.targetPos = null;
      this.renderBox = null;
      this.alpha = 0.0F;
      this.frameDelta = 0L;
      this.lastFrameTime = System.currentTimeMillis();
   }
}
