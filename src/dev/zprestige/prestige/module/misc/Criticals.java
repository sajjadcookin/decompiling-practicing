package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.SwingHandEvent;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.network.PacketSender;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2879;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2828.class_2829;

public class Criticals extends Module {
   private EnumSetting mode;
   private class_1297 pendingTarget = null;
   private int ticksUntilAttack = 0;
   private boolean replayingAttack = false;

   public Criticals() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (this.canCrit() && !this.replayingAttack) {
         class_1297 target = event.getTarget();
         if (target != null) {
            if (this.mode.getValue().equals("Silent")) {
               this.sendOffsetPosition(0.0625F);
               this.sendOffsetPosition(0.0F);
            } else {
               this.pendingTarget = target;
               if (this.mode.getValue().equals("Legit")) {
                  JumpKeyPresser.pressJump();
               } else {
                  mc.field_1724
                     .method_18799(
                        new class_243(
                           mc.field_1724.method_18798().field_1352, mc.field_1724.method_18798().field_1351 + 0.15, mc.field_1724.method_18798().field_1350
                        )
                     );
               }

               this.ticksUntilAttack = this.mode.getValue().equals("Legit") ? 6 : 1;
               event.cancel();
            }
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (this.canCrit()
         && !this.replayingAttack
         && event.getPacket() instanceof class_2879
         && !this.mode.getValue().equals("Silent")
         && this.pendingTarget != null) {
         event.cancel();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.pendingTarget != null) {
         if (this.ticksUntilAttack <= 0) {
            this.replayingAttack = true;

            try {
               if (mc.field_1724 != null && mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1331) {
                  PlayerInteractions.attackEntity(this.pendingTarget);
                  return;
               }
            } finally {
               this.replayingAttack = false;
               this.pendingTarget = null;
            }
         } else {
            this.ticksUntilAttack--;
         }
      }
   }

   @Subscribe
   public void onSwingHand(SwingHandEvent event) {
      if (event.getPhase() == EventPhase.PRE && this.pendingTarget != null && this.ticksUntilAttack > 0) {
         event.cancel();
      }
   }

   @Override
   public void onDisable() {
      this.pendingTarget = null;
      this.ticksUntilAttack = 0;
      this.replayingAttack = false;
   }

   private void sendOffsetPosition(float yOffset) {
      PacketSender.sendPacket(
         new class_2829(mc.field_1724.method_23317(), mc.field_1724.method_23318() + yOffset, mc.field_1724.method_23321(), false, mc.field_1724.field_5976)
      );
   }

   private boolean canCrit() {
      return mc.field_1724 != null
         && mc.field_1724.method_24828()
         && !mc.field_1724.method_5869()
         && !mc.field_1724.method_5771()
         && !mc.field_1724.method_6101();
   }
}
