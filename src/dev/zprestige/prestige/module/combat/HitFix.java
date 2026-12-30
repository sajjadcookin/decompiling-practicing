package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.AutoAttackEvent;
import dev.zprestige.prestige.event.ResetAttackCooldownEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import dev.zprestige.prestige.world.RotationUtil;
import net.minecraft.class_1657;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public class HitFix extends Module implements RotationProvider {
   private BoolSetting weaponOnly;
   private BoolSetting onlyOnGround;
   private BoolSetting damageTick;
   private StopWatch pendingHitTimer = new StopWatch();
   private boolean hitPending = false;
   private boolean sendingAttack = false;
   private class_1657 pendingTarget = null;

   public HitFix() {
      Bootstrap.pre(this);
   }

   private boolean shouldDelayHit(class_1657 target) {
      if (target == null) {
         return false;
      } else if (this.weaponOnly.getValue() && !InventoryUtil.isSword(mc.field_1724.method_6047())) {
         return false;
      } else {
         return this.damageTick.getValue() && target.field_6235 != 0 ? true : this.onlyOnGround.getValue() && PositionUtil.getHeightAboveGround(target) > 0.3F;
      }
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (mc.field_1755 == null && mc.method_1569() && event.getPhase() == EventPhase.PRE) {
         if (this.sendingAttack) {
            event.setSkipPost(true);
         } else if (mc.field_1765 != null
            && mc.field_1765.method_17783() == class_240.field_1331
            && mc.field_1765 instanceof class_3966
            && ((class_3966)mc.field_1765).method_17782() instanceof class_1657 target
            && this.shouldDelayHit(target)) {
            this.hitPending = true;
            this.pendingTarget = target;
            this.pendingHitTimer.reset();
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && mc.field_1765 != null
         && mc.field_1765.method_17783() == class_240.field_1331
         && mc.field_1765 instanceof class_3966
         && ((class_3966)mc.field_1765).method_17782() instanceof class_1657 target
         && (this.hitPending || this.shouldDelayHit(target))) {
         this.hitPending = true;
         this.pendingTarget = target;
         this.pendingHitTimer.reset();
         event.cancel();
      }
   }

   @Subscribe
   public void onResetAttackCooldown(ResetAttackCooldownEvent event) {
      if (mc.field_1755 == null
         && mc.method_1569()
         && mc.field_1765 != null
         && mc.field_1765.method_17783() == class_240.field_1331
         && mc.field_1765 instanceof class_3966
         && ((class_3966)mc.field_1765).method_17782() instanceof class_1657 target
         && (this.hitPending || this.shouldDelayHit(target))) {
         this.hitPending = true;
         this.pendingTarget = target;
         this.pendingHitTimer.reset();
         event.cancel();
      }
   }

   @Override
   public Rotation provideRotation() {
      if (!this.hitPending) {
         return null;
      } else if (mc.field_1724.method_6115()) {
         return null;
      } else {
         class_1657 target = this.pendingTarget != null && this.pendingTarget.method_5805() ? this.pendingTarget : TargetSelector.getClosestEnemy();
         if (target == null || mc.field_1724.method_5739(target) > 3.0F || !mc.field_1724.method_6057(target)) {
            this.hitPending = false;
            this.pendingTarget = null;
            return null;
         } else if (this.shouldDelayHit(target)) {
            return null;
         } else if (this.pendingHitTimer.hasElapsed(1000.0F)) {
            this.hitPending = false;
            this.pendingTarget = null;
            return null;
         } else {
            Rotation rotation = RotationUtil.getRotationTo(target.method_33571());
            this.hitPending = false;
            this.pendingTarget = null;
            new AutoAttackEvent().post();
            this.sendingAttack = true;
            PlayerInteractions.attackEntity(target);
            this.sendingAttack = false;
            return rotation;
         }
      }
   }

   @Override
   public void onEnable() {
      this.hitPending = false;
      this.pendingTarget = null;
      this.sendingAttack = false;
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.hitPending = false;
      this.pendingTarget = null;
      this.sendingAttack = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }
}
