package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ResetAttackCooldownEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_239;
import net.minecraft.class_239.class_240;

public class NoMissDelay extends Module {
   private IntSetting humanizePercent;
   private BoolSetting inCombatOnly;
   private FloatSetting range;
   private boolean allowVanillaMiss = false;
   private static final long PERCENT_ROLL_MAX = 1273304670500028516L;

   public NoMissDelay() {
      Bootstrap.pre(this);
      this.range.visibleWhen(ignored -> this.inCombatOnly.getValue());
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onResetAttackCooldown(ResetAttackCooldownEvent event) {
      class_239 crosshairHit = mc.field_1765;
      if (crosshairHit != null
         && (InventoryUtil.isSword(mc.field_1724.method_6047()) || mc.field_1724.method_6047().method_7909() instanceof class_1743)
         && crosshairHit.method_17783() == class_240.field_1333) {
         if (this.inCombatOnly.getValue() && !this.isEnemyNearby()) {
            this.allowVanillaMiss = true;
            return;
         }

         this.allowVanillaMiss = RandomUtil.randomInt(1, 100) <= this.humanizePercent.getValue();
         if (!this.allowVanillaMiss) {
            event.cancel();
         }
      }
   }

   private boolean isEnemyNearby() {
      float radius = this.range.getValue();
      float radiusSq = radius * radius;

      for (class_1657 player : mc.field_1687.method_18456()) {
         if (player != mc.field_1724
            && player.method_5805()
            && Prestige.botFilter.isValidTarget(player)
            && !Prestige.friendManager.isFriend(player.method_5477().getString())
            && mc.field_1724.method_5858(player) <= radiusSq) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (event.getPhase() == EventPhase.POST) {
         class_239 crosshairHit = mc.field_1765;
         if (crosshairHit != null
            && (InventoryUtil.isSword(mc.field_1724.method_6047()) || mc.field_1724.method_6047().method_7909() instanceof class_1743)
            && crosshairHit.method_17783() == class_240.field_1333
            && !this.allowVanillaMiss) {
            mc.field_1724.field_6252 = false;
            event.cancel();
         }
      }
   }
}
