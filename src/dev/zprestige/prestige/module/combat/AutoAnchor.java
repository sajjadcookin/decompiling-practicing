package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.ColorSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.data.AnchorCandidate;
import dev.zprestige.prestige.data.AutoAnchorPlaceTarget;
import dev.zprestige.prestige.data.AutoAnchorPlan;
import dev.zprestige.prestige.data.CameraMatrices;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.HandleBlockBreakingEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.BufferSource;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.render.SwapBackTracker;
import dev.zprestige.prestige.render.ToggleAnimation;
import dev.zprestige.prestige.type.AutoAnchorState;
import dev.zprestige.prestige.type.Easing;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2626;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_640;
import net.minecraft.class_2338.class_2339;

public class AutoAnchor extends Module implements RotationProvider {
   private FloatSetting targetRange;
   private FloatSetting minDamage;
   private FloatSetting maxSelfDamage;
   private BoolSetting antiSuicide;
   private BoolSetting safeAnchor;
   private EnumSetting safeBlock;
   private BoolSetting rotateSilently;
   private BoolSetting swapBack;
   private RangeSetting placeDelay;
   private RangeSetting chargeDelay;
   private RangeSetting detonateDelay;
   private BoolSetting onlyExisting;
   private BoolSetting render;
   private ColorSetting anchorColor;
   private ColorSetting safeColor;
   private ColorSetting targetColor;
   private static final class_2350[] DIRECTIONS = class_2350.values();
   private static final int[][] COVER_OFFSETS = new int[][]{
      {-1, 0, 0}, {1, 0, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, -1}, {-1, 0, 1}, {1, 0, -1}, {1, 0, 1}, {0, 1, 0}
   };
   public static boolean sequenceActive;
   private AutoAnchorState state = AutoAnchorState.IDLE;
   private StopWatch placeDelayTimer = new StopWatch();
   private StopWatch chargeDelayTimer = new StopWatch();
   private StopWatch detonateDelayTimer = new StopWatch();
   private StopWatch stallTimer = new StopWatch();
   private int failedAttempts;
   private HashMap blacklistedAnchors = new HashMap();
   private long tickCount;
   private long cacheExpiryTick;
   private class_1657 cachedTarget;
   private class_2338 cachedPlayerBlockPos;
   private class_2338 cachedTargetBlockPos;
   private class_243 cachedEyePos;
   private class_243 cachedTargetPos;
   private class_243 cachedTargetVelocity;
   private float cachedYaw;
   private int cachedStateHash;
   private volatile long blockUpdateCount;
   private long cachedBlockUpdateCount;
   private int hurtWaitTicks;
   private class_1657 target;
   private class_2338 anchorPos;
   private class_2338 anchorSupportPos;
   private class_243 anchorHitVec;
   private class_2338 coverPos;
   private class_2338 coverSupportPos;
   private class_243 coverHitVec;
   private class_2338 plannedTargetPos;
   private int originalSlot = -1;
   private class_243 lastSentEyePos;
   private List placedAnchors = new ArrayList();
   private ToggleAnimation targetBoxFade = new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT);
   private ToggleAnimation anchorBoxFade = new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT);
   private ToggleAnimation coverBoxFade = new ToggleAnimation(180.0F, false, Easing.SINE_IN_OUT);
   private class_2338 renderedTargetPos;
   private class_2338 renderedAnchorPos;
   private class_2338 renderedCoverPos;
   private StopWatch errorNotifyTimer = new StopWatch();

   public AutoAnchor() {
      Bootstrap.pre(this);
      this.targetColor.visibleWhen(ignored -> this.render.getValue());
      this.safeColor.visibleWhen(ignored -> this.render.getValue() && this.safeAnchor.getValue());
      this.anchorColor.visibleWhen(ignored -> this.render.getValue());
      this.safeBlock.visibleWhen(ignored -> this.safeAnchor.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      this.resetAll();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      if (this.originalSlot != -1 && this.swapBack.getValue() && Prestige.silentRotationManager.hasActedThisTick()) {
         Prestige.silentRotationManager.scheduleSlotSwitch(this.originalSlot);
         SwapBackTracker.release(this);
         this.originalSlot = -1;
      }

      this.restoreOriginalSlot();
      this.resetAll();
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Override
   public int getRotationPriority() {
      return 20;
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.resetAll();
      this.placedAnchors.clear();
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (this.state != AutoAnchorState.IDLE) {
         event.cancel();
      }
   }

   @Subscribe
   public void onHandleBlockBreaking(HandleBlockBreakingEvent event) {
      if (this.state != AutoAnchorState.IDLE) {
         event.cancel();
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.state != AutoAnchorState.IDLE) {
         event.cancel();
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (event.getPhase() == EventPhase.PRE && mc.field_1724 != null) {
         this.lastSentEyePos = mc.field_1724.method_33571();
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2626 blockUpdate) {
         this.blockUpdateCount++;
         if (blockUpdate.method_11308() != null && blockUpdate.method_11308().method_26204() != class_2246.field_23152) {
            mc.execute(() -> this.placedAnchors.remove(blockUpdate.method_11309()));
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && mc.field_1724 != null && mc.field_1687 != null) {
         float pulse = getPulse();
         boolean hasTarget = this.target != null;
         if (hasTarget) {
            this.renderedTargetPos = this.target.method_24515();
         }

         float targetProgress = updateFade(this.targetBoxFade, hasTarget);
         if (targetProgress > 0.01F && this.renderedTargetPos != null) {
            Color targetBoxColor = fadeColor(this.targetColor.getValue(), targetProgress, pulse);
            if (targetBoxColor.getAlpha() > 0) {
               this.drawBlockOutline(event, this.renderedTargetPos, targetBoxColor);
            }
         }

         boolean hasAnchor = this.anchorPos != null;
         if (hasAnchor) {
            this.renderedAnchorPos = this.anchorPos;
         }

         float anchorProgress = updateFade(this.anchorBoxFade, hasAnchor);
         if (anchorProgress > 0.01F && this.renderedAnchorPos != null) {
            Color anchorBoxColor = fadeColor(this.anchorColor.getValue(), anchorProgress, pulse);
            if (anchorBoxColor.getAlpha() > 0) {
               this.drawBlockOutline(event, this.renderedAnchorPos, anchorBoxColor);
            }
         }

         boolean hasCover = this.coverPos != null && this.state == AutoAnchorState.SAFE_COVER;
         if (hasCover) {
            this.renderedCoverPos = this.coverPos;
         }

         float coverProgress = updateFade(this.coverBoxFade, hasCover);
         if (coverProgress > 0.01F && this.renderedCoverPos != null) {
            Color coverBoxColor = fadeColor(this.safeColor.getValue(), coverProgress, pulse);
            if (coverBoxColor.getAlpha() > 0) {
               this.drawBlockOutline(event, this.renderedCoverPos, coverBoxColor);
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

   private void drawBlockOutline(Render3DEvent event, class_2338 pos, Color color) {
      CameraMatrices matrices = event.context;
      BufferSource bufferSource = event.renderer;
      float minX = pos.method_10263();
      float minY = pos.method_10264();
      float minZ = pos.method_10260();
      ShapeRenderer.drawBoxOutline(
         matrices, bufferSource, minX, minY, minZ, pos.method_10263() + 1.0F, pos.method_10264() + 1.0F, pos.method_10260() + 1.0F, color
      );
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.tickCount++;
      if (!this.blacklistedAnchors.isEmpty()) {
         this.blacklistedAnchors.entrySet().removeIf(entry -> this.tickCount - (Long)((Entry)entry).getValue() > 40L);
      }

      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
         sequenceActive = false;
      } else if (!AutoObbyCrystal.sequenceActive && !AnchorPearlCatch.active) {
         if (this.state != AutoAnchorState.IDLE && (!this.isTargetValid() || this.hasTargetMoved())) {
            this.abortSequence();
         }

         if (this.state != AutoAnchorState.IDLE && this.stallTimer.hasElapsed(200.0F)) {
            this.abortSequence();
         }

         if (this.state == AutoAnchorState.IDLE) {
            this.restoreOriginalSlot();
            this.tryStartSequence();
         } else if (!this.rotateSilently.getValue()) {
            if (Prestige.silentRotationManager.hasActedThisTick()) {
               return;
            }

            this.executeStageWithCameraRotation();
         }

         sequenceActive = this.state != AutoAnchorState.IDLE;
      } else {
         if (this.state != AutoAnchorState.IDLE) {
            this.abortSequence();
         }

         this.restoreOriginalSlot();
         sequenceActive = false;
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.rotateSilently.getValue()) {
         return null;
      } else if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
         return null;
      } else if (this.state == AutoAnchorState.IDLE || this.anchorPos == null || this.target == null) {
         return null;
      } else if (AutoObbyCrystal.sequenceActive) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (!this.isStageReady()) {
         return null;
      } else {
         class_243 aimPoint = this.getStageAimPoint();
         if (this.isOutOfReach(aimPoint)) {
            this.abortSequence();
            return null;
         } else if (aimPoint == null) {
            this.registerFailure();
            return null;
         } else {
            Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
            rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
            if (Math.abs(RotationUtil.wrapDegrees(rotation.getYaw() - mc.field_1724.method_36454())) >= 60.0F) {
               this.abortSequence();
               return null;
            } else if (rotation.isClamped()) {
               return rotation;
            } else {
               this.executeStage(rotation);
               return this.state == AutoAnchorState.IDLE ? null : rotation;
            }
         }
      }
   }

   private void executeStageWithCameraRotation() {
      if (this.isStageReady()) {
         class_243 aimPoint = this.getStageAimPoint();
         if (this.isOutOfReach(aimPoint)) {
            this.abortSequence();
         } else if (aimPoint == null) {
            this.registerFailure();
         } else {
            Rotation rotation = RotationUtil.getRotationTo(aimPoint);
            RotationUtil.applyRotation(rotation);
            this.executeStage(rotation);
         }
      }
   }

   private boolean isStageReady() {
      return switch (this.state) {
         case PLACE_ANCHOR -> true;
         case SAFE_COVER -> this.placeDelayTimer.hasElapsedRandom(this.placeDelay);
         case CHARGE_ANCHOR -> this.chargeDelayTimer.hasElapsedRandom(this.chargeDelay);
         case DETONATE -> this.detonateDelayTimer.hasElapsedRandom(this.detonateDelay);
         default -> false;
      };
   }

   private class_243 getStageAimPoint() {
      return switch (this.state) {
         case PLACE_ANCHOR -> this.anchorHitVec;
         case SAFE_COVER -> this.coverHitVec;
         case CHARGE_ANCHOR, DETONATE -> RaycastUtil.getVisibleTopPoint(this.anchorPos);
         default -> null;
      };
   }

   private boolean isOutOfReach(class_243 aimPoint) {
      return aimPoint == null
         ? false
         : mc.field_1724.method_33571().method_1022(aimPoint) > 4.4 || this.lastSentEyePos != null && this.lastSentEyePos.method_1022(aimPoint) > 4.4;
   }

   private boolean registerFailure() {
      if (++this.failedAttempts >= 3) {
         this.abortSequence();
         return true;
      } else {
         return false;
      }
   }

   private void executeStage(Rotation rotation) {
      switch (this.state) {
         case PLACE_ANCHOR:
            this.handlePlaceStage(rotation);
            break;
         case SAFE_COVER:
            this.handleCoverStage(rotation);
            break;
         case CHARGE_ANCHOR:
            this.handleChargeStage(rotation);
            break;
         case DETONATE:
            this.handleDetonateStage(rotation);
      }
   }

   private void handlePlaceStage(Rotation rotation) {
      if (BlockUtil.isOf(this.anchorPos, class_2246.field_23152)) {
         this.advanceAfterPlace();
      } else if (BlockUtil.isClickableBlock(this.anchorPos)) {
         this.abortSequence();
      } else {
         Integer anchorSlot = InventoryUtil.findHotbarSlot(class_1802.field_23141);
         if (anchorSlot == null) {
            this.abortWithError("No respawn anchor in hotbar.");
         } else {
            class_3965 hitResult = this.raycastBlock(rotation);
            if (hitResult != null
               && hitResult.method_17777().equals(this.anchorSupportPos)
               && hitResult.method_17777().method_10093(hitResult.method_17780()).equals(this.anchorPos)) {
               this.failedAttempts = 0;
               if (this.originalSlot == -1) {
                  this.originalSlot = SwapBackTracker.claim(this);
               }

               if (InventoryUtil.getSelectedSlot() != anchorSlot) {
                  InventoryUtil.selectSlot(anchorSlot);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.stallTimer.reset();
               } else {
                  this.clickBlock(hitResult);
                  this.placedAnchors.add(this.anchorPos);
                  this.placeDelayTimer.reset();
                  this.placeDelay.reroll();
                  this.advanceAfterPlace();
                  this.stallTimer.reset();
               }
            } else {
               this.registerFailure();
            }
         }
      }
   }

   private void advanceAfterPlace() {
      if (this.safeAnchor.getValue() && this.coverPos != null) {
         this.state = AutoAnchorState.SAFE_COVER;
      } else {
         this.state = AutoAnchorState.CHARGE_ANCHOR;
      }

      this.failedAttempts = 0;
   }

   private void handleCoverStage(Rotation rotation) {
      if (this.coverPos == null || this.coverSupportPos == null || this.coverHitVec == null) {
         this.advanceToCharge();
      } else if (BlockUtil.isClickableBlock(this.coverPos)) {
         this.advanceToCharge();
      } else {
         Integer coverSlot = InventoryUtil.findHotbarSlot(
            (this.safeBlock.getValue().equals("Glowstone") ? class_2246.field_10171 : class_2246.field_10540).method_8389()
         );
         if (coverSlot == null) {
            this.advanceToCharge();
         } else {
            class_3965 hitResult = this.raycastBlock(rotation);
            if (hitResult != null
               && hitResult.method_17777().equals(this.coverSupportPos)
               && hitResult.method_17777().method_10093(hitResult.method_17780()).equals(this.coverPos)) {
               this.failedAttempts = 0;
               if (this.originalSlot == -1) {
                  this.originalSlot = SwapBackTracker.claim(this);
               }

               if (InventoryUtil.getSelectedSlot() != coverSlot) {
                  InventoryUtil.selectSlot(coverSlot);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.stallTimer.reset();
               } else {
                  this.clickBlock(hitResult);
                  this.chargeDelayTimer.reset();
                  this.chargeDelay.reroll();
                  this.state = AutoAnchorState.CHARGE_ANCHOR;
                  this.failedAttempts = 0;
                  this.stallTimer.reset();
               }
            } else {
               this.registerFailure();
            }
         }
      }
   }

   private void advanceToCharge() {
      this.state = AutoAnchorState.CHARGE_ANCHOR;
      this.failedAttempts = 0;
      this.stallTimer.reset();
   }

   private void handleChargeStage(Rotation rotation) {
      if (!BlockUtil.isOf(this.anchorPos, class_2246.field_23152)) {
         this.registerFailure();
      } else if (this.getChargesAt(this.anchorPos) > 0) {
         this.advanceToDetonate();
      } else {
         Integer glowstoneSlot = InventoryUtil.findHotbarSlot(class_1802.field_8801);
         if (glowstoneSlot == null) {
            this.abortWithError("No glowstone in hotbar.");
         } else {
            class_3965 hitResult = this.raycastBlock(rotation);
            if (hitResult != null && hitResult.method_17777().equals(this.anchorPos)) {
               this.failedAttempts = 0;
               if (this.originalSlot == -1) {
                  this.originalSlot = SwapBackTracker.claim(this);
               }

               if (InventoryUtil.getSelectedSlot() != glowstoneSlot) {
                  InventoryUtil.selectSlot(glowstoneSlot);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  this.stallTimer.reset();
               } else {
                  this.clickBlock(hitResult);
                  this.detonateDelayTimer.reset();
                  this.detonateDelay.reroll();
                  this.advanceToDetonate();
               }
            } else {
               this.registerFailure();
            }
         }
      }
   }

   private void advanceToDetonate() {
      this.state = AutoAnchorState.DETONATE;
      this.failedAttempts = 0;
      this.stallTimer.reset();
   }

   private void handleDetonateStage(Rotation rotation) {
      if (!BlockUtil.isOf(this.anchorPos, class_2246.field_23152)) {
         this.registerFailure();
      } else if (this.getChargesAt(this.anchorPos) <= 0) {
         this.advanceToCharge();
      } else {
         if (this.target != null && this.target.field_6235 > 2) {
            this.stallTimer.reset();
            if (++this.hurtWaitTicks <= 12) {
               return;
            }
         }

         this.hurtWaitTicks = 0;
         double selfDamage = Prestige.damageCalculator.getAnchorDamage(mc.field_1724, this.anchorPos.method_46558());
         float health = mc.field_1724.method_6032() + mc.field_1724.method_6067();
         if (selfDamage > this.maxSelfDamage.getValue().floatValue()) {
            this.blacklistedAnchors.put(this.anchorPos.method_10062(), this.tickCount);
            this.abortSequence();
         } else if (this.antiSuicide.getValue() && selfDamage >= health - 1.0F) {
            this.abortSequence();
         } else if (InventoryUtil.isHolding(class_1802.field_8801)) {
            int detonateSlot = this.originalSlot != -1 ? this.originalSlot : this.findNonGlowstoneSlot();
            if (detonateSlot == -1) {
               this.abortWithError("No non-glowstone slot to detonate with.");
            } else {
               InventoryUtil.selectSlot(detonateSlot);
               Prestige.silentRotationManager.setActedThisTick(true);
               this.stallTimer.reset();
            }
         } else {
            class_3965 hitResult = this.raycastBlock(rotation);
            if (hitResult != null && hitResult.method_17777().equals(this.anchorPos)) {
               this.failedAttempts = 0;
               this.clickBlock(hitResult);
               this.abortSequence();
            } else {
               this.registerFailure();
            }
         }
      }
   }

   private int findNonGlowstoneSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() != class_1802.field_8801) {
            return slot;
         }
      }

      return -1;
   }

   private void clickBlock(class_3965 hitResult) {
      boolean accepted = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hitResult).method_23665();
      Prestige.silentRotationManager.setActedThisTick(true);
      if (accepted) {
         mc.field_1724.method_6104(class_1268.field_5808);
      }
   }

   private class_3965 raycastBlock(Rotation rotation) {
      return RotationUtil.raycastRotation(rotation) instanceof class_3965 blockHit ? blockHit : null;
   }

   private void tryStartSequence() {
      class_1657 enemy = TargetSelector.getClosestEnemy();
      if (enemy == null || !enemy.method_5805() || mc.field_1724.method_5739(enemy) > this.targetRange.getValue()) {
         this.clearPlanCache();
      } else if (!this.isFailedPlanCached(enemy)) {
         this.target = enemy;
         long updateCountBefore = this.blockUpdateCount;
         AutoAnchorPlan plan = this.findBestPlan();
         if (plan == null) {
            if (updateCountBefore == this.blockUpdateCount) {
               this.cacheFailedPlan(enemy, updateCountBefore);
            }

            this.target = null;
         } else {
            this.clearPlanCache();
            this.anchorPos = plan.anchorPos();
            this.anchorSupportPos = plan.anchorSupportPos();
            this.anchorHitVec = plan.anchorHitVec();
            this.coverPos = plan.blockerPos();
            this.coverSupportPos = plan.blockerSupportPos();
            this.coverHitVec = plan.blockerHitVec();
            this.plannedTargetPos = this.target.method_24515();
            if (!plan.anchorExists()) {
               this.state = AutoAnchorState.PLACE_ANCHOR;
            } else {
               int charges = this.getChargesAt(this.anchorPos);
               this.state = this.safeAnchor.getValue() && this.coverPos != null
                  ? AutoAnchorState.SAFE_COVER
                  : (charges > 0 ? AutoAnchorState.DETONATE : AutoAnchorState.CHARGE_ANCHOR);
            }

            this.failedAttempts = 0;
            this.stallTimer.reset();
            this.placeDelayTimer.reset();
            this.placeDelay.reroll();
            this.chargeDelayTimer.reset();
            this.chargeDelay.reroll();
            this.detonateDelayTimer.reset();
            this.detonateDelay.reroll();
         }
      }
   }

   private class_243 predictTargetPos() {
      class_243 currentPos = PositionUtil.getEntityPos(this.target);
      class_243 velocity = this.target.method_18798();
      if (velocity.method_1027() < 1.0E-6) {
         return currentPos;
      } else {
         int latency = 0;
         class_640 listEntry = mc.field_1724.field_3944.method_2871(this.target.method_5667());
         if (listEntry != null) {
            latency = Math.max(0, listEntry.method_2959());
         }

         float predictTicks = class_3532.method_15363(3.0F + latency / 50.0F * 1.0F, 0.0F, 20.0F);
         class_243 offset = new class_243(velocity.field_1352 * predictTicks, 0.0, velocity.field_1350 * predictTicks);
         double maxOffset = 3.0;
         if (offset.method_1027() > maxOffset * maxOffset) {
            offset = offset.method_1027() > 1.0E-6 ? offset.method_1029().method_1021(maxOffset) : class_243.field_1353;
         }

         return currentPos.method_1019(offset);
      }
   }

   private AutoAnchorPlan findBestPlan() {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 targetPos = PositionUtil.getEntityPos(this.target);
      class_243 predictedPos = this.predictTargetPos();
      class_243 predictionOffset = predictedPos.method_1020(targetPos);
      float health = mc.field_1724.method_6032() + mc.field_1724.method_6067();
      List candidates = this.collectCandidates(eyePos, targetPos, predictedPos);
      candidates.sort((first, second) -> {
         int scoreComparison = Double.compare(((AnchorCandidate)second).score(), ((AnchorCandidate)first).score());
         return scoreComparison != 0 ? scoreComparison : Integer.compare(((AnchorCandidate)first).scanIndex(), ((AnchorCandidate)second).scanIndex());
      });
      AutoAnchorPlan bestPlan = null;
      double bestScore = -Double.MAX_VALUE;
      int bestScanIndex = Integer.MAX_VALUE;
      class_2248 coverBlock = this.safeBlock.getValue().equals("Glowstone") ? class_2246.field_10171 : class_2246.field_10540;
      class_2680 coverState = coverBlock.method_9564();
      boolean hasCoverBlock = InventoryUtil.findHotbarSlot(coverBlock.method_8389()) != null;

      for (AnchorCandidate candidate : candidates) {
         if (bestPlan != null && !couldBeatBest(candidate.score(), candidate.scanIndex(), bestScore, bestScanIndex)) {
            break;
         }

         class_243 anchorCenter = candidate.anchorPos().method_46558();
         class_243 visiblePoint = RaycastUtil.getVisibleTopPoint(candidate.anchorPos());
         if (!candidate.anchorExists() || visiblePoint != null) {
            class_243 aimPoint = visiblePoint != null ? visiblePoint : anchorCenter.method_1031(0.0, 0.5, 0.0);
            if (!(eyePos.method_1025(aimPoint) > 19.360000000000003)
               && (
                  !this.rotateSilently.getValue()
                     || !(Math.abs(RotationUtil.wrapDegrees(RotationUtil.getRotationTo(aimPoint).getYaw() - mc.field_1724.method_36454())) >= 60.0F)
               )) {
               double targetDamage = this.computeTargetDamage(candidate, anchorCenter, predictionOffset);
               if (!(targetDamage < this.minDamage.getValue().floatValue())) {
                  double maxPossibleScore = scoreCandidate(candidate, targetDamage, 0.0);
                  if (bestPlan == null || couldBeatBest(maxPossibleScore, candidate.scanIndex(), bestScore, bestScanIndex)) {
                     double selfDamage = Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorCenter);
                     if (!this.antiSuicide.getValue() || !(selfDamage >= health * 2.0F)) {
                        class_2338 bestCoverPos = null;
                        class_2338 bestCoverSupportPos = null;
                        class_243 bestCoverHitVec = null;
                        double effectiveSelfDamage = selfDamage;
                        if (this.safeAnchor.getValue() && hasCoverBlock && selfDamage > 6.0) {
                           double lowestCoveredDamage = selfDamage;

                           for (int[] offset : COVER_OFFSETS) {
                              class_2338 coverCandidate = candidate.anchorPos().method_10069(offset[0], offset[1], offset[2]);
                              if (!BlockUtil.isClickableBlock(coverCandidate) && !BlockUtil.hasEntityAt(coverCandidate)) {
                                 AutoAnchorPlaceTarget coverPlaceTarget = this.findPlaceTarget(coverCandidate, eyePos);
                                 if (coverPlaceTarget != null) {
                                    double coverDamage = Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorCenter, coverCandidate, coverState);
                                    if (!(coverDamage >= lowestCoveredDamage) && !(selfDamage - coverDamage < 2.0)) {
                                       lowestCoveredDamage = coverDamage;
                                       bestCoverPos = coverCandidate;
                                       bestCoverSupportPos = coverPlaceTarget.supportPos();
                                       bestCoverHitVec = coverPlaceTarget.hitVec();
                                    }
                                 }
                              }
                           }

                           if (bestCoverPos != null) {
                              effectiveSelfDamage = lowestCoveredDamage;
                           }
                        }

                        if (!(effectiveSelfDamage > this.maxSelfDamage.getValue().floatValue())
                           && (!this.antiSuicide.getValue() || !(effectiveSelfDamage >= health - 1.0F))) {
                           double score = scoreCandidate(candidate, targetDamage, effectiveSelfDamage);
                           if (isBetterThanBest(score, candidate.scanIndex(), bestScore, bestScanIndex)) {
                              bestScore = score;
                              bestScanIndex = candidate.scanIndex();
                              bestPlan = new AutoAnchorPlan(
                                 candidate.anchorPos(),
                                 candidate.supportPos(),
                                 candidate.hitVec(),
                                 candidate.anchorExists(),
                                 bestCoverPos,
                                 bestCoverSupportPos,
                                 bestCoverHitVec
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return bestPlan;
   }

   private List collectCandidates(class_243 eyePos, class_243 targetPos, class_243 predictedPos) {
      ArrayList candidates = new ArrayList();
      class_2338 targetBlockPos = this.target.method_24515();
      class_2339 mutablePos = new class_2339();
      boolean hasAnchorItem = InventoryUtil.findHotbarSlot(class_1802.field_23141) != null;
      boolean hasGlowstone = InventoryUtil.findHotbarSlot(class_1802.field_8801) != null;
      int scanIndex = 0;
      if (this.findNonGlowstoneSlot() == -1) {
         return candidates;
      } else {
         for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -5; dz <= 5; scanIndex++) {
                  mutablePos.method_10103(targetBlockPos.method_10263() + dx, targetBlockPos.method_10264() + dy, targetBlockPos.method_10260() + dz);
                  class_243 center = new class_243(mutablePos.method_10263() + 0.5, mutablePos.method_10264() + 0.5, mutablePos.method_10260() + 0.5);
                  double eyeDistanceSq = eyePos.method_1025(center);
                  label99:
                  if (!(eyeDistanceSq > 21.159999999999997) && (this.blacklistedAnchors.isEmpty() || !this.blacklistedAnchors.containsKey(mutablePos))) {
                     boolean anchorExists = BlockUtil.isOf(mutablePos, class_2246.field_23152);
                     class_2338 supportPos = null;
                     class_243 hitVec = null;
                     class_2338 candidatePos;
                     if (anchorExists) {
                        candidatePos = mutablePos.method_10062();
                     } else {
                        if (!hasAnchorItem
                           || !hasGlowstone
                           || this.onlyExisting.getValue()
                           || BlockUtil.isClickableBlock(mutablePos)
                           || BlockUtil.hasEntityAt(mutablePos)) {
                           break label99;
                        }

                        candidatePos = mutablePos.method_10062();
                        AutoAnchorPlaceTarget placeTarget = this.findPlaceTarget(candidatePos, eyePos);
                        if (placeTarget == null) {
                           break label99;
                        }

                        supportPos = placeTarget.supportPos();
                        hitVec = placeTarget.hitVec();
                     }

                     int charges = anchorExists ? this.getChargesAt(candidatePos) : 0;
                     if (!anchorExists || charges > 0 || hasGlowstone) {
                        double currentDamageEstimate = estimateRawDamage(targetPos, center);
                        double predictedDamageEstimate = estimateRawDamage(predictedPos, center);
                        double maxDamageEstimate = Math.max(currentDamageEstimate, predictedDamageEstimate);
                        if (!(maxDamageEstimate < this.minDamage.getValue().floatValue())) {
                           double eyeDistance = Math.sqrt(eyeDistanceSq);
                           boolean sameLevel = candidatePos.method_10264() == targetBlockPos.method_10264();
                           boolean adjacent = sameLevel
                              && Math.max(
                                    Math.abs(candidatePos.method_10263() - targetBlockPos.method_10263()),
                                    Math.abs(candidatePos.method_10260() - targetBlockPos.method_10260())
                                 )
                                 == 1;
                           candidates.add(
                              new AnchorCandidate(
                                 candidatePos,
                                 supportPos,
                                 hitVec,
                                 anchorExists,
                                 charges,
                                 eyeDistance,
                                 sameLevel,
                                 adjacent,
                                 scanIndex,
                                 currentDamageEstimate,
                                 predictedDamageEstimate,
                                 computeScore(maxDamageEstimate, 0.0, eyeDistance, sameLevel, adjacent, anchorExists, charges)
                              )
                           );
                        }
                     }
                  }

                  dz++;
               }
            }
         }

         return candidates;
      }
   }

   private AutoAnchorPlaceTarget findPlaceTarget(class_2338 placePos, class_243 eyePos) {
      class_2338 bestSupportPos = null;
      class_243 bestHitVec = null;
      double bestDistanceSq = Double.MAX_VALUE;
      class_2350[] directions = DIRECTIONS;

      for (class_2350 direction : directions) {
         class_2338 neighborPos = placePos.method_10093(direction);
         if (!mc.field_1687.method_8320(neighborPos).method_45474()) {
            class_2350 face = direction.method_10153();
            class_243 faceCenter = neighborPos.method_46558().method_1031(face.method_10148() * 0.5, face.method_10164() * 0.5, face.method_10165() * 0.5);
            double distanceSq = eyePos.method_1025(faceCenter);
            if (!(distanceSq > 18.0625) && !(distanceSq >= bestDistanceSq)) {
               bestDistanceSq = distanceSq;
               bestSupportPos = neighborPos;
               bestHitVec = faceCenter;
            }
         }
      }

      return bestSupportPos == null ? null : new AutoAnchorPlaceTarget(bestSupportPos, bestHitVec);
   }

   private static double estimateRawDamage(class_243 entityPos, class_243 explosionPos) {
      double distance = entityPos.method_1022(explosionPos);
      if (distance > 10.0) {
         return 0.0;
      } else {
         double impact = 1.0 - distance / 10.0;
         return Math.nextUp((float)(((impact * impact + impact) * 0.5 * 7.0 * 10.0 + 1.0) * 1.5));
      }
   }

   private double computeTargetDamage(AnchorCandidate candidate, class_243 anchorCenter, class_243 predictionOffset) {
      if (predictionOffset.method_1027() < 1.0E-6) {
         return Prestige.damageCalculator.getAnchorDamage(this.target, anchorCenter);
      } else if (candidate.predictedDamageEstimate() > candidate.targetDamageEstimate()) {
         double predictedDamage = Prestige.damageCalculator.getAnchorDamage(this.target, anchorCenter.method_1020(predictionOffset));
         return candidate.targetDamageEstimate() <= predictedDamage
            ? predictedDamage
            : Math.max(predictedDamage, Prestige.damageCalculator.getAnchorDamage(this.target, anchorCenter));
      } else {
         double currentDamage = Prestige.damageCalculator.getAnchorDamage(this.target, anchorCenter);
         return candidate.predictedDamageEstimate() <= currentDamage
            ? currentDamage
            : Math.max(currentDamage, Prestige.damageCalculator.getAnchorDamage(this.target, anchorCenter.method_1020(predictionOffset)));
      }
   }

   private static double scoreCandidate(AnchorCandidate candidate, double targetDamage, double selfDamage) {
      return computeScore(
         targetDamage, selfDamage, candidate.distance(), candidate.sameLevel(), candidate.adjacent(), candidate.anchorExists(), candidate.charges()
      );
   }

   private static double computeScore(
      double targetDamage, double selfDamage, double distance, boolean sameLevel, boolean adjacent, boolean anchorExists, int charges
   ) {
      double score = targetDamage - 0.6 * selfDamage - 0.15 * distance - 0.15 * distance * distance;
      if (sameLevel) {
         score += 4.0;
      }

      if (adjacent) {
         score += 3.5;
      }

      if (anchorExists) {
         double closeness = Math.max(0.0, 1.0 - distance / 4.4);
         score += 5.0 * closeness;
         if (charges > 0) {
            score += 6.0 * closeness;
         }
      }

      return score;
   }

   private static boolean couldBeatBest(double score, int scanIndex, double bestScore, int bestScanIndex) {
      return score > bestScore || score == bestScore && scanIndex < bestScanIndex;
   }

   private static boolean isBetterThanBest(double score, int scanIndex, double bestScore, int bestScanIndex) {
      return score > bestScore || score == bestScore && scanIndex < bestScanIndex;
   }

   private int getChargesAt(class_2338 pos) {
      class_2680 blockState = mc.field_1687.method_8320(pos);
      return !blockState.method_27852(class_2246.field_23152) ? 0 : (Integer)blockState.method_11654(class_2741.field_23187);
   }

   private boolean isTargetValid() {
      return this.target != null
         && this.target.method_5805()
         && mc.field_1724.method_5739(this.target) <= 12.0F
         && Prestige.botFilter.isValidTarget(this.target);
   }

   private boolean hasTargetMoved() {
      if (this.plannedTargetPos != null && this.target != null) {
         class_2338 currentPos = this.target.method_24515();
         return Math.max(
               Math.abs(currentPos.method_10263() - this.plannedTargetPos.method_10263()),
               Math.max(
                  Math.abs(currentPos.method_10264() - this.plannedTargetPos.method_10264()),
                  Math.abs(currentPos.method_10260() - this.plannedTargetPos.method_10260())
               )
            )
            > 1;
      } else {
         return false;
      }
   }

   private boolean isFailedPlanCached(class_1657 enemy) {
      if (this.blockUpdateCount != this.cachedBlockUpdateCount) {
         return false;
      } else if (this.tickCount < this.cacheExpiryTick && this.cachedTarget == enemy) {
         if (!mc.field_1724.method_24515().equals(this.cachedPlayerBlockPos) || !enemy.method_24515().equals(this.cachedTargetBlockPos)) {
            return false;
         } else if (this.cachedEyePos == null || !mc.field_1724.method_33571().equals(this.cachedEyePos)) {
            return false;
         } else if (this.cachedTargetPos == null || !PositionUtil.getEntityPos(enemy).equals(this.cachedTargetPos)) {
            return false;
         } else if (this.cachedTargetVelocity != null && enemy.method_18798().equals(this.cachedTargetVelocity)) {
            return Float.compare(mc.field_1724.method_36454(), this.cachedYaw) != 0 ? false : this.cachedStateHash == this.computeStateHash();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void cacheFailedPlan(class_1657 enemy, long updateCount) {
      this.cachedTarget = enemy;
      this.cachedPlayerBlockPos = mc.field_1724.method_24515().method_10062();
      this.cachedTargetBlockPos = enemy.method_24515().method_10062();
      this.cachedEyePos = mc.field_1724.method_33571();
      this.cachedTargetPos = PositionUtil.getEntityPos(enemy);
      this.cachedTargetVelocity = enemy.method_18798();
      this.cachedYaw = mc.field_1724.method_36454();
      this.cachedStateHash = this.computeStateHash();
      this.cachedBlockUpdateCount = updateCount;
      this.cacheExpiryTick = this.tickCount + 3L;
   }

   private int computeStateHash() {
      int hash = Float.floatToIntBits(this.targetRange.getValue());
      hash = 31 * hash + Float.floatToIntBits(this.minDamage.getValue());
      hash = 31 * hash + Float.floatToIntBits(this.maxSelfDamage.getValue());
      hash = 31 * hash + Boolean.hashCode(this.antiSuicide.getValue());
      hash = 31 * hash + Boolean.hashCode(this.safeAnchor.getValue());
      hash = 31 * hash + this.safeBlock.getValue().hashCode();
      hash = 31 * hash + Boolean.hashCode(this.rotateSilently.getValue());
      hash = 31 * hash + Boolean.hashCode(this.onlyExisting.getValue());
      hash = 31 * hash + Float.floatToIntBits(mc.field_1724.method_6032() + mc.field_1724.method_6067());

      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         hash = 31 * hash + stack.method_7909().hashCode();
         hash = 31 * hash + stack.method_7947();
      }

      return hash;
   }

   private void clearPlanCache() {
      this.cacheExpiryTick = 0L;
      this.cachedTarget = null;
      this.cachedPlayerBlockPos = null;
      this.cachedTargetBlockPos = null;
      this.cachedEyePos = null;
      this.cachedTargetPos = null;
      this.cachedTargetVelocity = null;
      this.cachedYaw = 0.0F;
      this.cachedStateHash = 0;
      this.cachedBlockUpdateCount = this.blockUpdateCount;
   }

   private void abortWithError(String message) {
      if (this.errorNotifyTimer.hasElapsed(3000.0F)) {
         ModuleNotificationsElement.postNotification(this, message, NotificationType.ERROR);
         this.errorNotifyTimer.reset();
      }

      this.abortSequence();
   }

   private void restoreOriginalSlot() {
      if (this.originalSlot != -1) {
         if (mc.field_1724 == null) {
            SwapBackTracker.release(this);
            this.originalSlot = -1;
         } else if (!SwapBackTracker.isOwner(this)) {
            this.originalSlot = -1;
         } else if (!Prestige.silentRotationManager.hasActedThisTick()) {
            if (this.swapBack.getValue()) {
               InventoryUtil.selectSlot(this.originalSlot);
               Prestige.silentRotationManager.setActedThisTick(true);
            }

            SwapBackTracker.release(this);
            this.originalSlot = -1;
         }
      }
   }

   private void abortSequence() {
      this.restoreOriginalSlot();
      this.clearPlanCache();
      this.state = AutoAnchorState.IDLE;
      this.target = null;
      this.anchorPos = null;
      this.anchorSupportPos = null;
      this.anchorHitVec = null;
      this.coverPos = null;
      this.coverSupportPos = null;
      this.coverHitVec = null;
      this.plannedTargetPos = null;
      this.failedAttempts = 0;
      this.hurtWaitTicks = 0;
      sequenceActive = false;
   }

   private void resetAll() {
      this.clearPlanCache();
      this.state = AutoAnchorState.IDLE;
      this.target = null;
      this.anchorPos = null;
      this.anchorSupportPos = null;
      this.anchorHitVec = null;
      this.coverPos = null;
      this.coverSupportPos = null;
      this.coverHitVec = null;
      this.plannedTargetPos = null;
      this.originalSlot = -1;
      this.failedAttempts = 0;
      this.placeDelayTimer.reset();
      this.chargeDelayTimer.reset();
      this.detonateDelayTimer.reset();
      this.stallTimer.reset();
      sequenceActive = false;
      this.targetBoxFade.reset();
      this.anchorBoxFade.reset();
      this.coverBoxFade.reset();
      this.renderedTargetPos = null;
      this.renderedAnchorPos = null;
      this.renderedCoverPos = null;
   }
}
