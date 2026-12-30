package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.DeathLootDetector;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public class AutoHitCrystal extends Module {
   public static boolean active = false;
   private BoolSetting stopInAir;
   private BoolSetting swordOnly;
   private BoolSetting pauseOnKill;
   private RangeSetting delay;
   private BoolSetting perfectTiming;
   private EnumSetting crystalMode;
   private RangeSetting crystalDelay;
   private BoolSetting silentRotations;
   private StopWatch delayTimer = new StopWatch();
   private int stage = 0;

   public AutoHitCrystal() {
      Bootstrap.pre(this);
      this.crystalDelay.visibleWhen(ignored -> this.crystalMode.getValue().equals("Double Tap") || this.crystalMode.getValue().equals("Infinite"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public boolean isPersistent() {
      return "Infinite".equals(this.crystalMode.getValue());
   }

   @Override
   public void onEnable() {
      if (this.getKey() == 9998 && PlayerInteractions.isHoldingUsableItem()) {
         this.toggle();
      } else if (!this.crystalMode.getValue().equals("None")) {
         active = true;
      }
   }

   @Override
   public void onDisable() {
      active = false;
      this.stage = 0;
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.getKey() == 9998
         && (
            mc.field_1724.method_6047().method_7909().equals(class_1802.field_8301)
               || mc.field_1724.method_6047().method_7909().equals(class_2246.field_10540.method_8389())
         )) {
         event.cancel();
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && this.delayTimer.hasElapsedRandom(this.delay)
         && (!this.stopInAir.getValue() || mc.field_1724.method_24828())
         && !mc.field_1724.method_6115()) {
         if (this.getKey() == 9998 && PlayerInteractions.isHoldingUsableItem()) {
            active = false;
         } else if (!InventoryUtil.isHolding(class_1802.field_63390) && !Prestige.silentRotationManager.hasActedThisTick()) {
            class_1657 enemy = TargetSelector.getClosestEnemy();
            if (enemy != null && enemy.method_5739(mc.field_1724) > 10.0F) {
               enemy = null;
            }

            if (this.stage == 0 && this.swordOnly.getValue() && !InventoryUtil.isSword(mc.field_1724.method_6047())) {
               this.toggle();
            } else {
               class_239 hitResult = mc.field_1765;
               if (hitResult != null) {
                  if (!this.crystalMode.getValue().equals("None")) {
                     active = true;
                  }

                  switch (this.stage) {
                     case 0:
                        if (hitResult instanceof class_3966 entityHit && entityHit.method_17782() instanceof class_1511) {
                           if (this.crystalMode.getValue().equals("None")) {
                              active = false;
                              return;
                           }

                           if (this.pauseOnKill.getValue() && DeathLootDetector.isLootNearby(entityHit.method_17782().method_24515())) {
                              active = false;
                              return;
                           }

                           if (this.perfectTiming.getValue() && enemy != null && enemy.field_6235 != 0) {
                              return;
                           }

                           PlayerInteractions.attackEntity(entityHit.method_17782());
                           this.delay.reroll();
                           this.delayTimer.reset();
                           active = false;
                           return;
                        }

                        if (!(hitResult instanceof class_3965) || !BlockUtil.isClickableHit(hitResult)) {
                           active = false;
                           return;
                        }

                        if (mc.field_1687.method_8320(((class_3965)hitResult).method_17777()).method_26204() == class_2246.field_10540) {
                           this.stage = 2;
                           return;
                        }

                        if (!InventoryUtil.switchToBlock(class_2246.field_10540)) {
                           active = false;
                           return;
                        }

                        this.nextStage();
                        break;
                     case 1:
                        if (!(hitResult instanceof class_3965)) {
                           active = false;
                           return;
                        }

                        if (!BlockUtil.isClickableHit(hitResult)) {
                           active = false;
                           return;
                        }

                        if (BlockUtil.hasEntityAt(((class_3965)hitResult).method_17777().method_10093(((class_3965)hitResult).method_17780()))) {
                           active = false;
                           return;
                        }

                        if (mc.field_1687.method_8320(((class_3965)hitResult).method_17777()).method_26204() == class_2246.field_10540) {
                           active = false;
                           this.nextStage();
                           return;
                        }

                        if (BlockUtil.hasEntityAt(((class_3965)hitResult).method_17777())) {
                           active = false;
                           return;
                        }

                        if (!InventoryUtil.runWithBlock(class_2246.field_10540, () -> PlayerInteractions.interactBlock((class_3965)hitResult), false)) {
                           return;
                        }

                        this.nextStage();
                        break;
                     case 2:
                        if (!InventoryUtil.switchToItem(class_1802.field_8301)) {
                           return;
                        }

                        this.nextStage();
                        break;
                     case 3:
                     case 5:
                        if (this.crystalMode.getValue().equals("None")) {
                           this.toggle();
                           return;
                        }

                        if (this.stage == 5 && !this.delayTimer.hasElapsedRandom(this.crystalDelay)) {
                           return;
                        }

                        if (!(hitResult instanceof class_3965)) {
                           return;
                        }

                        class_2338 blockPos = ((class_3965)hitResult).method_17777();
                        if (mc.field_1687.method_8320(blockPos).method_26204() != class_2246.field_10540) {
                           return;
                        }

                        if (BlockUtil.hasEntityAt(blockPos)) {
                           return;
                        }

                        if (!InventoryUtil.runWithItem(class_1802.field_8301, () -> PlayerInteractions.interactBlock((class_3965)hitResult), false)) {
                           return;
                        }

                        this.nextStage();
                        break;
                     case 4:
                        if (this.perfectTiming.getValue() && enemy != null && enemy.field_6235 != 0) {
                           return;
                        }

                        if (mc.field_1765.method_17783() == class_240.field_1331 && ((class_3966)hitResult).method_17782() instanceof class_1511) {
                           if (this.pauseOnKill.getValue() && DeathLootDetector.isLootNearby(((class_3966)hitResult).method_17782().method_24515())) {
                              return;
                           }

                           PlayerInteractions.attackEntity(((class_3966)hitResult).method_17782());
                           if (!this.crystalMode.getValue().equals("Double Tap") && !this.crystalMode.getValue().equals("Infinite")) {
                              this.toggle();
                           } else {
                              this.nextStage();
                           }

                           return;
                        }

                        if (this.silentRotations.getValue()) {
                           this.breakCrystalSilently(event);
                        }
                        break;
                     case 6:
                        if (!this.delayTimer.hasElapsedRandom(this.crystalDelay)) {
                           return;
                        }

                        if (this.perfectTiming.getValue() && enemy != null && enemy.field_6235 != 0) {
                           return;
                        }

                        if (mc.field_1765.method_17783() == class_240.field_1331 && ((class_3966)hitResult).method_17782() instanceof class_1511) {
                           if (this.pauseOnKill.getValue() && DeathLootDetector.isLootNearby(((class_3966)hitResult).method_17782().method_24515())) {
                              return;
                           }

                           PlayerInteractions.attackEntity(((class_3966)hitResult).method_17782());
                           if (this.crystalMode.getValue().equals("Infinite")) {
                              this.stage = 5;
                              this.delay.reroll();
                              this.crystalDelay.reroll();
                              this.delayTimer.reset();
                           } else {
                              this.toggle();
                           }

                           return;
                        }

                        if (this.silentRotations.getValue()) {
                           this.breakCrystalSilently(event);
                        }
                  }
               }
            }
         }
      }
   }

   private void breakCrystalSilently(SendMovementPacketsEvent event) {
      class_2338 obsidianPos = null;
      if (mc.field_1765.method_17783() == class_240.field_1332) {
         obsidianPos = ((class_3965)mc.field_1765).method_17777();
      }

      if (obsidianPos != null && mc.field_1687.method_8320(obsidianPos).method_26204() == class_2246.field_10540) {
         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1511) {
               class_243 crystalPos = PositionUtil.getEntityPos(entity);
               if (crystalPos.method_1022(obsidianPos.method_10084().method_46558()) < 1.0) {
                  class_238 box = entity.method_5829();
                  class_243 eyePos = mc.field_1724.method_33571();
                  double dx = Math.max(box.field_1323 - eyePos.field_1352, Math.max(0.0, eyePos.field_1352 - box.field_1320));
                  double dy = Math.max(box.field_1322 - eyePos.field_1351, Math.max(0.0, eyePos.field_1351 - box.field_1325));
                  double dz = Math.max(box.field_1321 - eyePos.field_1350, Math.max(0.0, eyePos.field_1350 - box.field_1324));
                  if (Math.sqrt(dx * dx + dy * dy + dz * dz) <= 2.7F
                     && (!this.pauseOnKill.getValue() || !DeathLootDetector.isLootNearby(entity.method_24515()))) {
                     event.setPitch(
                        RotationUtil.getRotationToPoint((float)crystalPos.field_1352, (float)(crystalPos.field_1351 + 0.45F), (float)crystalPos.field_1350)
                           .getPitch()
                     );
                     PlayerInteractions.attackEntity(entity);
                     if (this.crystalMode.getValue().equals("Infinite")) {
                        this.stage = 5;
                        this.delay.reroll();
                        this.delayTimer.reset();
                        return;
                     }

                     if (this.stage != 6 && this.crystalMode.getValue().equals("Double Tap")) {
                        this.nextStage();
                     } else {
                        this.toggle();
                     }

                     return;
                  }
               }
            }
         }
      } else {
         this.toggle();
      }
   }

   private void nextStage() {
      this.crystalDelay.reroll();
      this.delay.reroll();
      this.stage++;
      this.delayTimer.reset();
   }
}
