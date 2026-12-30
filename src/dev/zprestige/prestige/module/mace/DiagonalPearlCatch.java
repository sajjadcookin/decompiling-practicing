package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.math.MotionState;
import dev.zprestige.prestige.render.PearlThrowSolution;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.DiagonalPearlState;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public class DiagonalPearlCatch extends Module implements RotationProvider {
   private EnumSetting mode;
   private FloatSetting windChargeDelay;
   private BoolSetting silentAim;
   private FloatSetting maxYawDelta;
   private DiagonalPearlState state = DiagonalPearlState.IDLE;
   private int ticksUntilWindCharge;
   private List pearlPath;
   private PearlThrowSolution solution;
   private StopWatch pearlTimer = new StopWatch();
   private boolean macroPearlThrown;
   private Rotation lockedRotation;
   private boolean rotationSynced;
   private boolean rotationApplied;
   private boolean itemUsed;
   private boolean disableAfterRelease;
   private Object lockWorld;
   private Object trackedWorld;

   public DiagonalPearlCatch() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      this.resetState();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.resetState();
      this.trackedWorld = null;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private void resetState() {
      this.state = DiagonalPearlState.IDLE;
      this.ticksUntilWindCharge = 0;
      this.pearlPath = null;
      this.solution = null;
      this.macroPearlThrown = false;
      this.pearlTimer.reset();
      this.releaseRotationLock();
      this.trackedWorld = mc.field_1687;
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.resetState();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.trackedWorld != mc.field_1687) {
         this.resetState();
      }

      if (!Prestige.silentRotationManager.canRotate()) {
         this.resetState();
      } else if (mc.field_1724 != null && mc.field_1687 != null && mc.method_1569() && mc.field_1755 == null) {
         int windChargeSlot = this.findHotbarSlot(windChargeCandidate -> !windChargeCandidate.method_7960() && InventoryUtil.isWindCharge(windChargeCandidate));
         if (windChargeSlot == -1) {
            this.toggle();
         } else {
            boolean needsPearl = this.mode.getValue().equals("Macro")
               ? !this.macroPearlThrown
               : this.state == DiagonalPearlState.IDLE || this.state == DiagonalPearlState.THROW_PEARL;
            int pearlSlot = -1;
            if (needsPearl) {
               pearlSlot = this.findHotbarSlot(pearlCandidate -> !pearlCandidate.method_7960() && pearlCandidate.method_7909() == class_1802.field_8634);
               if (pearlSlot == -1) {
                  this.toggle();
                  return;
               }
            }

            if (this.mode.getValue().equals("Macro")) {
               this.runMacroMode(pearlSlot, windChargeSlot);
            } else {
               this.runTrajectoryMode(pearlSlot, windChargeSlot);
            }
         }
      } else if (!this.itemUsed) {
         this.releaseRotationLock();
      }
   }

   private void runMacroMode(int pearlSlot, int windChargeSlot) {
      if (!this.macroPearlThrown) {
         if (this.throwFromSlot(pearlSlot, this.getViewRotation())) {
            this.macroPearlThrown = true;
            this.pearlTimer.reset();
         }
      } else if (this.pearlTimer.hasElapsed(this.windChargeDelay.getValue()) && this.throwFromSlot(windChargeSlot, this.getViewRotation())) {
         this.disableAfterRelease = true;
      }
   }

   private void runTrajectoryMode(int pearlSlot, int windChargeSlot) {
      switch (this.state) {
         case IDLE:
            if (!this.solveIntercept(this.getViewRotation())) {
               this.toggle();
               return;
            }

            this.state = DiagonalPearlState.THROW_PEARL;
            break;
         case THROW_PEARL:
            if (this.rotationSynced && !this.itemUsed && !Prestige.silentRotationManager.hasActedThisTick() && !this.solveIntercept(this.lockedRotation)) {
               this.toggle();
               return;
            }

            if (this.throwFromSlot(pearlSlot, this.getViewRotation())) {
               this.ticksUntilWindCharge = this.solution.throwTick;
               this.state = this.ticksUntilWindCharge > 0 ? DiagonalPearlState.WAIT_FOR_LAUNCH : DiagonalPearlState.THROW_WIND_CHARGE;
            }
            break;
         case WAIT_FOR_LAUNCH:
            if (--this.ticksUntilWindCharge <= 0) {
               this.state = DiagonalPearlState.THROW_WIND_CHARGE;
               this.throwWindCharge(windChargeSlot);
            }
            break;
         case THROW_WIND_CHARGE:
            this.throwWindCharge(windChargeSlot);
      }
   }

   private void throwWindCharge(int windChargeSlot) {
      if (!this.throwFromSlot(windChargeSlot, this.getWindChargeRotation()) && !this.itemUsed) {
         this.toggle();
      } else {
         this.disableAfterRelease = true;
      }
   }

   @Override
   public Rotation provideRotation() {
      if (this.trackedWorld != mc.field_1687) {
         this.resetState();
      }

      if (!Prestige.silentRotationManager.canRotate()) {
         this.resetState();
         return null;
      } else if (this.lockedRotation != null) {
         return this.lockedRotation;
      } else if (!this.mode.getValue().equals("Macro")) {
         if (this.state == DiagonalPearlState.THROW_PEARL) {
            return this.lockRotation(this.getViewRotation());
         } else if (this.state != DiagonalPearlState.WAIT_FOR_LAUNCH) {
            return this.state == DiagonalPearlState.THROW_WIND_CHARGE ? this.lockRotation(this.getWindChargeRotation()) : null;
         } else {
            Rotation interceptRotation = this.getInterceptRotation();
            return interceptRotation == null && this.ticksUntilWindCharge > 2
               ? null
               : this.lockRotation(interceptRotation != null ? interceptRotation : this.getViewRotation());
         }
      } else {
         return this.macroPearlThrown && !(this.pearlTimer.getElapsed() + 55.0F >= this.windChargeDelay.getValue())
            ? null
            : this.lockRotation(this.getViewRotation());
      }
   }

   private Rotation getInterceptRotation() {
      if (!this.mode.getValue().equals("Trajectory")) {
         return null;
      } else if (!this.silentAim.getValue()) {
         return null;
      } else if (mc.field_1724 == null) {
         return null;
      } else if (this.solution == null) {
         return null;
      } else if (this.state != DiagonalPearlState.WAIT_FOR_LAUNCH && this.state != DiagonalPearlState.THROW_WIND_CHARGE) {
         return null;
      } else {
         return Math.abs(RotationUtil.wrapDegrees(this.solution.yaw - mc.field_1724.method_36454())) > this.maxYawDelta.getValue()
            ? null
            : new Rotation(this.solution.yaw, this.solution.pitch);
      }
   }

   private Rotation getWindChargeRotation() {
      Rotation interceptRotation = this.getInterceptRotation();
      return interceptRotation != null ? interceptRotation : this.getViewRotation();
   }

   private Rotation getViewRotation() {
      return new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455());
   }

   private boolean solveIntercept(Rotation pearlRotation) {
      List playerStates = this.simulatePlayerMotion(mc.field_1724.method_33571(), mc.field_1724.method_18798(), mc.field_1724.method_24828(), 17);
      this.pearlPath = this.simulatePearlPath((MotionState)playerStates.get(0), pearlRotation.getYaw(), pearlRotation.getPitch());
      this.solution = this.findBestIntercept(playerStates, this.pearlPath);
      return this.solution != null;
   }

   private boolean throwFromSlot(int slot, Rotation rotation) {
      if (Prestige.silentRotationManager.hasActedThisTick()) {
         return false;
      } else {
         Rotation throwRotation = this.lockRotation(rotation);
         if (this.rotationSynced && !this.itemUsed) {
            InventoryUtil.selectSlot(slot);
            float previousYaw = mc.field_1724.method_36454();
            float previousPitch = mc.field_1724.method_36455();

            boolean success;
            try {
               mc.field_1724.method_36456(throwRotation.getYaw());
               mc.field_1724.method_36457(throwRotation.getPitch());
               boolean used = PlayerInteractions.interactItem(class_1268.field_5808);
               this.itemUsed = true;
               success = used;
            } finally {
               mc.field_1724.method_36456(previousYaw);
               mc.field_1724.method_36457(previousPitch);
            }

            return success;
         } else {
            return false;
         }
      }
   }

   private Rotation lockRotation(Rotation requestedRotation) {
      if (this.lockedRotation == null) {
         float adjustedYaw = requestedRotation.getYaw();
         if (mc.field_1724 != null) {
            adjustedYaw = mc.field_1724.method_36454() + RotationUtil.wrapDegrees(adjustedYaw - mc.field_1724.method_36454());
         }

         this.lockedRotation = new Rotation(adjustedYaw, requestedRotation.getPitch());
         this.rotationSynced = false;
         this.rotationApplied = false;
         this.itemUsed = false;
         this.lockWorld = mc.field_1687;
      }

      Prestige.silentRotationManager.tryLockRotation(this, this.lockedRotation);
      return this.lockedRotation;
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

   private int findHotbarSlot(Predicate filter) {
      for (int slot = 0; slot < 9; slot++) {
         if (filter.test(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private static class_243 computeLaunchVelocity(class_243 direction, double speed, class_243 shooterVelocity, boolean shooterOnGround) {
      return direction.method_1021(speed)
         .method_1031(shooterVelocity.field_1352, shooterOnGround ? 0.0 : shooterVelocity.field_1351, shooterVelocity.field_1350);
   }

   private List simulatePlayerMotion(class_243 startPos, class_243 startVelocity, boolean onGround, int ticks) {
      ArrayList states = new ArrayList(ticks + 1);
      class_243 pos = startPos;
      class_243 velocity = startVelocity;
      states.add(new MotionState(startPos, startVelocity, onGround));

      for (int tick = 0; tick < ticks; tick++) {
         pos = pos.method_1019(velocity);
         velocity = new class_243(velocity.field_1352 * 0.91, (velocity.field_1351 - 0.08) * 0.98, velocity.field_1350 * 0.91);
         states.add(new MotionState(pos, velocity, false));
      }

      return states;
   }

   private List simulatePearlPath(MotionState shooter, float yaw, float pitch) {
      ArrayList path = new ArrayList(31);
      class_243 velocity = computeLaunchVelocity(directionFromRotation(yaw, pitch), 1.5, shooter.velocity, shooter.onGround);
      class_243 pos = shooter.pos;
      path.add(pos);

      for (int tick = 0; tick < 30; tick++) {
         pos = pos.method_1019(velocity);
         velocity = velocity.method_1021(0.99).method_1023(0.0, 0.03, 0.0);
         path.add(pos);
         if (pos.field_1351 < shooter.pos.field_1351 - 256.0) {
            break;
         }
      }

      return path;
   }

   private List simulateWindChargePath(MotionState shooter, float yaw, float pitch, int ticks) {
      ArrayList path = new ArrayList(ticks + 1);
      class_243 velocity = computeLaunchVelocity(directionFromRotation(yaw, pitch), 1.5, shooter.velocity, shooter.onGround);
      class_243 pos = shooter.pos;
      path.add(pos);

      for (int tick = 0; tick < ticks; tick++) {
         pos = pos.method_1019(velocity);
         velocity = velocity.method_1021(0.99);
         path.add(pos);
      }

      return path;
   }

   private PearlThrowSolution findBestIntercept(List playerStates, List pearlPositions) {
      PearlThrowSolution best = null;
      double bestMiss = Double.MAX_VALUE;
      int pearlTickCount = pearlPositions.size();
      int stateCount = playerStates.size();

      for (int throwTick = 2; throwTick <= 15 && throwTick < pearlTickCount - 1 && throwTick < stateCount; throwTick++) {
         MotionState throwState = (MotionState)playerStates.get(throwTick);

         for (int pearlTick = throwTick + 1; pearlTick < pearlTickCount; pearlTick++) {
            class_243 pearlPos = (class_243)pearlPositions.get(pearlTick);
            int flightTicks = pearlTick - throwTick;
            class_243 toPearl = pearlPos.method_1020(throwState.pos);
            if (!(toPearl.method_1027() < 1.0E-6)) {
               class_243 aimVector = toPearl.method_1020(
                  (throwState.onGround ? new class_243(throwState.velocity.field_1352, 0.0, throwState.velocity.field_1350) : throwState.velocity)
                     .method_1021(flightTicks)
               );
               float baseYaw = (float)Math.toDegrees(Math.atan2(-aimVector.field_1352, aimVector.field_1350));
               double horizontalDist = Math.sqrt(aimVector.field_1352 * aimVector.field_1352 + aimVector.field_1350 * aimVector.field_1350);
               float basePitch = (float)Math.toDegrees(-Math.atan2(aimVector.field_1351, horizontalDist));

               for (float pitch = basePitch - 5.0F; pitch <= basePitch + 5.0F; pitch += 0.5F) {
                  for (float yaw = baseYaw - 5.0F; yaw <= baseYaw + 5.0F; yaw += 0.5F) {
                     PearlThrowSolution candidate = this.evaluateIntercept(throwState, pearlPositions, throwTick, flightTicks, yaw, pitch);
                     if (candidate != null && candidate.missDistance < bestMiss) {
                        bestMiss = candidate.missDistance;
                        best = candidate;
                     }
                  }
               }
            }
         }
      }

      if (best == null) {
         return null;
      } else {
         MotionState refineState = (MotionState)playerStates.get(best.throwTick);

         for (float refinePitch = best.pitch - 0.5F; refinePitch <= best.pitch + 0.5F; refinePitch += 0.05F) {
            for (float refineYaw = best.yaw - 1.0F; refineYaw <= best.yaw + 1.0F; refineYaw += 0.1F) {
               PearlThrowSolution refined = this.evaluateRefinedIntercept(refineState, pearlPositions, best.throwTick, refineYaw, refinePitch);
               if (refined != null && refined.missDistance < best.missDistance) {
                  best = refined;
               }
            }
         }

         return best.missDistance > 0.4 ? null : best;
      }
   }

   private PearlThrowSolution evaluateIntercept(MotionState throwState, List pearlPositions, int throwTick, int flightTicks, float yaw, float pitch) {
      List windPath = this.simulateWindChargePath(throwState, yaw, pitch, flightTicks + 4);
      double bestDistanceSq = Double.MAX_VALUE;
      int closestTick = throwTick;

      for (int step = 1; step < windPath.size(); step++) {
         int pearlTick = throwTick + step;
         if (pearlTick >= pearlPositions.size()) {
            break;
         }

         double distanceSq = ((class_243)windPath.get(step)).method_1025((class_243)pearlPositions.get(pearlTick));
         if (distanceSq < bestDistanceSq) {
            bestDistanceSq = distanceSq;
            closestTick = pearlTick;
         }
      }

      return bestDistanceSq == Double.MAX_VALUE ? null : new PearlThrowSolution(throwTick, yaw, pitch, Math.sqrt(bestDistanceSq), closestTick);
   }

   private PearlThrowSolution evaluateRefinedIntercept(MotionState throwState, List pearlPositions, int throwTick, float yaw, float pitch) {
      int remainingTicks = pearlPositions.size() - throwTick;
      if (remainingTicks <= 1) {
         return null;
      } else {
         List windPath = this.simulateWindChargePath(throwState, yaw, pitch, remainingTicks);
         double bestDistanceSq = Double.MAX_VALUE;
         int closestTick = throwTick;

         for (int step = 1; step < windPath.size(); step++) {
            int pearlTick = throwTick + step;
            if (pearlTick >= pearlPositions.size()) {
               break;
            }

            double distanceSq = ((class_243)windPath.get(step)).method_1025((class_243)pearlPositions.get(pearlTick));
            if (distanceSq < bestDistanceSq) {
               bestDistanceSq = distanceSq;
               closestTick = pearlTick;
            }
         }

         return bestDistanceSq == Double.MAX_VALUE ? null : new PearlThrowSolution(throwTick, yaw, pitch, Math.sqrt(bestDistanceSq), closestTick);
      }
   }

   private static class_243 directionFromRotation(float yaw, float pitch) {
      float yawRad = (float)Math.toRadians(yaw);
      float pitchRad = (float)Math.toRadians(pitch);
      double dirX = -class_3532.method_15374(yawRad) * class_3532.method_15362(pitchRad);
      double dirY = -class_3532.method_15374(pitchRad);
      double dirZ = class_3532.method_15362(yawRad) * class_3532.method_15362(pitchRad);
      double length = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
      return length < 1.0E-9 ? new class_243(0.0, 0.0, 1.0) : new class_243(dirX / length, dirY / length, dirZ / length);
   }
}
