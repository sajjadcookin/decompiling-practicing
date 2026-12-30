package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2885;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class AutoDrain extends Module implements RotationProvider {
   private EnumSetting mode;
   private MultiSetting liquid;
   private RangeSetting delay;
   private EnumSetting swap;
   private BoolSetting fallbackToCobweb;
   private BoolSetting interact;
   private BoolSetting swapBack;
   private FloatSetting silentAimFov;
   private ArrayList ownPlacedLiquids = new ArrayList();
   private ArrayList drainedPositions = new ArrayList();
   private int previousSlot = -1;
   private boolean awaitingSwapBack = false;
   private StopWatch actionTimer = new StopWatch();

   public AutoDrain() {
      Bootstrap.pre(this);
      this.swapBack.visibleWhen(ignored -> this.swap.getValue().equals("Normal") && this.interact.getValue());
      this.silentAimFov.visibleWhen(ignored -> this.mode.getValue().equals("Silent Aim"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      this.previousSlot = -1;
      this.awaitingSwapBack = false;
      this.actionTimer.reset();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      if (this.swapBack.getValue() && this.previousSlot != -1) {
         if (Prestige.silentRotationManager.hasActedThisTick()) {
            Prestige.silentRotationManager.scheduleSlotSwitch(this.previousSlot);
         } else {
            InventoryUtil.selectSlot(this.previousSlot);
         }

         this.previousSlot = -1;
      }

      this.drainedPositions.clear();
      this.awaitingSwapBack = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.ownPlacedLiquids.clear();
      this.drainedPositions.clear();
      this.previousSlot = -1;
      this.awaitingSwapBack = false;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.ownPlacedLiquids.removeIf(pos -> !this.isLiquid(mc.field_1687.method_8320((class_2338)pos).method_26204()));
      this.drainedPositions.removeIf(pos -> !this.isLiquid(mc.field_1687.method_8320((class_2338)pos).method_26204()));
      if (this.mode.getValue().equals("Legit") && !mc.field_1724.method_6115() && !Prestige.silentRotationManager.hasActedThisTick()) {
         if (this.awaitingSwapBack && this.previousSlot != -1) {
            if (this.actionTimer.hasElapsedRandom(this.delay)) {
               if (this.swapBack.getValue() && this.interact.getValue()) {
                  InventoryUtil.selectSlot(this.previousSlot);
               }

               this.previousSlot = -1;
               this.awaitingSwapBack = false;
               this.actionTimer.reset();
               this.delay.reroll();
            }
         } else if (this.actionTimer.hasElapsedRandom(this.delay)
            && (
               InventoryUtil.findHotbarSlot(class_1802.field_8550) != null
                  || this.fallbackToCobweb.getValue() && InventoryUtil.findHotbarSlot(class_1802.field_8786) != null
            )) {
            class_1657 enemy = TargetSelector.getClosestEnemy();
            if (enemy != null && !(PositionUtil.getEntityPos(enemy).method_1022(PositionUtil.getPlayerPos()) > 10.0)) {
               class_3965 hitResult = this.raycastCrosshairLiquid();
               if (hitResult != null) {
                  class_2338 liquidPos = hitResult.method_17777();
                  if (this.isDrainable(liquidPos) && this.tryDrain(liquidPos, hitResult)) {
                     this.actionTimer.reset();
                     this.delay.reroll();
                  }
               }
            }
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else if (!this.mode.getValue().equalsIgnoreCase("Silent Aim")) {
         return null;
      } else if (mc.field_1724.method_6115()) {
         return null;
      } else if (this.awaitingSwapBack && this.previousSlot != -1) {
         if (!this.actionTimer.hasElapsedRandom(this.delay)) {
            return null;
         } else {
            if (this.swapBack.getValue() && this.interact.getValue()) {
               InventoryUtil.selectSlot(this.previousSlot);
            }

            this.previousSlot = -1;
            this.awaitingSwapBack = false;
            this.actionTimer.reset();
            this.delay.reroll();
            return null;
         }
      } else if (!this.actionTimer.hasElapsedRandom(this.delay)) {
         return null;
      } else if (InventoryUtil.findHotbarSlot(class_1802.field_8550) != null
         || this.fallbackToCobweb.getValue() && InventoryUtil.findHotbarSlot(class_1802.field_8786) != null) {
         class_1657 enemy = TargetSelector.getClosestEnemy();
         if (enemy != null && !(PositionUtil.getEntityPos(enemy).method_1022(PositionUtil.getPlayerPos()) > 10.0)) {
            class_3965 hitResult = this.findReachableLiquidHit();
            if (hitResult == null) {
               return null;
            } else {
               class_2338 liquidPos = hitResult.method_17777();
               boolean useCobweb = InventoryUtil.findHotbarSlot(class_1802.field_8550) == null && this.fallbackToCobweb.getValue();
               Rotation rotation;
               if (useCobweb) {
                  class_243 aimPoint = class_243.method_24953(liquidPos.method_10074()).method_1031(0.0, 0.5, 0.0);
                  rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
                  class_239 cobwebHit = RotationUtil.raycastRotation(rotation);
                  if (cobwebHit == null || cobwebHit.method_17783() != class_240.field_1332 || !(cobwebHit instanceof class_3965 cobwebBlockHit)) {
                     return null;
                  }

                  hitResult = cobwebBlockHit;
               } else {
                  rotation = Prestige.silentRotationManager.getRotationTowards(hitResult.method_17784());
               }

               if (Math.abs(rotation.getYaw() - mc.field_1724.method_36454()) > this.silentAimFov.getValue()) {
                  return null;
               } else if (rotation.isClamped()) {
                  return rotation;
               } else {
                  Prestige.silentRotationManager.setActiveRotation(rotation);
                  if (this.tryDrain(liquidPos, hitResult)) {
                     this.actionTimer.reset();
                     this.delay.reroll();
                  }

                  return rotation;
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket) {
         class_1799 usedStack = interactPacket.method_12546() == class_1268.field_5808 ? mc.field_1724.method_6047() : mc.field_1724.method_6079();
         if (usedStack.method_7909() == class_1802.field_8705 || usedStack.method_7909() == class_1802.field_8187) {
            class_3965 hitResult = interactPacket.method_12543();
            this.ownPlacedLiquids
               .add(
                  hitResult.method_17777()
                     .method_10069(hitResult.method_17780().method_10148(), hitResult.method_17780().method_10164(), hitResult.method_17780().method_10165())
               );
         }
      }
   }

   private boolean tryDrain(class_2338 liquidPos, class_3965 hitResult) {
      if (this.drainedPositions.contains(liquidPos)) {
         return false;
      } else if (InventoryUtil.findHotbarSlot(class_1802.field_8550) != null) {
         if (!InventoryUtil.isHolding(class_1802.field_8550)) {
            if (this.swap.getValue().equals("None")) {
               return false;
            } else {
               if (this.previousSlot == -1) {
                  this.previousSlot = InventoryUtil.getSelectedSlot();
               }

               InventoryUtil.switchToItem(class_1802.field_8550);
               return true;
            }
         } else {
            if (this.interact.getValue()) {
               PlayerInteractions.interactItem(class_1268.field_5808);
               this.awaitingSwapBack = true;
            }

            this.drainedPositions.add(liquidPos);
            return true;
         }
      } else {
         return this.fallbackToCobweb.getValue() && this.tryPlaceCobweb(liquidPos, hitResult);
      }
   }

   private boolean tryPlaceCobweb(class_2338 liquidPos, class_3965 hitResultx) {
      if (!this.interact.getValue()) {
         return false;
      } else if (!InventoryUtil.isHolding(class_1802.field_8786)) {
         if (this.swap.getValue().equals("None")) {
            return false;
         } else if (InventoryUtil.findHotbarSlot(class_1802.field_8786) == null) {
            return false;
         } else {
            if (this.previousSlot == -1) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
            }

            InventoryUtil.switchToItem(class_1802.field_8786);
            return true;
         }
      } else if (!this.mode.getValue().equals("Silent Aim") && !(mc.field_1765 instanceof class_3965 hitResultx)) {
         return false;
      } else {
         PlayerInteractions.interactBlock(hitResultx);
         this.drainedPositions.add(liquidPos);
         this.awaitingSwapBack = this.previousSlot != -1;
         return true;
      }
   }

   private class_3965 raycastCrosshairLiquid() {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 lookVec = mc.field_1724.method_5828(1.0F);
      class_3965 hitResult = mc.field_1687
         .method_17742(
            new class_3959(
               eyePos,
               eyePos.method_1019(lookVec.method_1021(PlayerInteractions.getReachDistance())),
               class_3960.field_17559,
               class_242.field_1345,
               mc.field_1724
            )
         );
      return hitResult != null && hitResult.method_17783() == class_240.field_1332 ? hitResult : null;
   }

   private class_3965 findReachableLiquidHit() {
      class_243 eyePos = mc.field_1724.method_33571();

      for (class_2338 pos : class_2338.method_25996(mc.field_1724.method_24515(), 5, 5, 5)) {
         if (!(PositionUtil.getPlayerPos().method_1022(pos.method_46558()) > PlayerInteractions.getReachDistance()) && this.isDrainable(pos)) {
            class_238 blockBox = new class_238(
               pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1, pos.method_10264() + 1, pos.method_10260() + 1
            );
            if (!(eyePos.method_1022(this.getClosestPointInBox(eyePos, blockBox)) > PlayerInteractions.getReachDistance())) {
               class_3965 hitResult = mc.field_1687
                  .method_17742(new class_3959(eyePos, blockBox.method_1005(), class_3960.field_17559, class_242.field_1345, mc.field_1724));
               if (hitResult.method_17783() != class_240.field_1333 && hitResult.method_17777().method_19455(pos) == 0) {
                  return hitResult;
               }
            }
         }
      }

      return null;
   }

   private boolean isDrainable(class_2338 pos) {
      if (!this.isLiquid(mc.field_1687.method_8320(pos).method_26204())) {
         return false;
      } else if (!mc.field_1687.method_8316(pos).method_15771()) {
         return false;
      } else if (this.drainedPositions.contains(pos)) {
         return false;
      } else {
         return this.ownPlacedLiquids.contains(pos) ? false : this.isSelectedLiquid(mc.field_1687.method_8320(pos).method_26204(), pos);
      }
   }

   private boolean isSelectedLiquid(class_2248 block, class_2338 pos) {
      if (this.liquid.isSelected("Water") && block == class_2246.field_10382) {
         return true;
      } else if (this.liquid.isSelected("Lava") && block == class_2246.field_10164) {
         return true;
      } else {
         return this.liquid.isSelected("Water On Web") && block == class_2246.field_10382 && this.isNextToCobweb(pos)
            ? true
            : this.liquid.isSelected("Lava On Web") && block == class_2246.field_10164 && this.isNextToCobweb(pos);
      }
   }

   private boolean isLiquid(class_2248 block) {
      return block == class_2246.field_10382 || block == class_2246.field_10164;
   }

   private boolean isNextToCobweb(class_2338 pos) {
      for (class_2350 direction : class_2350.values()) {
         if (mc.field_1687.method_8320(pos.method_10093(direction)).method_26204() == class_2246.field_10343) {
            return true;
         }
      }

      return false;
   }

   private class_243 getClosestPointInBox(class_243 point, class_238 box) {
      return new class_243(
         Math.max(box.field_1323, Math.min(point.field_1352, box.field_1320)),
         Math.max(box.field_1322, Math.min(point.field_1351, box.field_1325)),
         Math.max(box.field_1321, Math.min(point.field_1350, box.field_1324))
      );
   }
}
