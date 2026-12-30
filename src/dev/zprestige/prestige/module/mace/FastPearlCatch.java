package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.network.PacketSender;
import dev.zprestige.prestige.reflect.MethodAccessor;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.type.FastPearlCatchStage;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1684;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2846;
import net.minecraft.class_2846.class_2847;

public class FastPearlCatch extends Module implements RotationProvider {
   private EnumSetting mode;
   private FloatSetting pearlAngle;
   private FloatSetting offhandPearlAngle;
   private FloatSetting offhandWindChargeAngle;
   private FloatSetting windChargeAngle;
   private BoolSetting swapBack;
   private BoolSetting legitRotate;
   private FloatSetting smoothing;
   private boolean pearlThrown;
   private boolean windChargeThrown;
   private StopWatch pearlTimer = new StopWatch();
   private boolean pearlAimReady;
   private boolean windChargeReady;
   private float originalPitch;
   private float originalYaw;
   private Rotation lockedRotation;
   private boolean rotationSynced;
   private boolean rotationApplied;
   private boolean itemUsed;
   private boolean disableAfterRelease;
   private Object lockWorld;
   private Object trackedWorld;
   private int lastUseTick = Integer.MIN_VALUE;
   private FastPearlCatchStage offhandStage = FastPearlCatchStage.PREP;
   private int originalSlot;
   private int offhandSwapSlot = -1;

   public FastPearlCatch() {
      Bootstrap.pre(this);
      this.pearlAngle.visibleWhen(ignoredPearlAngle -> this.mode.getValue().equals("Swap"));
      this.offhandWindChargeAngle.visibleWhen(ignoredOffhandWindChargeAngle -> this.mode.getValue().equals("Offhand"));
      this.offhandPearlAngle.visibleWhen(ignoredOffhandPearlAngle -> this.mode.getValue().equals("Offhand"));
      this.legitRotate.visibleWhen(ignoredLegitRotate -> this.mode.getValue().equals("Swap"));
      this.smoothing.visibleWhen(ignoredSmoothing -> this.legitRotate.getValue());
      this.swapBack.visibleWhen(ignoredSwapBack -> this.mode.getValue().equals("Swap"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (this.trackedWorld != mc.field_1687) {
         this.resetState();
      }

      if (this.legitRotate.getValue() && this.mode.getValue().equals("Swap")) {
         if (this.isUseKeyActive()) {
            this.pauseForItemUse();
         } else if (!this.pearlThrown) {
            if (RotationUtil.smoothRotate(new Rotation(this.originalYaw, -this.pearlAngle.getValue()), this.smoothing.getValue() / 2.0F, 0.0F, 0.2F)) {
               this.pearlAimReady = true;
            }
         } else if (this.windChargeThrown) {
            if (this.itemUsed) {
               return;
            }

            if (RotationUtil.smoothRotate(new Rotation(this.originalYaw, this.originalPitch), this.smoothing.getValue() / 2.0F, 0.0F, 0.2F)) {
               this.toggle();
            }
         } else {
            this.windChargeReady = true;
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (this.trackedWorld != mc.field_1687) {
         this.resetState();
      }

      boolean usingItem = this.isUseKeyActive();
      if (!Prestige.silentRotationManager.canRotate()) {
         this.resetState();
         return null;
      } else if (usingItem) {
         this.pauseForItemUse();
         return this.itemUsed ? this.lockedRotation : null;
      } else if (this.lockedRotation != null && this.itemUsed) {
         return this.lockedRotation;
      } else if (mc.method_1569() && mc.field_1755 == null) {
         if (this.legitRotate.getValue() && this.mode.getValue().equals("Swap")) {
            int legitPearlSlot = this.pearlThrown ? -1 : this.findPearlSlot();
            int legitWindChargeSlot = this.findWindChargeSlot();
            if ((this.pearlThrown || legitPearlSlot != -1) && legitWindChargeSlot != -1) {
               if (this.pearlAimReady) {
                  Rotation legitPearlRotation = this.lockRotation(new Rotation(this.originalYaw, -this.pearlAngle.getValue()));
                  if (this.throwFromSlot(legitPearlSlot, class_1268.field_5808)) {
                     this.pearlThrown = true;
                     this.pearlAimReady = false;
                     this.pearlTimer.reset();
                  }

                  return legitPearlRotation;
               } else {
                  if (this.windChargeReady) {
                     class_1684 legitPearl = null;
                     int legitYoungestAge = Integer.MAX_VALUE;

                     for (class_1297 legitEntity : mc.field_1687.method_18112()) {
                        if (legitEntity instanceof class_1684 legitOwnPearl
                           && legitOwnPearl.method_24921() == mc.field_1724
                           && legitOwnPearl.field_6012 < legitYoungestAge) {
                           legitYoungestAge = legitOwnPearl.field_6012;
                           legitPearl = legitOwnPearl;
                        }
                     }

                     if (legitPearl == null) {
                        for (class_1297 legitFallbackEntity : mc.field_1687.method_18112()) {
                           if (legitFallbackEntity instanceof class_1684 legitFallbackPearl) {
                              if (legitFallbackPearl.method_24921() == mc.field_1724) {
                                 legitPearl = legitFallbackPearl;
                              }
                              break;
                           }
                        }
                     }

                     if (legitPearl != null) {
                        class_243 legitVelocity = mc.field_1724.method_18798();
                        double legitYawRadians = Math.toRadians(this.originalYaw);
                        class_243 legitForward = new class_243(-Math.sin(legitYawRadians), 0.0, Math.cos(legitYawRadians)).method_1029();
                        float legitForwardSpeed = (float)(
                           legitVelocity.field_1352 * legitForward.field_1352 + legitVelocity.field_1350 * legitForward.field_1350
                        );
                        Rotation legitWindRotation = this.lockRotation(
                           new Rotation(this.originalYaw, -this.windChargeAngle.getValue() + legitForwardSpeed * 1.6F)
                        );
                        if (this.throwFromSlot(legitWindChargeSlot, class_1268.field_5808)) {
                           this.windChargeThrown = true;
                           this.windChargeReady = false;
                           if (this.swapBack.getValue() && this.originalSlot != legitWindChargeSlot) {
                              InventoryUtil.selectSlot(this.originalSlot);
                           }
                        }

                        return new Rotation(legitWindRotation.getYaw(), legitWindRotation.getPitch());
                     }

                     if (this.hasPearlTimedOut()) {
                        this.toggle();
                     }
                  }

                  return null;
               }
            } else {
               this.toggle();
               return null;
            }
         } else if (this.mode.getValue().equals("Offhand")) {
            return this.runOffhandMode();
         } else {
            int pearlSlot = this.pearlThrown ? -1 : this.findPearlSlot();
            int windChargeSlot = this.findWindChargeSlot();
            if ((this.pearlThrown || pearlSlot != -1) && windChargeSlot != -1) {
               if (!this.pearlThrown) {
                  Rotation pearlRotation = this.lockRotation(new Rotation(this.originalYaw, -this.pearlAngle.getValue()));
                  if (this.throwFromSlot(pearlSlot, class_1268.field_5808)) {
                     this.pearlThrown = true;
                     this.pearlTimer.reset();
                  }

                  return pearlRotation;
               } else {
                  class_1684 pearl = null;
                  int youngestAge = Integer.MAX_VALUE;

                  for (class_1297 entity : mc.field_1687.method_18112()) {
                     if (entity instanceof class_1684 ownPearl && ownPearl.method_24921() == mc.field_1724 && ownPearl.field_6012 < youngestAge) {
                        youngestAge = ownPearl.field_6012;
                        pearl = ownPearl;
                     }
                  }

                  if (pearl == null) {
                     for (class_1297 fallbackEntity : mc.field_1687.method_18112()) {
                        if (fallbackEntity instanceof class_1684 fallbackPearl) {
                           if (fallbackPearl.method_24921() == mc.field_1724) {
                              pearl = fallbackPearl;
                           }
                           break;
                        }
                     }
                  }

                  if (pearl != null) {
                     class_243 velocity = mc.field_1724.method_18798();
                     double yawRadians = Math.toRadians(this.originalYaw);
                     class_243 forward = new class_243(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians)).method_1029();
                     float forwardSpeed = (float)(velocity.field_1352 * forward.field_1352 + velocity.field_1350 * forward.field_1350);
                     Rotation windRotation = this.lockRotation(new Rotation(this.originalYaw, -this.windChargeAngle.getValue() + forwardSpeed * 1.6F));
                     if (this.throwFromSlot(windChargeSlot, class_1268.field_5808)) {
                        if (this.swapBack.getValue() && this.originalSlot != windChargeSlot) {
                           InventoryUtil.selectSlot(this.originalSlot);
                        }

                        this.disableAfterRelease = true;
                     }

                     return new Rotation(windRotation.getYaw(), windRotation.getPitch());
                  } else {
                     if (this.hasPearlTimedOut()) {
                        this.toggle();
                     }

                     return null;
                  }
               }
            } else {
               this.toggle();
               return null;
            }
         }
      } else {
         if (!this.itemUsed) {
            this.releaseRotationLock();
         }

         return null;
      }
   }

   private boolean hasPearlTimedOut() {
      return this.pearlTimer.hasElapsed(1500.0F);
   }

   private Rotation runOffhandMode() {
      switch (this.offhandStage) {
         case PREP:
            if (Prestige.silentRotationManager.hasActedThisTick()) {
               return null;
            } else {
               int pearlSlot = this.findPearlSlot();
               int windChargeSlot = this.findWindChargeSlot();
               boolean windChargeInOffhand = InventoryUtil.isHoldingOffhand(class_1802.field_49098);
               if (pearlSlot != -1 && (windChargeInOffhand || windChargeSlot != -1)) {
                  this.originalSlot = InventoryUtil.getSelectedSlot();
                  this.offhandSwapSlot = -1;
                  if (!windChargeInOffhand) {
                     if (InventoryUtil.getSelectedSlot() != windChargeSlot) {
                        InventoryUtil.selectSlot(windChargeSlot);
                        this.syncSelectedSlot();
                     }

                     PacketSender.sendPacket(new class_2846(class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
                     this.offhandSwapSlot = windChargeSlot;
                  }

                  if (InventoryUtil.getSelectedSlot() != pearlSlot) {
                     InventoryUtil.selectSlot(pearlSlot);
                     this.syncSelectedSlot();
                  }

                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.offhandStage = FastPearlCatchStage.PEARL;
                  return this.lockRotation(new Rotation(this.originalYaw, -this.offhandPearlAngle.getValue()));
               }

               this.toggle();
               return null;
            }
         case PEARL:
            int currentPearlSlot = this.findPearlSlot();
            if (currentPearlSlot == -1) {
               this.toggle();
               return null;
            }

            Rotation pearlRotation = this.lockRotation(new Rotation(this.originalYaw, -this.offhandPearlAngle.getValue()));
            if (this.throwFromSlot(currentPearlSlot, class_1268.field_5808)) {
               this.pearlTimer.reset();
               this.offhandStage = FastPearlCatchStage.WIND;
            }

            return pearlRotation;
         case WIND:
            if (this.findThrownPearl() == null) {
               if (this.hasPearlTimedOut()) {
                  this.toggle();
               }

               return null;
            } else {
               class_243 velocity = mc.field_1724.method_18798();
               double yawRadians = Math.toRadians(this.originalYaw);
               class_243 forward = new class_243(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians)).method_1029();
               float forwardSpeed = (float)(velocity.field_1352 * forward.field_1352 + velocity.field_1350 * forward.field_1350);
               Rotation windRotation = this.lockRotation(new Rotation(this.originalYaw, -this.offhandWindChargeAngle.getValue() + forwardSpeed * 1.6F));
               if (!InventoryUtil.isHoldingOffhand(class_1802.field_49098)) {
                  if (this.hasPearlTimedOut()) {
                     this.toggle();
                  }

                  return new Rotation(windRotation.getYaw(), windRotation.getPitch());
               }

               if (this.throwFromSlot(-1, class_1268.field_5810)) {
                  this.offhandStage = FastPearlCatchStage.RESTORE;
               }

               return new Rotation(windRotation.getYaw(), windRotation.getPitch());
            }
         case RESTORE:
            if (Prestige.silentRotationManager.hasActedThisTick()) {
               return null;
            }

            if (this.offhandSwapSlot != -1) {
               if (InventoryUtil.getSelectedSlot() != this.offhandSwapSlot) {
                  InventoryUtil.selectSlot(this.offhandSwapSlot);
                  this.syncSelectedSlot();
               }

               PacketSender.sendPacket(new class_2846(class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
            }

            if (InventoryUtil.getSelectedSlot() != this.originalSlot) {
               InventoryUtil.selectSlot(this.originalSlot);
               this.syncSelectedSlot();
            }

            Prestige.silentRotationManager.setActedThisTick(true);
            this.toggle();
            return null;
         default:
            return null;
      }
   }

   private void syncSelectedSlot() {
      try {
         MethodAccessor.forInstance(mc.field_1761, "syncSelectedSlot", new Class[0]).invoke(mc.field_1761, new Object[0]);
      } catch (Throwable var2) {
      }
   }

   private class_1684 findThrownPearl() {
      class_1684 pearl = null;
      int youngestAge = Integer.MAX_VALUE;

      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity instanceof class_1684 ownPearl && ownPearl.method_24921() == mc.field_1724 && ownPearl.field_6012 < youngestAge) {
            youngestAge = ownPearl.field_6012;
            pearl = ownPearl;
         }
      }

      if (pearl == null) {
         for (class_1297 fallbackEntity : mc.field_1687.method_18112()) {
            if (fallbackEntity instanceof class_1684 fallbackPearl && fallbackPearl.method_24921() == mc.field_1724) {
               pearl = fallbackPearl;
               break;
            }
         }
      }

      return pearl;
   }

   private boolean isUseKeyActive() {
      int currentAge = mc.field_1724.field_6012;
      if (mc.field_1724.method_6115() || mc.field_1690.field_1904.method_1434()) {
         this.lastUseTick = currentAge;
         return true;
      } else if (this.lastUseTick == Integer.MIN_VALUE) {
         return false;
      } else {
         int ticksSinceUse = currentAge - this.lastUseTick;
         if (ticksSinceUse >= 0 && ticksSinceUse <= 1) {
            return true;
         } else {
            this.lastUseTick = Integer.MIN_VALUE;
            return false;
         }
      }
   }

   private void pauseForItemUse() {
      if (!this.itemUsed) {
         this.releaseRotationLock();
      }

      this.pearlAimReady = false;
      this.windChargeReady = false;
   }

   private Rotation lockRotation(Rotation rotation) {
      if (this.lockedRotation == null) {
         this.lockedRotation = new Rotation(rotation.getYaw(), rotation.getPitch());
         this.rotationSynced = false;
         this.rotationApplied = false;
         this.itemUsed = false;
         this.lockWorld = mc.field_1687;
      }

      Prestige.silentRotationManager.tryLockRotation(this, this.lockedRotation);
      return this.lockedRotation;
   }

   private boolean throwFromSlot(int slot, class_1268 hand) {
      if (this.lockedRotation != null && this.rotationSynced && !this.itemUsed && !Prestige.silentRotationManager.hasActedThisTick()) {
         if (slot >= 0) {
            InventoryUtil.selectSlot(slot);
         }

         float previousYaw = mc.field_1724.method_36454();
         float previousPitch = mc.field_1724.method_36455();

         boolean accepted;
         try {
            mc.field_1724.method_36456(this.lockedRotation.getYaw());
            mc.field_1724.method_36457(this.lockedRotation.getPitch());
            accepted = mc.field_1761.method_2919(mc.field_1724, hand).method_23665();
            Prestige.silentRotationManager.setActedThisTick(true);
            this.itemUsed = true;
            if (accepted) {
               mc.field_1724.method_6104(hand);
            }
         } finally {
            mc.field_1724.method_36456(previousYaw);
            mc.field_1724.method_36457(previousPitch);
         }

         return accepted;
      } else {
         return false;
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (this.lockedRotation != null) {
         if (event.getPhase() == EventPhase.PRE) {
            if (!Prestige.silentRotationManager.tryLockRotation(this, this.lockedRotation)) {
               this.rotationApplied = false;
            } else {
               event.setYaw(this.lockedRotation.getYaw());
               event.setPitch(this.lockedRotation.getPitch());
               this.rotationApplied = true;
            }
         } else if (event.getPhase() == EventPhase.POST && this.rotationApplied) {
            this.rotationApplied = false;
            if (Prestige.silentRotationManager.isLockHeldBy(this)) {
               if (this.itemUsed) {
                  boolean shouldDisable = this.disableAfterRelease;
                  this.releaseRotationLock();
                  if (shouldDisable && this.isEnabled()) {
                     this.toggle();
                  }
               } else {
                  this.rotationSynced = true;
               }
            }
         }
      }
   }

   private void releaseRotationLock() {
      Prestige.silentRotationManager.releaseLock(this);
      this.lockedRotation = null;
      this.lockWorld = null;
      this.rotationSynced = false;
      this.rotationApplied = false;
      this.itemUsed = false;
      this.disableAfterRelease = false;
   }

   private void resetState() {
      boolean worldChanged = this.trackedWorld != mc.field_1687;
      this.releaseRotationLock();
      this.pearlThrown = false;
      this.windChargeThrown = false;
      this.pearlAimReady = false;
      this.windChargeReady = false;
      this.offhandStage = FastPearlCatchStage.PREP;
      this.offhandSwapSlot = -1;
      this.pearlTimer.reset();
      this.trackedWorld = mc.field_1687;
      if (worldChanged) {
         this.lastUseTick = Integer.MIN_VALUE;
      }

      if (mc.field_1724 != null) {
         this.originalPitch = mc.field_1724.method_36455();
         this.originalYaw = mc.field_1724.method_36454();
         this.originalSlot = InventoryUtil.getSelectedSlot();
      }
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.lastUseTick = Integer.MIN_VALUE;
      this.resetState();
   }

   private int findPearlSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (!mc.field_1724.method_31548().method_5438(slot).method_7960()
            && mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8634) {
            return slot;
         }
      }

      return -1;
   }

   private int findWindChargeSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (!mc.field_1724.method_31548().method_5438(slot).method_7960() && isWindCharge(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   public static boolean isWindCharge(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49098);
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
      this.resetState();
   }

   @Override
   public void onDisable() {
      this.releaseRotationLock();
      this.trackedWorld = null;
      this.lastUseTick = Integer.MIN_VALUE;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }
}
