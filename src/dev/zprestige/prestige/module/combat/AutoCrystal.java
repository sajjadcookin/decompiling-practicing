package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.data.QueuedCrystalAttack;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.DeathLootDetector;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.math.AutoCrystalRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1589;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public class AutoCrystal extends Module {
   public static boolean active = false;
   private BoolSetting inAir;
   private BoolSetting damageTick;
   private BoolSetting pauseOnKill;
   private RangeSetting delay;
   private BoolSetting autoSwitch;
   private BoolSetting headBob;
   public BoolSetting render;
   public ColorSetting color;
   private BoolSetting alwaysBreakLast;
   private StopWatch delayTimer = new StopWatch();
   private class_2338 lastPlacePos = null;
   private ArrayDeque queuedAttacks = new ArrayDeque();
   private boolean wasSprinting;
   private float lastCrystalDamage = 0.0F;
   private AutoCrystalRenderer crystalRenderer = new AutoCrystalRenderer(this);
   private boolean pendingDisable = false;
   private int pendingDisableTicks = 0;

   public AutoCrystal() {
      Bootstrap.pre(this);
      this.color.visibleWhen(ignored -> this.render.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      active = true;
      this.pendingDisable = false;
      this.pendingDisableTicks = 0;
      this.crystalRenderer.reset();
      Prestige.eventBus.register(this.crystalRenderer);
   }

   @Override
   public void onDisable() {
      active = false;
      this.pendingDisable = false;
      this.queuedAttacks.clear();
      this.wasSprinting = false;
      Prestige.eventBus.unregister(this.crystalRenderer);
      this.crystalRenderer.reset();
      this.lastPlacePos = null;
   }

   @Override
   public void toggle() {
      if (this.isEnabled()) {
         if (!this.pendingDisable && this.alwaysBreakLast.getValue() && this.getCrosshairCrystal() != null) {
            this.pendingDisable = true;
            this.pendingDisableTicks = 0;
            return;
         }

         this.pendingDisable = false;
      }

      super.toggle();
   }

   private class_1297 getCrosshairCrystal() {
      if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
         class_1297 entity = ((class_3966)mc.field_1765).method_17782();
         if (!(entity instanceof class_1511) && !(entity instanceof class_1621) && !(entity instanceof class_1589)) {
            return null;
         } else {
            return !entity.method_5805() ? null : entity;
         }
      } else {
         return null;
      }
   }

   private void breakLastCrystal(SendMovementPacketsEvent event) {
      if (event.getPhase() != EventPhase.POST) {
         class_1297 crystal = this.getCrosshairCrystal();
         if (crystal == null || ++this.pendingDisableTicks > 20) {
            this.pendingDisable = false;
            super.toggle();
         } else if (mc.field_1755 == null && mc.method_1569() && !mc.field_1724.method_6115() && !Prestige.silentRotationManager.hasActedThisTick()) {
            event.cancel();
            this.attackCrystal(crystal, event.getYaw(), event.getPitch());
            this.lastPlacePos = null;
            this.crystalRenderer.setTargetPos(crystal.method_24515().method_10074());
         }
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.getKey() == 9998 && mc.field_1724.method_6047().method_7909().equals(class_1802.field_8301)) {
         event.cancel();
      }
   }

   private void attackCrystal(class_1297 crystal, float yaw, float pitch) {
      if (this.wasSprinting) {
         if (this.queuedAttacks.size() < 4 && this.queuedAttacks.stream().noneMatch(queuedAttack -> ((QueuedCrystalAttack)queuedAttack).entity() == crystal)) {
            this.queuedAttacks.add(new QueuedCrystalAttack(crystal, yaw, pitch));
         }
      } else {
         PlayerInteractions.attackEntity(crystal);
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!this.queuedAttacks.isEmpty() && !Prestige.silentRotationManager.hasActedThisTick()) {
         QueuedCrystalAttack attack = (QueuedCrystalAttack)this.queuedAttacks.poll();
         if (attack != null && attack.entity().method_5805()) {
            class_243 eyePos = mc.field_1724.method_33571();
            Optional hitPoint = attack.entity()
               .method_5829()
               .method_1014(0.1)
               .method_992(eyePos, eyePos.method_1019(class_243.method_1030(attack.pitch(), attack.yaw()).method_1021(3.0)));
            if (!hitPoint.isEmpty() && !(eyePos.method_1022((class_243)hitPoint.get()) > 2.9)) {
               PlayerInteractions.attackEntity(attack.entity());
            }
         }
      }
   }

   private static class_243 getClosestPoint(class_238 box, class_243 point) {
      class_243 clamped = new class_243(
         class_3532.method_15350(point.field_1352, box.field_1323, box.field_1320),
         class_3532.method_15350(point.field_1351, box.field_1322, box.field_1325),
         class_3532.method_15350(point.field_1350, box.field_1321, box.field_1324)
      );
      return clamped.equals(point) ? box.method_1005() : clamped;
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (event.getPhase() == EventPhase.POST) {
         this.wasSprinting = mc.field_1724 != null && mc.field_1724.method_5624();
      } else if (this.pendingDisable) {
         this.breakLastCrystal(event);
      } else if (mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && (mc.field_1724.method_24828() || this.inAir.getValue())
         && this.delayTimer.hasElapsed(this.delay.getValue())
         && !AutoHitCrystal.active
         && !AutoObbyCrystal.sequenceActive
         && event.getPhase() != EventPhase.POST) {
         if (Prestige.silentRotationManager.hasActedThisTick()) {
            return;
         }

         if (mc.field_1765 == null) {
            return;
         }

         event.cancel();
         if (!InventoryUtil.isHolding(class_1802.field_8301)) {
            if (this.autoSwitch.getValue()) {
               Integer crystalSlot = InventoryUtil.findHotbarSlot(class_1802.field_8301);
               if (crystalSlot == null) {
                  return;
               }

               InventoryUtil.selectSlot(crystalSlot);
               this.delayTimer.reset();
               return;
            }

            return;
         }

         if (!this.delayTimer.hasElapsedRandom(this.delay)) {
            return;
         }

         this.resetDelay();
         class_1657 enemy = TargetSelector.getClosestEnemy();
         if (this.passesDamageTick(enemy)) {
            if (mc.field_1765.method_17783() == class_240.field_1331) {
               class_3966 entityHit = (class_3966)mc.field_1765;
               if (entityHit.method_17782() instanceof class_1511
                  || entityHit.method_17782() instanceof class_1621
                  || entityHit.method_17782() instanceof class_1589) {
                  if (this.pauseOnKill.getValue() && DeathLootDetector.isLootNearby(entityHit.method_17782().method_24515())) {
                     return;
                  }

                  this.attackCrystal(entityHit.method_17782(), event.getYaw(), event.getPitch());
                  if (enemy != null) {
                     this.lastCrystalDamage = (float)Prestige.damageCalculator.getCrystalDamage(enemy, PositionUtil.getEntityPos(entityHit.method_17782()));
                  }

                  this.lastPlacePos = null;
                  this.crystalRenderer.setTargetPos(entityHit.method_17782().method_24515().method_10074());
               }
            } else if (this.headBob.getValue()) {
               class_2338 basePos = this.lastPlacePos;
               if (basePos == null && mc.field_1765.method_17783() == class_240.field_1332) {
                  basePos = ((class_3965)mc.field_1765).method_17777();
               }

               if (basePos == null) {
                  return;
               }

               for (class_1297 entity : mc.field_1687.method_18112()) {
                  if (entity instanceof class_1511) {
                     class_243 crystalPos = PositionUtil.getEntityPos(entity);
                     if (crystalPos.method_1022(basePos.method_10084().method_46558()) < 1.0) {
                        class_238 box = entity.method_5829();
                        class_243 eyePos = mc.field_1724.method_33571();
                        double dx = Math.max(box.field_1323 - eyePos.field_1352, Math.max(0.0, eyePos.field_1352 - box.field_1320));
                        double dy = Math.max(box.field_1322 - eyePos.field_1351, Math.max(0.0, eyePos.field_1351 - box.field_1325));
                        double dz = Math.max(box.field_1321 - eyePos.field_1350, Math.max(0.0, eyePos.field_1350 - box.field_1324));
                        if (Math.sqrt(dx * dx + dy * dy + dz * dz) <= 2.7F
                           && (!this.pauseOnKill.getValue() || !DeathLootDetector.isLootNearby(entity.method_24515()))) {
                           class_243 closestPoint = getClosestPoint(box, eyePos);
                           class_243 aimPoint = closestPoint.method_1019(box.method_1005().method_1020(closestPoint).method_1021(0.3));
                           float pitch = class_3532.method_15363(
                              RotationUtil.getRotationToPoint((float)aimPoint.field_1352, (float)aimPoint.field_1351, (float)aimPoint.field_1350).getPitch(),
                              -89.9F,
                              89.9F
                           );
                           class_243 lookVec = class_243.method_1030(pitch, event.getYaw());
                           Optional hitPoint = box.method_1014(0.1).method_992(eyePos, eyePos.method_1019(lookVec.method_1021(3.0)));
                           if (!hitPoint.isEmpty() && !(eyePos.method_1022((class_243)hitPoint.get()) > 2.9)) {
                              event.setPitch(pitch);
                              this.attackCrystal(entity, event.getYaw(), pitch);
                              if (enemy != null) {
                                 this.lastCrystalDamage = (float)Prestige.damageCalculator.getCrystalDamage(enemy, crystalPos);
                              }

                              this.lastPlacePos = null;
                              this.crystalRenderer.setTargetPos(entity.method_24515().method_10074());
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (mc.field_1765.method_17783() == class_240.field_1332) {
            class_3965 blockHit = (class_3965)mc.field_1765;
            if (!BlockUtil.isBlock(blockHit.method_17777(), class_2246.field_9987) && !BlockUtil.isBlock(blockHit.method_17777(), class_2246.field_10540)) {
               return;
            }

            if (BlockUtil.hasEntityAt(blockHit.method_17777().method_10084()) || !BlockUtil.canPlaceCrystal(blockHit.method_17777())) {
               return;
            }

            if (!InventoryUtil.isHolding(class_1802.field_8301)) {
               return;
            }

            PlayerInteractions.interactBlock(blockHit);
            this.lastPlacePos = blockHit.method_17777();
            this.crystalRenderer.setTargetPos(blockHit.method_17777());
         }

         return;
      }
   }

   private void resetDelay() {
      this.delay.reroll();
      this.delayTimer.reset();
   }

   private boolean passesDamageTick(class_1657 target) {
      if (this.damageTick.getValue() && target != null) {
         if (target.field_6235 == 0) {
            this.lastCrystalDamage = 0.0F;
         }

         class_243 crystalPos = class_243.field_1353;
         if (mc.field_1765 instanceof class_3965) {
            crystalPos = mc.field_1765.method_17784().method_1031(0.0, 1.0, 0.0);
         } else if (mc.field_1765 instanceof class_3966) {
            crystalPos = PositionUtil.getEntityPos(((class_3966)mc.field_1765).method_17782());
         }

         return !((float)Prestige.damageCalculator.getCrystalDamage(target, crystalPos) < this.lastCrystalDamage);
      } else {
         return true;
      }
   }
}
