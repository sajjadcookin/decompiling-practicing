package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.event.ShieldBreakEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2616;
import net.minecraft.class_2724;
import org.lwjgl.glfw.GLFW;

public class AutoShield extends Module {
   private FloatSetting targetDistance;
   private FloatSetting fov;
   private FloatSetting movementThreshold;
   private FloatSetting swordCooldownCorrection;
   private BoolSetting disableTracker;
   private BoolSetting swapToSword;
   private StopWatch targetSwingTimer = new StopWatch();
   private StopWatch attackTimer = new StopWatch();
   private StopWatch shieldDisableTimer = new StopWatch();
   private boolean shieldDisabled = false;
   public static boolean shieldOnCooldown = false;

   public AutoShield() {
      Bootstrap.pre(this);
      this.swapToSword.visibleWhen(ignored -> this.disableTracker.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (this.shieldDisabled) {
         if (!this.shieldDisableTimer.hasElapsed(5000.0F)) {
            this.restoreUseKeyState();
            return;
         }

         this.shieldDisabled = false;
         shieldOnCooldown = false;
      }

      class_1657 target = TargetSelector.getClosestEnemyInFov(this.fov.getValue());
      if (this.attackTimer.hasElapsed(100.0F)) {
         if (target == null) {
            this.restoreUseKeyState();
         } else if (mc.field_1724.method_5739(target) > this.targetDistance.getValue()) {
            this.restoreUseKeyState();
         } else if (mc.field_1724.method_6047().method_7909() == class_1802.field_8255
            || mc.field_1724.method_6079().method_7909() == class_1802.field_8255 && !PlayerInteractions.isHoldingUsableItem()) {
            if (PositionUtil.isPlayerGliding()) {
               this.restoreUseKeyState();
            } else if (target.method_6047().method_7909() instanceof class_1743) {
               this.releaseUseKey();
            } else if (!InventoryUtil.isSword(target.method_6047()) && !InventoryUtil.isMace(target.method_6047())) {
               this.releaseUseKey();
            } else {
               boolean targetCooldownReady = this.targetSwingTimer.hasElapsed(625.0F * (0.94F - this.swordCooldownCorrection.getValue() / 100.0F));
               if (!mc.field_1724.method_24828() && mc.field_1724.field_6017 > 0.0 && mc.field_1724.method_7261(0.0F) > 0.94F) {
                  this.releaseUseKey();
               } else if (!targetCooldownReady || !this.isApproaching(target) && !(mc.field_1724.method_5739(target) <= 3.0F)) {
                  if (!mc.field_1724.method_24828() && mc.field_1724.field_6017 <= 0.0) {
                     this.pressUseKey();
                  } else {
                     this.releaseUseKey();
                  }
               } else {
                  this.pressUseKey();
               }
            }
         } else {
            this.restoreUseKeyState();
         }
      }
   }

   @Subscribe
   public void onShieldBreak(ShieldBreakEvent event) {
      if (this.disableTracker.getValue() && event.entity == mc.field_1724) {
         this.shieldDisableTimer.reset();
         this.shieldDisabled = true;
         shieldOnCooldown = true;
         this.restoreUseKeyState();
         if (this.swapToSword.getValue()) {
            for (int slot = 0; slot < 9; slot++) {
               if (InventoryUtil.isSword(mc.field_1724.method_31548().method_5438(slot))) {
                  InventoryUtil.selectSlot(slot);
                  break;
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.field_1687 != null) {
         if (event.getPacket() instanceof class_2724) {
            this.shieldDisabled = false;
            shieldOnCooldown = false;
         } else if (event.getPacket() instanceof class_2616) {
            int entityId = ((class_2616)event.getPacket()).method_11269();
            class_1297 swingingEntity = mc.field_1687.method_8469(entityId);
            if (swingingEntity instanceof class_1657) {
               class_1657 closestEnemy = TargetSelector.getClosestEnemyInFov(this.fov.getValue());
               if (closestEnemy == null) {
                  return;
               }

               if (closestEnemy.equals(swingingEntity)) {
                  this.targetSwingTimer.reset();
               }
            }
         }
      }
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (mc.field_1724.method_6115()) {
         event.cancel();
      }

      this.attackTimer.reset();
   }

   private boolean isApproaching(class_1657 enemy) {
      class_243 velocity = new class_243(
         enemy.method_23317() - enemy.field_6014, enemy.method_23318() - enemy.field_6036, enemy.method_23321() - enemy.field_5969
      );
      if (velocity.method_1033() < this.movementThreshold.getValue() / 10.0F) {
         return false;
      } else {
         class_243 toSelf = PositionUtil.getPlayerPos().method_1020(PositionUtil.getEntityPos(enemy)).method_1029();
         return velocity.method_1029().method_1026(toSelf) > 0.0;
      }
   }

   @Override
   public void onDisable() {
      this.shieldDisabled = false;
      shieldOnCooldown = false;
      this.restoreUseKeyState();
   }

   private void pressUseKey() {
      mc.field_1690.field_1904.method_23481(true);
   }

   private void releaseUseKey() {
      mc.field_1690.field_1904.method_23481(false);
   }

   private void restoreUseKeyState() {
      int keyCode = new KeyBindingAccessor(mc.field_1690.field_1904).getBoundKey().method_1444();
      boolean physicallyPressed;
      if (keyCode < 8) {
         physicallyPressed = GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), keyCode) == 1;
      } else {
         physicallyPressed = GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) == 1;
      }

      mc.field_1690.field_1904.method_23481(physicallyPressed);
   }
}
