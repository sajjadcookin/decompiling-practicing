package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.KeybindSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.DoubleAnchorState;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.RaycastUtil;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2741;
import net.minecraft.class_2885;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;

public class DoubleAnchor extends Module {
   private FloatSetting chance;
   private BoolSetting glowStone;
   private RangeSetting delay;
   private KeybindSetting macroBind;
   private BoolSetting macroHoldRepeat;
   private RangeSetting macroDelay;
   private EnumSetting macroSwap;
   private BoolSetting macroSwapBack;
   private IntSetting macroExplodeSlot;
   private BoolSetting macroDamageTick;
   private FloatSetting macroDamageTickRange;
   private IntSetting macroDamageTickMaxWait;
   private StopWatch doubleAnchorTimer = new StopWatch();
   private StopWatch glowstoneTimer = new StopWatch();
   private class_2338 lastAnchorPos = null;
   private int doubleAnchorCount = 0;
   private boolean glowstonePending = false;
   public static boolean acting;
   private int actingUntilAge = 0;
   private StopWatch macroStageTimer = new StopWatch();
   private StopWatch damageTickWaitTimer = new StopWatch();
   private DoubleAnchorState macroState = DoubleAnchorState.IDLE;
   private class_3965 startHit = null;
   private class_2338 macroAnchorPos = null;
   private int startSlot = -1;
   private boolean startedThisPress = false;
   private boolean runningMacroStage = false;
   private boolean damageTickWaitNotified = false;

   public DoubleAnchor() {
      Bootstrap.pre(this);
      this.macroSwap.visibleWhen(ignored -> this.macroBind.getValue() != -1);
      this.macroDelay.visibleWhen(ignored -> this.macroBind.getValue() != -1);
      this.macroDamageTickRange.visibleWhen(ignored -> this.macroBind.getValue() != -1 && this.macroDamageTick.getValue());
      this.macroDamageTickMaxWait.visibleWhen(ignored -> this.macroBind.getValue() != -1 && this.macroDamageTick.getValue());
      this.macroSwapBack.visibleWhen(ignored -> this.macroBind.getValue() != -1 && this.macroSwap.getValue().equals("Swap"));
      this.macroDamageTick.visibleWhen(ignored -> this.macroBind.getValue() != -1);
      this.macroHoldRepeat.visibleWhen(ignored -> this.macroBind.getValue() != -1);
      this.macroExplodeSlot.visibleWhen(ignored -> this.macroBind.getValue() != -1 && this.macroSwap.getValue().equals("Swap"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Override
   public void onEnable() {
      this.resetMacro();
      this.startedThisPress = false;
   }

   @Override
   public void onDisable() {
      this.resetMacro();
      this.startedThisPress = false;
      acting = false;
      this.actingUntilAge = 0;
   }

   private void resetMacro() {
      this.macroState = DoubleAnchorState.IDLE;
      this.startHit = null;
      this.macroAnchorPos = null;
      this.startSlot = -1;
      this.runningMacroStage = false;
      this.damageTickWaitNotified = false;
   }

   private boolean isChargedAnchor(class_2338 pos) {
      return mc.field_1687.method_8320(pos).method_27852(class_2246.field_23152)
         && (Integer)mc.field_1687.method_8320(pos).method_11654(class_2741.field_23187) > 0;
   }

   private boolean isAnchor(class_2338 pos) {
      return mc.field_1687.method_8320(pos).method_27852(class_2246.field_23152);
   }

   private boolean shouldWaitForDamageTick() {
      if (!this.macroDamageTick.getValue()) {
         return false;
      } else {
         class_1657 enemy = TargetSelector.getClosestEnemy();
         if (enemy == null) {
            return false;
         } else if (mc.field_1724.method_5739(enemy) >= this.macroDamageTickRange.getValue()) {
            return false;
         } else if (enemy.field_6235 == 0) {
            return false;
         } else {
            StopWatch waitTimer = this.damageTickWaitTimer;
            float maxWaitMs = this.macroDamageTickMaxWait.getValue().intValue();
            return !waitTimer.hasElapsed(maxWaitMs);
         }
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      acting = this.runningMacroStage || mc.field_1724 != null && mc.field_1724.field_6012 <= this.actingUntilAge;
      if (this.glowStone.getValue() && this.glowstonePending && this.glowstoneTimer.hasElapsed(this.delay.getValue())) {
         if (mc.field_1765 instanceof class_3965 crosshairHit) {
            if (mc.field_1687.method_8320(crosshairHit.method_17777()).method_26204() == class_2246.field_23152
               && (Integer)mc.field_1687.method_8320(crosshairHit.method_17777()).method_11654(class_2741.field_23187) == 0) {
               this.glowstonePending = false;
               this.actingUntilAge = mc.field_1724.field_6012 + 2;
               acting = true;
               InventoryUtil.runWithItem(class_1802.field_8801, () -> PlayerInteractions.interactBlock(crosshairHit), false);
            } else {
               this.glowstonePending = false;
            }
         } else {
            this.glowstonePending = false;
         }
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (!this.runningMacroStage && event.getPacket() instanceof class_2885 && this.doubleAnchorTimer.hasElapsed(200.0F)) {
         if (!InventoryUtil.isHolding(class_1802.field_23141)) {
            return;
         }

         class_3965 crosshairHit = mc.field_1765 instanceof class_3965 blockCrosshair ? blockCrosshair : null;
         if (crosshairHit != null
            && mc.field_1687.method_8320(crosshairHit.method_17777()).method_27852(class_2246.field_23152)
            && (Integer)mc.field_1687.method_8320(crosshairHit.method_17777()).method_11654(class_2741.field_23187) != 0) {
            if (RandomUtil.randomFloat(0.0F, 100.0F) > this.chance.getValue()) {
               return;
            }

            if (crosshairHit.method_17777().equals(this.lastAnchorPos)) {
               if (this.doubleAnchorCount >= 1) {
                  return;
               }
            } else {
               this.lastAnchorPos = crosshairHit.method_17777();
               this.doubleAnchorCount = 0;
            }

            this.doubleAnchorTimer.reset();
            this.actingUntilAge = mc.field_1724.field_6012 + 2;
            acting = true;
            PlayerInteractions.interactBlock(crosshairHit);
            this.glowstonePending = true;
            this.delay.reroll();
            this.glowstoneTimer.reset();
            this.doubleAnchorCount++;
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.macroBind.getValue() != -1
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !mc.field_1724.method_5715()) {
         if (this.macroState != DoubleAnchorState.IDLE) {
            if (this.macroStageTimer.hasElapsedRandom(this.macroDelay)) {
               this.runMacroStage();
            }
         } else if (!this.macroBind.isPressed()) {
            this.startedThisPress = false;
         } else if ((!this.startedThisPress || this.macroHoldRepeat.getValue())
            && this.macroStageTimer.hasElapsedRandom(this.macroDelay)
            && mc.field_1765 instanceof class_3965 crosshairHit
            && crosshairHit.method_17783() == class_240.field_1332
            && BlockUtil.isClickableBlockHit(crosshairHit)
            && !mc.field_1687.method_8320(crosshairHit.method_17777()).method_27852(class_2246.field_23152)) {
            class_2338 placePos = mc.field_1687.method_8320(crosshairHit.method_17777()).method_45474()
               ? crosshairHit.method_17777()
               : BlockUtil.getPlacePos(crosshairHit);
            if (!mc.field_1724.method_5829().method_994(new class_238(placePos))) {
               this.startedThisPress = true;
               this.startHit = crosshairHit;
               this.macroAnchorPos = placePos;
               this.startSlot = InventoryUtil.getSelectedSlot();
               this.macroState = DoubleAnchorState.PLACE_1;
               this.macroStageTimer.reset();
               this.macroDelay.reroll();
               this.notifyInfo("Macro: sequence started");
            }
         }
      }
   }

   private void runMacroStage() {
      this.runningMacroStage = true;

      label225: {
         try {
            switch (this.macroState) {
               case PLACE_1:
                  if (mc.field_1724.method_5829().method_994(new class_238(this.macroAnchorPos))) {
                     this.abortMacro("player blocking placement");
                     return;
                  }

                  if (this.placeAnchor(this.startHit)) {
                     this.notifyInfo("Macro: placed anchor");
                     this.macroState = DoubleAnchorState.GLOW_1;
                     break label225;
                  }

                  this.abortMacro("no respawn anchor");
                  return;
               case GLOW_1:
                  if (!this.isAnchor(this.macroAnchorPos)) {
                     this.abortMacro("anchor missing");
                     return;
                  }

                  if (this.chargeAnchor(this.createTopFaceHit(this.macroAnchorPos))) {
                     this.notifyInfo("Macro: charged anchor");
                     this.macroState = DoubleAnchorState.EXPLODE_DOUBLE_1;
                     break label225;
                  }

                  this.abortMacro("no glowstone");
                  return;
               case EXPLODE_DOUBLE_1:
                  if (!this.isChargedAnchor(this.macroAnchorPos)) {
                     this.abortMacro("anchor not charged");
                     return;
                  }

                  if (this.explodeAndDoublePlace(this.createTopFaceHit(this.macroAnchorPos))) {
                     this.notifyInfo("Macro: exploded + double-placed");
                     this.macroState = DoubleAnchorState.GLOW_2;
                     break label225;
                  }

                  this.abortMacro("explode failed");
                  return;
               case GLOW_2:
                  if (!this.isAnchor(this.macroAnchorPos)) {
                     this.abortMacro("double failed");
                     return;
                  }

                  if (this.chargeAnchor(this.createTopFaceHit(this.macroAnchorPos))) {
                     this.notifyInfo("Macro: charged again");
                     this.macroState = DoubleAnchorState.EXPLODE_2;
                     this.damageTickWaitTimer.reset();
                     this.damageTickWaitNotified = false;
                     break label225;
                  }

                  this.abortMacro("no glowstone (2)");
                  return;
               case EXPLODE_2:
                  if (!this.isChargedAnchor(this.macroAnchorPos)) {
                     this.abortMacro("second anchor not charged");
                     return;
                  }

                  if (!this.shouldWaitForDamageTick()) {
                     this.damageTickWaitNotified = false;
                     if (this.explodeAnchor(this.createTopFaceHit(this.macroAnchorPos))) {
                        this.notifyInfo("Macro: exploded again");
                        this.macroState = DoubleAnchorState.RESTORE;
                        break label225;
                     }

                     this.abortMacro("explode failed (2)");
                     return;
                  }

                  if (!this.damageTickWaitNotified) {
                     this.notifyInfo("Macro: waiting for damage tick");
                     this.damageTickWaitNotified = true;
                  }
                  break;
               case RESTORE:
                  if (this.macroSwapBack.getValue() && "Swap".equals(this.macroSwap.getValue()) && this.startSlot != -1) {
                     Prestige.silentRotationManager.scheduleSlotSwitch(this.startSlot);
                  }

                  this.notifyInfo("Macro: done");
                  this.resetMacro();
               default:
                  break label225;
            }
         } finally {
            this.runningMacroStage = false;
         }

         return;
      }

      this.macroStageTimer.reset();
      this.macroDelay.reroll();
   }

   private void abortMacro(String reason) {
      if ("Swap".equals(this.macroSwap.getValue()) && this.startSlot != -1) {
         Prestige.silentRotationManager.scheduleSlotSwitch(this.startSlot);
      }

      this.notifyInfo("Macro aborted: " + reason);
      this.resetMacro();
      this.macroStageTimer.reset();
      this.macroDelay.reroll();
   }

   private void notifyInfo(String message) {
      ModuleNotificationsElement.postNotification(this, message, NotificationType.INFO);
   }

   private class_3965 createTopFaceHit(class_2338 anchorPos) {
      class_243 hitVec = RaycastUtil.getVisibleTopPoint(anchorPos);
      if (hitVec == null) {
         hitVec = new class_243(anchorPos.method_10263() + 0.5, anchorPos.method_10264() + 1.0, anchorPos.method_10260() + 0.5);
      }

      return new class_3965(hitVec, class_2350.field_11036, anchorPos, false);
   }

   private boolean placeAnchor(class_3965 hitResult) {
      if ("None".equals(this.macroSwap.getValue())) {
         if (!InventoryUtil.isHolding(class_1802.field_23141)) {
            return false;
         }
      } else if (!InventoryUtil.switchToBlock(class_2246.field_23152)) {
         return false;
      }

      PlayerInteractions.interactBlock(hitResult);
      return true;
   }

   private boolean chargeAnchor(class_3965 hitResult) {
      if ("None".equals(this.macroSwap.getValue())) {
         if (!InventoryUtil.isHolding(class_1802.field_8801)) {
            return false;
         }
      } else if (!InventoryUtil.switchToBlock(class_2246.field_10171)) {
         return false;
      }

      PlayerInteractions.interactBlock(hitResult);
      return true;
   }

   private boolean explodeAnchor(class_3965 hitResult) {
      if ("None".equals(this.macroSwap.getValue())) {
         if (InventoryUtil.isHolding(class_1802.field_8801)) {
            return false;
         }
      } else {
         InventoryUtil.selectSlot(this.macroExplodeSlot.getValue() - 1);
      }

      PlayerInteractions.interactBlock(hitResult);
      return true;
   }

   private boolean explodeAndDoublePlace(class_3965 hitResult) {
      if (!this.explodeAnchor(hitResult)) {
         return false;
      } else {
         if ("None".equals(this.macroSwap.getValue())) {
            if (InventoryUtil.isHolding(class_1802.field_23141)) {
               PlayerInteractions.interactBlock(hitResult);
            }
         } else if (InventoryUtil.switchToBlock(class_2246.field_23152)) {
            PlayerInteractions.interactBlock(hitResult);
         }

         return true;
      }
   }
}
