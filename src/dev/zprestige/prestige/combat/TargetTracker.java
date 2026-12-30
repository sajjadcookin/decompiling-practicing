package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;

public class TargetTracker implements MinecraftAccess {
   private class_1657 target = null;
   private long lastAttackTime = 0L;

   public TargetTracker() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.target != null
         && (
            mc.field_1687 == null
               || mc.field_1724 == null
               || !this.target.method_5805()
               || this.target.method_5739(mc.field_1724) > 15.0F
               || System.currentTimeMillis() - this.lastAttackTime > 5000L
         )) {
         this.target = null;
      }
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      class_1297 attacked = event.getTarget();
      if (attacked instanceof class_1657 attackedPlayer) {
         this.setTarget(attackedPlayer);
      } else if (attacked instanceof class_1511) {
         for (class_1657 player : mc.field_1687.method_18456()) {
            if (player != null
               && player != mc.field_1724
               && !Prestige.friendManager.isFriend(player.method_5477().getString())
               && player.method_5739(attacked) <= 5.0F) {
               this.setTarget(player);
            }
         }
      }
   }

   public class_1657 getTarget() {
      return this.target;
   }

   public void setTarget(class_1657 newTarget) {
      if (!Prestige.friendManager.isFriend(newTarget.method_5477().getString())) {
         this.target = newTarget;
         this.lastAttackTime = System.currentTimeMillis();
      }
   }
}
