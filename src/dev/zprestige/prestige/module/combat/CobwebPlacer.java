package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.data.CameraMatrices;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.BufferSource;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.render.SwapBackTracker;
import dev.zprestige.prestige.type.CobwebPlaceState;
import dev.zprestige.prestige.type.SwapQueueResult;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.CobwebSwitchBackTask;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3965;

public class CobwebPlacer extends Module implements RotationProvider {
   private EnumSetting mode;
   private FloatSetting targetRange;
   private RangeSetting delay;
   private IntSetting leadTicks;
   private BoolSetting onlyWhenFalling;
   private IntSetting maxWebsPerFall;
   private BoolSetting silent;
   private EnumSetting switchBack;
   private IntSetting switchSlot;
   private EnumSetting swapMode;
   private BoolSetting fromInventory;
   private BoolSetting headTrap;
   private EnumSetting autoSwitchBack;
   private IntSetting autoSwitchSlot;
   private BoolSetting render;
   private ColorSetting renderColor;
   private StopWatch delayTimer = new StopWatch();
   private int manualStage = 0;
   private Integer manualOriginalSlot = null;
   private class_243 predictedPlacePos = null;
   private UUID fallTargetUuid = null;
   private int websThisFall = 0;
   private int originalSlot = -1;
   private int expectedSlot = -1;
   private int switchBackSlot = -1;
   public boolean switchBackPending = false;
   public boolean switchBackScheduled = false;
   private Object swapWorld = null;

   public CobwebPlacer() {
      Bootstrap.pre(this);
      this.silent.visibleWhen(ignored -> this.mode.getValue().equals("Manual"));
      this.switchSlot.visibleWhen(ignored -> this.mode.getValue().equals("Manual") && !this.silent.getValue() && this.switchBack.getValue().equals("Slot"));
      this.switchBack.visibleWhen(ignored -> this.mode.getValue().equals("Manual") && !this.silent.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public boolean isPersistent() {
      return "Auto".equals(this.mode.getValue());
   }

   @Override
   public void onEnable() {
      this.manualStage = 0;
      this.manualOriginalSlot = null;
      this.predictedPlacePos = null;
      this.fallTargetUuid = null;
      this.websThisFall = 0;
      if (!this.switchBackPending) {
         this.releaseSwap();
      } else if (this.swapWorld != mc.field_1687) {
         this.releaseSwap();
      }

      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.finishSwitchBack();
      this.manualStage = 0;
      this.manualOriginalSlot = null;
      this.predictedPlacePos = null;
      this.fallTargetUuid = null;
      this.websThisFall = 0;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (!this.mode.getValue().equals("Auto")
         && mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !Prestige.silentRotationManager.hasActedThisTick()
         && this.delayTimer.hasElapsedRandom(this.delay)) {
         if (mc.field_1765 instanceof class_3965 blockHit) {
            if (mc.field_1687.method_8320(blockHit.method_17777()).method_45474()) {
               this.toggle();
            } else if (this.silent.getValue()) {
               if (InventoryUtil.runWithBlock(class_2246.field_10343, () -> PlayerInteractions.interactBlock(blockHit), this.silent.getValue())) {
                  this.toggle();
               }
            } else {
               switch (this.manualStage) {
                  case 0:
                     this.manualOriginalSlot = InventoryUtil.getSelectedSlot();
                     if (!InventoryUtil.switchToBlock(class_2246.field_10343)) {
                        this.toggle();
                        return;
                     }

                     this.advanceManualStage();
                     break;
                  case 1:
                     PlayerInteractions.interactBlock(blockHit);
                     this.advanceManualStage();
                     break;
                  case 2:
                     if (this.switchBack.getValue().equals("Slot")) {
                        InventoryUtil.selectSlot(this.switchSlot.getValue() - 1);
                     } else if (this.switchBack.getValue().equals("Original")) {
                        InventoryUtil.selectSlot(this.manualOriginalSlot);
                     }

                     this.toggle();
               }
            }
         } else {
            this.toggle();
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.mode.getValue().equals("Auto")) {
         this.predictedPlacePos = null;
         this.restoreOriginalSlot();
         this.processSwitchBack();
         return null;
      } else if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.originalSlot == -1
            || this.swapWorld == mc.field_1687
               && SwapBackTracker.isOwner(this)
               && (this.expectedSlot == -1 || InventoryUtil.getSelectedSlot() == this.expectedSlot)) {
            if (this.processSwitchBack()) {
               return null;
            } else if (mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
               return this.restoreAndSkip();
            } else if (Prestige.silentRotationManager.hasActedThisTick()) {
               return null;
            } else if (!this.delayTimer.hasElapsedRandom(this.delay)) {
               return null;
            } else {
               class_1657 enemy = TargetSelector.getClosestEnemy();
               if (enemy == null || mc.field_1724.method_5739(enemy) > this.targetRange.getValue()) {
                  this.predictedPlacePos = null;
                  return this.restoreAndSkip();
               } else if (BlockUtil.isCobwebInLineOfSight(enemy)) {
                  this.predictedPlacePos = null;
                  return this.restoreAndSkip();
               } else {
                  Integer hotbarSlot = InventoryUtil.findBlockSlot(class_2246.field_10343);
                  int inventorySlot = -1;
                  if (hotbarSlot == null && this.fromInventory.getValue()) {
                     List inventorySlots = InventoryUtil.collectInventorySlots(class_1802.field_8786, false);
                     if (!inventorySlots.isEmpty()) {
                        inventorySlot = (Integer)inventorySlots.get(0);
                     }
                  }

                  if (hotbarSlot == null && inventorySlot == -1) {
                     this.predictedPlacePos = null;
                     return this.restoreAndSkip();
                  } else {
                     boolean noSwap = this.swapMode.getValue().equals("None");
                     if (noSwap && !InventoryUtil.isHolding(class_1802.field_8786) && inventorySlot == -1) {
                        this.predictedPlacePos = null;
                        return this.restoreAndSkip();
                     } else {
                        class_243 predictedPos;
                        if (!this.onlyWhenFalling.getValue()) {
                           predictedPos = this.predictPlacePos(enemy);
                        } else {
                           if (this.fallTargetUuid == null
                              || !this.fallTargetUuid.equals(enemy.method_5667())
                              || PositionUtil.getHeightAboveGround(enemy) < 0.3F) {
                              this.fallTargetUuid = enemy.method_5667();
                              this.websThisFall = 0;
                           }

                           if (this.websThisFall >= this.maxWebsPerFall.getValue()) {
                              this.predictedPlacePos = null;
                              return this.restoreAndSkip();
                           }

                           predictedPos = this.predictFallLanding(enemy);
                           if (predictedPos == null || predictedPos.field_1351 >= PositionUtil.getEntityPos(enemy).field_1351 - 0.5) {
                              this.predictedPlacePos = null;
                              return this.restoreAndSkip();
                           }
                        }

                        if (predictedPos == null) {
                           return this.restoreAndSkip();
                        } else {
                           this.predictedPlacePos = predictedPos;
                           class_2338 placePos = class_2338.method_49637(predictedPos.field_1352, predictedPos.field_1351, predictedPos.field_1350);
                           class_2338[] candidates = this.headTrap.getValue()
                              ? new class_2338[]{placePos, placePos.method_10084()}
                              : new class_2338[]{placePos};
                           Rotation bestRotation = null;
                           class_3965 bestHit = null;
                           double bestAngle = Double.MAX_VALUE;
                           Rotation fallbackRotation = null;
                           class_243 eyePos = mc.field_1724.method_33571();
                           double reach = PlayerInteractions.getReachDistance();
                           float playerYaw = mc.field_1724.method_36454();
                           float playerPitch = mc.field_1724.method_36455();
                           class_2338 feetPos = mc.field_1724.method_24515();
                           class_2338 headPos = feetPos.method_10084();

                           for (class_2338 candidate : candidates) {
                              if (!candidate.equals(feetPos) && !candidate.equals(headPos)) {
                                 class_2680 candidateState = mc.field_1687.method_8320(candidate);
                                 if (candidateState.method_45474() && candidateState.method_26227().method_15769()) {
                                    for (class_2350 direction : class_2350.values()) {
                                       class_2338 neighborPos = candidate.method_10093(direction);
                                       class_2680 neighborState = mc.field_1687.method_8320(neighborPos);
                                       if (!neighborState.method_26215() && !neighborState.method_45474() && neighborState.method_26227().method_15769()) {
                                          class_2350 side = direction.method_10153();
                                          class_243 hitVec = new class_243(
                                             neighborPos.method_10263() + 0.5 + side.method_10148() * 0.5,
                                             neighborPos.method_10264() + 0.5 + side.method_10164() * 0.5,
                                             neighborPos.method_10260() + 0.5 + side.method_10165() * 0.5
                                          );
                                          if (!(eyePos.method_1022(hitVec) > reach)) {
                                             Rotation rotation = Prestige.silentRotationManager.getRotationTowards(hitVec);
                                             float yawDelta = RotationUtil.wrapDegrees(rotation.getYaw() - playerYaw);
                                             if (rotation.isClamped()) {
                                                if (fallbackRotation == null) {
                                                   fallbackRotation = rotation;
                                                }
                                             } else if (RotationUtil.raycastRotation(rotation) instanceof class_3965 rayHit
                                                && rayHit.method_17777().equals(neighborPos)
                                                && rayHit.method_17780() == side
                                                && !(eyePos.method_1022(rayHit.method_17784()) > reach)) {
                                                float pitchDelta = rotation.getPitch() - playerPitch;
                                                double angle = Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
                                                if (angle < bestAngle) {
                                                   bestAngle = angle;
                                                   bestRotation = rotation;
                                                   bestHit = rayHit;
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }

                           if (bestRotation == null) {
                              return fallbackRotation != null ? fallbackRotation : this.restoreAndSkip();
                           } else if (bestHit == null) {
                              return bestRotation;
                           } else {
                              if (InventoryUtil.isHolding(class_1802.field_8786) || this.originalSlot != -1 || noSwap || hotbarSlot == null) {
                                 class_3965 serverHit = this.getMatchingServerHit(bestHit);
                                 if (serverHit == null) {
                                    return bestRotation;
                                 }

                                 bestHit = serverHit;
                              }

                              CobwebPlaceState placeState = this.tryPlace(bestHit, hotbarSlot, inventorySlot, noSwap);
                              if (placeState == CobwebPlaceState.PLACE_SENT) {
                                 this.recordPlacement();
                              } else if (placeState == CobwebPlaceState.INVENTORY_QUEUED) {
                                 this.delayTimer.reset();
                                 this.delay.reroll();
                              }

                              return bestRotation;
                           }
                        }
                     }
                  }
               }
            }
         } else {
            this.releaseSwap();
            return null;
         }
      } else {
         this.releaseSwap();
         return null;
      }
   }

   private class_3965 getMatchingServerHit(class_3965 desiredHit) {
      Rotation serverRotation = Prestige.silentRotationManager.getServerRotation();
      if (serverRotation == null) {
         return null;
      } else if (RotationUtil.raycastRotation(serverRotation) instanceof class_3965 serverHit) {
         if (!serverHit.method_17777().equals(desiredHit.method_17777())) {
            return null;
         } else if (serverHit.method_17780() != desiredHit.method_17780()) {
            return null;
         } else {
            return mc.field_1724.method_33571().method_1022(serverHit.method_17784()) > PlayerInteractions.getReachDistance() ? null : serverHit;
         }
      } else {
         return null;
      }
   }

   private CobwebPlaceState tryPlace(class_3965 hitResult, Integer hotbarSlot, int inventorySlot, boolean noSwap) {
      int selectedSlot = InventoryUtil.getSelectedSlot();
      if (!InventoryUtil.isHolding(class_1802.field_8786)) {
         if (this.originalSlot != -1) {
            if (SwapBackTracker.isOwner(this) && selectedSlot == this.expectedSlot) {
               this.restoreOriginalSlot();
               return CobwebPlaceState.NONE;
            } else {
               if (SwapBackTracker.isOwner(this)) {
                  SwapBackTracker.release(this);
               }

               this.clearSwapState();
               return CobwebPlaceState.NONE;
            }
         } else if (!noSwap && hotbarSlot != null) {
            this.originalSlot = SwapBackTracker.claim(this);
            this.expectedSlot = hotbarSlot;
            this.swapWorld = mc.field_1687;
            InventoryUtil.selectSlot(hotbarSlot);
            Prestige.silentRotationManager.setActedThisTick(true);
            return CobwebPlaceState.HOTBAR_SWAPPED;
         } else if (inventorySlot != -1) {
            if (Prestige.inventorySwapQueue != null) {
               SwapQueueResult swapResult = Prestige.inventorySwapQueue.requestSwapThen(inventorySlot, selectedSlot, () -> {
                  if (this.placeFromInventory(hitResult, inventorySlot, selectedSlot)) {
                     this.recordPlacement();
                  }
               });
               if (swapResult == SwapQueueResult.QUEUED) {
                  return CobwebPlaceState.INVENTORY_QUEUED;
               }

               if (swapResult == SwapQueueResult.REJECTED) {
                  return CobwebPlaceState.NONE;
               }
            } else {
               InventoryUtil.clickSlot(inventorySlot, selectedSlot, class_1713.field_7791);
            }

            return this.placeFromInventory(hitResult, inventorySlot, selectedSlot) ? CobwebPlaceState.PLACE_SENT : CobwebPlaceState.NONE;
         } else {
            return CobwebPlaceState.NONE;
         }
      } else if (this.originalSlot != -1 && (!SwapBackTracker.isOwner(this) || selectedSlot != this.expectedSlot)) {
         if (SwapBackTracker.isOwner(this)) {
            SwapBackTracker.release(this);
         }

         this.clearSwapState();
         return CobwebPlaceState.NONE;
      } else {
         PlayerInteractions.interactBlock(hitResult);
         this.applyAutoSwitchBack();
         return CobwebPlaceState.PLACE_SENT;
      }
   }

   private boolean placeFromInventory(class_3965 hitResult, int inventorySlot, int hotbarSlot) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         PlayerInteractions.interactBlock(hitResult);
         if (this.autoSwitchBack.getValue().equals("Slot")) {
            this.queueSwitchBack(this.autoSwitchSlot.getValue() - 1);
         }

         Prestige.silentRotationManager.scheduleTask(() -> {
            if (mc.field_1724 != null) {
               InventoryUtil.swapSlot(inventorySlot, hotbarSlot);
            }
         });
         return true;
      } else {
         return false;
      }
   }

   private void recordPlacement() {
      if (this.onlyWhenFalling.getValue()) {
         this.websThisFall++;
      }

      this.delayTimer.reset();
      this.delay.reroll();
   }

   private void applyAutoSwitchBack() {
      String var1 = this.autoSwitchBack.getValue();
      switch (var1) {
         case "Slot":
            this.queueSwitchBack(this.autoSwitchSlot.getValue() - 1);
            break;
         case "Original":
            if (this.originalSlot != -1) {
               this.queueSwitchBack(this.originalSlot);
            } else {
               this.releaseSwap();
            }
            break;
         default:
            this.releaseSwap();
      }
   }

   private void queueSwitchBack(int slot) {
      if (slot >= 0 && slot <= 8 && slot != InventoryUtil.getSelectedSlot()) {
         if (this.originalSlot == -1) {
            this.originalSlot = SwapBackTracker.claim(this);
            this.expectedSlot = InventoryUtil.getSelectedSlot();
            this.swapWorld = mc.field_1687;
         }

         if (!SwapBackTracker.isOwner(this)) {
            this.clearSwapState();
         } else {
            this.switchBackSlot = slot;
            this.switchBackPending = true;
            this.scheduleSwitchBack();
         }
      } else {
         this.releaseSwap();
      }
   }

   private void restoreOriginalSlot() {
      if (!this.switchBackPending && this.originalSlot != -1) {
         if (mc.field_1724 == null || mc.field_1687 == null || this.swapWorld != mc.field_1687) {
            this.releaseSwap();
         } else if (!SwapBackTracker.isOwner(this)) {
            this.clearSwapState();
         } else if (this.expectedSlot != -1 && InventoryUtil.getSelectedSlot() != this.expectedSlot) {
            this.releaseSwap();
         } else {
            this.queueSwitchBack(this.originalSlot);
         }
      }
   }

   public boolean processSwitchBack() {
      if (!this.switchBackPending) {
         return false;
      } else if (mc.field_1724 == null || mc.field_1687 == null || this.swapWorld != mc.field_1687) {
         this.releaseSwap();
         return true;
      } else if (!SwapBackTracker.isOwner(this)) {
         this.clearSwapState();
         return true;
      } else if (this.expectedSlot != -1 && InventoryUtil.getSelectedSlot() != this.expectedSlot) {
         this.releaseSwap();
         return true;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return true;
      } else {
         if (InventoryUtil.getSelectedSlot() != this.switchBackSlot) {
            InventoryUtil.selectSlot(this.switchBackSlot);
            Prestige.silentRotationManager.setActedThisTick(true);
         }

         SwapBackTracker.release(this);
         this.clearSwapState();
         return true;
      }
   }

   private Rotation restoreAndSkip() {
      this.restoreOriginalSlot();
      this.processSwitchBack();
      return null;
   }

   private void finishSwitchBack() {
      if (mc.field_1724 != null && mc.field_1687 != null && this.swapWorld == mc.field_1687) {
         this.restoreOriginalSlot();
         if (!this.switchBackPending) {
            this.releaseSwap();
         } else if (SwapBackTracker.isOwner(this) && mc.field_1724 != null && mc.field_1687 != null) {
            if (this.expectedSlot != -1 && InventoryUtil.getSelectedSlot() != this.expectedSlot) {
               this.releaseSwap();
            } else if (Prestige.silentRotationManager.hasActedThisTick()) {
               this.scheduleSwitchBack();
            } else {
               this.processSwitchBack();
            }
         } else {
            this.releaseSwap();
         }
      } else {
         this.releaseSwap();
      }
   }

   public void scheduleSwitchBack() {
      if (!this.switchBackScheduled) {
         this.switchBackScheduled = true;
         Prestige.silentRotationManager.scheduleTask(new CobwebSwitchBackTask(this));
      }
   }

   private void releaseSwap() {
      if (SwapBackTracker.isOwner(this)) {
         SwapBackTracker.release(this);
      }

      this.clearSwapState();
   }

   private void clearSwapState() {
      this.originalSlot = -1;
      this.expectedSlot = -1;
      this.switchBackSlot = -1;
      this.switchBackPending = false;
      this.swapWorld = null;
   }

   private class_243 predictPlacePos(class_1657 enemy) {
      return PositionUtil.getHeightAboveGround(enemy) < 0.3F ? this.predictGroundedPos(enemy) : this.predictAirbornePos(enemy);
   }

   private class_243 predictFallLanding(class_1657 enemy) {
      class_243 pos = PositionUtil.getEntityPos(enemy);
      class_243 lastPos = PositionUtil.getLastPos(enemy);
      class_243 velocity = enemy.method_18798();
      double motionY = Math.min(pos.field_1351 - lastPos.field_1351, velocity.field_1351);
      class_243 motion = new class_243(pos.field_1352 - lastPos.field_1352, motionY, pos.field_1350 - lastPos.field_1350);
      class_238 box = enemy.method_5829();
      double halfWidth = Math.max((box.field_1320 - box.field_1323) / 2.0, 0.15);
      int bottomY = mc.field_1687.method_31607();
      double simX = pos.field_1352;
      double simY = pos.field_1351;
      double simZ = pos.field_1350;

      for (int tick = 0; tick < 80; tick++) {
         double stepX = motion.field_1352 / 4.0;
         double stepY = motion.field_1351 / 4.0;
         double stepZ = motion.field_1350 / 4.0;

         for (int subStep = 0; subStep < 4; subStep++) {
            double nextX = simX + stepX;
            double nextY = simY + stepY;
            double nextZ = simZ + stepZ;
            if (motion.field_1351 <= 0.0 && this.hasGroundBelow(nextX, nextY, nextZ, halfWidth)) {
               return new class_243(nextX, class_3532.method_15357(nextY - 1.0E-4) + 1.0, nextZ);
            }

            simX = nextX;
            simY = nextY;
            simZ = nextZ;
         }

         if (simY <= bottomY) {
            return null;
         }

         motion = motion.method_1023(0.0, 0.08, 0.0).method_18805(0.91, 0.98, 0.91);
      }

      return null;
   }

   private boolean hasGroundBelow(double posX, double posY, double posZ, double halfWidth) {
      int minX = class_3532.method_15357(posX - halfWidth + 0.001);
      int maxX = class_3532.method_15357(posX + halfWidth - 0.001);
      int minZ = class_3532.method_15357(posZ - halfWidth + 0.001);
      int maxZ = class_3532.method_15357(posZ + halfWidth - 0.001);
      int blockY = class_3532.method_15357(posY - 0.001);

      for (int blockX = minX; blockX <= maxX; blockX++) {
         for (int blockZ = minZ; blockZ <= maxZ; blockZ++) {
            class_2338 blockPos = new class_2338(blockX, blockY, blockZ);
            class_2680 state = mc.field_1687.method_8320(blockPos);
            if (!state.method_26215() && !state.method_26220(mc.field_1687, blockPos).method_1110()) {
               return true;
            }
         }
      }

      return false;
   }

   private class_243 predictAirbornePos(class_1657 enemy) {
      class_243 pos = PositionUtil.getEntityPos(enemy);
      class_243 lastPos = PositionUtil.getLastPos(enemy);
      class_243 velocity = enemy.method_18798();
      double motionY = Math.min(pos.field_1351 - lastPos.field_1351, velocity.field_1351);
      class_243 motion = new class_243(pos.field_1352 - lastPos.field_1352, motionY, pos.field_1350 - lastPos.field_1350);
      class_243 previousPos = pos;
      int ticks = this.leadTicks.getValue();
      int bottomY = mc.field_1687.method_31607();

      for (int tick = 0; tick < ticks; tick++) {
         previousPos = pos;
         pos = pos.method_1019(motion);
         class_2338 belowPos = class_2338.method_49637(pos.field_1352, pos.field_1351 - 0.1, pos.field_1350);
         if (!mc.field_1687.method_8320(belowPos).method_26215()) {
            return new class_243(pos.field_1352, belowPos.method_10264() + 1.0, pos.field_1350);
         }

         if (pos.field_1351 <= bottomY) {
            return null;
         }

         motion = motion.method_1023(0.0, 0.08, 0.0).method_18805(0.91, 0.98, 0.91);
      }

      return previousPos;
   }

   private class_243 predictGroundedPos(class_1657 enemy) {
      class_243 pos = PositionUtil.getEntityPos(enemy);
      class_243 lastPos = PositionUtil.getLastPos(enemy);
      class_243 motion = new class_243(pos.field_1352 - lastPos.field_1352, 0.0, pos.field_1350 - lastPos.field_1350);
      int ticks = this.leadTicks.getValue();

      for (int tick = 0; tick < ticks; tick++) {
         pos = pos.method_1031(motion.field_1352, 0.0, motion.field_1350);
         class_2338 belowPos = class_2338.method_49637(pos.field_1352, pos.field_1351 - 0.1, pos.field_1350);
         if (mc.field_1687.method_8320(belowPos).method_26215()) {
            break;
         }

         motion = motion.method_18805(0.999, 1.0, 0.999);
         if (Math.abs(motion.field_1352) < 0.005 && Math.abs(motion.field_1350) < 0.005) {
            break;
         }
      }

      return pos;
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.mode.getValue().equals("Auto") && this.render.getValue()) {
         class_243 predictedPos = this.predictedPlacePos;
         if (predictedPos != null) {
            class_2338 blockPos = class_2338.method_49637(predictedPos.field_1352, predictedPos.field_1351, predictedPos.field_1350);
            this.drawOutline(event, blockPos, this.renderColor.getValue());
            if (this.headTrap.getValue()) {
               this.drawOutline(event, blockPos.method_10084(), this.renderColor.getValue());
            }
         }
      }
   }

   private void drawOutline(Render3DEvent event, class_2338 pos, Color color) {
      CameraMatrices matrices = event.context;
      BufferSource buffers = event.renderer;
      float minX = pos.method_10263();
      float minY = pos.method_10264();
      float minZ = pos.method_10260();
      ShapeRenderer.drawBoxOutline(matrices, buffers, minX, minY, minZ, pos.method_10263() + 1.0F, pos.method_10264() + 1.0F, pos.method_10260() + 1.0F, color);
   }

   private void advanceManualStage() {
      this.delayTimer.reset();
      this.delay.reroll();
      this.manualStage++;
   }
}
