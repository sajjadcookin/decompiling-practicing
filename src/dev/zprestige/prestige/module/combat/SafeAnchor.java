package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.AnchorUseGuard;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.math.BlockChangeTracker;
import dev.zprestige.prestige.render.DelayTimer;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2626;
import net.minecraft.class_2680;
import net.minecraft.class_2885;
import net.minecraft.class_3532;
import net.minecraft.class_3965;

public class SafeAnchor extends Module implements RotationProvider {
   private EnumSetting mode;
   private BoolSetting onlyOwn;
   private FloatSetting minDamage;
   private FloatSetting maxDamage;
   private EnumSetting coverTiming;
   private RangeSetting delay;
   private EnumSetting swap;
   private EnumSetting block;
   private IntSetting limit;
   private FloatSetting fov;
   private HashMap coverCounts = new HashMap();
   private HashMap reactionTimers = new HashMap();
   private class_2338 lastPlacedAnchor;
   private int lastAnchorCharges;
   private ArrayList nearbyAnchors = new ArrayList();
   private ArrayList ownAnchors = new ArrayList();
   private StopWatch delayTimer = new StopWatch();
   private static boolean coverPending;

   public SafeAnchor() {
      Bootstrap.pre(this);
      this.coverTiming.visibleWhen(ignored -> this.mode.getValue().equals("Legit"));
      this.fov.visibleWhen(ignored -> this.mode.getValue().equals("Blatant"));
      this.onlyOwn.visibleWhen(ignored -> this.mode.getValue().equals("Blatant"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   public static boolean isCoverPending() {
      return coverPending;
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.coverCounts.clear();
      this.reactionTimers.clear();
      this.nearbyAnchors.clear();
      this.ownAnchors.clear();
      this.lastPlacedAnchor = null;
      this.lastAnchorCharges = 0;
      coverPending = false;
   }

   private void updateCoverPending() {
      coverPending = false;
      if (this.mode.getValue().equalsIgnoreCase("Legit")) {
         if (this.lastPlacedAnchor == null) {
            return;
         }

         if (!BlockUtil.isOf(this.lastPlacedAnchor, class_2246.field_23152)
            || PositionUtil.getPlayerPos().method_1022(this.lastPlacedAnchor.method_46558()) > PlayerInteractions.getReachDistance()
            || mc.field_1724.method_23318() < this.lastPlacedAnchor.method_10264()
            || this.coverCounts.getOrDefault(this.lastPlacedAnchor, 0) >= this.limit.getValue()) {
            this.lastAnchorCharges = 0;
            return;
         }

         int charges = BlockUtil.getAnchorCharges(this.lastPlacedAnchor);
         if (charges > 0 && this.lastAnchorCharges == 0) {
            this.delayTimer.reset();
            this.delay.reroll();
         }

         this.lastAnchorCharges = charges;
         if (!this.coverTiming.getValue().equals("Before Charge") && charges == 0) {
            return;
         }

         if (this.delayTimer.hasElapsed(this.delay.getRolled() + 250.0F)) {
            return;
         }

         if (this.swap.getValue().equals("None")
            && !InventoryUtil.isHolding((this.block.getValue().equals("Glowstone") ? class_2246.field_10171 : class_2246.field_10540).method_8389())) {
            return;
         }

         coverPending = Prestige.damageCalculator.getAnchorDamage(mc.field_1724, this.lastPlacedAnchor.method_46558())
            >= this.minDamage.getValue().floatValue();
      } else {
         for (class_2338 anchorPos : this.reactionTimers.keySet()) {
            if (BlockUtil.isOf(anchorPos, class_2246.field_23152)
               && (!this.onlyOwn.getValue() || this.ownAnchors.contains(anchorPos))
               && this.coverCounts.getOrDefault(anchorPos, 0) < this.limit.getValue()) {
               DelayTimer reactionTimer = (DelayTimer)this.reactionTimers.get(anchorPos);
               if ((reactionTimer != null && !reactionTimer.hasElapsed() || !this.delayTimer.hasElapsedRandom(this.delay))
                  && Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorPos.method_46558()) >= this.minDamage.getValue().floatValue()) {
                  coverPending = true;
                  return;
               }
            }
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.updateCoverPending();
      if (this.onlyOwn.getValue()) {
         this.ownAnchors.removeIf(ownAnchorPos -> mc.field_1687.method_8320((class_2338)ownAnchorPos).method_26204() != class_2246.field_23152);
      }

      this.coverCounts.keySet().removeIf(coveredAnchorPos -> !BlockUtil.isOf((class_2338)coveredAnchorPos, class_2246.field_23152));
      this.reactionTimers.keySet().removeIf(timedAnchorPos -> !BlockUtil.isOf((class_2338)timedAnchorPos, class_2246.field_23152));
      if (this.mode.getValue().equalsIgnoreCase("Legit")
         && mc.field_1755 == null
         && !mc.field_1724.method_6115()
         && mc.field_1724.method_24828()
         && !Prestige.silentRotationManager.hasActedThisTick()
         && this.lastPlacedAnchor != null) {
         if (!BlockUtil.isOf(this.lastPlacedAnchor, class_2246.field_23152)
            || PositionUtil.getPlayerPos().method_1022(this.lastPlacedAnchor.method_46558()) > PlayerInteractions.getReachDistance()) {
            this.lastPlacedAnchor = null;
         } else if (this.delayTimer.hasElapsedRandom(this.delay)) {
            class_2338 anchorPos = this.lastPlacedAnchor;
            if (!(mc.field_1724.method_23318() < anchorPos.method_10264())) {
               class_2248 coverBlock = this.block.getValue().equals("Glowstone") ? class_2246.field_10171 : class_2246.field_10540;
               if ((!this.swap.getValue().equals("None") || InventoryUtil.isHolding(coverBlock.method_8389()))
                  && mc.field_1765 instanceof class_3965 crosshairHit
                  && !BlockChangeTracker.isRecentlyExploded(crosshairHit.method_17777())
                  && !BlockChangeTracker.isRecentlyPlaced(crosshairHit.method_17777())) {
                  class_2338 hitPos = crosshairHit.method_17777();
                  if (!anchorPos.equals(hitPos)
                     && this.coverCounts.getOrDefault(anchorPos, 0) < this.limit.getValue()
                     && (!this.coverTiming.getValue().equals("After Charge") || BlockUtil.getAnchorCharges(anchorPos) != 0)
                     && !(Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorPos.method_46558()) < this.minDamage.getValue().floatValue())
                     && (
                        !BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_10036)
                              && !BlockUtil.isOf(crosshairHit.method_17777(), BlockUtil.getShortGrass())
                           ? hitPos.method_10264() < anchorPos.method_10264()
                           : hitPos.method_10264() <= anchorPos.method_10264()
                     )
                     && hitPos.method_10264() >= anchorPos.method_10264() - 1
                     && !(mc.field_1724.method_5707(anchorPos.method_46558()) > mc.field_1724.method_5707(this.lastPlacedAnchor.method_46558()))
                     && !(anchorPos.method_19770(this.lastPlacedAnchor.method_46558()) > mc.field_1724.method_5707(this.lastPlacedAnchor.method_46558()))) {
                     class_2338 coverPos = !BlockUtil.isOf(hitPos, class_2246.field_10036) && !BlockUtil.isOf(hitPos, BlockUtil.getShortGrass())
                        ? hitPos.method_10069(
                           crosshairHit.method_17780().method_10148(), crosshairHit.method_17780().method_10164(), crosshairHit.method_17780().method_10165()
                        )
                        : hitPos;
                     class_2680 previousState = mc.field_1687.method_8320(coverPos);
                     mc.field_1687.method_8501(coverPos, coverBlock.method_9564());
                     double coveredDamage = Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorPos.method_46558());
                     mc.field_1687.method_8501(coverPos, previousState);
                     if (!(coveredDamage > this.maxDamage.getValue().floatValue())) {
                        this.coverCounts.merge(anchorPos, 1, (oldCount, increment) -> Integer.sum(oldCount, increment));
                        Prestige.silentRotationManager.clearRotation();
                        InventoryUtil.runWithBlock(coverBlock, () -> PlayerInteractions.interactBlock(crosshairHit), this.swap.getValue().equals("Silent"));
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (AnchorUseGuard.shouldCancelItemUse()) {
         event.cancel();
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket
         && (interactPacket.method_12546().equals(class_1268.field_5808) ? mc.field_1724.method_6047() : mc.field_1724.method_6079()).method_7909()
            == class_1802.field_23141) {
         class_3965 hitResult = interactPacket.method_12543();
         class_2338 placePos = hitResult.method_17777()
            .method_10069(hitResult.method_17780().method_10148(), hitResult.method_17780().method_10164(), hitResult.method_17780().method_10165());
         if (!this.onlyOwn.getValue() || this.ownAnchors.contains(placePos)) {
            return;
         }

         this.ownAnchors
            .add(
               !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_23152)
                     && !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_10036)
                     && !BlockUtil.isOf(hitResult.method_17777(), BlockUtil.getShortGrass())
                  ? placePos
                  : hitResult.method_17777()
            );
      }

      if (this.mode.getValue().equalsIgnoreCase("Legit")
         && event.getPacket() instanceof class_2885 legitPacket
         && (legitPacket.method_12546().equals(class_1268.field_5808) ? mc.field_1724.method_6047() : mc.field_1724.method_6079()).method_7909()
            == class_1802.field_23141) {
         class_3965 legitHit = legitPacket.method_12543();
         class_2338 legitPlacePos = legitHit.method_17777()
            .method_10069(legitHit.method_17780().method_10148(), legitHit.method_17780().method_10164(), legitHit.method_17780().method_10165());
         this.lastPlacedAnchor = !BlockUtil.isOf(legitHit.method_17777(), class_2246.field_23152)
               && !BlockUtil.isOf(legitHit.method_17777(), class_2246.field_10036)
               && !BlockUtil.isOf(legitHit.method_17777(), BlockUtil.getShortGrass())
            ? legitPlacePos
            : legitHit.method_17777();
         this.lastAnchorCharges = 0;
         this.delayTimer.reset();
         this.delay.reroll();
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.coverCounts.clear();
      this.reactionTimers.clear();
      this.nearbyAnchors.clear();
      this.lastPlacedAnchor = null;
      this.lastAnchorCharges = 0;
      coverPending = false;
   }

   @Override
   public Rotation provideRotation() {
      if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (!this.mode.getValue().equalsIgnoreCase("Blatant")) {
         return null;
      } else if (mc.field_1755 == null && !mc.field_1724.method_6115()) {
         if (!this.delayTimer.hasElapsedRandom(this.delay)) {
            return null;
         } else if (this.swap.getValue().equals("None")
            && !InventoryUtil.isHolding(this.block.getValue().equals("Glowstone") ? class_2246.field_10171.method_8389() : class_2246.field_10540.method_8389())
            )
          {
            return null;
         } else {
            class_2248 coverBlock = this.block.getValue().equals("Glowstone") ? class_2246.field_10171 : class_2246.field_10540;
            this.nearbyAnchors.clear();

            for (class_2338 scannedPos : BlockUtil.getBlocksInRadius(10, pos -> BlockUtil.isOf(pos, class_2246.field_23152))) {
               if (PositionUtil.getPlayerPos().method_1022(scannedPos.method_46558()) <= 10.0) {
                  this.nearbyAnchors.add(scannedPos);
                  this.reactionTimers.computeIfAbsent(scannedPos, ignored -> new DelayTimer(this.delay.randomInRange()));
               }
            }

            class_239 bestHit = null;
            Rotation bestRotation = null;
            class_2338 bestAnchorPos = null;
            double bestCoveredDamage = Double.MAX_VALUE;

            for (class_2338 anchorPos : this.nearbyAnchors) {
               if (this.ownAnchors.contains(anchorPos) || !this.onlyOwn.getValue()) {
                  DelayTimer reactionTimer = (DelayTimer)this.reactionTimers.get(anchorPos);
                  if (reactionTimer != null
                     && reactionTimer.hasElapsed()
                     && !(Prestige.damageCalculator.getAnchorDamage(mc.field_1724, anchorPos.method_46558()) < this.minDamage.getValue().floatValue())
                     && this.coverCounts.getOrDefault(anchorPos, 0) < this.limit.getValue()) {
                     for (int dx = -5; dx <= 5; dx++) {
                        for (int dz = -5; dz <= 5; dz++) {
                           if (!(PositionUtil.getPlayerPos().method_1022(anchorPos.method_46558()) > PlayerInteractions.getReachDistance())) {
                              class_2338 supportPos = anchorPos.method_10069(dx, -1, dz);
                              if (BlockUtil.isClickableBlock(supportPos) && !BlockUtil.hasEntityAt(supportPos.method_10084())) {
                                 class_2338 coverPos = anchorPos.method_10069(dx, 0, dz);
                                 double coveredDamage = Prestige.damageCalculator
                                    .getAnchorDamage(mc.field_1724, anchorPos.method_46558(), coverPos, coverBlock.method_9564());
                                 if (!(coveredDamage > this.maxDamage.getValue().floatValue())) {
                                    class_243 aimPoint = RaycastUtil.getVisibleTopPoint(supportPos);
                                    if (aimPoint != null) {
                                       Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
                                       float yawDelta = class_3532.method_15393(rotation.getYaw() - mc.field_1724.method_36454());
                                       if (!(yawDelta > this.fov.getValue()) && !(yawDelta < -this.fov.getValue())) {
                                          class_239 rayHit = RotationUtil.raycastRotation(rotation);
                                          if (!(rayHit.method_17784().method_1022(aimPoint) > 0.5) && (bestHit == null || coveredDamage < bestCoveredDamage)) {
                                             bestHit = rayHit;
                                             bestCoveredDamage = coveredDamage;
                                             bestRotation = rotation;
                                             bestAnchorPos = anchorPos;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (bestHit == null) {
               return null;
            } else if (bestRotation.isClamped()) {
               return bestRotation;
            } else {
               class_239 hitToPlace = bestHit;
               if (hitToPlace instanceof class_3965 blockHit
                  && (BlockChangeTracker.isRecentlyExploded(blockHit.method_17777()) || BlockChangeTracker.isRecentlyPlaced(blockHit.method_17777()))) {
                  return bestRotation;
               } else {
                  InventoryUtil.runWithBlock(coverBlock, () -> PlayerInteractions.interactBlock((class_3965)hitToPlace), this.swap.getValue().equals("Silent"));
                  this.coverCounts.merge(bestAnchorPos, 1, (oldCount, increment) -> Integer.sum(oldCount, increment));
                  this.delayTimer.reset();
                  this.delay.reroll();
                  return bestRotation;
               }
            }
         }
      } else {
         return null;
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2626 blockUpdate) {
         if (blockUpdate.method_11308() == null || blockUpdate.method_11308().method_26204() == class_2246.field_23152) {
            return;
         }

         mc.execute(() -> this.ownAnchors.remove(blockUpdate.method_11309()));
      }
   }
}
