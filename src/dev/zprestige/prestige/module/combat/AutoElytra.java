package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.KeyEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_2848;
import net.minecraft.class_490;
import net.minecraft.class_2848.class_2849;

public class AutoElytra extends Module {
   private BoolSetting requireLand;
   private RangeSetting delay;
   private BoolSetting firework;
   private BoolSetting autoDisable;
   private FloatSetting flyTime;
   private BoolSetting silentInventory;
   private BoolSetting autoJump;
   private BoolSetting fireworkOnSpace;
   private RangeSetting spaceCooldown;
   private StopWatch actionTimer = new StopWatch();
   private StopWatch flightTimer = new StopWatch();
   private StopWatch spaceTimer = new StopWatch();
   private boolean glideStarted;
   private boolean restoring;
   private boolean hasLanded;
   private boolean skipInventoryScreen;
   private int stage = 0;
   private int fireworkSlot = -1;
   private int restoreSlot = -1;
   public static boolean active;
   public static AutoElytra instance;

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal, Gamemode.Mace);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   public AutoElytra() {
      Bootstrap.pre(this);
      instance = this;
      this.flyTime.visibleWhen(ignored -> this.autoDisable.getValue());
      this.spaceCooldown.visibleWhen(ignored -> this.fireworkOnSpace.getValue());
   }

   @Override
   public void onDisable() {
      if (!this.autoDisable.getValue()) {
         if (this.restoring) {
            this.restoring = false;
            return;
         }

         this.restoring = true;
         this.toggle();
      }

      if (!this.restoring && mc.field_1724.method_6118(class_1304.field_6174).method_7909() == class_1802.field_8833) {
         this.restoring = true;
      }

      active = false;
   }

   @Override
   public void onEnable() {
      if (!this.restoring) {
         this.glideStarted = false;
         this.stage = 0;
         this.actionTimer.reset();
         this.delay.reroll();
         this.flightTimer.reset();
         this.fireworkSlot = -1;
         this.restoreSlot = -1;
         this.hasLanded = false;
         active = true;
         this.skipInventoryScreen = false;
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.method_1569() && (mc.field_1755 == null || mc.field_1755 instanceof class_490)) {
         if (mc.field_1724.method_24828() && !this.restoring) {
            if (this.autoJump.getValue() && this.stage == 0) {
               JumpKeyPresser.pressJump();
            }

            this.glideStarted = false;
            this.flightTimer.reset();
            this.hasLanded = true;
            if (this.stage >= 3) {
               return;
            }
         }

         if (this.actionTimer.hasElapsedRandom(this.delay) && (this.hasLanded || !this.requireLand.getValue())) {
            List elytraSlots = InventoryUtil.findInventorySlots(class_1802.field_8833, true);
            List fireworkSlots = InventoryUtil.findInventorySlots(class_1802.field_8639, true);
            boolean alreadyWearing = false;
            if (this.stage == 0 && mc.field_1724.method_6118(class_1304.field_6174).method_7909() == class_1802.field_8833) {
               this.stage = 1;
               alreadyWearing = true;
            }

            if (this.stage < 2) {
               if (!alreadyWearing && elytraSlots.isEmpty()) {
                  this.toggle();
                  return;
               }

               if (this.firework.getValue() && fireworkSlots.isEmpty()) {
                  this.toggle();
                  return;
               }

               int firstElytraSlot = alreadyWearing ? 0 : (Integer)elytraSlots.getFirst();
               int firstFireworkSlot = !this.firework.getValue() ? 0 : (Integer)fireworkSlots.getFirst();
               this.skipInventoryScreen = this.silentInventory.getValue() || firstElytraSlot < 9 && firstFireworkSlot < 9;
            }

            if (this.stage == 8 && mc.field_1724.method_6118(class_1304.field_6174).method_7909() != class_1802.field_8833) {
               this.toggle();
            } else {
               switch (this.stage) {
                  case 0:
                  case 5:
                     if (!this.skipInventoryScreen) {
                        mc.method_1507(new class_490(mc.field_1724));
                     }

                     this.actionTimer.reset();
                     this.delay.reroll();
                     this.stage++;
                     break;
                  case 1:
                     if (mc.field_1755 == null && !this.skipInventoryScreen) {
                        this.stage = 0;
                     } else {
                        int syncId = mc.field_1724.field_7512.field_7763;
                        if (!elytraSlots.isEmpty()) {
                           int elytraSlot = (Integer)elytraSlots.getFirst();
                           if (elytraSlot < 9) {
                              InventoryUtil.selectSlot(elytraSlot);
                           } else {
                              mc.field_1761.method_2906(syncId, elytraSlot, 0, class_1713.field_7790, mc.field_1724);
                              mc.field_1761.method_2906(syncId, 6, 0, class_1713.field_7790, mc.field_1724);
                              mc.field_1761.method_2906(syncId, elytraSlot, 0, class_1713.field_7790, mc.field_1724);
                           }

                           this.restoreSlot = elytraSlot;
                        } else {
                           List chestplateSlots = InventoryUtil.findInventorySlots(class_1802.field_22028, true);
                           if (chestplateSlots.isEmpty()) {
                              chestplateSlots = InventoryUtil.findInventorySlots(class_1802.field_8058, true);
                           }

                           if (!chestplateSlots.isEmpty()) {
                              this.restoreSlot = (Integer)chestplateSlots.getFirst();
                           }
                        }

                        if (this.firework.getValue()) {
                           int rocketSlot = (Integer)fireworkSlots.getFirst();
                           if (rocketSlot < 9) {
                              if (!elytraSlots.isEmpty() && (Integer)elytraSlots.getFirst() > 9) {
                                 InventoryUtil.selectSlot(rocketSlot);
                              }
                           } else {
                              mc.field_1761.method_2906(syncId, rocketSlot, InventoryUtil.getSelectedSlot(), class_1713.field_7791, mc.field_1724);
                           }

                           this.fireworkSlot = rocketSlot;
                        }

                        this.stage++;
                        this.actionTimer.reset();
                        this.delay.reroll();
                     }
                     break;
                  case 2:
                  case 7:
                     mc.method_1507(null);
                     this.stage++;
                     this.actionTimer.reset();
                     this.delay.reroll();
                     break;
                  case 3:
                     if (mc.field_1755 != null) {
                        return;
                     }

                     if (mc.field_1724.method_6118(class_1304.field_6174).method_7909() != class_1802.field_8833) {
                        if (mc.field_1724.method_6047().method_31574(class_1802.field_8833)) {
                           PlayerInteractions.interactItem(class_1268.field_5808);
                        }

                        this.actionTimer.reset();
                        this.delay.reroll();
                        return;
                     }

                     if (mc.field_1724.method_24828()) {
                        return;
                     }

                     mc.field_1724.field_3944.method_52787(new class_2848(mc.field_1724, class_2849.field_12982));
                     PlayerInteractions.startGliding();
                     this.glideStarted = true;
                     this.flightTimer.reset();
                     this.stage++;
                     this.actionTimer.reset();
                     this.delay.reroll();
                     break;
                  case 4:
                     if (this.firework.getValue()) {
                        if (!mc.field_1724.method_6047().method_31574(class_1802.field_8639)) {
                           if (fireworkSlots.isEmpty()) {
                              return;
                           }

                           InventoryUtil.selectSlot((Integer)fireworkSlots.getFirst());
                           this.actionTimer.reset();
                           this.delay.reroll();
                           return;
                        }

                        PlayerInteractions.interactItem(class_1268.field_5808);
                        this.actionTimer.reset();
                        this.delay.reroll();
                     }

                     this.stage++;
                     break;
                  case 6:
                     if (mc.field_1755 == null && !this.skipInventoryScreen) {
                        this.stage = 5;
                     } else {
                        if (this.firework.getValue()) {
                           if (this.fireworkSlot < 9) {
                              InventoryUtil.selectSlot(this.fireworkSlot);
                           } else {
                              mc.field_1761
                                 .method_2906(
                                    mc.field_1724.field_7512.field_7763,
                                    this.fireworkSlot,
                                    InventoryUtil.getSelectedSlot(),
                                    class_1713.field_7791,
                                    mc.field_1724
                                 );
                           }

                           this.actionTimer.reset();
                           this.delay.reroll();
                        }

                        this.stage++;
                     }
                     break;
                  case 8:
                     if (this.autoDisable.getValue()) {
                        if (!this.flightTimer.hasElapsed(this.flyTime.getValue())) {
                           return;
                        }
                     } else if (!this.restoring) {
                        return;
                     }

                     if (!this.skipInventoryScreen) {
                        mc.method_1507(new class_490(mc.field_1724));
                     }

                     this.actionTimer.reset();
                     this.delay.reroll();
                     this.stage++;
                     break;
                  case 9:
                     if (mc.field_1755 == null && !this.skipInventoryScreen) {
                        this.stage = 8;
                     } else {
                        if (this.restoreSlot == -1) {
                           List emptySlots = InventoryUtil.findInventorySlots(class_1802.field_8162, false);
                           if (emptySlots.isEmpty()) {
                              this.stage++;
                              this.actionTimer.reset();
                              this.delay.reroll();
                              break;
                           }

                           this.restoreSlot = (Integer)emptySlots.getFirst();
                        }

                        if (this.restoreSlot < 9) {
                           InventoryUtil.selectSlot(this.restoreSlot);
                           PlayerInteractions.interactItem(class_1268.field_5808);
                        } else {
                           int screenSyncId = mc.field_1724.field_7512.field_7763;
                           mc.field_1761.method_2906(screenSyncId, this.restoreSlot, 0, class_1713.field_7790, mc.field_1724);
                           mc.field_1761.method_2906(screenSyncId, 6, 0, class_1713.field_7790, mc.field_1724);
                           mc.field_1761.method_2906(screenSyncId, this.restoreSlot, 0, class_1713.field_7790, mc.field_1724);
                        }

                        this.stage++;
                        this.actionTimer.reset();
                        this.delay.reroll();
                     }
                     break;
                  case 10:
                     mc.method_1507(null);
                     if (mc.field_1755 == null) {
                        this.toggle();
                     }
               }
            }
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (this.glideStarted && event.getPacket() instanceof class_2848 packet && packet.method_12365() == class_2849.field_12982) {
         event.cancel();
      }
   }

   @Subscribe
   public void onKey(KeyEvent event) {
      if (this.fireworkOnSpace.getValue()
         && event.getAction() == 1
         && event.getKey() == 32
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1755 == null
         && mc.method_1569()
         && PositionUtil.isPlayerGliding()
         && (!active || this.stage >= 4 && this.stage <= 8)
         && this.spaceTimer.hasElapsedRandom(this.spaceCooldown)
         && !Prestige.silentRotationManager.hasActedThisTick()) {
         if (InventoryUtil.isHolding(class_1802.field_8639)) {
            PlayerInteractions.interactItem(class_1268.field_5808);
            Prestige.silentRotationManager.setActedThisTick(true);
            this.spaceTimer.reset();
            this.spaceCooldown.reroll();
         } else {
            boolean[] rocketUsed = new boolean[]{false};
            InventoryUtil.runWithItem(class_1802.field_8639, () -> {
               if (mc.field_1724.method_6047().method_31574(class_1802.field_8639)) {
                  PlayerInteractions.interactItem(class_1268.field_5808);
                  Prestige.silentRotationManager.setActedThisTick(true);
                  rocketUsed[0] = true;
               }
            }, true);
            if (rocketUsed[0]) {
               this.spaceTimer.reset();
               this.spaceCooldown.reroll();
            }
         }
      }
   }
}
