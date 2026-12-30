package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.math.UiMath;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.awt.Color;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public class MacePrediction extends Module {
   private EnumSetting mode;
   private BoolSetting predictAirPath;
   private IntSetting maxAirPredTicks;
   private ColorSetting airPathColor;
   private ColorSetting airLandingColor;
   private BoolSetting predictGroundPath;
   private IntSetting groundPredTicks;
   private ColorSetting groundPathColor;
   private BoolSetting rangeCircles;
   private ColorSetting circleInner;
   private ColorSetting circleOuter;
   private FloatSetting circleAlpha;

   public MacePrediction() {
      Bootstrap.pre(this);
      this.groundPathColor.visibleWhen(ignoredGroundPathColor -> this.predictGroundPath.getValue());
      this.circleInner.visibleWhen(ignoredCircleInner -> this.rangeCircles.getValue());
      this.airLandingColor.visibleWhen(ignoredAirLandingColor -> this.predictAirPath.getValue());
      this.maxAirPredTicks.visibleWhen(ignoredMaxAirPredTicks -> this.predictAirPath.getValue());
      this.circleAlpha.visibleWhen(ignoredCircleAlpha -> this.rangeCircles.getValue());
      this.airPathColor.visibleWhen(ignoredAirPathColor -> this.predictAirPath.getValue());
      this.circleOuter.visibleWhen(ignoredCircleOuter -> this.rangeCircles.getValue());
      this.groundPredTicks.visibleWhen(ignoredGroundPredTicks -> this.predictGroundPath.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      class_1657 target = TargetSelector.getClosestEnemy();
      if (target != null) {
         if (PositionUtil.getHeightAboveGround(target) < 0.3F) {
            if (!this.predictGroundPath.getValue()) {
               return;
            }

            class_243 groundPos = PositionUtil.getEntityPos(target);
            if (this.rangeCircles.getValue()) {
               ShapeRenderer.drawDisc(
                  event.context,
                  event.renderer,
                  (float)groundPos.field_1352,
                  (float)groundPos.field_1351,
                  (float)groundPos.field_1350,
                  3.0F,
                  UiMath.withAlpha(this.circleInner.getValue(), 0.8F),
                  UiMath.withAlpha(this.circleOuter.getValue(), 0.2F * (this.circleAlpha.getValue() / 255.0F))
               );
            }

            this.drawGroundPrediction(target, event);
         } else {
            if (!this.predictAirPath.getValue()) {
               return;
            }

            class_243 landingPos = this.traceAirPath(target, event);
            if (landingPos != null && this.rangeCircles.getValue()) {
               ShapeRenderer.drawDisc(
                  event.context,
                  event.renderer,
                  (float)landingPos.field_1352,
                  (float)landingPos.field_1351,
                  (float)landingPos.field_1350,
                  3.0F,
                  UiMath.withAlpha(this.circleInner.getValue(), 0.8F),
                  UiMath.withAlpha(this.circleOuter.getValue(), 0.2F * (this.circleAlpha.getValue() / 255.0F))
               );
            }
         }
      }
   }

   private class_243 traceAirPath(class_1297 entity, Render3DEvent event) {
      class_243 pos = PositionUtil.getEntityPos(entity);
      class_243 velocity = entity.method_18798();
      class_243 previousPos = pos;
      class_243 lastMarkerPos = null;

      for (int tick = 0; tick < this.maxAirPredTicks.getValue(); tick++) {
         previousPos = pos;
         pos = pos.method_1019(velocity);
         class_2338 belowPos = new class_2338((int)Math.floor(pos.field_1352), (int)Math.floor(pos.field_1351 - 0.1), (int)Math.floor(pos.field_1350));
         if (!entity.method_73183().method_8320(belowPos).method_26215() || pos.field_1351 <= entity.method_73183().method_31607()) {
            this.drawMarker(previousPos, this.airLandingColor.getValue(), event);
            return new class_243(previousPos.field_1352, belowPos.method_10264() + 1, previousPos.field_1350);
         }

         if (lastMarkerPos == null || lastMarkerPos.method_1025(pos) >= 0.1) {
            this.drawMarker(pos, this.airPathColor.getValue(), event);
            lastMarkerPos = pos;
         }

         velocity = velocity.method_1023(0.0, 0.08, 0.0);
         velocity = velocity.method_18805(0.98, 0.98, 0.98);
      }

      return previousPos;
   }

   private void drawGroundPrediction(class_1657 player, Render3DEvent event) {
      class_243 currentPos = PositionUtil.getEntityPos(player);
      class_243 lastPos = PositionUtil.getLastPos(player);
      this.traceGroundPath(
         player,
         currentPos,
         new class_243(currentPos.field_1352 - lastPos.field_1352, currentPos.field_1351, currentPos.field_1350 - lastPos.field_1350),
         event
      );
   }

   private void traceGroundPath(class_1657 player, class_243 startPos, class_243 startVelocity, Render3DEvent event) {
      class_243 pos = startPos;
      class_243 velocity = startVelocity;
      class_243 lastMarkerPos = null;

      for (int tick = 0; tick < this.groundPredTicks.getValue(); tick++) {
         pos = pos.method_1031(velocity.field_1352, 0.0, velocity.field_1350);
         class_2338 belowPos = new class_2338((int)Math.floor(pos.field_1352), (int)Math.floor(pos.field_1351 - 0.1), (int)Math.floor(pos.field_1350));
         if (player.method_73183() != null && player.method_73183().method_8320(belowPos).method_26215()) {
            break;
         }

         velocity = velocity.method_18805(0.999, 1.0, 0.999);
         if (Math.abs(velocity.field_1352) < 0.005 && Math.abs(velocity.field_1350) < 0.005) {
            break;
         }

         if (lastMarkerPos == null || lastMarkerPos.method_1025(pos) >= 0.1) {
            this.drawMarker(pos, this.groundPathColor.getValue(), event);
            lastMarkerPos = pos;
         }
      }
   }

   public void drawMarker(class_243 pos, Color color, Render3DEvent event) {
      String var4 = this.mode.getValue();
      switch (var4) {
         case "Box":
            ShapeRenderer.drawFilledBox(
               event.context,
               event.renderer,
               (float)pos.field_1352 - 0.25F,
               (float)pos.field_1351,
               (float)pos.field_1350 - 0.25F,
               (float)pos.field_1352 + 0.25F,
               (float)pos.field_1351 + 2.0F,
               (float)pos.field_1350 + 0.25F,
               color
            );
            break;
         case "Outline":
            ShapeRenderer.drawBoxOutline(
               event.context,
               event.renderer,
               (float)pos.field_1352 - 0.25F,
               (float)pos.field_1351,
               (float)pos.field_1350 - 0.25F,
               (float)pos.field_1352 + 0.25F,
               (float)pos.field_1351 + 2.0F,
               (float)pos.field_1350 + 0.25F,
               color
            );
            break;
         case "Both":
            ShapeRenderer.drawFilledBox(
               event.context,
               event.renderer,
               (float)pos.field_1352 - 0.25F,
               (float)pos.field_1351,
               (float)pos.field_1350 - 0.25F,
               (float)pos.field_1352 + 0.25F,
               (float)pos.field_1351 + 2.0F,
               (float)pos.field_1350 + 0.25F,
               UiMath.withAlpha(color, color.getAlpha() / 255.0F * 0.5F)
            );
            ShapeRenderer.drawBoxOutline(
               event.context,
               event.renderer,
               (float)pos.field_1352 - 0.25F,
               (float)pos.field_1351,
               (float)pos.field_1350 - 0.25F,
               (float)pos.field_1352 + 0.25F,
               (float)pos.field_1351 + 2.0F,
               (float)pos.field_1350 + 0.25F,
               color
            );
      }
   }
}
