package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.BoundingBoxEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_239.class_240;

public class Hitboxes extends Module implements RotationProvider {
   private BoolSetting playerOnly;
   private FloatSetting expand;
   private BoolSetting renderHitboxes;
   private FloatSetting distance;
   private EnumSetting antiCheat;
   private BoolSetting ignoreWalls;
   private BoolSetting skipShielding;
   private boolean hitPending = false;
   private boolean sendingAttack = false;

   public Hitboxes() {
      Bootstrap.pre(this);
      this.ignoreWalls.visibleWhen(ignored -> this.antiCheat.getValue().equals("Grim/Vulcan"));
      this.skipShielding.visibleWhen(ignored -> this.antiCheat.getValue().equals("Grim/Vulcan"));
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderHitboxes.getValue()) {
         class_1657 closestEnemy = TargetSelector.getClosestEnemy();
         float maxDistance = this.distance.getValue();
         boolean grimVulcanMode = this.antiCheat.getValue().equals("Grim/Vulcan");
         double expansion = grimVulcanMode ? this.expand.getValue().floatValue() / 5.0 : 0.0;

         for (class_1657 player : mc.field_1687.method_18456()) {
            float playerDistance = mc.field_1724.method_5739(player);
            if (!(playerDistance > maxDistance) && Prestige.botFilter.isValidTarget(player)) {
               class_238 box = grimVulcanMode ? player.method_5829().method_1014(expansion) : player.method_5829();
               ShapeRenderer.drawBoxOutline(
                  event.context,
                  event.renderer,
                  (float)box.field_1323,
                  (float)box.field_1322,
                  (float)box.field_1321,
                  (float)box.field_1320,
                  (float)box.field_1325,
                  (float)box.field_1324,
                  playerDistance <= 3.0F && grimVulcanMode && closestEnemy == player ? Color.GREEN : Color.RED
               );
            }
         }
      }
   }

   @Subscribe
   public void onBoundingBox(BoundingBoxEvent event) {
      if (this.antiCheat.getValue().equals("None")
         && !event.getEntity().equals(mc.field_1724)
         && (!this.playerOnly.getValue() || event.getEntity() instanceof class_1657)
         && (!(event.getEntity() instanceof class_1657) || Prestige.botFilter.isValidTarget((class_1657)event.getEntity()))
         && !(mc.field_1724.method_5739(event.getEntity()) > this.distance.getValue())) {
         event.setBox(event.getBox().method_1014(this.expand.getValue().floatValue() / 5.0));
         event.cancel();
      }
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (event.getPhase() == EventPhase.PRE && this.antiCheat.getValue().equals("Grim/Vulcan")) {
         if (this.sendingAttack) {
            event.setSkipPost(true);
         } else {
            class_239 crosshairHit = mc.field_1765;
            if (crosshairHit != null && crosshairHit.method_17783() == class_240.field_1333) {
               class_1657 enemy = TargetSelector.getClosestEnemy();
               if (enemy != null
                  && !(mc.field_1724.method_5739(enemy) > 3.0F)
                  && (this.ignoreWalls.getValue() || mc.field_1724.method_6057(enemy))
                  && (!this.skipShielding.getValue() || !this.isRaisingShield(enemy))
                  && !enemy.method_5829()
                     .method_1014(this.expand.getValue().floatValue() / 5.0)
                     .method_992(mc.field_1724.method_33571(), crosshairHit.method_17784())
                     .isEmpty()) {
                  this.hitPending = true;
                  event.cancel();
               }
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.antiCheat.getValue().equals("Grim/Vulcan")) {
         return null;
      } else if (!this.hitPending) {
         return null;
      } else {
         class_239 crosshairHit = mc.field_1765;
         if (crosshairHit != null && crosshairHit.method_17783() == class_240.field_1333) {
            class_1657 enemy = TargetSelector.getClosestEnemy();
            if (enemy != null && !(mc.field_1724.method_5739(enemy) > 3.0F) && (this.ignoreWalls.getValue() || mc.field_1724.method_6057(enemy))) {
               if (this.skipShielding.getValue() && this.isRaisingShield(enemy)) {
                  this.hitPending = false;
                  return null;
               } else {
                  class_238 expandedBox = enemy.method_5829().method_1014(this.expand.getValue().floatValue() / 5.0);
                  class_243 missPos = crosshairHit.method_17784();
                  class_243 aimPoint = new class_243(
                     class_3532.method_15350(missPos.field_1352, expandedBox.field_1323, expandedBox.field_1320),
                     class_3532.method_15350(missPos.field_1351, expandedBox.field_1322, expandedBox.field_1325),
                     class_3532.method_15350(missPos.field_1350, expandedBox.field_1321, expandedBox.field_1324)
                  );
                  Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
                  rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
                  if (rotation.isClamped()) {
                     return rotation;
                  } else {
                     this.hitPending = false;
                     this.sendingAttack = true;
                     PlayerInteractions.attackEntity(enemy);
                     this.sendingAttack = false;
                     return rotation;
                  }
               }
            } else {
               this.hitPending = false;
               return null;
            }
         } else {
            this.hitPending = false;
            return null;
         }
      }
   }

   private boolean isRaisingShield(class_1657 player) {
      return player != null && player.method_6115() && player.method_6030().method_31574(class_1802.field_8255);
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
   }
}
