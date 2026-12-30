package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_3966;

public class SwapHit extends Module {
   private BoolSetting totemOnly;
   private FloatSetting swapDelay;
   private FloatSetting swapBackDelay;
   private BoolSetting shieldAware;
   private BoolSetting preferAxe;
   private StopWatch swapTimer = new StopWatch();
   private StopWatch swapBackTimer = new StopWatch();
   private int previousSlot = -1;
   private int swapStage = 0;

   public SwapHit() {
      Bootstrap.pre(this);
   }

   @Override
   public void onEnable() {
      this.previousSlot = -1;
      this.swapStage = 0;
   }

   @Override
   public void onDisable() {
      this.previousSlot = -1;
      this.swapStage = 0;
   }

   private int findSwordSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isSword(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   private int findAxeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isAxe(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && mc.method_1569()
         && mc.field_1755 == null
         && !InventoryUtil.isSword(mc.field_1724.method_6047())
         && (!this.totemOnly.getValue() || mc.field_1724.method_6047().method_7909() == class_1802.field_8288)
         && mc.field_1765 instanceof class_3966 entityHit
         && entityHit.method_17782() instanceof class_1657 target) {
         int weaponSlot;
         if (this.shieldAware.getValue() && TargetSelector.isBlockingWithShield(target)) {
            if (!this.preferAxe.getValue()) {
               return;
            }

            int axeSlot = this.findAxeSlot();
            if (axeSlot == -1) {
               return;
            }

            weaponSlot = axeSlot;
         } else {
            int swordSlot = this.findSwordSlot();
            if (swordSlot == -1) {
               return;
            }

            weaponSlot = swordSlot;
         }

         event.cancel();
         this.previousSlot = InventoryUtil.getSelectedSlot();
         InventoryUtil.selectSlot(weaponSlot);
         this.swapStage = 1;
         this.swapTimer.reset();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.swapStage != 0) {
         if (mc.field_1724 == null || mc.field_1687 == null) {
            this.swapStage = 0;
            this.previousSlot = -1;
         } else if (this.swapStage == 1) {
            if (!this.swapTimer.hasElapsed(this.swapDelay.getValue())) {
               return;
            }

            if (mc.field_1765 instanceof class_3966 entityHit) {
               class_1297 target = entityHit.method_17782();
               if (target != null) {
                  PlayerInteractions.attackEntity(target);
               }
            }

            this.swapStage = 2;
            this.swapBackTimer.reset();
         } else if (this.swapStage == 2) {
            if (!this.swapBackTimer.hasElapsed(this.swapBackDelay.getValue())) {
               return;
            }

            if (this.previousSlot != -1) {
               InventoryUtil.selectSlot(this.previousSlot);
               this.previousSlot = -1;
            }

            this.swapStage = 0;
         }
      }
   }
}
