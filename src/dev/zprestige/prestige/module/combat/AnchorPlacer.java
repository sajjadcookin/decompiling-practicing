package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.inventory.AnchorUseGuard;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.math.BlockChangeTracker;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2626;
import net.minecraft.class_3965;

public class AnchorPlacer extends Module implements RotationProvider {
   private EnumSetting fireMode;
   private RangeSetting delay;
   private EnumSetting swap;
   private BoolSetting swapBack;
   private BoolSetting silentAim;
   private FloatSetting silentAimFov;
   public ArrayList placedAnchors = new ArrayList();
   private StopWatch actionTimer = new StopWatch();
   private int swapBackSlot = -1;
   public static boolean acting;
   private int actingUntilAge = 0;

   public AnchorPlacer() {
      Bootstrap.pre(this);
      this.silentAimFov.visibleWhen(ignored -> this.silentAim.getValue());
      this.swapBack.visibleWhen(ignored -> this.swap.getValue().equals("Swap"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public boolean isPersistent() {
      return "Persistent".equals(this.fireMode.getValue());
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.placedAnchors.clear();
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2626 blockUpdate
         && blockUpdate.method_11308() != null
         && blockUpdate.method_11308().method_26204() != class_2246.field_23152) {
         mc.execute(() -> this.placedAnchors.remove(blockUpdate.method_11309()));
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (AnchorUseGuard.shouldCancelItemUse()) {
         event.cancel();
      }
   }

   @Override
   public void onEnable() {
      this.swapBackSlot = -1;
      acting = false;
      this.actingUntilAge = 0;
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.placedAnchors.clear();
      this.swapBackSlot = -1;
      acting = false;
      this.actingUntilAge = 0;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private void disableIfOneShot() {
      if (this.fireMode.getValue().equals("One-Shot")) {
         this.toggle();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      acting = mc.field_1724 != null && mc.field_1724.field_6012 <= this.actingUntilAge;
      if (mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !Prestige.silentRotationManager.hasActedThisTick()
         && !AutoObbyCrystal.sequenceActive
         && !AnchorPearlCatch.active
         && !SafeAnchor.isCoverPending()
         && this.actionTimer.hasElapsedRandom(this.delay)) {
         if (this.swapBackSlot != -1) {
            this.actingUntilAge = mc.field_1724.field_6012 + 2;
            acting = true;
            InventoryUtil.selectSlot(this.swapBackSlot);
            this.swapBackSlot = -1;
            this.disableIfOneShot();
         } else if (!this.silentAim.getValue()
            || mc.field_1765 instanceof class_3965 targetedHit
               && (
                  BlockUtil.isClickableBlockHit(targetedHit) && !BlockUtil.hasEntityAt(BlockUtil.getPlacePos(targetedHit))
                     || BlockUtil.isOf(targetedHit.method_17777(), class_2246.field_23152)
               )) {
            if (mc.field_1765 instanceof class_3965 crosshairHit) {
               if (!BlockChangeTracker.isRecentlyExploded(crosshairHit.method_17777()) && !BlockChangeTracker.isRecentlyPlaced(crosshairHit.method_17777())) {
                  boolean emptyAnchor = BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_23152)
                     && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) == 0;
                  if (BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_23152) && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) > 0) {
                     this.actingUntilAge = mc.field_1724.field_6012 + 2;
                     acting = true;
                     this.explodeAnchor(crosshairHit);
                  } else if (!BlockUtil.isClickableBlockHit(crosshairHit) && !emptyAnchor) {
                     this.disableIfOneShot();
                  } else {
                     this.actingUntilAge = mc.field_1724.field_6012 + 2;
                     acting = true;
                     this.placeOrChargeAnchor(crosshairHit, emptyAnchor);
                  }
               }
            } else {
               this.disableIfOneShot();
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.silentAim.getValue()) {
         return null;
      } else if (mc.field_1724.method_6115()) {
         return null;
      } else if (!this.actionTimer.hasElapsedRandom(this.delay)) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (SafeAnchor.isCoverPending()) {
         return null;
      } else if (AnchorPearlCatch.active) {
         return null;
      } else if (!(
         mc.field_1765 instanceof class_3965 crosshairHit
            && (
               BlockUtil.isClickableBlockHit(crosshairHit) && !BlockUtil.hasEntityAt(BlockUtil.getPlacePos(crosshairHit))
                  || BlockUtil.isOf(crosshairHit.method_17777(), class_2246.field_23152)
            )
      )) {
         Rotation bestRotation = null;
         double bestAngleDelta = Double.MAX_VALUE;

         for (class_2338 candidatePos : BlockUtil.getBlocksInRadius(5, pos -> BlockUtil.isClickableBlock(pos))) {
            if (!BlockUtil.hasEntityAt(candidatePos.method_10084())) {
               class_243 aimPoint = RaycastUtil.getVisibleTopPoint(candidatePos);
               if (aimPoint != null && !(mc.field_1724.method_33571().method_1022(aimPoint) > 4.4)) {
                  Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
                  rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
                  float yawDelta = rotation.getYaw() - mc.field_1724.method_36454();
                  float pitchDelta = rotation.getPitch() - mc.field_1724.method_36455();
                  if (!(Math.abs(yawDelta) > this.silentAimFov.getValue())
                     && RotationUtil.raycastRotation(rotation) instanceof class_3965 rayHit
                     && (rayHit.method_17777().equals(candidatePos) || rayHit.method_17777().method_10084().equals(candidatePos))) {
                     double angleDelta = Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
                     if (angleDelta < bestAngleDelta) {
                        bestAngleDelta = angleDelta;
                        bestRotation = rotation;
                     }
                  }
               }
            }
         }

         if (bestRotation == null) {
            return null;
         } else if (bestRotation.isClamped()) {
            return bestRotation;
         } else if (!(RotationUtil.raycastRotation(bestRotation) instanceof class_3965 bestHit)) {
            return bestRotation;
         } else if (!BlockChangeTracker.isRecentlyExploded(bestHit.method_17777()) && !BlockChangeTracker.isRecentlyPlaced(bestHit.method_17777())) {
            this.actOnBlockHit(bestHit);
            this.actionTimer.reset();
            this.delay.reroll();
            return bestRotation;
         } else {
            return bestRotation;
         }
      } else {
         return null;
      }
   }

   private void actOnBlockHit(class_3965 hitResult) {
      boolean emptyAnchor = BlockUtil.isOf(hitResult.method_17777(), class_2246.field_23152) && BlockUtil.getAnchorCharges(hitResult.method_17777()) == 0;
      if (BlockUtil.isOf(hitResult.method_17777(), class_2246.field_23152) && BlockUtil.getAnchorCharges(hitResult.method_17777()) > 0) {
         this.explodeAnchor(hitResult);
      } else if (BlockUtil.isClickableBlockHit(hitResult) || emptyAnchor) {
         this.placeOrChargeAnchor(hitResult, emptyAnchor);
      }
   }

   private void explodeAnchor(class_3965 hitResult) {
      Prestige.silentRotationManager.clearRotation();
      String var2 = this.swap.getValue();
      switch (var2) {
         case "Swap":
            Integer totemSlot = InventoryUtil.findHotbarSlot(class_1802.field_8288);
            if (totemSlot != null) {
               if (this.swapBack.getValue()) {
                  this.swapBackSlot = InventoryUtil.getSelectedSlot();
               }

               InventoryUtil.selectSlot(totemSlot);
            } else if (InventoryUtil.isHolding(class_1802.field_8801)) {
               Integer nonGlowstoneSlot = InventoryUtil.findSlotWithOtherItem(class_1802.field_8801);
               if (nonGlowstoneSlot == null) {
                  return;
               }

               if (this.swapBack.getValue()) {
                  this.swapBackSlot = InventoryUtil.getSelectedSlot();
               }

               InventoryUtil.selectSlot(nonGlowstoneSlot);
            }

            PlayerInteractions.interactBlock(hitResult);
            if (this.swapBackSlot == -1) {
               this.disableIfOneShot();
            }
            break;
         case "None":
            if (!InventoryUtil.isHolding(class_1802.field_8801)) {
               PlayerInteractions.interactBlock(hitResult);
               this.disableIfOneShot();
            }
      }
   }

   private void placeOrChargeAnchor(class_3965 hitResult, boolean emptyAnchor) {
      String placePos = this.swap.getValue();
      switch (placePos) {
         case "None":
            if (emptyAnchor) {
               if (!InventoryUtil.isHolding(class_1802.field_8801)) {
                  return;
               }
            } else if (!InventoryUtil.isHolding(class_1802.field_23141)) {
               return;
            }
            break;
         case "Swap":
            if (this.swapBack.getValue()) {
               this.swapBackSlot = InventoryUtil.getSelectedSlot();
            }

            if (emptyAnchor) {
               if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                  this.disableIfOneShot();
                  return;
               }
            } else if (!InventoryUtil.switchToBlock(class_2246.field_23152)) {
               this.disableIfOneShot();
               return;
            }
      }

      class_2338 placePos = !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_10036)
            && !BlockUtil.isOf(hitResult.method_17777(), BlockUtil.getShortGrass())
         ? hitResult.method_17777()
            .method_10069(hitResult.method_17780().method_10148(), hitResult.method_17780().method_10164(), hitResult.method_17780().method_10165())
         : hitResult.method_17777();
      if (!emptyAnchor) {
         this.placedAnchors.add(placePos);
      }

      Prestige.silentRotationManager.clearRotation();
      PlayerInteractions.interactBlock(hitResult);
      this.actionTimer.reset();
      this.delay.reroll();
      if (this.swapBackSlot == -1) {
         this.disableIfOneShot();
      }
   }
}
