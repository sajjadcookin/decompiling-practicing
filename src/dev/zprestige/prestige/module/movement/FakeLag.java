package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.math.UiMath;
import dev.zprestige.prestige.module.combat.AutoElytra;
import dev.zprestige.prestige.network.PacketSender;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2664;
import net.minecraft.class_2743;
import net.minecraft.class_2813;
import net.minecraft.class_2824;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_2886;

public class FakeLag extends Module {
   private EnumSetting mode;
   private RangeSetting lagRange;
   private FloatSetting targetFov;
   private RangeSetting choke;
   private RangeSetting rangeChoke;
   private MultiSetting sendPackets;
   private BoolSetting render;
   private Queue heldPackets = new ConcurrentLinkedQueue();
   private StopWatch chokeTimer = new StopWatch();
   private StopWatch knockbackTimer = new StopWatch();
   private class_243 lastFlushPos = class_243.field_1353;
   private boolean flushing;
   private boolean rangeFlushed;
   private boolean knockbackActive;
   private float lastTargetDistance = 0.0F;

   public FakeLag() {
      Bootstrap.pre(this);
      this.choke
         .visibleWhen(ignored -> this.mode.getValue().equals("Timed") || this.mode.getValue().equals("Dynamic") || this.mode.getValue().equals("Knockback"));
      this.sendPackets.visibleWhen(ignored -> !this.mode.getValue().equals("Manual"));
      this.lagRange.visibleWhen(ignored -> this.mode.getValue().equals("Ranged") || this.mode.getValue().equals("Dynamic"));
      this.targetFov.visibleWhen(ignored -> this.mode.getValue().equals("Ranged") || this.mode.getValue().equals("Dynamic"));
      this.rangeChoke.visibleWhen(ignored -> this.mode.getValue().equals("Ranged") || this.mode.getValue().equals("Dynamic"));
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (!this.mode.getValue().equals("Manual") && event.getPacket() instanceof class_2664 && this.sendPackets.isSelected("On Explosion")) {
            if (!(
               mc.field_1724
                     .method_5649(
                        ((class_2664)event.getPacket()).comp_2883().method_10216(),
                        ((class_2664)event.getPacket()).comp_2883().method_10214(),
                        ((class_2664)event.getPacket()).comp_2883().method_10215()
                     )
                  > 100.0
            )) {
               this.flushPackets();
            }
         } else if (this.mode.getValue().equals("Knockback")
            && event.getPacket() instanceof class_2743 velocityPacket
            && velocityPacket.method_11818() == mc.field_1724.method_5628()) {
            this.knockbackActive = true;
            this.knockbackTimer.reset();
            this.choke.reroll();
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (this.mode.getValue().equals("Manual")
            || (!(event.getPacket() instanceof class_2824) || !this.sendPackets.isSelected("On Interact Entity"))
               && (!(event.getPacket() instanceof class_2879) || !this.sendPackets.isSelected("On Hand Swing"))
               && (!(event.getPacket() instanceof class_2885) || !this.sendPackets.isSelected("On Interact Block"))
               && (!(event.getPacket() instanceof class_2886) || !this.sendPackets.isSelected("On Interact Item"))
               && (!(event.getPacket() instanceof class_2813) || !this.sendPackets.isSelected("On Click Slot"))) {
            if (!this.flushing && (!this.mode.getValue().equals("Knockback") || !this.knockbackTimer.hasElapsedRandom(this.choke))) {
               if (AutoElytra.active) {
                  this.flushPackets();
                  return;
               }

               this.heldPackets.add(event.getPacket());
               event.cancel();
            }
         } else {
            this.flushPackets();
         }
      }
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      this.rangeFlushed = false;
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.mode.getValue().equals("Knockback") && this.knockbackTimer.hasElapsedRandom(this.choke)) {
            this.knockbackActive = false;
            this.flushPackets();
         }

         if (this.mode.getValue().equals("Ranged") || this.mode.getValue().equals("Dynamic")) {
            class_1657 enemy = TargetSelector.getClosestEnemyInFov(this.targetFov.getValue());
            if (enemy != null) {
               double distance = (float)Math.sqrt(mc.field_1724.method_5858(enemy));
               if (!(distance < this.lagRange.getHigh()) || !(distance > this.lagRange.getLow()) || !(distance <= this.lastTargetDistance)) {
                  if (this.mode.getValue().equals("Ranged") || this.chokeTimer.hasElapsedRandom(this.choke) || mc.field_1724.method_6115()) {
                     this.flushPackets();
                  }
               } else if (this.chokeTimer.hasElapsedRandom(this.rangeChoke)) {
                  this.chokeTimer.reset();
                  this.rangeChoke.reroll();
                  this.flushPackets();
                  this.rangeFlushed = true;
               }

               this.lastTargetDistance = (float)distance;
            } else if (this.mode.getValue().equals("Ranged") || this.chokeTimer.hasElapsedRandom(this.choke) || mc.field_1724.method_6115()) {
               this.flushPackets();
            }
         }

         if (this.mode.getValue().equals("Timed") && (this.chokeTimer.hasElapsedRandom(this.choke) || mc.field_1724.method_6115())) {
            this.flushPackets();
         }
      }
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         StopWatch activeTimer = this.knockbackActive ? this.knockbackTimer : this.chokeTimer;
         float chokeDuration = this.mode.getValue().equals("Manual") ? 1000.0F : (this.rangeFlushed ? this.rangeChoke.getRolled() : this.choke.getRolled());
         if (chokeDuration > 0.0F && !(activeTimer.getElapsed() / chokeDuration / 2.0F < 0.1F)) {
            ShapeRenderer.drawGlowRing(
               event.context,
               event.renderer,
               (float)this.lastFlushPos.field_1352,
               (float)this.lastFlushPos.field_1351,
               (float)this.lastFlushPos.field_1350,
               Math.min(0.5F, activeTimer.getElapsed() / chokeDuration / 2.0F),
               0.005F,
               0.1F,
               UiMath.withAlpha(UiMath.getAccentColor().brighter(), Math.min(1.0F, activeTimer.getElapsed() / chokeDuration)),
               UiMath.getAccentColor()
            );
         }
      }
   }

   @Override
   public void onEnable() {
      this.chokeTimer.reset();
      this.lastFlushPos = PositionUtil.getPlayerPos();
   }

   @Override
   public void onDisable() {
      this.flushPackets();
      this.heldPackets.clear();
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.heldPackets.clear();
      this.knockbackActive = false;
   }

   private void flushPackets() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.flushing = true;

         try {
            while (mc.method_1562() != null && !this.heldPackets.isEmpty()) {
               PacketSender.sendPacket((class_2596)this.heldPackets.poll());
            }
         } finally {
            this.flushing = false;
         }

         this.chokeTimer.reset();
         this.choke.reroll();
         this.lastFlushPos = PositionUtil.getPlayerPos();
      }
   }
}
