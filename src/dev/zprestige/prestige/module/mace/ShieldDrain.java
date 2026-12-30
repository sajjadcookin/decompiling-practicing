package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3966;

public class ShieldDrain extends Module {
   private FloatSetting horizontalTargetDist;
   private FloatSetting maxRange;
   private FloatSetting minFallDistance;
   private BoolSetting onlyOnCrosshair;
   private BoolSetting requireMace;
   private BoolSetting pauseOnGround;
   private IntSetting clicksPerTick;
   private BoolSetting autoSwap;
   private BoolSetting silent;
   private int previousSlot = -1;
   private static boolean drainingThisTick;

   public ShieldDrain() {
      Bootstrap.pre(this);
      this.autoSwap.visibleWhen(ignoredAutoSwap -> !this.requireMace.getValue());
      this.silent.visibleWhen(ignoredSilent -> !this.requireMace.getValue() && this.autoSwap.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   public static boolean isDraining() {
      return drainingThisTick;
   }

   @Override
   public void onEnable() {
      this.previousSlot = -1;
   }

   @Override
   public void onDisable() {
      drainingThisTick = false;
      this.restorePreviousSlot();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      drainingThisTick = false;
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null && mc.method_1569() && !mc.field_1724.method_6115()) {
         if (this.pauseOnGround.getValue() && mc.field_1724.method_24828()) {
            this.restorePreviousSlot();
         } else if (mc.field_1724.field_6017 < this.minFallDistance.getValue().floatValue()) {
            this.restorePreviousSlot();
         } else {
            class_1657 target = this.findShieldTarget();
            if (target == null) {
               this.restorePreviousSlot();
            } else if (mc.field_1724.method_5739(target) > this.maxRange.getValue()) {
               this.restorePreviousSlot();
            } else {
               if (!InventoryUtil.isMace(mc.field_1724.method_6047())) {
                  if (this.requireMace.getValue()) {
                     return;
                  }

                  if (!this.autoSwap.getValue()) {
                     return;
                  }

                  Integer maceSlot = InventoryUtil.findMaceSlot();
                  if (maceSlot == null) {
                     return;
                  }

                  if (this.silent.getValue() && this.previousSlot == -1) {
                     this.previousSlot = InventoryUtil.getSelectedSlot();
                  }

                  InventoryUtil.selectSlot(maceSlot);
               }

               drainingThisTick = true;
               int clicks = this.clicksPerTick.getValue();

               for (int clickIndex = 0; clickIndex < clicks; clickIndex++) {
                  PlayerInteractions.attackEntity(target);
               }
            }
         }
      }
   }

   private class_1657 findShieldTarget() {
      if (mc.field_1765 instanceof class_3966 crosshairHit
         && crosshairHit.method_17782() instanceof class_1657 crosshairPlayer
         && TargetSelector.isBlockingWithShield(crosshairPlayer)
         && !Prestige.friendManager.isFriend(crosshairPlayer.method_5477().getString())) {
         return crosshairPlayer;
      } else {
         return this.onlyOnCrosshair.getValue() ? null : this.findClosestShielder(this.horizontalTargetDist.getValue());
      }
   }

   private class_1657 findClosestShielder(float maxDistance) {
      class_1657 closest = null;
      double closestDistanceSq = Double.MAX_VALUE;

      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player.method_5805()
            && !player.equals(mc.field_1724)
            && !Prestige.friendManager.isFriend(player.method_5477().getString())
            && TargetSelector.isBlockingWithShield(player)) {
            class_243 levelPos = new class_243(player.method_23317(), mc.field_1724.method_23318(), player.method_23321());
            double distanceSq = mc.field_1724.method_5707(levelPos);
            if (!(distanceSq > maxDistance * maxDistance) && distanceSq < closestDistanceSq) {
               closestDistanceSq = distanceSq;
               closest = player;
            }
         }
      }

      return closest;
   }

   private void restorePreviousSlot() {
      if (this.previousSlot != -1) {
         InventoryUtil.selectSlot(this.previousSlot);
         this.previousSlot = -1;
      }
   }
}
