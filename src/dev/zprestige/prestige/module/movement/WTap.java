package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import org.lwjgl.glfw.GLFW;

public class WTap extends Module {
   private FloatSetting chance;
   private RangeSetting holdLength;
   private RangeSetting reaction;
   private StopWatch reactionTimer = new StopWatch();
   private StopWatch releaseTimer = new StopWatch();
   private boolean tapPending = false;
   private boolean forwardReleased = false;
   private static final long W_KEY_CODE = 5341673954434089047L;

   public WTap() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Sword, Gamemode.UHC);
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      if (!this.tapPending && !this.forwardReleased) {
         class_1297 target = event.getTarget();
         if (target != null
            && mc.field_1724 != null
            && target instanceof class_1657
            && mc.field_1690.field_1894.method_1434()
            && mc.field_1724.method_5624()
            && RandomUtil.RANDOM.nextFloat() * 100.0F <= this.chance.getValue()) {
            this.reaction.reroll();
            this.reactionTimer.reset();
            this.tapPending = true;
         }
      }
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (GLFW.glfwGetKey(mc.method_22683().method_4490(), 87) != 1) {
         this.forwardReleased = false;
         this.tapPending = false;
      } else {
         if (this.tapPending && this.reactionTimer.hasElapsed(this.reaction.getValue())) {
            mc.field_1690.field_1894.method_23481(false);
            this.releaseTimer.reset();
            this.holdLength.reroll();
            this.forwardReleased = true;
            this.tapPending = false;
         }

         if (this.forwardReleased && this.releaseTimer.hasElapsed(this.holdLength.getValue())) {
            if (mc.field_1755 == null) {
               mc.field_1690.field_1894.method_23481(true);
            }

            this.forwardReleased = false;
         }
      }
   }

   @Override
   public void onDisable() {
      this.tapPending = false;
      this.forwardReleased = false;
   }

   public boolean isTapPending() {
      return this.tapPending;
   }

   public boolean isForwardReleased() {
      return this.forwardReleased;
   }
}
