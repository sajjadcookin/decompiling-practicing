package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.AutoAttackEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.ExtendedReachAttackEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.inventory.DeathLootDetector;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.module.spear.ExtendedReach;
import dev.zprestige.prestige.render.MouseAccessor;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.util.SimulatedClickManager;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_2561;
import net.minecraft.class_2724;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import org.lwjgl.glfw.GLFW;

public class Triggerbot extends Module {
   private MultiSetting targets;
   private BoolSetting stickyTarget;
   private FloatSetting stickyRange;
   private MultiSetting swordSettings;
   private MultiSetting crystalSettings;
   private BoolSetting requireLeftClick;
   private BoolSetting pauseInScreen;
   private BoolSetting ignoreFriends;
   private BoolSetting debugTargets;
   private RangeSetting delay;
   private RangeSetting cooldown;
   private BoolSetting tpsSync;
   private FloatSetting missChance;
   private RangeSetting customCooldown;
   private StopWatch delayTimer = new StopWatch();
   private StopWatch customCooldownTimer = new StopWatch();
   private int stickyTargetId = -1;
   private int trackedTargetId = -1;
   private boolean trackedTargetMissed = false;
   private boolean trackedViaExtendedReach = false;
   private long lastTickNanos = System.nanoTime();
   private double estimatedTps = 20.0;
   private int lastDebugEntityId = -1;
   private long lastDebugTime = 0L;

   public Triggerbot() {
      Bootstrap.pre(this);
      this.cooldown.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Players"));
      this.missChance.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Players"));
      this.crystalSettings.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Crystals"));
      this.tpsSync.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Players"));
      this.stickyTarget.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Players"));
      this.stickyRange.visibleWhen(ignored -> this.stickyTarget.getValue() && (this.targets.isSelected("Any") || this.targets.isSelected("Players")));
      this.customCooldown
         .visibleWhen(ignored -> (this.targets.isSelected("Any") || this.targets.isSelected("Players")) && !this.swordSettings.isSelected("Weapon Only"));
      this.swordSettings.visibleWhen(ignored -> this.targets.isSelected("Any") || this.targets.isSelected("Players"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   public void updateTpsEstimate() {
      long now = System.nanoTime();
      long elapsedNanos = now - this.lastTickNanos;
      if (elapsedNanos > 0L) {
         this.estimatedTps = Math.min(20.0, 1.0 / (elapsedNanos / 1.0E9));
      }

      this.lastTickNanos = now;
   }

   private double applyTpsSync(float threshold) {
      return threshold + (1.0F - threshold) * ((20.0 - Math.clamp(this.estimatedTps, 10.0, 20.0)) / 10.0);
   }

   @Override
   public void onDisable() {
      this.stickyTargetId = -1;
      this.resetMissTracking();
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.stickyTargetId = -1;
      this.resetMissTracking();
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2724) {
         this.stickyTargetId = -1;
         this.resetMissTracking();
      }
   }

   private void resetMissTracking() {
      this.trackedTargetId = -1;
      this.trackedTargetMissed = false;
      this.trackedViaExtendedReach = false;
   }

   private void updateTrackedTarget(class_1297 target, boolean viaExtendedReach) {
      if (!TargetSelector.isPlayer(target)) {
         this.resetMissTracking();
      } else if (target.method_5628() != this.trackedTargetId || viaExtendedReach != this.trackedViaExtendedReach) {
         this.trackedTargetId = target.method_5628();
         this.trackedTargetMissed = false;
         this.trackedViaExtendedReach = viaExtendedReach;
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      this.updateTpsEstimate();
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.stickyTargetId != -1) {
            class_1297 stickyEntity = mc.field_1687.method_8469(this.stickyTargetId);
            if (stickyEntity == null || !stickyEntity.method_5805() || mc.field_1724.method_5739(stickyEntity) > this.stickyRange.getValue()) {
               this.stickyTargetId = -1;
            }
         }

         if (mc.field_1765 == null) {
            this.resetMissTracking();
         } else if ((!this.pauseInScreen.getValue() || mc.field_1755 == null)
            && mc.method_1569()
            && !mc.field_1724.method_6115()
            && !PlayerInteractions.isBlocking()) {
            if (this.requireLeftClick.getValue() && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 0) != 1) {
               this.resetMissTracking();
            } else {
               class_1297 retainedReachTarget = null;
               if (this.trackedTargetMissed) {
                  if (this.trackedViaExtendedReach) {
                     retainedReachTarget = ExtendedReach.findExtendedReachTarget();
                     if (retainedReachTarget == null || retainedReachTarget.method_5628() != this.trackedTargetId) {
                        this.resetMissTracking();
                        retainedReachTarget = null;
                     }
                  } else if (!(mc.field_1765 instanceof class_3966 entityHit && entityHit.method_17782().method_5628() == this.trackedTargetId)) {
                     this.resetMissTracking();
                  }
               }

               if (this.delayTimer.hasElapsedRandom(this.delay)) {
                  class_1297 reachTarget = retainedReachTarget != null ? retainedReachTarget : ExtendedReach.findExtendedReachTarget();
                  class_239 crosshairHit = mc.field_1765;
                  if ((crosshairHit == null || !crosshairHit.method_17783().equals(class_240.field_1331)) && reachTarget == null) {
                     this.resetMissTracking();
                     this.delay.reroll();
                     this.delayTimer.reset();
                  } else {
                     class_1297 target = reachTarget != null ? reachTarget : ((class_3966)crosshairHit).method_17782();
                     this.updateTrackedTarget(target, Boolean.valueOf(reachTarget != null));
                     if (!this.isAttackable(target)) {
                        this.resetMissTracking();
                        if (this.debugTargets.getValue()) {
                           this.logRejection(target);
                        }
                     } else {
                        boolean holdingWeapon = InventoryUtil.isSword(mc.field_1724.method_6047())
                           || mc.field_1724.method_6047().method_7909() instanceof class_1743
                           || InventoryUtil.isMace(mc.field_1724.method_6047());
                        if ((
                              !(target instanceof class_1657) && (!this.targets.isSelected("Any") || target instanceof class_1511)
                                 || !this.swordSettings.isSelected("Weapon Only")
                                 || holdingWeapon
                           )
                           && (
                              !(target instanceof class_1511)
                                 || !this.crystalSettings.isSelected("Crystal Only")
                                 || mc.field_1724.method_6047().method_7909() == class_1802.field_8301
                           )) {
                           float cooldownThreshold = this.cooldown.randomInRange() / 100.0F;
                           if (this.tpsSync.getValue()) {
                              cooldownThreshold = (float)this.applyTpsSync(cooldownThreshold);
                           }

                           if (!(target instanceof class_1511)) {
                              if (this.swordSettings.isSelected("Weapon Only")) {
                                 if (mc.field_1724.method_7261(0.0F) < cooldownThreshold) {
                                    return;
                                 }
                              } else if (!this.customCooldownTimer.hasElapsedRandom(this.customCooldown)) {
                                 return;
                              }
                           }

                           if ((!this.crystalSettings.isSelected("On Ground Only") || !(target instanceof class_1511) || mc.field_1724.method_24828())
                              && (
                                 !(target instanceof class_1657)
                                    || !TargetSelector.isBlockingWithShield((class_1657)target)
                                    || mc.field_1724.method_6047().method_7909() instanceof class_1743
                              )) {
                              if (target instanceof class_1657
                                 && holdingWeapon
                                 && !mc.field_1724.method_24828()
                                 && mc.field_1724.field_6017 > 0.0
                                 && mc.field_1724.method_18798().field_1351 <= 0.0) {
                              }

                              if ((
                                    !this.swordSettings.isSelected("Criticals Timing")
                                       || !(target instanceof class_1657)
                                       || !holdingWeapon
                                       || mc.field_1724.method_24828()
                                       || !(mc.field_1724.field_6017 <= 0.0) && !(mc.field_1724.method_18798().field_1351 >= 0.0)
                                 )
                                 && (
                                    !this.swordSettings.isSelected("Crit Only")
                                       || !(target instanceof class_1657)
                                       || !holdingWeapon
                                       || !mc.field_1724.method_24828()
                                          && !(mc.field_1724.field_6017 <= 0.0)
                                          && !(mc.field_1724.method_18798().field_1351 >= 0.0)
                                 )
                                 && (
                                    !this.crystalSettings.isSelected("Pause On Kill")
                                       || !(target instanceof class_1511)
                                       || !DeathLootDetector.isLootNearby(target.method_24515())
                                 )) {
                                 if (this.stickyTarget.getValue() && target instanceof class_1657) {
                                    int targetId = target.method_5628();
                                    if (this.stickyTargetId == -1) {
                                       this.stickyTargetId = targetId;
                                    } else if (targetId != this.stickyTargetId) {
                                       return;
                                    }
                                 }

                                 if (target instanceof class_1657) {
                                    if (this.missChance.getValue() <= 0.0F) {
                                       this.trackedTargetMissed = false;
                                    } else {
                                       if (this.trackedTargetMissed) {
                                          return;
                                       }

                                       if (RandomUtil.randomFloat(0.0F, 100.0F) < this.missChance.getValue()) {
                                          this.trackedTargetMissed = true;
                                          this.delay.reroll();
                                          this.delayTimer.reset();
                                          return;
                                       }
                                    }
                                 }

                                 if (target instanceof class_1657) {
                                    new AutoAttackEvent().post();
                                 }

                                 if (reachTarget != null) {
                                    new ExtendedReachAttackEvent().post();
                                    new MouseAccessor(mc.field_1729)
                                       .invokeMouseButton(mc.method_22683().method_4490(), SimulatedClickManager.attackButton, 1, 0);
                                    new MouseAccessor(mc.field_1729)
                                       .invokeMouseButton(mc.method_22683().method_4490(), SimulatedClickManager.attackButton, 0, 0);
                                 } else {
                                    PlayerInteractions.attackEntity(target);
                                 }

                                 this.delay.reroll();
                                 this.delayTimer.reset();
                                 this.customCooldown.reroll();
                                 this.customCooldownTimer.reset();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.resetMissTracking();
      }
   }

   private boolean isAttackable(class_1297 entity) {
      if (this.ignoreFriends.getValue() && entity instanceof class_1657 player && Prestige.friendManager.isFriend(player.method_5477().getString())) {
         return false;
      } else {
         return entity instanceof class_1657 playerTarget
               && (playerTarget.method_7325() || playerTarget.method_29504() || playerTarget.method_31481() || playerTarget.method_31549().field_7480)
            ? false
            : entity != null
               && entity != mc.field_1724
               && (this.swordSettings.isSelected("Attack Invisibles") || !entity.method_5767())
               && (
                  this.targets.isSelected("Any")
                     || this.targets.isSelected("Players") && TargetSelector.isPlayer(entity)
                     || this.targets.isSelected("Crystals") && entity instanceof class_1511
               );
      }
   }

   private void logRejection(class_1297 entity) {
      long now = System.currentTimeMillis();
      if (entity.method_5628() != this.lastDebugEntityId || now - this.lastDebugTime >= 3000L) {
         this.lastDebugEntityId = entity.method_5628();
         this.lastDebugTime = now;
         String entityName = entity.method_5477().getString();
         String className = entity.getClass().getSimpleName();
         StringBuilder reasons = new StringBuilder();
         if (entity instanceof class_1657 player) {
            if (this.ignoreFriends.getValue() && Prestige.friendManager.isFriend(entityName)) {
               reasons.append("friend ");
            }

            if (player.method_7325()) {
               reasons.append("spectator ");
            }

            if (player.method_29504()) {
               reasons.append("dead ");
            }

            if (player.method_31481()) {
               reasons.append("removed ");
            }

            if (player.method_31549().field_7480) {
               reasons.append("invulnerable ");
            }

            if (!this.targets.isSelected("Any") && !this.targets.isSelected("Players")) {
               reasons.append("targets-filter ");
            }

            reasons.append("uuid-v").append(player.method_5667().version()).append(' ');
         } else {
            reasons.append("not-a-player-type ");
         }

         if (entity instanceof class_1511 && !this.targets.isSelected("Crystals") && !this.targets.isSelected("Any")) {
            reasons.append("crystals-off ");
         }

         if (!this.swordSettings.isSelected("Attack Invisibles") && entity.method_5767()) {
            reasons.append("invisible ");
         }

         if (reasons.length() == 0) {
            reasons.append("unknown");
         }

         mc.field_1724.method_7353(class_2561.method_43470("§7[Triggerbot] §f" + entityName + " §8(" + className + ") §crejected:§7 " + reasons), false);
      }
   }
}
