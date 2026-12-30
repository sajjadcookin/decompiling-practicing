package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.BoundingBoxEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_243;
import net.minecraft.class_3966;
import net.minecraft.class_6880;

public class AutoMace extends Module implements RotationProvider {
   private FloatSetting horizontalTargetDist;
   private FloatSetting minFallDistance;
   private BoolSetting stunSlam;
   private EnumSetting stunSlamMode;
   private KeybindSetting stunSlamBind;
   private FloatSetting chance;
   private BoolSetting scaleWithFall;
   private FloatSetting stunMinFall;
   private IntSetting axeHoldDelay;
   private BoolSetting breachCheck;
   private BoolSetting trigger;
   private BoolSetting silentAim;
   private FloatSetting maxYaw;
   private BoolSetting takeoffElytra;
   private BoolSetting swapBack;
   private IntSetting swapBackDelay;
   private BoolSetting expandHitbox;
   private FloatSetting hitboxExpansion;
   private StopWatch attackTimer = new StopWatch();
   private StopWatch stunSlamTimer = new StopWatch();
   private StopWatch swapBackTimer = new StopWatch();
   private StopWatch savedSlotTimer = new StopWatch();
   private boolean stunSlamQueued;
   private boolean attackingInternally;
   private int previousSlot = -1;
   private boolean swapBackPending;
   private boolean equippedChestplateThisTick;
   private class_1657 pendingAxeTarget;
   private Rotation pendingAxeRotation;
   private long axeHoldStartTime;
   private int pendingMaceSlot = -1;

   public AutoMace() {
      Bootstrap.pre(this);
      this.chance.visibleWhen(ignoredChance -> this.stunSlam.getValue() && this.stunSlamMode.getValue().equals("Chance"));
      this.stunMinFall.visibleWhen(ignoredStunMinFall -> this.stunSlam.getValue());
      this.stunSlamMode.visibleWhen(ignoredStunSlamMode -> this.stunSlam.getValue());
      this.axeHoldDelay.visibleWhen(ignoredAxeHoldDelay -> this.stunSlam.getValue());
      this.silentAim.visibleWhen(ignoredSilentAim -> this.trigger.getValue());
      this.maxYaw.visibleWhen(ignoredMaxYaw -> this.trigger.getValue() && this.silentAim.getValue());
      this.hitboxExpansion.visibleWhen(ignoredHitboxExpansion -> this.expandHitbox.getValue());
      this.scaleWithFall.visibleWhen(ignoredScaleWithFall -> this.stunSlam.getValue() && this.stunSlamMode.getValue().equals("Chance"));
      this.stunSlamBind.visibleWhen(ignoredStunSlamBind -> this.stunSlam.getValue() && this.stunSlamMode.getValue().equals("Hold Key"));
      this.swapBackDelay.visibleWhen(ignoredSwapBackDelay -> this.swapBack.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public Rotation provideRotation() {
      this.equippedChestplateThisTick = false;
      if (this.previousSlot != -1 && !this.swapBackPending && this.savedSlotTimer.hasElapsed(2000.0F)) {
         this.clearSavedSlot();
      }

      if (this.previousSlot != -1 && this.swapBackPending && !this.stunSlamQueued && this.pendingAxeTarget == null) {
         StopWatch swapBackStopWatch = this.swapBackTimer;
         float swapBackDelayMs = this.swapBackDelay.getValue().intValue();
         if (swapBackStopWatch.hasElapsed(swapBackDelayMs)) {
            this.swapBackToSavedSlot();
         }
      }

      if (this.pendingAxeTarget != null && !this.stunSlam.getValue()) {
         int returnSlot = this.swapBack.getValue() && this.previousSlot != -1 ? this.previousSlot : this.pendingMaceSlot;
         this.clearPendingStunSlam();
         this.clearSavedSlot();
         if (returnSlot >= 0 && InventoryUtil.getSelectedSlot() != returnSlot) {
            InventoryUtil.selectSlot(returnSlot);
         }
      }

      if (this.pendingAxeTarget != null) {
         return this.processPendingStunSlam();
      } else if (this.swapElytraForChestplate()) {
         return null;
      } else {
         int maceSlot = this.findBestMaceSlot();
         if (maceSlot == -1) {
            this.stunSlamQueued = false;
            return null;
         } else if (mc.field_1724.field_6017 <= this.minFallDistance.getValue().floatValue()) {
            return null;
         } else if (this.stunSlam.getValue() && this.stunSlamQueued) {
            int axeSlot = this.findAxeSlot();
            if (axeSlot == -1) {
               this.stunSlamQueued = false;
               return null;
            } else {
               Rotation stunRotation = null;
               class_1657 stunTarget;
               if (mc.field_1765 instanceof class_3966 stunCrosshairHit && stunCrosshairHit.method_17782() instanceof class_1657) {
                  stunTarget = (class_1657)stunCrosshairHit.method_17782();
               } else {
                  stunTarget = TargetSelector.getClosestEnemyInFov(this.maxYaw.getValue());
                  if (stunTarget == null
                     || mc.field_1724.method_5739(stunTarget) > 3.0F
                     || !mc.field_1724.method_6057(stunTarget)
                     || BlockUtil.isCobwebInLineOfSight(stunTarget)) {
                     this.stunSlamQueued = false;
                     return null;
                  }

                  stunRotation = RotationUtil.getRotationTo(stunTarget.method_33571());
                  if (stunRotation.getYaw() - mc.field_1724.method_36454() > this.maxYaw.getValue()
                     || stunRotation.getYaw() - mc.field_1724.method_36454() < -this.maxYaw.getValue()) {
                     this.stunSlamQueued = false;
                     return null;
                  }
               }

               if (!this.hasFallenEnoughToStun()) {
                  this.stunSlamQueued = false;
                  return null;
               } else {
                  this.stunSlamQueued = false;
                  return this.startStunSlam(stunTarget, stunRotation, axeSlot, maceSlot);
               }
            }
         } else {
            if (mc.field_1765 instanceof class_3966 crosshairHit && crosshairHit.method_17782() instanceof class_1657 hitPlayer) {
               if (this.trigger.getValue() && this.attackTimer.hasElapsed(800.0F)) {
                  if (TargetSelector.isBlockingWithShield(hitPlayer)
                     && !ShieldDrain.isDraining()
                     && this.stunSlam.getValue()
                     && this.stunSlamTimer.hasElapsed(800.0F)
                     && this.shouldStunSlam()
                     && this.hasFallenEnoughToStun()) {
                     int crosshairAxeSlot = this.findAxeSlot();
                     if (crosshairAxeSlot != -1) {
                        return this.startStunSlam(hitPlayer, null, crosshairAxeSlot, maceSlot);
                     }
                  }

                  if (PositionUtil.isPlayerGliding()) {
                     return null;
                  }

                  this.attackingInternally = true;
                  if (InventoryUtil.getSelectedSlot() != maceSlot) {
                     this.savePreviousSlot();
                     InventoryUtil.selectSlot(maceSlot);
                  }

                  PlayerInteractions.attackEntity(hitPlayer);
                  this.attackingInternally = false;
                  this.attackTimer.reset();
                  if (this.swapBack.getValue() && this.previousSlot != -1) {
                     this.swapBackTimer.reset();
                     this.swapBackPending = true;
                  }
               }
            } else {
               if (this.trigger.getValue() && this.silentAim.getValue() && this.attackTimer.hasElapsed(800.0F)) {
                  class_1657 aimTarget = TargetSelector.getClosestEnemyInFov(this.maxYaw.getValue());
                  if (aimTarget != null
                     && !(mc.field_1724.method_5739(aimTarget) > 3.0F)
                     && mc.field_1724.method_6057(aimTarget)
                     && !BlockUtil.isCobwebInLineOfSight(aimTarget)) {
                     Rotation aimRotation = RotationUtil.getRotationTo(aimTarget.method_33571());
                     if (!(aimRotation.getYaw() - mc.field_1724.method_36454() > this.maxYaw.getValue())
                        && !(aimRotation.getYaw() - mc.field_1724.method_36454() < -this.maxYaw.getValue())) {
                        if (!this.stunSlamQueued
                           && TargetSelector.isBlockingWithShield(aimTarget)
                           && !ShieldDrain.isDraining()
                           && this.stunSlam.getValue()
                           && this.stunSlamTimer.hasElapsed(800.0F)
                           && this.shouldStunSlam()
                           && this.hasFallenEnoughToStun()) {
                           int aimAxeSlot = this.findAxeSlot();
                           if (aimAxeSlot == -1) {
                              this.stunSlamQueued = false;
                              return null;
                           }

                           return this.startStunSlam(aimTarget, aimRotation, aimAxeSlot, maceSlot);
                        }

                        if (PositionUtil.isPlayerGliding()) {
                           return null;
                        }

                        if (InventoryUtil.getSelectedSlot() != maceSlot) {
                           this.savePreviousSlot();
                           InventoryUtil.selectSlot(maceSlot);
                        }

                        PlayerInteractions.attackEntity(aimTarget);
                        this.attackTimer.reset();
                        if (this.swapBack.getValue() && this.previousSlot != -1) {
                           this.swapBackTimer.reset();
                           this.swapBackPending = true;
                        }

                        return aimRotation;
                     }

                     return null;
                  }

                  return null;
               }

               this.stunSlamQueued = false;
            }

            return null;
         }
      }
   }

   private Rotation startStunSlam(class_1657 target, Rotation rotation, int axeSlot, int maceSlot) {
      if (InventoryUtil.getSelectedSlot() != axeSlot) {
         this.savePreviousSlot();
         InventoryUtil.selectSlot(axeSlot);
      }

      int holdTicks = this.axeHoldDelay.getValue();
      if (holdTicks <= 0) {
         this.attackingInternally = true;
         PlayerInteractions.attackEntity(target);
         this.attackingInternally = false;
         this.stunSlamTimer.reset();
         return rotation;
      } else {
         this.pendingAxeTarget = target;
         this.pendingAxeRotation = rotation;
         this.pendingMaceSlot = maceSlot;
         this.axeHoldStartTime = System.currentTimeMillis();
         return rotation;
      }
   }

   private Rotation processPendingStunSlam() {
      if (this.pendingAxeTarget != null
         && this.pendingAxeTarget.method_5805()
         && mc.field_1724 != null
         && mc.field_1687 != null
         && !(mc.field_1724.method_5739(this.pendingAxeTarget) > 6.0F)) {
         if (System.currentTimeMillis() - this.axeHoldStartTime < this.axeHoldDelay.getValue().intValue() * 50L) {
            return this.pendingAxeRotation;
         } else {
            class_1657 target = this.pendingAxeTarget;
            Rotation rotation = this.pendingAxeRotation;
            int maceSlot = this.pendingMaceSlot;
            this.attackingInternally = true;
            PlayerInteractions.attackEntity(target);
            this.attackingInternally = false;
            this.stunSlamTimer.reset();
            if (maceSlot >= 0 && InventoryUtil.getSelectedSlot() != maceSlot) {
               InventoryUtil.selectSlot(maceSlot);
            }

            this.clearPendingStunSlam();
            return rotation;
         }
      } else {
         int returnSlot = this.swapBack.getValue() && this.previousSlot != -1 ? this.previousSlot : this.pendingMaceSlot;
         this.clearPendingStunSlam();
         this.clearSavedSlot();
         if (returnSlot >= 0 && InventoryUtil.getSelectedSlot() != returnSlot) {
            InventoryUtil.selectSlot(returnSlot);
         }

         return null;
      }
   }

   private void clearPendingStunSlam() {
      this.pendingAxeTarget = null;
      this.pendingAxeRotation = null;
      this.axeHoldStartTime = 0L;
      this.pendingMaceSlot = -1;
   }

   private void savePreviousSlot() {
      if (this.swapBack.getValue() && this.previousSlot == -1 && !this.equippedChestplateThisTick) {
         this.previousSlot = InventoryUtil.getSelectedSlot();
         this.savedSlotTimer.reset();
      }
   }

   private void swapBackToSavedSlot() {
      int savedSlot = this.previousSlot;
      this.clearSavedSlot();
      if (savedSlot >= 0 && InventoryUtil.getSelectedSlot() != savedSlot) {
         InventoryUtil.selectSlot(savedSlot);
      }
   }

   private void clearSavedSlot() {
      this.previousSlot = -1;
      this.swapBackPending = false;
   }

   private boolean shouldStunSlam() {
      if (!this.stunSlam.getValue()) {
         return false;
      } else if (!this.stunSlamMode.getValue().equals("Hold Key")) {
         float rollChance = this.chance.getValue();
         if (this.scaleWithFall.getValue()) {
            float fallScale = Math.max(
               0.0F, Math.min(1.0F, ((float)mc.field_1724.field_6017 - Math.max(this.minFallDistance.getValue(), this.stunMinFall.getValue())) / 10.0F)
            );
            rollChance *= fallScale;
         }

         return Math.random() * 100.0 < rollChance;
      } else {
         return this.stunSlamBind.getValue() != -1 && this.stunSlamBind.isPressed();
      }
   }

   private boolean hasFallenEnoughToStun() {
      float requiredFall = Math.max(this.minFallDistance.getValue(), this.stunMinFall.getValue());
      return mc.field_1724.field_6017 >= requiredFall;
   }

   @Subscribe
   public void onBoundingBox(BoundingBoxEvent event) {
      if (this.expandHitbox.getValue() && !(mc.field_1724.field_6017 <= this.minFallDistance.getValue().floatValue())) {
         class_1657 target = this.findClosestHorizontalTarget(this.horizontalTargetDist.getValue());
         if (target != null && target.equals(event.getEntity())) {
            event.setBox(event.getBox().method_1014(this.hitboxExpansion.getValue().floatValue() / 5.0));
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (!this.attackingInternally) {
         class_1657 target = this.findClosestHorizontalTarget(this.horizontalTargetDist.getValue());
         if (!this.stunSlamQueued
            && mc.field_1724.field_6017 > this.minFallDistance.getValue().floatValue()
            && target != null
            && TargetSelector.isBlockingWithShield(target)
            && mc.field_1724.method_6047().method_7909() instanceof class_1743
            && this.stunSlam.getValue()
            && this.stunSlamTimer.hasElapsed(800.0F)
            && this.shouldStunSlam()
            && this.hasFallenEnoughToStun()
            && this.findAxeSlot() != -1) {
            this.stunSlamQueued = true;
            return;
         }

         int maceSlot = this.findBestMaceSlot();
         if (maceSlot != -1
            && InventoryUtil.getSelectedSlot() != maceSlot
            && mc.field_1765 instanceof class_3966
            && !(mc.field_1724.field_6017 <= this.minFallDistance.getValue().floatValue())) {
            this.savePreviousSlot();
            InventoryUtil.selectSlot(maceSlot);
            if (this.swapBack.getValue() && this.previousSlot != -1) {
               this.swapBackTimer.reset();
               this.swapBackPending = true;
            }
         }
      }
   }

   private class_1657 findClosestHorizontalTarget(float maxDistance) {
      float maxDistanceSq = maxDistance * maxDistance;
      class_1657 closest = null;
      double closestDistanceSq = Double.MAX_VALUE;

      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player.method_5805() && !player.equals(mc.field_1724) && !Prestige.friendManager.isFriend(player.method_5477().getString())) {
            class_243 levelPos = new class_243(player.method_23317(), mc.field_1724.method_23318(), player.method_23321());
            double distanceSq = mc.field_1724.method_5707(levelPos);
            if (!(distanceSq > maxDistanceSq) && distanceSq < closestDistanceSq) {
               closestDistanceSq = distanceSq;
               closest = player;
            }
         }
      }

      return closest;
   }

   private boolean swapElytraForChestplate() {
      if (!this.takeoffElytra.getValue()) {
         return false;
      } else if (mc.field_1724.field_6017 < this.minFallDistance.getValue().floatValue()) {
         return false;
      } else {
         class_1657 target = this.findClosestHorizontalTarget(this.horizontalTargetDist.getValue());
         if (target == null) {
            return false;
         } else if (!target.method_5805() || mc.field_1724.method_5739(target) > (TargetSelector.isBlockingWithShield(target) ? 8.0F : 6.0F)) {
            return false;
         } else if (!PositionUtil.isPlayerGliding()) {
            return false;
         } else if (mc.field_1724.method_6118(class_1304.field_6174).method_7909() != class_1802.field_8833) {
            return false;
         } else {
            Integer chestplateSlot = InventoryUtil.findHotbarSlot(class_1802.field_22028);
            if (chestplateSlot != null) {
               InventoryUtil.selectSlot(chestplateSlot);
               PlayerInteractions.interactItem(class_1268.field_5808);
               this.equippedChestplateThisTick = true;
               return false;
            } else {
               chestplateSlot = InventoryUtil.findHotbarSlot(class_1802.field_8058);
               if (chestplateSlot != null) {
                  InventoryUtil.selectSlot(chestplateSlot);
                  PlayerInteractions.interactItem(class_1268.field_5808);
                  this.equippedChestplateThisTick = true;
                  return false;
               } else {
                  List inventorySlots = InventoryUtil.findInventorySlots(class_1802.field_22028, false);
                  if (!inventorySlots.isEmpty()) {
                     int netheriteSlot = (Integer)inventorySlots.getFirst();
                     InventoryUtil.clickSlot(netheriteSlot, 0, class_1713.field_7790);
                     InventoryUtil.clickSlot(6, 0, class_1713.field_7790);
                     InventoryUtil.clickSlot(netheriteSlot, 0, class_1713.field_7790);
                     return true;
                  } else {
                     inventorySlots = InventoryUtil.findInventorySlots(class_1802.field_8058, false);
                     if (!inventorySlots.isEmpty()) {
                        int diamondSlot = (Integer)inventorySlots.getFirst();
                        InventoryUtil.clickSlot(diamondSlot, 0, class_1713.field_7790);
                        InventoryUtil.clickSlot(6, 0, class_1713.field_7790);
                        InventoryUtil.clickSlot(diamondSlot, 0, class_1713.field_7790);
                        return true;
                     } else {
                        return false;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.clearPendingStunSlam();
      this.clearSavedSlot();
      this.equippedChestplateThisTick = false;
   }

   public int findAxeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() instanceof class_1743) {
            return slot;
         }
      }

      return -1;
   }

   public int findBestMaceSlot() {
      ArrayList maceSlots = new ArrayList();

      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isMace(mc.field_1724.method_31548().method_5438(slot))) {
            maceSlots.add(slot);
         }
      }

      int bestLevel = -1;
      int bestSlot = -1;

      for (int maceSlot : maceSlots) {
         int enchantLevel;
         if (this.breachCheck.getValue() && mc.field_1724.field_6017 <= 7.0) {
            enchantLevel = this.getBreachLevel(maceSlot);
         } else {
            enchantLevel = this.getDensityLevel(maceSlot);
         }

         if (enchantLevel > bestLevel) {
            bestLevel = enchantLevel;
            bestSlot = maceSlot;
         }
      }

      return bestSlot;
   }

   public int getDensityLevel(int slot) {
      class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
      if (stack != null) {
         float level = class_1890.method_8225(
            (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_50157.method_58273()).get())
               .method_10223(class_1893.field_50157.method_29177())
               .get(),
            stack
         );
         return (int)level;
      } else {
         return 0;
      }
   }

   public int getBreachLevel(int slot) {
      class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
      if (stack != null) {
         float level = class_1890.method_8225(
            (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_50158.method_58273()).get())
               .method_10223(class_1893.field_50158.method_29177())
               .get(),
            stack
         );
         return (int)level;
      } else {
         return 0;
      }
   }
}
