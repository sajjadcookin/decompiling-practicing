package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.ResetAttackCooldownEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.event.TextReplaceEvent;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public class Friends extends Module {
   private BoolSetting noAttack;
   private BoolSetting highlight;

   public Friends() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onTextReplace(TextReplaceEvent event) {
      if (this.highlight.getValue() && event.getText() != null) {
         for (Object friendName : Prestige.friendManager.getFriends()) {
            if (event.getText().contains((CharSequence)friendName)) {
               event.setTarget((String)friendName);
               event.setText("" + class_124.field_1075 + friendName + class_124.field_1070);
               event.cancel();
            }
         }
      }
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (this.noAttack.getValue()) {
         class_1297 target = event.getTarget();
         if (target instanceof class_1657 && Prestige.friendManager.isFriend(target.method_5477().getString())) {
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onResetAttackCooldown(ResetAttackCooldownEvent event) {
      if (this.noAttack.getValue()) {
         class_239 hitResult = mc.field_1765;
         if (hitResult != null && hitResult.method_17783() == class_240.field_1331) {
            class_1297 targetEntity = ((class_3966)hitResult).method_17782();
            if (targetEntity instanceof class_1657 && Prestige.friendManager.isFriend(targetEntity.method_5477().getString())) {
               event.cancel();
            }
         }
      }
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (event.getPhase() == EventPhase.PRE && this.noAttack.getValue()) {
         class_239 hitResult = mc.field_1765;
         if (hitResult != null && hitResult.method_17783() == class_240.field_1331) {
            class_1297 targetEntity = ((class_3966)hitResult).method_17782();
            if (targetEntity instanceof class_1657 && Prestige.friendManager.isFriend(targetEntity.method_5477().getString())) {
               if (mc.field_1724 != null) {
                  mc.field_1724.field_6252 = false;
               }

               event.cancel();
            }
         }
      }
   }
}
