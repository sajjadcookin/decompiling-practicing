package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1802;
import net.minecraft.class_3532;

public class AutoShieldBreaker extends Module implements RotationProvider {
   private EnumSetting mode;
   private BoolSetting stun;
   private FloatSetting chance;
   private BoolSetting fromInventory;
   private RangeSetting hitDelay;
   private RangeSetting breakCooldown;
   private BoolSetting swapBack;
   private BoolSetting silentAim;
   private FloatSetting maxYaw;
   private int previousSlot = -1;
   private int axeInventorySlot = -1;
   private boolean swappedToAxe = false;
   private StopWatch breakCooldownTimer = new StopWatch();
   private StopWatch hitDelayTimer = new StopWatch();
   private StopWatch axeSwapTimer = new StopWatch();
   private static final long NOTIFICATION_DURATION_MS = 3000L;

   public AutoShieldBreaker() {
      Bootstrap.pre(this);
      this.stun.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.breakCooldown.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.swapBack.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.silentAim.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.maxYaw.visibleWhen(ignored -> this.mode.getValue().equals("Automatic") && this.silentAim.getValue());
      this.chance.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.hitDelay.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
      this.fromInventory.visibleWhen(ignored -> this.mode.getValue().equals("Automatic"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword);
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (!mc.field_1724.method_5805()) {
         this.previousSlot = -1;
         this.axeInventorySlot = -1;
         this.swappedToAxe = false;
      } else if (!(mc.field_1724.field_6017 > 2.0)) {
         if (this.swappedToAxe && this.axeSwapTimer.hasElapsed(this.hitDelay.getRolled() + 400.0F)) {
            this.swappedToAxe = false;
         }

         if (this.previousSlot != -1 && !this.swappedToAxe && mc.field_1755 == null && !PlayerInteractions.isHoldingUsableItem()) {
            if (this.swapBack.getValue()) {
               if (this.axeInventorySlot != -1) {
                  InventoryUtil.swapSlot(this.axeInventorySlot, this.previousSlot);
               } else {
                  InventoryUtil.selectSlot(this.previousSlot);
               }
            }

            this.previousSlot = -1;
            this.axeInventorySlot = -1;
         }

         if (mc.field_1692 != null && mc.field_1692 instanceof class_1657) {
            this.tryBreakShield((class_1657)mc.field_1692);
         }
      }
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (this.mode.getValue().equals("On Hit")
         && mc.field_1692 != null
         && mc.field_1755 == null
         && mc.method_1569()
         && mc.field_1692 instanceof class_1657 target
         && !Prestige.friendManager.isFriend(target.method_5477().getString())
         && Prestige.botFilter.isValidTarget(target)
         && this.isBlockingWithShield(target)) {
         int axeSlot = this.findHotbarAxe();
         if (axeSlot != -1) {
            if (this.previousSlot == -1) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               this.axeInventorySlot = -1;
            }

            InventoryUtil.selectSlot(axeSlot);
         }
      }
   }

   private int findHotbarAxe() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() instanceof class_1743) {
            return slot;
         }
      }

      return -1;
   }

   private int findInventoryAxe() {
      for (int slot = 9; slot <= 35; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() instanceof class_1743) {
            return slot;
         }
      }

      return -1;
   }

   private boolean isBlockingWithShield(class_1657 target) {
      return target.method_6115() && target.method_6030().method_7909() == class_1802.field_8255;
   }

   @Override
   public Rotation provideRotation() {
      if (!this.silentAim.getValue()) {
         return null;
      } else if (mc.field_1724.field_6017 > 2.0) {
         return null;
      } else {
         class_1657 target = TargetSelector.getClosestEnemyInFov(this.maxYaw.getValue());
         if (target != null) {
            if (mc.field_1724.method_5739(target) > 3.0F || !mc.field_1724.method_6057(target)) {
               return null;
            }

            if (!Prestige.botFilter.isValidTarget(target)) {
               return null;
            }

            Rotation rotation = RotationUtil.getRotationTo(target.method_33571());
            if (Math.abs(class_3532.method_15393(rotation.getYaw() - mc.field_1724.method_36454())) > this.maxYaw.getValue()) {
               return null;
            }

            if (this.tryBreakShield(target)) {
               return rotation;
            }
         }

         return null;
      }
   }

   public boolean tryBreakShield(class_1657 target) {
      if (mc.field_1724.field_6017 > 2.0) {
         return false;
      } else if (mc.field_1755 != null || !mc.method_1569()) {
         return false;
      } else if (PlayerInteractions.isHoldingUsableItem()) {
         return false;
      } else if (mc.field_1724.method_6115()
         || !(RandomUtil.randomInt(0, 100) <= this.chance.getValue())
         || !this.breakCooldownTimer.hasElapsedRandom(this.breakCooldown)) {
         return false;
      } else if (!this.mode.getValue().equals("Automatic")) {
         return false;
      } else if (Prestige.friendManager.isFriend(target.method_5477().getString())) {
         return false;
      } else if (!Prestige.botFilter.isValidTarget(target)) {
         return false;
      } else if (!this.isBlockingWithShield(target)) {
         return false;
      } else if (!(mc.field_1724.method_6047().method_7909() instanceof class_1743)) {
         if (this.swappedToAxe) {
            return false;
         } else {
            int hotbarAxeSlot = this.findHotbarAxe();
            if (hotbarAxeSlot != -1) {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               this.axeInventorySlot = -1;
               InventoryUtil.selectSlot(hotbarAxeSlot);
               this.swappedToAxe = true;
               this.axeSwapTimer.reset();
            } else if (this.fromInventory.getValue()) {
               int inventoryAxeSlot = this.findInventoryAxe();
               if (inventoryAxeSlot != -1) {
                  this.previousSlot = InventoryUtil.getSelectedSlot();
                  this.axeInventorySlot = inventoryAxeSlot;
                  InventoryUtil.swapSlot(inventoryAxeSlot, this.previousSlot);
                  this.swappedToAxe = true;
                  this.axeSwapTimer.reset();
               }
            }

            this.hitDelayTimer.reset();
            this.hitDelay.reroll();
            return false;
         }
      } else if (!this.hitDelayTimer.hasElapsedRandom(this.hitDelay)) {
         return false;
      } else {
         PlayerInteractions.attackEntity(target);
         if (this.stun.getValue()) {
            PlayerInteractions.attackEntity(target);
         }

         if (ModuleNotificationsElement.instance.isEnabled()) {
            Prestige.notificationManager.addNotification("AutoShieldBreaker", "Broke target's shield!", 3000L, NotificationType.INFO);
         }

         this.swappedToAxe = false;
         this.breakCooldownTimer.reset();
         this.breakCooldown.reroll();
         return true;
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.previousSlot = -1;
      this.axeInventorySlot = -1;
      this.swappedToAxe = false;
   }
}
