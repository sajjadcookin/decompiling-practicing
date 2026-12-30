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
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.HandleBlockBreakingEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.math.ObbyCrystalCandidate;
import dev.zprestige.prestige.render.BufferSource;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.render.SwapBackTracker;
import dev.zprestige.prestige.render.ToggleAnimation;
import dev.zprestige.prestige.type.Easing;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.type.ObbyCrystalState;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2879;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_640;
import net.minecraft.class_2338.class_2339;

public class AutoObbyCrystal extends Module implements RotationProvider {
   private FloatSetting targetRange;
   private FloatSetting minDamage;
   private FloatSetting maxSelfDamage;
   private BoolSetting antiSuicide;
   private EnumSetting breakMode;
   private BoolSetting rotateSilently;
   private BoolSetting swapBack;
   private BoolSetting render;
   private BoolSetting advanced;
   private FloatSetting maxTargetDistance;
   private RangeSetting placeDelay;
   private RangeSetting breakDelay;
   private RangeSetting firstActionDelay;
   private IntSetting midSequenceMovementTolerance;
   private FloatSetting midSequenceDamageTolerance;
   private BoolSetting debugAborts;
   private BoolSetting fastSwap;
   private FloatSetting silentAimFov;
   private EnumSetting momentumMode;
   private FloatSetting momentumWeight;
   private FloatSetting yawChangeWeight;
   private FloatSetting yawChangeCap;
   private BoolSetting prefer1x1;
   private BoolSetting preferExistingObby;
   private BoolSetting onlyExistingObby;
   private IntSetting pathLookahead;
   private BoolSetting predictTarget;
   private FloatSetting predictTicks;
   private FloatSetting predictPingBonus;
   private FloatSetting predictMaxOffset;
   private BoolSetting predictSelf;
   private FloatSetting selfPredictTicks;
   private FloatSetting selfPredictMaxOffset;
   private FloatSetting reach;
   private BoolSetting renderTarget;
   private BoolSetting renderPlacement;
   private BoolSetting renderCandidates;
   private IntSetting maxCandidates;
   private ColorSetting obsidianColor;
   private ColorSetting crystalColor;
   private ColorSetting targetColor;
   private ColorSetting candidateColor;
   public static boolean sequenceActive;
   private ObbyCrystalState state = ObbyCrystalState.IDLE;
   private StopWatch placeTimer = new StopWatch();
   private StopWatch breakTimer = new StopWatch();
   private StopWatch stageTimer = new StopWatch();
   private StopWatch firstActionTimer = new StopWatch();
   private boolean actedThisSequence;
   private boolean obsidianJustPlaced;
   private class_1657 target;
   private class_2338 basePos;
   private class_2338 supportPos;
   private class_2350 placeSide;
   private class_243 hitVec;
   private class_2338 targetStartPos;
   private int swapBackSlot = -1;
   private boolean breakTimeoutRetried;
   private boolean crystalOutOfReach;
   private int lastAttackedCrystalId = -1;
   private List candidates = new ArrayList();
   private class_243 serverEyePos;
   private class_1297 trackedEntity;
   private class_243 trackedLastPos;
   private class_243 trackedVelocity = class_243.field_1353;
   private long trackedLastTime = Long.MIN_VALUE;
   private ToggleAnimation targetFade = new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT);
   private ToggleAnimation placementFade = new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT);
   private LinkedHashMap candidateFades = new LinkedHashMap();
   private HashSet renderedCandidates = new HashSet();
   private class_2338 lastTargetPos;
   private class_2338 lastBasePos;
   private int targetDrift;
   private StopWatch errorNotifyTimer = new StopWatch();

   public AutoObbyCrystal() {
      Bootstrap.pre(this);
      this.maxTargetDistance.visibleWhen(ignored -> this.advanced.getValue());
      this.silentAimFov.visibleWhen(ignored -> this.advanced.getValue() && this.rotateSilently.getValue());
      this.firstActionDelay.visibleWhen(ignored -> this.advanced.getValue());
      this.predictTarget.visibleWhen(ignored -> this.advanced.getValue());
      this.predictPingBonus.visibleWhen(ignored -> this.advanced.getValue() && this.predictTarget.getValue());
      this.renderTarget.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue());
      this.reach.visibleWhen(ignored -> this.advanced.getValue());
      this.predictTicks.visibleWhen(ignored -> this.advanced.getValue() && this.predictTarget.getValue());
      this.midSequenceDamageTolerance.visibleWhen(ignored -> this.advanced.getValue());
      this.debugAborts.visibleWhen(ignored -> this.advanced.getValue());
      this.candidateColor.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue() && this.renderCandidates.getValue());
      this.crystalColor.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue() && this.renderPlacement.getValue());
      this.targetColor.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue() && this.renderTarget.getValue());
      this.yawChangeWeight.visibleWhen(ignored -> this.advanced.getValue());
      this.predictMaxOffset.visibleWhen(ignored -> this.advanced.getValue() && this.predictTarget.getValue());
      this.selfPredictTicks.visibleWhen(ignored -> this.advanced.getValue() && this.predictSelf.getValue());
      this.breakDelay.visibleWhen(ignored -> this.advanced.getValue());
      this.yawChangeCap.visibleWhen(ignored -> this.advanced.getValue() && this.yawChangeWeight.getValue() > 0.0F);
      this.selfPredictMaxOffset.visibleWhen(ignored -> this.advanced.getValue() && this.predictSelf.getValue());
      this.midSequenceMovementTolerance.visibleWhen(ignored -> this.advanced.getValue());
      this.fastSwap.visibleWhen(ignored -> this.advanced.getValue());
      this.momentumMode.visibleWhen(ignored -> this.advanced.getValue());
      this.onlyExistingObby.visibleWhen(ignored -> this.advanced.getValue());
      this.renderCandidates.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue());
      this.momentumWeight.visibleWhen(ignored -> this.advanced.getValue() && !this.momentumMode.getValue().equals("None"));
      this.obsidianColor.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue() && this.renderPlacement.getValue());
      this.placeDelay.visibleWhen(ignored -> this.advanced.getValue());
      this.maxCandidates.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue() && this.renderCandidates.getValue());
      this.preferExistingObby.visibleWhen(ignored -> this.advanced.getValue());
      this.pathLookahead.visibleWhen(ignored -> this.advanced.getValue());
      this.prefer1x1.visibleWhen(ignored -> this.advanced.getValue());
      this.renderPlacement.visibleWhen(ignored -> this.advanced.getValue() && this.render.getValue());
      this.predictSelf.visibleWhen(ignored -> this.advanced.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      this.resetState();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      if (this.swapBackSlot != -1 && this.swapBack.getValue() && Prestige.silentRotationManager.hasActedThisTick()) {
         Prestige.silentRotationManager.scheduleSlotSwitch(this.swapBackSlot);
         SwapBackTracker.release(this);
         this.swapBackSlot = -1;
      }

      this.restoreSwapSlot();
      this.resetState();
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Override
   public int getRotationPriority() {
      return 30;
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.resetState();
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (this.state != ObbyCrystalState.IDLE
         && (
            !this.breakMode.getValue().equals("Manual")
               || this.state != ObbyCrystalState.BREAK_CRYSTAL
               || !(mc.field_1765 instanceof class_3966 entityHit && entityHit.method_17782() instanceof class_1511)
         )) {
         event.cancel();
      }
   }

   @Subscribe
   public void onHandleBlockBreaking(HandleBlockBreakingEvent event) {
      if (this.state != ObbyCrystalState.IDLE) {
         event.cancel();
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.state != ObbyCrystalState.IDLE) {
         event.cancel();
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (event.getPhase() == EventPhase.PRE && mc.field_1724 != null) {
         this.serverEyePos = mc.field_1724.method_33571();
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && mc.field_1724 != null && mc.field_1687 != null) {
         float pulse = getPulse();
         boolean showTarget = this.renderTarget.getValue() && this.target != null;
         if (showTarget) {
            this.lastTargetPos = this.target.method_24515();
         }

         float targetProgress = updateFade(this.targetFade, showTarget);
         if (this.renderTarget.getValue() && targetProgress > 0.01F && this.lastTargetPos != null) {
            Color targetBoxColor = fadeColor(this.targetColor.getValue(), targetProgress, pulse);
            if (targetBoxColor.getAlpha() > 0) {
               this.drawOutline(event, this.lastTargetPos, targetBoxColor);
               this.drawOutline(event, this.lastTargetPos.method_10084(), targetBoxColor);
            }
         }

         boolean showPlacement = this.renderPlacement.getValue() && this.basePos != null;
         if (showPlacement) {
            this.lastBasePos = this.basePos;
         }

         float placementProgress = updateFade(this.placementFade, showPlacement);
         if (this.renderPlacement.getValue() && placementProgress > 0.01F && this.lastBasePos != null) {
            boolean hasBase = BlockUtil.isOf(this.lastBasePos, class_2246.field_10540) || BlockUtil.isOf(this.lastBasePos, class_2246.field_9987);
            this.drawBox(event, this.lastBasePos, fadeColor(this.obsidianColor.getValue(), placementProgress, pulse), !hasBase, pulse);
            this.drawBox(event, this.lastBasePos.method_10084(), fadeColor(this.crystalColor.getValue(), placementProgress, pulse), true, pulse);
         }

         this.renderedCandidates.clear();
         boolean showCandidates = this.renderCandidates.getValue();
         if (showCandidates && this.state == ObbyCrystalState.IDLE && !this.candidates.isEmpty()) {
            int count = Math.min(this.candidates.size(), this.maxCandidates.getValue());
            Color color = this.candidateColor.getValue();

            for (int index = 0; index < count; index++) {
               class_2338 candidatePos = ((ObbyCrystalCandidate)this.candidates.get(index)).basePos.method_10084();
               this.renderedCandidates.add(candidatePos);
               ToggleAnimation fade = this.candidateFades.computeIfAbsent(candidatePos, ignored -> new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT));
               if (!fade.getState()) {
                  fade.setState(true);
               }

               int alpha = scaleAlpha(Math.max(30, color.getAlpha() - color.getAlpha() * index / Math.max(1, count)), fade.getProgress(), pulse);
               if (alpha > 0) {
                  this.drawOutline(event, candidatePos, new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
               }
            }
         }

         Iterator iterator = this.candidateFades.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry entry = (Entry)iterator.next();
            if (!this.renderedCandidates.contains(entry.getKey())) {
               ToggleAnimation staleFade = (ToggleAnimation)entry.getValue();
               if (staleFade.getState()) {
                  staleFade.setState(false);
               }

               float progress = staleFade.getProgress();
               if (progress < 0.01F) {
                  iterator.remove();
               } else if (showCandidates) {
                  Color staleColor = this.candidateColor.getValue();
                  int staleAlpha = scaleAlpha(30, progress, pulse);
                  if (staleAlpha > 0) {
                     this.drawOutline(
                        event, (class_2338)entry.getKey(), new Color(staleColor.getRed(), staleColor.getGreen(), staleColor.getBlue(), staleAlpha)
                     );
                  }
               }
            }
         }
      }
   }

   private static float getPulse() {
      return 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() / 900.0 * (Math.PI * 2));
   }

   private static float updateFade(ToggleAnimation animation, boolean visible) {
      if (animation.getState() != visible) {
         animation.setState(visible);
      }

      return animation.getProgress();
   }

   private static int scaleAlpha(int alpha, float progress, float pulse) {
      return Math.max(0, Math.min(255, Math.round(alpha * progress * (0.6F + 0.4F * pulse))));
   }

   private static Color fadeColor(Color color, float progress, float pulse) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), scaleAlpha(color.getAlpha(), progress, pulse));
   }

   private void drawOutline(Render3DEvent event, class_2338 pos, Color color) {
      CameraMatrices matrices = event.context;
      BufferSource buffers = event.renderer;
      float minX = pos.method_10263();
      float minY = pos.method_10264();
      float minZ = pos.method_10260();
      ShapeRenderer.drawBoxOutline(matrices, buffers, minX, minY, minZ, pos.method_10263() + 1.0F, pos.method_10264() + 1.0F, pos.method_10260() + 1.0F, color);
   }

   private void drawBox(Render3DEvent event, class_2338 pos, Color color, boolean filled, float pulse) {
      if (filled) {
         Color fillColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(1, color.getAlpha() / 4));
         float inflate = 0.01F * pulse;
         ShapeRenderer.drawFilledBox(
            event.context,
            event.renderer,
            pos.method_10263() - inflate,
            pos.method_10264() - inflate,
            pos.method_10260() - inflate,
            pos.method_10263() + 1.0F + inflate,
            pos.method_10264() + 1.0F + inflate,
            pos.method_10260() + 1.0F + inflate,
            fillColor
         );
      }

      this.drawOutline(event, pos, color);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
         sequenceActive = false;
      } else if (AutoHitCrystal.active) {
         if (this.state != ObbyCrystalState.IDLE) {
            this.abort("AutoHitCrystal enabled");
         }

         this.restoreSwapSlot();
         sequenceActive = false;
      } else {
         this.trackVelocity(this.target != null ? this.target : TargetSelector.getClosestEnemy());
         if (this.state != ObbyCrystalState.IDLE && !this.isTargetValid()) {
            this.abort("invalid target");
         }

         if (this.state != ObbyCrystalState.IDLE && this.hasTargetMoved()) {
            this.abort("targetMoved d=" + this.targetDrift);
         }

         if (this.state != ObbyCrystalState.IDLE && this.stageTimer.hasElapsed(this.getStageTimeout())) {
            if (this.state == ObbyCrystalState.BREAK_CRYSTAL && !this.breakTimeoutRetried) {
               this.breakTimeoutRetried = true;
               this.state = ObbyCrystalState.PLACE_CRYSTAL;
               this.stageTimer.reset();
            } else {
               this.abort("stageTimeout " + (int)this.getStageTimeout() + "ms");
            }
         }

         if (this.state == ObbyCrystalState.IDLE) {
            this.restoreSwapSlot();
            this.startSequence();
         } else if (this.state == ObbyCrystalState.BREAK_CRYSTAL && this.breakMode.getValue().equals("Manual")) {
            if (this.basePos != null && !this.hasCrystalAt(this.basePos.method_10084()) && this.breakTimer.hasElapsedRandom(this.breakDelay)) {
               this.state = ObbyCrystalState.PLACE_CRYSTAL;
               this.stageTimer.reset();
            }
         } else if (!this.rotateSilently.getValue()) {
            if (Prestige.silentRotationManager.hasActedThisTick()) {
               return;
            }

            this.rotateAndAct();
         }

         sequenceActive = this.state != ObbyCrystalState.IDLE;
      }
   }

   private void trackVelocity(class_1297 entity) {
      long worldTime = mc.field_1687.method_75260();
      if (entity == null) {
         this.trackedEntity = null;
         this.trackedLastPos = null;
         this.trackedVelocity = class_243.field_1353;
         this.trackedLastTime = worldTime;
      } else {
         class_243 pos = PositionUtil.getEntityPos(entity);
         if (entity == this.trackedEntity && this.trackedLastPos != null && worldTime - this.trackedLastTime == 1L) {
            this.trackedVelocity = this.trackedVelocity.method_1021(0.5).method_1019(pos.method_1020(this.trackedLastPos).method_1021(0.5));
            this.trackedLastPos = pos;
            this.trackedLastTime = worldTime;
         } else {
            this.trackedEntity = entity;
            this.trackedLastPos = pos;
            this.trackedLastTime = worldTime;
            this.trackedVelocity = class_243.field_1353;
         }
      }
   }

   private class_243 getTargetVelocity() {
      return this.target != null && this.trackedEntity == this.target ? this.trackedVelocity : class_243.field_1353;
   }

   private boolean isTargetMoving() {
      class_243 velocity = this.getTargetVelocity();
      return velocity.field_1352 * velocity.field_1352 + velocity.field_1350 * velocity.field_1350 > 4.0E-4;
   }

   private double getPredictedDamage(class_243 crystalPos, class_243 predictedPos, class_2338 crystalBase, double ignoredDamage) {
      return Prestige.damageCalculator.getCrystalDamageAt(this.target, crystalPos, predictedPos, crystalBase);
   }

   @Override
   public Rotation provideRotation() {
      if (!this.rotateSilently.getValue()) {
         return null;
      } else if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
         return null;
      } else if (this.state == ObbyCrystalState.IDLE || this.basePos == null || this.target == null) {
         return null;
      } else if (AutoHitCrystal.active) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (!this.isActionReady()) {
         return null;
      } else {
         class_243 aimPoint = this.getAimPoint();
         if (this.isOutOfReach(aimPoint)) {
            this.abort("unreachable");
            return null;
         } else if (aimPoint == null) {
            return null;
         } else {
            Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
            rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
            if (Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) > this.silentAimFov.getValue()) {
               this.abort("silentAimFov");
               return null;
            } else if (rotation.isClamped()) {
               return rotation;
            } else {
               this.executeStage(rotation);
               return this.state == ObbyCrystalState.IDLE ? null : rotation;
            }
         }
      }
   }

   private void rotateAndAct() {
      if (this.isActionReady()) {
         class_243 aimPoint = this.getAimPoint();
         if (this.isOutOfReach(aimPoint)) {
            this.abort("unreachable");
         } else if (aimPoint != null) {
            Rotation rotation = RotationUtil.getRotationTo(aimPoint);
            RotationUtil.applyRotation(rotation);
            this.executeStage(rotation);
         }
      }
   }

   private boolean isActionReady() {
      if (!this.actedThisSequence) {
         return this.state == ObbyCrystalState.BREAK_CRYSTAL && this.breakMode.getValue().equals("Manual")
            ? false
            : this.state != ObbyCrystalState.IDLE && this.firstActionTimer.hasElapsedRandom(this.firstActionDelay);
      } else {
         return switch (this.state) {
            case PLACE_OBSIDIAN -> true;
            case PLACE_CRYSTAL -> this.obsidianJustPlaced || this.placeTimer.hasElapsedRandom(this.placeDelay);
            case BREAK_CRYSTAL -> !this.breakMode.getValue().equals("Manual") && this.breakTimer.hasElapsedRandom(this.breakDelay);
            default -> false;
         };
      }
   }

   private class_243 getAimPoint() {
      switch (this.state) {
         case PLACE_OBSIDIAN:
            return this.hitVec;
         case PLACE_CRYSTAL:
            return RaycastUtil.getVisiblePoint(this.basePos);
         case BREAK_CRYSTAL:
            class_1511 crystal = this.findBreakableCrystal();
            return crystal == null ? null : this.getCrystalAimPoint(crystal);
         default:
            return null;
      }
   }

   private boolean isOutOfReach(class_243 aimPoint) {
      if (this.state == ObbyCrystalState.BREAK_CRYSTAL) {
         return this.crystalOutOfReach;
      } else {
         return aimPoint == null
            ? false
            : mc.field_1724.method_33571().method_1022(aimPoint) > 4.4 || this.serverEyePos != null && this.serverEyePos.method_1022(aimPoint) > 4.4;
      }
   }

   private void executeStage(Rotation rotation) {
      switch (this.state) {
         case PLACE_OBSIDIAN:
            this.placeObsidian(rotation);
            break;
         case PLACE_CRYSTAL:
            this.placeCrystal(rotation);
            break;
         case BREAK_CRYSTAL:
            this.breakCrystal(rotation);
      }
   }

   private class_243 getCrystalAimPoint(class_1511 crystal) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_238 box = crystal.method_5829();
      class_243 closest = new class_243(
         class_3532.method_15350(eyePos.field_1352, box.field_1323, box.field_1320),
         class_3532.method_15350(eyePos.field_1351, box.field_1322, box.field_1325),
         class_3532.method_15350(eyePos.field_1350, box.field_1321, box.field_1324)
      );
      class_243 toCenter = box.method_1005().method_1020(closest);
      return toCenter.method_1027() > 1.0E-6 ? closest.method_1019(toCenter.method_1029().method_1021(0.15)) : closest;
   }

   private boolean ensureSlotSelected(int slot) {
      if (InventoryUtil.getSelectedSlot() == slot) {
         return true;
      } else {
         InventoryUtil.selectSlot(slot);
         if (this.fastSwap.getValue()) {
            return true;
         } else {
            Prestige.silentRotationManager.setActedThisTick(true);
            this.stageTimer.reset();
            return false;
         }
      }
   }

   private void placeObsidian(Rotation rotation) {
      if (!BlockUtil.isOf(this.basePos, class_2246.field_10540) && !BlockUtil.isOf(this.basePos, class_2246.field_9987)) {
         if (!BlockUtil.isClickableBlock(this.basePos) && !this.hasBlockingEntity(this.basePos, 1)) {
            Integer obsidianSlot = InventoryUtil.findHotbarSlot(class_1802.field_8281);
            if (obsidianSlot == null) {
               this.failWithError("No obsidian in hotbar.");
               return;
            }

            if (RotationUtil.raycastRotation(rotation) instanceof class_3965 blockHit
               && blockHit.method_17777().equals(this.supportPos)
               && blockHit.method_17777().method_10093(blockHit.method_17780()).equals(this.basePos)) {
               if (this.swapBackSlot == -1) {
                  this.swapBackSlot = SwapBackTracker.claim(this);
               }

               if (!this.ensureSlotSelected(obsidianSlot)) {
                  return;
               }

               this.clickBlock(blockHit);
               this.obsidianJustPlaced = true;
               this.state = ObbyCrystalState.PLACE_CRYSTAL;
               this.stageTimer.reset();
               return;
            }

            return;
         }

         this.abort("base blocked");
      } else {
         this.state = ObbyCrystalState.PLACE_CRYSTAL;
         this.stageTimer.reset();
      }
   }

   private void placeCrystal(Rotation rotation) {
      if (BlockUtil.isOf(this.basePos, class_2246.field_10540) || BlockUtil.isOf(this.basePos, class_2246.field_9987)) {
         class_2338 spawnPos = this.basePos.method_10084();
         if (this.hasCrystalAt(spawnPos)) {
            this.state = ObbyCrystalState.BREAK_CRYSTAL;
            this.stageTimer.reset();
         } else {
            if (mc.field_1687.method_8320(spawnPos).method_26215() && !this.hasBlockingEntity(spawnPos, 2)) {
               class_243 crystalPos = new class_243(this.basePos.method_10263() + 0.5, this.basePos.method_10264() + 1.0, this.basePos.method_10260() + 0.5);
               double rawDamage = Prestige.damageCalculator.getCrystalDamage(this.target, crystalPos, false, this.basePos, false);
               double bestDamage;
               if (this.predictTarget.getValue() && this.isTargetMoving()) {
                  bestDamage = Math.max(rawDamage, this.getPredictedDamage(crystalPos, this.predictTargetPos(), this.basePos, rawDamage));
               } else {
                  bestDamage = rawDamage;
               }

               double selfDamage = Prestige.damageCalculator.getCrystalDamage(mc.field_1724, crystalPos, false, this.basePos, false);
               if (bestDamage < this.minDamage.getValue() * this.midSequenceDamageTolerance.getValue()) {
                  this.abort("re-gate targetDamage " + String.format("%.1f", bestDamage));
                  return;
               }

               if (!(selfDamage > this.maxSelfDamage.getValue().floatValue())
                  && (!this.antiSuicide.getValue() || !(selfDamage >= mc.field_1724.method_6032() + mc.field_1724.method_6067() - 1.0F))) {
                  Integer crystalSlot = InventoryUtil.findHotbarSlot(class_1802.field_8301);
                  if (crystalSlot == null) {
                     this.failWithError("No end crystals in hotbar.");
                     return;
                  }

                  if (RotationUtil.raycastRotation(rotation) instanceof class_3965 blockHit && blockHit.method_17777().equals(this.basePos)) {
                     if (this.swapBackSlot == -1) {
                        this.swapBackSlot = SwapBackTracker.claim(this);
                     }

                     if (!this.ensureSlotSelected(crystalSlot)) {
                        return;
                     }

                     this.clickBlock(blockHit);
                     this.breakTimer.reset();
                     this.breakDelay.reroll();
                     this.obsidianJustPlaced = false;
                     this.state = ObbyCrystalState.BREAK_CRYSTAL;
                     this.stageTimer.reset();
                     return;
                  }

                  return;
               }

               this.abort("re-gate selfDamage " + String.format("%.1f", selfDamage));
               return;
            }

            this.abort("crystal spawn blocked");
         }
      }
   }

   private void breakCrystal(Rotation rotation) {
      class_1511 crystal = this.findBreakableCrystal();
      if (crystal != null) {
         class_238 box = crystal.method_5829();
         if (this.canRayHitBox(box, mc.field_1724.method_33571(), rotation)
            && (this.serverEyePos == null || this.canRayHitBox(box, this.serverEyePos, rotation))) {
            class_243 crystalPos = new class_243(this.basePos.method_10263() + 0.5, this.basePos.method_10264() + 1.0, this.basePos.method_10260() + 0.5);
            double selfDamage = Prestige.damageCalculator.getCrystalDamage(mc.field_1724, crystalPos, false, this.basePos, false);
            if (!(selfDamage > this.maxSelfDamage.getValue().floatValue())
               && (!this.antiSuicide.getValue() || !(selfDamage >= mc.field_1724.method_6032() + mc.field_1724.method_6067() - 1.0F))
               && (!AutoCrystal.active || !(mc.field_1765 instanceof class_3966 entityHit && entityHit.method_17782() == crystal))) {
               if (this.breakMode.getValue().equals("SwapAttack") && this.swapBackSlot != -1 && InventoryUtil.getSelectedSlot() != this.swapBackSlot) {
                  InventoryUtil.selectSlot(this.swapBackSlot);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.stageTimer.reset();
               } else {
                  this.attackCrystal(crystal);
                  this.lastAttackedCrystalId = crystal.method_5628();
                  this.placeTimer.reset();
                  this.placeDelay.reroll();
                  this.breakTimeoutRetried = false;
                  this.state = ObbyCrystalState.PLACE_CRYSTAL;
                  this.stageTimer.reset();
               }
            }
         }
      }
   }

   private void clickBlock(class_3965 blockHit) {
      boolean accepted = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, blockHit).method_23665();
      Prestige.silentRotationManager.setActedThisTick(true);
      this.actedThisSequence = true;
      if (accepted) {
         mc.field_1724.method_6104(class_1268.field_5808);
      }
   }

   private void attackCrystal(class_1297 crystal) {
      mc.method_1562().method_52787(new class_2879(class_1268.field_5808));
      mc.field_1761.method_2918(mc.field_1724, crystal);
      mc.field_1724.method_6104(class_1268.field_5808);
      mc.method_1562().method_52787(new class_2879(class_1268.field_5808));
      Prestige.silentRotationManager.setActedThisTick(true);
      this.actedThisSequence = true;
   }

   private boolean hasCrystalAt(class_2338 pos) {
      if (this.lastAttackedCrystalId != -1 && mc.field_1687.method_8469(this.lastAttackedCrystalId) == null) {
         this.lastAttackedCrystalId = -1;
      }

      class_238 box = new class_238(
         pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1.0, pos.method_10264() + 1.0, pos.method_10260() + 1.0
      );
      return !mc.field_1687.method_8333(null, box, entity -> entity instanceof class_1511 && entity.method_5628() != this.lastAttackedCrystalId).isEmpty();
   }

   private boolean hasBlockingEntity(class_2338 pos, int height) {
      class_238 box = new class_238(
         pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1.0, pos.method_10264() + height, pos.method_10260() + 1.0
      );
      return !mc.field_1687
         .method_8333(
            null, box, entity -> entity instanceof class_1542 ? false : !(entity instanceof class_1511) || entity.method_5628() != this.lastAttackedCrystalId
         )
         .isEmpty();
   }

   private boolean isBlockedOrInPath(class_2338 pos, int height) {
      if (this.hasBlockingEntity(pos, height)) {
         return true;
      } else {
         class_238 box = new class_238(
            pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1.0, pos.method_10264() + height, pos.method_10260() + 1.0
         );
         int lookahead = this.pathLookahead.getValue();
         if (lookahead <= 0) {
            return false;
         } else {
            if (this.target != null) {
               class_243 targetVelocity = this.getTargetVelocity();
               if (targetVelocity.method_1027() > 1.0E-6) {
                  class_238 targetBox = this.target.method_5829();

                  for (int step = 1; step <= lookahead; step++) {
                     if (targetBox.method_997(targetVelocity.method_1021(step)).method_994(box)) {
                        return true;
                     }
                  }
               }
            }

            class_243 selfVelocity = mc.field_1724.method_18798();
            if (selfVelocity.method_1027() > 1.0E-6) {
               class_238 selfBox = mc.field_1724.method_5829();

               for (int selfStep = 1; selfStep <= lookahead; selfStep++) {
                  if (selfBox.method_997(selfVelocity.method_1021(selfStep)).method_994(box)) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   private void startSequence() {
      class_1657 enemy = TargetSelector.getClosestEnemy();
      if (enemy != null && enemy.method_5805() && !(mc.field_1724.method_5739(enemy) > this.targetRange.getValue())) {
         this.target = enemy;
         ObbyCrystalCandidate candidate = this.findBestCandidate();
         if (candidate == null) {
            this.target = null;
         } else {
            this.basePos = candidate.basePos;
            this.supportPos = candidate.supportPos;
            this.placeSide = candidate.placeSide;
            this.hitVec = candidate.hitVec;
            this.targetStartPos = this.target.method_24515();
            this.breakTimeoutRetried = false;
            this.state = candidate.hasCrystal
               ? ObbyCrystalState.BREAK_CRYSTAL
               : (candidate.needsObsidian ? ObbyCrystalState.PLACE_OBSIDIAN : ObbyCrystalState.PLACE_CRYSTAL);
            this.stageTimer.reset();
            this.actedThisSequence = false;
            this.obsidianJustPlaced = false;
            this.firstActionTimer.reset();
            this.firstActionDelay.reroll();
            this.placeTimer.reset();
            this.breakTimer.reset();
            this.placeDelay.reroll();
            this.breakDelay.reroll();
         }
      }
   }

   private class_243 predictTargetPos() {
      class_243 targetPos = PositionUtil.getEntityPos(this.target);
      if (!this.predictTarget.getValue()) {
         return targetPos;
      } else {
         class_243 velocity = this.getTargetVelocity();
         if (velocity.method_1027() < 1.0E-6) {
            return targetPos;
         } else {
            int ping = 0;
            class_640 entry = mc.field_1724.field_3944.method_2871(this.target.method_5667());
            if (entry != null) {
               ping = Math.max(0, entry.method_2959());
            }

            float leadTicks = class_3532.method_15363(this.predictTicks.getValue() + ping / 50.0F * this.predictPingBonus.getValue(), 0.0F, 20.0F);
            class_243 offset = new class_243(velocity.field_1352 * leadTicks, 0.0, velocity.field_1350 * leadTicks);
            double maxOffset = this.predictMaxOffset.getValue().floatValue();
            if (offset.method_1027() > maxOffset * maxOffset) {
               offset = offset.method_1027() > 1.0E-6 ? offset.method_1029().method_1021(maxOffset) : class_243.field_1353;
            }

            return targetPos.method_1019(offset);
         }
      }
   }

   private class_243 predictEyePos() {
      class_243 eyePos = mc.field_1724.method_33571();
      if (!this.predictSelf.getValue()) {
         return eyePos;
      } else {
         class_243 velocity = mc.field_1724.method_18798();
         if (velocity.method_1027() < 1.0E-6) {
            return eyePos;
         } else {
            class_243 offset = new class_243(
               velocity.field_1352 * this.selfPredictTicks.getValue().floatValue(), 0.0, velocity.field_1350 * this.selfPredictTicks.getValue().floatValue()
            );
            double maxOffset = this.selfPredictMaxOffset.getValue().floatValue();
            if (offset.method_1027() > maxOffset * maxOffset) {
               offset = offset.method_1027() > 1.0E-6 ? offset.method_1029().method_1021(maxOffset) : class_243.field_1353;
            }

            return eyePos.method_1019(offset);
         }
      }
   }

   private double getYawChange(class_243 point) {
      Rotation rotation = Prestige.silentRotationManager.getRotationTowards(point);
      return rotation == null ? -1.0 : Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454()));
   }

   private ObbyCrystalCandidate findBestCandidate() {
      class_2338 targetFeet = this.target.method_24515();
      class_243 predictedTargetPos = this.predictTargetPos();
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 predictedEyePos = this.predictEyePos();
      class_243 momentumDir = this.getMomentumDirection(predictedTargetPos);
      float selfHealth = mc.field_1724.method_6032() + mc.field_1724.method_6067();
      boolean usePrediction = this.predictTarget.getValue() && this.isTargetMoving();
      ObbyCrystalCandidate best = null;
      this.candidates.clear();
      class_2339 scanPos = new class_2339();

      for (int offsetX = -4; offsetX <= 4; offsetX++) {
         for (int offsetZ = -4; offsetZ <= 4; offsetZ++) {
            for (int offsetY = -2; offsetY <= 2; offsetY++) {
               scanPos.method_10103(targetFeet.method_10263() + offsetX, targetFeet.method_10264() + offsetY, targetFeet.method_10260() + offsetZ);
               double centerX = scanPos.method_10263() + 0.5;
               double centerY = scanPos.method_10264() + 0.5;
               double centerZ = scanPos.method_10260() + 0.5;
               if (!(eyePos.method_1028(centerX, centerY, centerZ) > 27.5625) || !(predictedEyePos.method_1028(centerX, centerY, centerZ) > 27.5625)) {
                  class_2338 spawnPos = scanPos.method_10084();
                  boolean existingBase = BlockUtil.isOf(scanPos, class_2246.field_10540) || BlockUtil.isOf(scanPos, class_2246.field_9987);
                  boolean crystalPresent = existingBase && this.hasCrystalAt(spawnPos);
                  if (crystalPresent || mc.field_1687.method_8320(spawnPos).method_26215() && !this.isBlockedOrInPath(spawnPos, 2)) {
                     class_2338 base = scanPos.method_10062();
                     class_2338 support = null;
                     class_2350 side = null;
                     class_243 aimPoint;
                     if (existingBase) {
                        if (crystalPresent) {
                           class_243 crystalCenter = new class_243(base.method_10263() + 0.5, base.method_10264() + 1.5, base.method_10260() + 0.5);
                           if (eyePos.method_1022(crystalCenter) > this.reach.getValue().floatValue() + 0.5
                              && predictedEyePos.method_1022(crystalCenter) > this.reach.getValue().floatValue() + 0.5) {
                              continue;
                           }

                           if (this.rotateSilently.getValue()) {
                              Rotation rotation = Prestige.silentRotationManager.getRotationTowards(crystalCenter);
                              if (rotation == null
                                 || Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) > this.silentAimFov.getValue()) {
                                 continue;
                              }
                           }

                           aimPoint = crystalCenter;
                        } else {
                           aimPoint = RaycastUtil.getVisiblePoint(base);
                           if (aimPoint == null || this.rotateSilently.getValue() && !this.canHitSilently(aimPoint, base)) {
                              continue;
                           }
                        }
                     } else {
                        if (this.onlyExistingObby.getValue() || BlockUtil.isClickableBlock(base) || this.isBlockedOrInPath(base, 1)) {
                           continue;
                        }

                        aimPoint = null;
                        double bestSupportDist = Double.MAX_VALUE;

                        for (class_2350 direction : class_2350.values()) {
                           class_2338 neighbor = base.method_10093(direction);
                           if (!mc.field_1687.method_8320(neighbor).method_45474()) {
                              class_2350 opposite = direction.method_10153();
                              class_243 faceCenter = neighbor.method_46558()
                                 .method_1031(opposite.method_10148() * 0.5, opposite.method_10164() * 0.5, opposite.method_10165() * 0.5);
                              double faceDist = eyePos.method_1022(faceCenter);
                              if ((!(faceDist > 4.25) || !(predictedEyePos.method_1022(faceCenter) > 4.25))
                                 && (!this.rotateSilently.getValue() || this.canHitSilently(faceCenter, neighbor))
                                 && faceDist < bestSupportDist) {
                                 bestSupportDist = faceDist;
                                 support = neighbor;
                                 side = opposite;
                                 aimPoint = faceCenter;
                              }
                           }
                        }

                        if (support == null
                           || eyePos.method_1022(base.method_46558().method_1031(0.0, 0.5, 0.0)) > 4.25
                              && predictedEyePos.method_1022(base.method_46558().method_1031(0.0, 0.5, 0.0)) > 4.25) {
                           continue;
                        }
                     }

                     class_243 crystalPos = new class_243(base.method_10263() + 0.5, base.method_10264() + 1.0, base.method_10260() + 0.5);
                     double rawDamage = Prestige.damageCalculator.getCrystalDamage(this.target, crystalPos, false, base, false);
                     double damage = rawDamage;
                     if (usePrediction && rawDamage < this.minDamage.getValue().floatValue()) {
                        damage = Math.max(rawDamage, this.getPredictedDamage(crystalPos, predictedTargetPos, base, rawDamage));
                     }

                     if (!(damage < this.minDamage.getValue().floatValue())) {
                        double selfDamage = Prestige.damageCalculator.getCrystalDamage(mc.field_1724, crystalPos, false, base, false);
                        if (!(selfDamage > this.maxSelfDamage.getValue().floatValue()) && (!this.antiSuicide.getValue() || !(selfDamage >= selfHealth - 1.0F))) {
                           double score = damage;
                           if (damage >= this.target.method_6032() + this.target.method_6067()) {
                              score = damage + 50.0;
                           }

                           if (momentumDir != null) {
                              class_243 pushDir = predictedTargetPos.method_1020(crystalPos);
                              pushDir = new class_243(pushDir.field_1352, 0.0, pushDir.field_1350);
                              if (pushDir.method_1027() > 1.0E-4) {
                                 score += this.momentumWeight.getValue().floatValue() * 8.0 * Math.max(0.0, pushDir.method_1029().method_1026(momentumDir));
                              }
                           }

                           if (this.prefer1x1.getValue() && this.isAdjacentToFeet(base, targetFeet)) {
                              score += 3.0;
                           }

                           if (existingBase && this.preferExistingObby.getValue()) {
                              score += crystalPresent ? 8.0 : 4.0;
                           }

                           if (this.yawChangeWeight.getValue() > 0.0F) {
                              double yawChange = this.getYawChange(aimPoint);
                              if (yawChange >= 0.0) {
                                 score -= this.yawChangeWeight.getValue().floatValue() * Math.min(yawChange, (double)this.yawChangeCap.getValue().floatValue());
                              }
                           }

                           score -= 0.2 * eyePos.method_1022(aimPoint);
                           ObbyCrystalCandidate candidate = new ObbyCrystalCandidate(base, support, side, aimPoint, !existingBase, crystalPresent, score);
                           this.candidates.add(candidate);
                           if (best == null || score > best.score) {
                              best = candidate;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      this.candidates.sort(Comparator.<ObbyCrystalCandidate>comparingDouble(entry -> entry.score).reversed());
      return best;
   }

   private boolean canHitSilently(class_243 point, class_2338 pos) {
      Rotation rotation = Prestige.silentRotationManager.getRotationTowards(point);
      if (rotation == null) {
         return false;
      } else if (Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) > this.silentAimFov.getValue()) {
         return false;
      } else {
         return rotation.isClamped() ? true : RotationUtil.raycastRotation(rotation) instanceof class_3965 blockHit && blockHit.method_17777().equals(pos);
      }
   }

   private class_243 getMomentumDirection(class_243 targetPos) {
      String mode = this.momentumMode.getValue();
      if (mode.equals("None")) {
         return null;
      } else {
         switch (mode) {
            case "Away From Self":
               class_243 awayFromSelf = targetPos.method_1020(PositionUtil.getPlayerPos());
               awayFromSelf = new class_243(awayFromSelf.field_1352, 0.0, awayFromSelf.field_1350);
               return awayFromSelf.method_1027() > 1.0E-4 ? awayFromSelf.method_1029() : null;
            case "Toward Center":
               class_243 towardCenter = new class_243(-targetPos.field_1352, 0.0, -targetPos.field_1350);
               return towardCenter.method_1027() > 1.0E-4 ? towardCenter.method_1029() : null;
            case "Toward Hole":
               class_2338 hole = this.findNearestHole();
               if (hole == null) {
                  return null;
               }

               class_243 towardHole = hole.method_46558().method_1020(targetPos);
               towardHole = new class_243(towardHole.field_1352, 0.0, towardHole.field_1350);
               return towardHole.method_1027() > 1.0E-4 ? towardHole.method_1029() : null;
            default:
               return null;
         }
      }
   }

   private class_2338 findNearestHole() {
      class_2338 targetFeet = this.target.method_24515();
      class_2338 nearest = null;
      double nearestDistSq = Double.MAX_VALUE;
      class_2339 scanPos = new class_2339();

      for (int offsetX = -6; offsetX <= 6; offsetX++) {
         for (int offsetZ = -6; offsetZ <= 6; offsetZ++) {
            scanPos.method_10103(targetFeet.method_10263() + offsetX, targetFeet.method_10264(), targetFeet.method_10260() + offsetZ);
            if (mc.field_1687.method_8320(scanPos).method_26215()
               && mc.field_1687.method_8320(scanPos.method_10084()).method_26215()
               && BlockUtil.isClickableBlock(scanPos.method_10074())) {
               boolean surrounded = true;

               for (class_2350 direction : class_2350.values()) {
                  if (direction.method_10164() == 0 && !BlockUtil.isClickableBlock(scanPos.method_10093(direction))) {
                     surrounded = false;
                     break;
                  }
               }

               if (surrounded) {
                  double distSq = offsetX * offsetX + offsetZ * offsetZ;
                  if (distSq < nearestDistSq) {
                     nearestDistSq = distSq;
                     nearest = scanPos.method_10062();
                  }
               }
            }
         }
      }

      return nearest;
   }

   private boolean isAdjacentToFeet(class_2338 base, class_2338 feet) {
      return base.method_10264() == feet.method_10264()
         && Math.max(Math.abs(base.method_10263() - feet.method_10263()), Math.abs(base.method_10260() - feet.method_10260())) == 1;
   }

   private class_1511 findBreakableCrystal() {
      this.crystalOutOfReach = false;
      if (this.basePos != null && this.hasCrystalAt(this.basePos.method_10084())) {
         class_243 spawnCenter = this.basePos.method_10084().method_46558();
         class_243 eyePos = mc.field_1724.method_33571();
         class_238 searchBox = new class_238(this.basePos.method_10084()).method_1014(1.5);

         for (class_1297 entity : mc.field_1687.method_8333(null, searchBox, nearby -> nearby instanceof class_1511)) {
            if (entity instanceof class_1511 crystal
               && crystal.method_5805()
               && crystal.method_5628() != this.lastAttackedCrystalId
               && crystal.field_6012 >= 2
               && !(PositionUtil.getEntityPos(crystal).method_1022(spawnCenter) > 1.0)) {
               class_238 box = crystal.method_5829();
               double distance = distanceToBox(box, eyePos);
               if (this.serverEyePos != null) {
                  distance = Math.max(distance, distanceToBox(box, this.serverEyePos));
               }

               if (!(distance > this.reach.getValue().floatValue())) {
                  return crystal;
               }

               this.crystalOutOfReach = true;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static double distanceToBox(class_238 box, class_243 point) {
      double dx = Math.max(box.field_1323 - point.field_1352, Math.max(0.0, point.field_1352 - box.field_1320));
      double dy = Math.max(box.field_1322 - point.field_1351, Math.max(0.0, point.field_1351 - box.field_1325));
      double dz = Math.max(box.field_1321 - point.field_1350, Math.max(0.0, point.field_1350 - box.field_1324));
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private boolean canRayHitBox(class_238 box, class_243 origin, Rotation rotation) {
      return box.method_992(origin, origin.method_1019(RotationUtil.getDirectionVector(rotation).method_1021(6.0)))
         .map(hitPos -> origin.method_1022(hitPos) <= this.reach.getValue().floatValue())
         .orElse(false);
   }

   private boolean isTargetValid() {
      return this.target != null
         && this.target.method_5805()
         && mc.field_1724.method_5739(this.target) <= this.maxTargetDistance.getValue()
         && Prestige.botFilter.isValidTarget(this.target);
   }

   private boolean hasTargetMoved() {
      if (this.targetStartPos != null && this.target != null) {
         class_2338 currentPos = this.target.method_24515();
         this.targetDrift = Math.max(
            Math.abs(currentPos.method_10263() - this.targetStartPos.method_10263()),
            Math.max(
               Math.abs(currentPos.method_10264() - this.targetStartPos.method_10264()),
               Math.abs(currentPos.method_10260() - this.targetStartPos.method_10260())
            )
         );
         return this.targetDrift > (this.state == ObbyCrystalState.PLACE_OBSIDIAN ? 2 : this.midSequenceMovementTolerance.getValue());
      } else {
         return false;
      }
   }

   private void failWithError(String message) {
      if (this.errorNotifyTimer.hasElapsed(3000.0F)) {
         ModuleNotificationsElement.postNotification(this, message, NotificationType.ERROR);
         this.errorNotifyTimer.reset();
      }

      this.resetSequence();
   }

   private void abort(String reason) {
      if (this.debugAborts.getValue() && this.state != ObbyCrystalState.IDLE) {
         ModuleNotificationsElement.postNotification(this, "abort: " + this.state + ", " + reason, NotificationType.INFO);
      }

      this.resetSequence();
   }

   private float getStageTimeout() {
      int ping = 0;
      class_640 entry = mc.field_1724.field_3944.method_2871(mc.field_1724.method_5667());
      if (entry != null) {
         ping = Math.max(0, entry.method_2959());
      }

      return this.state == ObbyCrystalState.BREAK_CRYSTAL
         ? Math.min(1500.0F, Math.max(500.0F, 300.0F + ping * 1.5F))
         : Math.min(600.0F, Math.max(200.0F, 120.0F + ping * 0.8F));
   }

   private void restoreSwapSlot() {
      if (this.swapBackSlot != -1) {
         if (mc.field_1724 == null) {
            SwapBackTracker.release(this);
            this.swapBackSlot = -1;
         } else if (!SwapBackTracker.isOwner(this)) {
            this.swapBackSlot = -1;
         } else if (!Prestige.silentRotationManager.hasActedThisTick()) {
            if (this.swapBack.getValue()) {
               InventoryUtil.selectSlot(this.swapBackSlot);
               Prestige.silentRotationManager.setActedThisTick(true);
            }

            SwapBackTracker.release(this);
            this.swapBackSlot = -1;
         }
      }
   }

   private void resetSequence() {
      this.restoreSwapSlot();
      this.state = ObbyCrystalState.IDLE;
      this.target = null;
      this.basePos = null;
      this.supportPos = null;
      this.placeSide = null;
      this.hitVec = null;
      this.targetStartPos = null;
      this.breakTimeoutRetried = false;
      this.obsidianJustPlaced = false;
      this.candidates.clear();
      sequenceActive = false;
   }

   private void resetState() {
      this.state = ObbyCrystalState.IDLE;
      this.target = null;
      this.basePos = null;
      this.supportPos = null;
      this.placeSide = null;
      this.hitVec = null;
      this.targetStartPos = null;
      this.swapBackSlot = -1;
      this.breakTimeoutRetried = false;
      this.obsidianJustPlaced = false;
      this.actedThisSequence = false;
      this.lastAttackedCrystalId = -1;
      this.serverEyePos = null;
      this.trackedEntity = null;
      this.trackedLastPos = null;
      this.trackedVelocity = class_243.field_1353;
      this.trackedLastTime = Long.MIN_VALUE;
      this.candidates.clear();
      sequenceActive = false;
      this.targetFade.reset();
      this.placementFade.reset();
      this.candidateFades.clear();
      this.renderedCandidates.clear();
      this.lastTargetPos = null;
      this.lastBasePos = null;
   }
}
