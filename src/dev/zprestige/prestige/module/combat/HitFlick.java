package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.type.HitFlickState;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_3532;

public class HitFlick extends Module implements RotationProvider {
   private BoolSetting playersOnly;
   private BoolSetting requireSprint;
   private FloatSetting minAngle;
   private FloatSetting maxAngle;
   private EnumSetting direction;
   private HitFlickState state = HitFlickState.IDLE;
   private class_1297 pendingTarget;
   private float flickYaw;
   private boolean sendingAttack;

   public HitFlick() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
      this.state = HitFlickState.IDLE;
      this.pendingTarget = null;
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      this.state = HitFlickState.IDLE;
      this.pendingTarget = null;
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (!this.sendingAttack
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && this.state == HitFlickState.IDLE
         && (!this.requireSprint.getValue() || mc.field_1724.method_5624())) {
         class_1297 target = event.getTarget();
         if (target != null
            && target != mc.field_1724
            && (!this.playersOnly.getValue() || target instanceof class_1657)
            && !(target instanceof class_1657 player && Prestige.friendManager.isFriend(player.method_5477().getString()))
            && Prestige.botFilter.isValidTarget(target)) {
            String directionMode = this.direction.getValue();
            float flickSign;
            if (directionMode.equals("Left")) {
               flickSign = -1.0F;
            } else if (directionMode.equals("Right")) {
               flickSign = 1.0F;
            } else {
               flickSign = Math.random() < 0.5 ? -1.0F : 1.0F;
            }

            float lowAngle = Math.min(this.minAngle.getValue(), this.maxAngle.getValue());
            float highAngle = Math.max(this.minAngle.getValue(), this.maxAngle.getValue());
            float flickAngle = lowAngle + (float)(Math.random() * (highAngle - lowAngle));
            this.flickYaw = mc.field_1724.method_36454() + flickSign * flickAngle;
            this.pendingTarget = target;
            this.state = HitFlickState.FLICK;
            event.cancel();
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (this.state == HitFlickState.IDLE) {
         return null;
      } else if (this.state == HitFlickState.FLICK) {
         float yaw = this.flickYaw + (float)(Math.random() * 3.0 - 1.5);
         float pitch = class_3532.method_15363(mc.field_1724.method_36455() + (float)(Math.random() * 2.0 - 1.0), -89.9F, 89.9F);
         this.state = HitFlickState.ATTACK;
         return new Rotation(yaw, pitch);
      } else {
         this.state = HitFlickState.IDLE;
         class_1297 target = this.pendingTarget;
         this.pendingTarget = null;
         if (target != null && target.method_5805()) {
            Rotation rotationToTarget = RotationUtil.getRotationTo(target.method_33571());
            float attackYaw = rotationToTarget.getYaw() + (float)(Math.random() * 3.0 - 1.5);
            float attackPitch = class_3532.method_15363(rotationToTarget.getPitch() + (float)(Math.random() * 2.0 - 1.0), -89.9F, 89.9F);
            this.sendingAttack = true;
            PlayerInteractions.attackEntity(target);
            this.sendingAttack = false;
            return new Rotation(attackYaw, attackPitch);
         } else {
            return null;
         }
      }
   }
}
