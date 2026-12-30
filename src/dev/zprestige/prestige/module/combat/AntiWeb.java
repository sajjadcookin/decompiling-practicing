package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.hud.ModuleNotificationsElement;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.type.NotificationType;
import dev.zprestige.prestige.type.ScoopState;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3965;

public class AntiWeb extends Module implements RotationProvider {
   private EnumSetting mode;
   private RangeSetting delay;
   private EnumSetting swap;
   private BoolSetting swapBack;
   private BoolSetting partialWebs;
   private ScoopState state = ScoopState.IDLE;
   private class_2338 topWebPos;
   private class_2338 webPos;
   private int previousSlot = -1;
   private int waitTicks;
   private int scoopAttempts;
   private StopWatch actionTimer = new StopWatch();
   private StopWatch notifyTimer = new StopWatch();

   public AntiWeb() {
      Bootstrap.pre(this);
      this.swapBack.visibleWhen(ignored -> this.swap.getValue().equals("Normal"));
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.UHC);
   }

   @Override
   public void onEnable() {
      this.resetState();
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      if (this.swapBack.getValue() && this.previousSlot != -1) {
         if (Prestige.silentRotationManager.hasActedThisTick()) {
            Prestige.silentRotationManager.scheduleSlotSwitch(this.previousSlot);
         } else {
            InventoryUtil.selectSlot(this.previousSlot);
         }

         this.previousSlot = -1;
      }

      this.resetState();
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.resetState();
   }

   private void resetState() {
      this.state = ScoopState.IDLE;
      this.topWebPos = null;
      this.webPos = null;
      this.waitTicks = 0;
      this.scoopAttempts = 0;
      this.actionTimer.reset();
      this.delay.reroll();
   }

   private void notifyThrottled(String message) {
      if (this.notifyTimer.hasElapsed(3000.0F)) {
         ModuleNotificationsElement.postNotification(this, message, NotificationType.INFO);
         this.notifyTimer.reset();
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.resetState();
      } else if (mc.field_1755 == null && mc.method_1569() && !mc.field_1724.method_6115() && !Prestige.silentRotationManager.hasActedThisTick()) {
         switch (this.state) {
            case IDLE:
               this.detectWeb();
            case PLACE:
            case SCOOP:
            default:
               break;
            case WAIT:
               if (this.isWebCleared()) {
                  this.state = ScoopState.SCOOP;
                  this.actionTimer.reset();
                  this.delay.reroll();
               } else if (++this.waitTicks > 40) {
                  this.notifyThrottled("The water never cleared the web.");
                  this.abortEscape();
               }
               break;
            case BACK:
               if (!this.actionTimer.hasElapsedRandom(this.delay)) {
                  return;
               }

               if (this.swapBack.getValue() && this.previousSlot != -1 && !Prestige.silentRotationManager.hasActedThisTick()) {
                  InventoryUtil.selectSlot(this.previousSlot);
                  this.previousSlot = -1;
               }

               this.resetState();
         }

         if (this.mode.getValue().equalsIgnoreCase("Legit")) {
            this.tickLegit();
         }
      }
   }

   private void detectWeb() {
      class_2338 playerPos = mc.field_1724.method_24515();
      class_2338 foundWeb = null;
      if (this.isCobweb(playerPos.method_10074())) {
         foundWeb = playerPos.method_10074();
      } else if (this.isCobweb(playerPos)) {
         foundWeb = playerPos;
      } else if (this.isCobweb(playerPos.method_10084())) {
         foundWeb = playerPos.method_10084();
      }

      if (foundWeb == null && this.partialWebs.getValue()) {
         class_238 playerBox = mc.field_1724.method_5829();

         for (int dy = 0; dy <= 1 && foundWeb == null; dy++) {
            for (int dx = -1; dx <= 1 && foundWeb == null; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (dx != 0 || dz != 0) {
                     class_2338 candidate = playerPos.method_10069(dx, dy, dz);
                     if (this.isCobweb(candidate)
                        && playerBox.field_1320 > candidate.method_10263()
                        && playerBox.field_1323 < candidate.method_10263() + 1
                        && playerBox.field_1324 > candidate.method_10260()
                        && playerBox.field_1321 < candidate.method_10260() + 1
                        && playerBox.field_1325 > candidate.method_10264()
                        && playerBox.field_1322 < candidate.method_10264() + 1) {
                        foundWeb = candidate;
                        break;
                     }
                  }
               }
            }
         }
      }

      if (foundWeb != null) {
         this.webPos = foundWeb;
         this.topWebPos = foundWeb;

         while (this.isCobweb(this.topWebPos.method_10084())) {
            this.topWebPos = this.topWebPos.method_10084();
         }

         if (this.swap.getValue().equals("Normal") && InventoryUtil.findHotbarSlot(class_1802.field_8705) == null) {
            this.notifyThrottled("No water bucket in hotbar.");
         } else if (mc.field_1687.method_8316(this.topWebPos.method_10084()).method_15771()) {
            this.state = ScoopState.WAIT;
            this.waitTicks = 0;
         } else if (!mc.field_1687.method_8320(this.topWebPos.method_10084()).method_45474()) {
            this.notifyThrottled("No room above the web for water.");
         } else {
            this.state = ScoopState.PLACE;
            this.waitTicks = 0;
            this.scoopAttempts = 0;
            this.actionTimer.reset();
            this.delay.reroll();
         }
      }
   }

   private boolean isCobweb(class_2338 pos) {
      return pos != null && mc.field_1687.method_8320(pos).method_26204() == class_2246.field_10343;
   }

   private boolean isWebCleared() {
      for (class_2338 pos = this.webPos; !this.isCobweb(pos); pos = pos.method_10084()) {
         if (pos.equals(this.topWebPos)) {
            return true;
         }
      }

      return false;
   }

   private class_243 getAimPoint(class_2338 pos) {
      float yawRadians = (float)Math.toRadians(mc.field_1724.method_36454());
      return pos.method_46558().method_1031(-Math.sin(yawRadians) * 0.25, 0.0, Math.cos(yawRadians) * 0.25);
   }

   private void tickLegit() {
      switch (this.state) {
         case PLACE:
            if (!this.actionTimer.hasElapsedRandom(this.delay)) {
               return;
            }

            if (!this.isCobweb(this.topWebPos)) {
               if (mc.field_1687.method_8316(this.topWebPos.method_10084()).method_15771()) {
                  this.state = ScoopState.WAIT;
                  this.waitTicks = 0;
                  this.actionTimer.reset();
                  this.delay.reroll();
               } else {
                  this.startSwapBack();
               }

               return;
            }

            if (!this.ensureHolding(class_1802.field_8705)) {
               return;
            }

            if (!(mc.field_1765 instanceof class_3965 blockHit) || !blockHit.method_17777().equals(this.topWebPos)) {
               return;
            }

            if (PlayerInteractions.interactItem(class_1268.field_5808)) {
               this.state = ScoopState.WAIT;
               this.waitTicks = 0;
               this.actionTimer.reset();
               this.delay.reroll();
            }
            break;
         case SCOOP:
            if (!this.actionTimer.hasElapsedRandom(this.delay)) {
               return;
            }

            if (!this.ensureHolding(class_1802.field_8550)) {
               return;
            }

            if (!mc.field_1687.method_8316(this.topWebPos.method_10084()).method_15771()) {
               this.startSwapBack();
               return;
            }

            if (this.useItemFacing(this.topWebPos.method_10084().method_46558())) {
               this.startSwapBack();
            } else if (++this.scoopAttempts > 6) {
               this.notifyThrottled("Couldn't scoop the water.");
               this.startSwapBack();
            }
      }
   }

   private boolean useItemFacing(class_243 point) {
      Rotation rotation = RotationUtil.getEntityRotationTo(mc.field_1724, point);
      float savedYaw = mc.field_1724.method_36454();
      float savedPitch = mc.field_1724.method_36455();
      mc.field_1724.method_36456(rotation.getYaw());
      mc.field_1724.method_36457(rotation.getPitch());

      boolean used;
      try {
         used = PlayerInteractions.interactItem(class_1268.field_5808);
      } finally {
         mc.field_1724.method_36456(savedYaw);
         mc.field_1724.method_36457(savedPitch);
      }

      return used;
   }

   @Override
   public Rotation provideRotation() {
      if (!this.mode.getValue().equalsIgnoreCase("Blatant")) {
         return null;
      } else if (mc.field_1724 == null || mc.field_1687 == null) {
         return null;
      } else if (mc.field_1755 != null || !mc.method_1569() || mc.field_1724.method_6115()) {
         return null;
      } else if (Prestige.silentRotationManager.hasActedThisTick()) {
         return null;
      } else {
         ScoopState currentState = this.state;
         if (currentState != ScoopState.PLACE && currentState != ScoopState.SCOOP) {
            return null;
         } else if (!this.actionTimer.hasElapsedRandom(this.delay)) {
            return null;
         } else {
            class_243 aimPoint = this.getAimPoint(currentState == ScoopState.PLACE ? this.topWebPos : this.topWebPos.method_10084());
            Rotation rotation = Prestige.silentRotationManager.getRotationTowards(aimPoint);
            if (rotation.isClamped()) {
               return rotation;
            } else {
               Prestige.silentRotationManager.setActiveRotation(rotation);
               if (currentState == ScoopState.PLACE) {
                  if (!this.ensureHolding(class_1802.field_8705)) {
                     return null;
                  }

                  if (this.useItemWithRotation(rotation)) {
                     this.state = ScoopState.WAIT;
                     this.waitTicks = 0;
                     this.actionTimer.reset();
                     this.delay.reroll();
                  }
               } else {
                  if (!this.ensureHolding(class_1802.field_8550)) {
                     return null;
                  }

                  if (!mc.field_1687.method_8316(this.topWebPos.method_10084()).method_15771()) {
                     this.startSwapBack();
                     return null;
                  }

                  if (this.useItemWithRotation(rotation)) {
                     this.startSwapBack();
                  } else if (++this.scoopAttempts > 6) {
                     this.notifyThrottled("Couldn't scoop the water.");
                     this.startSwapBack();
                  }
               }

               return rotation;
            }
         }
      }
   }

   private boolean useItemWithRotation(Rotation rotation) {
      float savedYaw = mc.field_1724.method_36454();
      float savedPitch = mc.field_1724.method_36455();
      mc.field_1724.method_36456(rotation.getYaw());
      mc.field_1724.method_36457(rotation.getPitch());

      boolean used;
      try {
         used = PlayerInteractions.interactItem(class_1268.field_5808);
      } finally {
         mc.field_1724.method_36456(savedYaw);
         mc.field_1724.method_36457(savedPitch);
      }

      return used;
   }

   private boolean ensureHolding(class_1792 item) {
      if (InventoryUtil.isHolding(item)) {
         return true;
      } else if (!this.swap.getValue().equals("Normal")) {
         return false;
      } else if (InventoryUtil.findHotbarSlot(item) == null) {
         this.abortEscape();
         return false;
      } else {
         if (this.previousSlot == -1) {
            this.previousSlot = InventoryUtil.getSelectedSlot();
         }

         InventoryUtil.switchToItem(item);
         return false;
      }
   }

   private void startSwapBack() {
      this.state = ScoopState.BACK;
      this.actionTimer.reset();
      this.delay.reroll();
   }

   private void abortEscape() {
      if (this.swapBack.getValue() && this.previousSlot != -1 && !Prestige.silentRotationManager.hasActedThisTick()) {
         InventoryUtil.selectSlot(this.previousSlot);
         this.previousSlot = -1;
      }

      this.resetState();
   }
}
