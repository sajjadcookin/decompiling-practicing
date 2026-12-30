package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.AnchorUseGuard;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.math.BlockChangeTracker;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2626;
import net.minecraft.class_2885;
import net.minecraft.class_3965;

public class AnchorExploder extends Module implements RotationProvider {
   private BoolSetting onlyOwnAnchors;
   private RangeSetting delay;
   private BoolSetting glowstone;
   private EnumSetting glowstoneSwap;
   private BoolSetting glowstoneSwapBack;
   private BoolSetting explode;
   private EnumSetting explodeSwap;
   private IntSetting explodeSlot;
   private BoolSetting explodeSwapBack;
   private BoolSetting explodeDamageTick;
   private BoolSetting disableAfterExplode;
   private MultiSetting silentAim;
   private FloatSetting silentAimFov;
   public static boolean lookingAtAnchor;
   private StopWatch actionTimer = new StopWatch();
   private ArrayList ownAnchors = new ArrayList();
   private int glowstoneSwapBackSlot = -1;
   private int explodeSwapBackSlot = -1;

   public AnchorExploder() {
      Bootstrap.pre(this);
      this.glowstoneSwap.visibleWhen(ignored -> this.glowstone.getValue());
      this.explodeSwapBack.visibleWhen(ignored -> this.explode.getValue() && this.explodeSwap.getValue().equals("Swap"));
      this.explodeDamageTick.visibleWhen(ignored -> this.explode.getValue());
      this.explodeSlot.visibleWhen(ignored -> this.explode.getValue());
      this.silentAimFov.visibleWhen(ignored -> this.silentAim.isSelected("Glowstone") || this.silentAim.isSelected("Explode"));
      this.glowstoneSwapBack.visibleWhen(ignored -> this.glowstone.getValue() && this.glowstoneSwap.getValue().equals("Swap"));
      this.explodeSwap.visibleWhen(ignored -> this.explode.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public boolean isPersistent() {
      return Boolean.FALSE.equals(this.disableAfterExplode.getValue());
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.getKey() == 9998 && mc.field_1724.method_6047().method_7909().equals(class_2246.field_10171.method_8389())) {
         event.cancel();
      } else if (AnchorUseGuard.shouldCancelItemUse()) {
         event.cancel();
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.ownAnchors.clear();
      this.glowstoneSwapBackSlot = -1;
      this.explodeSwapBackSlot = -1;
      lookingAtAnchor = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.ownAnchors.clear();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !Prestige.silentRotationManager.hasActedThisTick()
         && !AutoObbyCrystal.sequenceActive
         && !AnchorPearlCatch.active
         && !SafeAnchor.isCoverPending()
         && this.actionTimer.hasElapsedRandom(this.delay)) {
         this.actionTimer.reset();
         this.delay.reroll();
         if (this.onlyOwnAnchors.getValue()) {
            this.ownAnchors.removeIf(anchorPos -> mc.field_1687.method_8320((class_2338)anchorPos).method_26204() != class_2246.field_23152);
         }

         if (mc.field_1765 instanceof class_3965 crosshairHit) {
            if (BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)) {
               lookingAtAnchor = true;
               if (BlockChangeTracker.isRecentlyExploded(crosshairHit.method_17777()) || BlockChangeTracker.isRecentlyPlaced(crosshairHit.method_17777())) {
                  return;
               }

               if (this.glowstone.getValue() && this.tryChargeAnchor()) {
                  return;
               }

               if (this.explode.getValue()) {
                  this.tryExplodeAnchor();
               }
            } else {
               lookingAtAnchor = false;
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.silentAim.isSelected("Glowstone") && !this.silentAim.isSelected("Explode")) {
         return null;
      } else if (mc.field_1724.method_6115()) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else {
         boolean silentCharge = this.silentAim.isSelected("Glowstone") && this.glowstone.getValue();
         boolean silentExplode = this.silentAim.isSelected("Explode") && this.explode.getValue();
         if (!silentCharge && !silentExplode) {
            return null;
         } else if (SafeAnchor.isCoverPending()) {
            return null;
         } else if (AnchorPearlCatch.active) {
            return null;
         } else if (mc.field_1765 instanceof class_3965 crosshairHit && BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)) {
            return null;
         } else {
            Rotation bestRotation = null;
            boolean bestNeedsCharge = false;
            double bestDistance = Double.MAX_VALUE;

            for (class_2338 anchorPos : BlockUtil.getBlocksInRadius(5, pos -> BlockUtil.isOf(pos, class_2246.field_23152))) {
               if (!(PositionUtil.getPlayerPos().method_1022(anchorPos.method_46558()) > PlayerInteractions.getReachDistance())
                  && (!this.onlyOwnAnchors.getValue() || this.ownAnchors.contains(anchorPos))) {
                  int charges = BlockUtil.getAnchorCharges(anchorPos);
                  boolean needsCharge = silentCharge && charges == 0;
                  boolean canExplode = silentExplode && charges > 0;
                  if (needsCharge || canExplode) {
                     class_243 aimPoint = RaycastUtil.getVisibleTopPoint(anchorPos);
                     if (aimPoint == null) {
                        aimPoint = anchorPos.method_46558();
                     }

                     Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
                     rotation = RotationUtil.addRandomJitter(rotation, aimPoint);
                     float yawDelta = rotation.getYaw() - mc.field_1724.method_36454();
                     if (!(yawDelta > this.silentAimFov.getValue())
                        && !(yawDelta < -this.silentAimFov.getValue())
                        && RotationUtil.raycastRotation(rotation) instanceof class_3965 rayHit
                        && rayHit.method_17777().equals(anchorPos)) {
                        double distance = PositionUtil.getPlayerPos().method_1022(anchorPos.method_46558());
                        if (distance < bestDistance) {
                           bestDistance = distance;
                           bestRotation = rotation;
                           bestNeedsCharge = needsCharge;
                        }
                     }
                  }
               }
            }

            if (bestRotation == null) {
               return null;
            } else if (bestRotation.isClamped()) {
               return bestRotation;
            } else if (RotationUtil.raycastRotation(bestRotation) instanceof class_3965 bestHit) {
               if (!BlockChangeTracker.isRecentlyExploded(bestHit.method_17777()) && !BlockChangeTracker.isRecentlyPlaced(bestHit.method_17777())) {
                  if (bestNeedsCharge) {
                     String var22 = this.glowstoneSwap.getValue();
                     switch (var22) {
                        case "None":
                           if (!InventoryUtil.isHolding(class_1802.field_8801)) {
                              return null;
                           }
                           break;
                        case "Swap":
                           if (this.glowstoneSwapBack.getValue()) {
                              this.glowstoneSwapBackSlot = InventoryUtil.getSelectedSlot();
                           }

                           if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                              return null;
                           }
                     }

                     PlayerInteractions.interactBlock(bestHit);
                  } else {
                     String var23 = this.explodeSwap.getValue();
                     switch (var23) {
                        case "None":
                           if (this.explodeSlot.getValue() - 1 != InventoryUtil.getSelectedSlot()) {
                              return null;
                           }
                           break;
                        case "Swap":
                           if (this.explodeSwapBack.getValue()) {
                              this.explodeSwapBackSlot = InventoryUtil.getSelectedSlot();
                           }

                           InventoryUtil.selectSlot(this.explodeSlot.getValue() - 1);
                     }

                     if (this.explodeDamageTick.getValue()) {
                        class_1657 enemy = TargetSelector.getClosestEnemy();
                        if (enemy != null && mc.field_1724.method_5739(enemy) < 10.0F && enemy.field_6235 != 0) {
                           return null;
                        }
                     }

                     PlayerInteractions.interactBlock(bestHit);
                     BlockChangeTracker.markExplosion(bestHit.method_17777());
                  }

                  return bestRotation;
               } else {
                  return bestRotation;
               }
            } else {
               return null;
            }
         }
      }
   }

   private boolean tryChargeAnchor() {
      if (this.glowstoneSwapBackSlot != -1) {
         InventoryUtil.selectSlot(this.glowstoneSwapBackSlot);
         this.glowstoneSwapBackSlot = -1;
         return false;
      } else if (!(mc.field_1765 instanceof class_3965 crosshairHit)) {
         return false;
      } else if (!mc.field_1724.method_5715()
         && BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)
         && (!this.onlyOwnAnchors.getValue() || this.ownAnchors.contains(crosshairHit.method_17777()))
         && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) == 0) {
         String var4 = this.glowstoneSwap.getValue();
         switch (var4) {
            case "None":
               if (!InventoryUtil.isHolding(class_1802.field_8801)) {
                  return false;
               }
               break;
            case "Swap":
               if (this.glowstoneSwapBack.getValue()) {
                  this.glowstoneSwapBackSlot = InventoryUtil.getSelectedSlot();
               }

               if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
                  return false;
               }
         }

         Prestige.silentRotationManager.clearRotation();
         PlayerInteractions.interactBlock(crosshairHit);
         return true;
      } else {
         return false;
      }
   }

   private void tryExplodeAnchor() {
      if (this.explodeDamageTick.getValue()) {
         class_1657 enemy = TargetSelector.getClosestEnemy();
         if (enemy != null && mc.field_1724.method_5739(enemy) < 10.0F && enemy.field_6235 != 0) {
            return;
         }
      }

      if (this.explodeSwapBackSlot != -1) {
         InventoryUtil.selectSlot(this.explodeSwapBackSlot);
         this.explodeSwapBackSlot = -1;
      } else if (mc.field_1765 instanceof class_3965 crosshairHit
         && !mc.field_1724.method_5715()
         && BlockUtil.isBlock(crosshairHit.method_17777(), class_2246.field_23152)
         && (!this.onlyOwnAnchors.getValue() || this.ownAnchors.contains(crosshairHit.method_17777()))
         && BlockUtil.getAnchorCharges(crosshairHit.method_17777()) != 0) {
         String var5 = this.explodeSwap.getValue();
         switch (var5) {
            case "None":
               if (this.explodeSlot.getValue() - 1 != InventoryUtil.getSelectedSlot()) {
                  return;
               }
               break;
            case "Swap":
               if (this.explodeSwapBack.getValue()) {
                  this.explodeSwapBackSlot = InventoryUtil.getSelectedSlot();
               }

               InventoryUtil.selectSlot(this.explodeSlot.getValue() - 1);
         }

         Prestige.silentRotationManager.clearRotation();
         PlayerInteractions.interactBlock(crosshairHit);
         BlockChangeTracker.markExplosion(crosshairHit.method_17777());
         if (this.disableAfterExplode.getValue()) {
            this.toggle();
         }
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
         if (this.onlyOwnAnchors.getValue() && !this.ownAnchors.contains(placePos)) {
            this.ownAnchors
               .add(
                  !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_23152)
                        && !BlockUtil.isOf(hitResult.method_17777(), class_2246.field_10036)
                        && !BlockUtil.isOf(hitResult.method_17777(), BlockUtil.getShortGrass())
                     ? placePos
                     : hitResult.method_17777()
               );
         }
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2626 blockUpdate
         && blockUpdate.method_11308() != null
         && blockUpdate.method_11308().method_26204() != class_2246.field_23152) {
         mc.execute(() -> this.ownAnchors.remove(blockUpdate.method_11309()));
      }
   }
}
