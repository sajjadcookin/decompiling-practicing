package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public class GhostPlace extends Module {
   private BoolSetting cobwebOnly;
   private BoolSetting useOffhand;
   private long lastPlaceTime;
   private static final long NEVER_PLACED = -1L;

   public GhostPlace() {
      Bootstrap.pre(this);
      this.lastPlaceTime = -1L;
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1755 == null
         && mc.method_1569()
         && !mc.field_1724.method_6115()
         && !Prestige.silentRotationManager.hasActedThisTick()
         && mc.field_1690.field_1904.method_1434()) {
         class_1268 hand = this.getPlaceHand();
         if (hand != null && isEnemyHit(mc.field_1765)) {
            class_3965 blockHit = this.raycastBlockBehind();
            if (blockHit != null && blockHit.method_17783() == class_240.field_1332) {
               PlayerInteractions.interactBlock(blockHit, hand);
               this.lastPlaceTime = mc.field_1687.method_75260();
            }
         }
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (mc.field_1724 != null && mc.field_1687 != null && isEnemyHit(mc.field_1765) && this.getPlaceHand() != null) {
         if (this.lastPlaceTime == mc.field_1687.method_75260()) {
            event.cancel();
         } else if (mc.field_1690.field_1904.method_1434()) {
            class_3965 blockHit = this.raycastBlockBehind();
            if (blockHit != null && blockHit.method_17783() == class_240.field_1332) {
               event.cancel();
            }
         }
      }
   }

   private class_1268 getPlaceHand() {
      if (this.isPlaceable(mc.field_1724.method_6047())) {
         return class_1268.field_5808;
      } else {
         return this.useOffhand.getValue() && this.isPlaceable(mc.field_1724.method_6079()) ? class_1268.field_5810 : null;
      }
   }

   private boolean isPlaceable(class_1799 stack) {
      return this.cobwebOnly.getValue() ? stack.method_7909() == class_1802.field_8786 : stack.method_7909() instanceof class_1747;
   }

   private static boolean isEnemyHit(class_239 hitResult) {
      if (hitResult instanceof class_3966 entityHit && entityHit.method_17782() instanceof class_1309 livingEntity) {
         return Prestige.friendManager.isFriend(livingEntity.method_5477().getString()) ? false : Prestige.botFilter.isValidTarget(livingEntity);
      } else {
         return false;
      }
   }

   private class_3965 raycastBlockBehind() {
      class_243 eyePos = mc.field_1724.method_33571();
      Rotation serverRotation = Prestige.silentRotationManager.getServerRotation();
      class_243 endPos = eyePos.method_1019(
         (serverRotation != null ? mc.field_1724.method_5631(serverRotation.getPitch(), serverRotation.getYaw()) : mc.field_1724.method_5828(1.0F))
            .method_1021(PlayerInteractions.getReachDistance())
      );
      return mc.field_1687.method_17742(new class_3959(eyePos, endPos, class_3960.field_17559, class_242.field_1348, mc.field_1724));
   }
}
