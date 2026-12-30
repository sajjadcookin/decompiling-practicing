package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.module.movement.WTap;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import org.lwjgl.glfw.GLFW;

public class KeepSprint extends Module {
   private RangeSetting restoreDelay;
   private boolean pendingSprintReset = false;
   private int restoreTicks = -1;

   public KeepSprint() {
      Bootstrap.pre(this);
   }

   private boolean isForwardKeyDown() {
      return GLFW.glfwGetKey(mc.method_22683().method_4490(), 87) == 1;
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (mc.field_1724 != null && event.getTarget() != null && mc.field_1724.method_5624() && this.isForwardKeyDown()) {
         this.pendingSprintReset = true;
      }
   }

   private boolean isWTapActive() {
      for (Module candidate : Prestige.moduleManager.getModules()) {
         if (candidate.getClass().equals(WTap.class)) {
            if (!candidate.isEnabled()) {
               return false;
            }

            WTap wTap = (WTap)candidate;
            return wTap.isTapPending() || wTap.isForwardReleased();
         }
      }

      return false;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.isWTapActive()) {
         this.pendingSprintReset = false;
         this.restoreTicks = -1;
      } else if (this.restoreTicks > 0) {
         this.restoreTicks--;
      } else {
         if (this.restoreTicks == 0) {
            this.restoreTicks = -1;
            if (mc.field_1724 != null && this.isForwardKeyDown()) {
               mc.field_1690.field_1894.method_23481(true);
               mc.field_1724.method_5728(true);
            }
         }

         if (this.pendingSprintReset) {
            this.pendingSprintReset = false;
            if (mc.field_1724 != null
               && !mc.field_1690.field_1832.method_1434()
               && !mc.field_1724.method_5715()
               && this.isForwardKeyDown()
               && !mc.field_1724.field_5976
               && !mc.field_1724.method_6115()
               && mc.field_1724.method_7344().method_7586() > 6) {
               mc.field_1690.field_1894.method_23481(false);
               int minTicks = Math.round(this.restoreDelay.getLow());
               int maxTicks = Math.round(this.restoreDelay.getHigh());
               int delayTicks;
               if (minTicks == maxTicks) {
                  delayTicks = minTicks;
               } else {
                  delayTicks = RandomUtil.randomInt(minTicks, maxTicks);
               }

               this.restoreTicks = delayTicks;
            }
         }
      }
   }
}
