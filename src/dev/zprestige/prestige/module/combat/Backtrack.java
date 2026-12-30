package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.data.DelayedPacket;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.math.UiMath;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.class_10264;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2661;
import net.minecraft.class_2668;
import net.minecraft.class_2684;
import net.minecraft.class_2708;
import net.minecraft.class_2716;
import net.minecraft.class_2724;
import net.minecraft.class_2743;
import net.minecraft.class_2777;
import net.minecraft.class_634;
import net.minecraft.class_7422;
import net.minecraft.class_8042;

public class Backtrack extends Module {
   private RangeSetting range;
   private RangeSetting latency;
   private BoolSetting weaponOnly;
   private Map trackedPositions = new ConcurrentHashMap();
   private ConcurrentLinkedQueue delayedPackets = new ConcurrentLinkedQueue();
   private volatile long lastReleaseTime;
   private volatile int targetId = -1;
   private volatile int pendingTargetId = -1;
   private class_243 lastTargetPos;
   private boolean holdingPackets;
   private volatile class_243 prevRenderPos = class_243.field_1353;
   private volatile class_243 renderPos = class_243.field_1353;
   private volatile class_243 renderTargetPos = class_243.field_1353;
   private int renderLerpSteps;

   public Backtrack() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      this.releasePackets(false);
      this.applyPendingTarget();
      if (mc.field_1687 == null || mc.field_1724 == null) {
         this.releasePackets(true);
         this.targetId = -1;
      } else if (mc.field_1724.field_6012 < 10) {
         this.resetState(true);
      } else {
         class_2596 packet = event.getPacket();
         if (!(packet instanceof class_2724) && !(packet instanceof class_2668) && !(packet instanceof class_2661)) {
            ArrayList packets = new ArrayList();
            if (packet instanceof class_8042 bundle) {
               for (class_2596 bundledPacket : bundle.method_48324()) {
                  packets.add(bundledPacket);
               }
            } else {
               packets.add(packet);
            }

            class_243 newTargetPos = null;

            for (class_2596 subPacket : packets) {
               class_243 updatedPos = this.processPositionPacket(subPacket);
               if (updatedPos != null) {
                  newTargetPos = updatedPos;
               }

               if (this.isSelfMotionPacket(subPacket)) {
                  this.releasePackets(true);
                  return;
               }
            }

            if (this.targetId == -1) {
               this.releasePackets(true);
            } else if (!this.passesWeaponCheck()) {
               this.releasePackets(true);
            } else {
               if (newTargetPos != null) {
                  this.holdingPackets = this.isMovingAway(newTargetPos);
                  this.lastTargetPos = newTargetPos;
               }

               if (this.holdingPackets) {
                  event.cancel();
                  this.queuePacket(packet);
               } else {
                  this.releasePackets(true);
               }
            }
         } else {
            this.resetState(true);
         }
      }
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      class_1297 target = event.getTarget();
      if (target != null && target instanceof class_1657 && this.isInRange(target) && this.passesWeaponCheck()) {
         int entityId = target.method_5628();
         if (entityId != this.targetId && entityId != this.pendingTargetId) {
            this.pendingTargetId = entityId;
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.prevRenderPos = this.renderPos;
      if (this.targetId != -1 && this.renderLerpSteps > 0) {
         this.renderPos = this.renderPos.method_1019(this.renderTargetPos.method_1020(this.renderPos).method_1021(1.0 / this.renderLerpSteps));
         this.renderLerpSteps--;
      }

      if (mc.field_1687 != null && mc.field_1724 != null && !mc.field_1724.method_5805()) {
         this.resetState(true);
      }
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.resetState(false);
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.targetId != -1 && mc.field_1687 != null && this.renderPos.method_10214() != 0.0 && mc.field_1687.method_8469(this.targetId) != null) {
         float tickDelta = Render2D.getTickDelta();
         class_243 interpolatedPos = this.prevRenderPos.method_1019(this.renderPos.method_1020(this.prevRenderPos).method_1021(tickDelta));
         ShapeRenderer.drawFilledBox(
            event.context,
            event.renderer,
            (float)(interpolatedPos.method_10216() - 0.25),
            (float)interpolatedPos.method_10214(),
            (float)(interpolatedPos.method_10215() - 0.25),
            (float)(interpolatedPos.method_10216() + 0.25),
            (float)(interpolatedPos.method_10214() + 2.0),
            (float)(interpolatedPos.method_10215() + 0.25),
            UiMath.withAlpha(UiMath.getAccentColor(), 0.3F)
         );
         ShapeRenderer.drawBoxOutline(
            event.context,
            event.renderer,
            (float)(interpolatedPos.method_10216() - 0.25),
            (float)interpolatedPos.method_10214(),
            (float)(interpolatedPos.method_10215() - 0.25),
            (float)(interpolatedPos.method_10216() + 0.25),
            (float)(interpolatedPos.method_10214() + 2.0),
            (float)(interpolatedPos.method_10215() + 0.25),
            UiMath.withAlpha(UiMath.getAccentColor(), 1.0F)
         );
      }
   }

   @Override
   public void onEnable() {
      this.resetState(false);
   }

   @Override
   public void onDisable() {
      this.resetState(true);
   }

   private class_243 processPositionPacket(class_2596 packet) {
      Integer entityId = null;
      if (packet instanceof class_2684 movePacket) {
         class_1297 entity = movePacket.method_11645(mc.field_1687);
         if (entity != null && movePacket.method_22826()) {
            entityId = entity.method_5628();
            class_7422 trackedPos = this.trackedPositions.computeIfAbsent(entityId, key -> this.createTrackedPosition(PositionUtil.getEntityPos(entity)));
            trackedPos.method_43494(trackedPos.method_43489(movePacket.method_36150(), movePacket.method_36151(), movePacket.method_36152()));
         }
      } else if (packet instanceof class_2777 positionPacket) {
         entityId = positionPacket.comp_3237();
         this.setTrackedPosition(entityId, positionPacket.comp_3238().comp_3148());
      } else if (packet instanceof class_2716 destroyPacket) {
         IntListIterator var11 = destroyPacket.method_36548().iterator();

         while (var11.hasNext()) {
            int destroyedId = (Integer)var11.next();
            this.trackedPositions.remove(destroyedId);
            if (destroyedId == this.targetId) {
               this.targetId = -1;
               this.lastTargetPos = null;
               this.releasePackets(true);
            }
         }

         return null;
      }

      if (packet instanceof class_10264 syncPacket) {
         entityId = syncPacket.comp_3223();
         this.setTrackedPosition(entityId, syncPacket.comp_3224().comp_3148());
      }

      if (entityId != null && entityId == this.targetId) {
         class_7422 targetTrackedPos = (class_7422)this.trackedPositions.get(entityId);
         if (targetTrackedPos == null) {
            return null;
         } else {
            class_243 serverPos = targetTrackedPos.method_43489(0L, 0L, 0L);
            this.setRenderTarget(serverPos);
            return serverPos;
         }
      } else {
         return null;
      }
   }

   private boolean isSelfMotionPacket(class_2596 packet) {
      if (packet instanceof class_2708) {
         return true;
      } else {
         return packet instanceof class_2743 velocityPacket && mc.field_1724 != null ? velocityPacket.method_11818() == mc.field_1724.method_5628() : false;
      }
   }

   private boolean isMovingAway(class_243 newPos) {
      if (this.lastTargetPos == null) {
         return false;
      } else {
         double lastDistance = this.getHitDistance(this.lastTargetPos);
         return this.getHitDistance(newPos) > lastDistance + 0.001;
      }
   }

   private double getHitDistance(class_243 pos) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 rayEnd = eyePos.method_1019(pos.method_1031(0.0, 0.9, 0.0).method_1020(eyePos).method_1029().method_1021(256.0));
      return new class_238(pos.field_1352 - 0.3, pos.field_1351, pos.field_1350 - 0.3, pos.field_1352 + 0.3, pos.field_1351 + 1.8, pos.field_1350 + 0.3)
         .method_1014(0.1)
         .method_992(eyePos, rayEnd)
         .<Double>map(eyePos::method_1022)
         .orElse(0.0);
   }

   private void queuePacket(class_2596 packet) {
      long releaseTime = System.currentTimeMillis() + (long)this.latency.randomInRange();
      if (releaseTime <= this.lastReleaseTime) {
         releaseTime = this.lastReleaseTime + 1L;
      }

      this.lastReleaseTime = releaseTime;
      this.delayedPackets.add(new DelayedPacket(packet, releaseTime));
   }

   private void releasePackets(boolean releaseAll) {
      if (!this.delayedPackets.isEmpty()) {
         class_634 networkHandler = mc.method_1562();
         if (networkHandler == null) {
            this.delayedPackets.clear();
            this.lastReleaseTime = 0L;
         } else {
            long now = System.currentTimeMillis();

            DelayedPacket delayedPacket;
            while ((delayedPacket = (DelayedPacket)this.delayedPackets.peek()) != null && (releaseAll || now >= delayedPacket.releaseTime())) {
               this.delayedPackets.poll();

               try {
                  delayedPacket.packet().method_65081(networkHandler);
               } catch (Exception var7) {
               }
            }

            if (this.delayedPackets.isEmpty()) {
               this.lastReleaseTime = 0L;
            }
         }
      }
   }

   private void applyPendingTarget() {
      if (this.pendingTargetId != -1) {
         this.targetId = this.pendingTargetId;
         this.pendingTargetId = -1;
         this.lastTargetPos = null;
         class_243 startPos = null;
         class_7422 trackedPos = (class_7422)this.trackedPositions.get(this.targetId);
         if (trackedPos != null) {
            startPos = trackedPos.method_43489(0L, 0L, 0L);
         } else if (mc.field_1687 != null) {
            class_1297 entity = mc.field_1687.method_8469(this.targetId);
            if (entity != null) {
               startPos = PositionUtil.getEntityPos(entity);
            }
         }

         this.snapRenderPos(startPos == null ? class_243.field_1353 : startPos);
         this.releasePackets(true);
      }
   }

   private void setTrackedPosition(int entityId, class_243 pos) {
      this.trackedPositions.computeIfAbsent(entityId, key -> new class_7422()).method_43494(pos);
   }

   private class_7422 createTrackedPosition(class_243 pos) {
      class_7422 trackedPos = new class_7422();
      trackedPos.method_43494(pos);
      return trackedPos;
   }

   private void resetState(boolean flushQueued) {
      if (flushQueued) {
         this.releasePackets(true);
      } else {
         this.delayedPackets.clear();
         this.lastReleaseTime = 0L;
      }

      this.trackedPositions.clear();
      this.targetId = -1;
      this.pendingTargetId = -1;
      this.lastTargetPos = null;
      this.holdingPackets = false;
      this.snapRenderPos(class_243.field_1353);
   }

   private void setRenderTarget(class_243 pos) {
      this.renderTargetPos = pos;
      this.renderLerpSteps = 3;
   }

   private void snapRenderPos(class_243 pos) {
      this.prevRenderPos = pos;
      this.renderPos = pos;
      this.renderTargetPos = pos;
      this.renderLerpSteps = 0;
   }

   private boolean passesWeaponCheck() {
      if (!this.weaponOnly.getValue()) {
         return true;
      } else {
         class_1799 mainHand = mc.field_1724.method_6047();
         return InventoryUtil.isSword(mainHand) || InventoryUtil.isAxe(mainHand) || InventoryUtil.isMace(mainHand);
      }
   }

   private boolean isInRange(class_1297 entity) {
      double distance = mc.field_1724.method_5739(entity);
      return distance >= this.range.getMin() && distance <= this.range.getMax();
   }
}
