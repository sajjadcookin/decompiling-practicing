package dev.zprestige.prestige.util;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.event.HandleBlockBreakingEvent;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.MouseAccessor;
import java.util.HashMap;
import org.lwjgl.glfw.GLFW;

public class SimulatedClickManager implements MinecraftAccess {
   private final HashMap heldButtons = new HashMap();
   private boolean suppressAttack;
   private boolean suppressUse;
   public static int attackButton = 0;
   public static int useButton = 1;
   private static final long MOUSE_BUTTON_LIMIT = -954273915637596152L;

   public SimulatedClickManager() {
      Prestige.eventBus.register(this);
   }

   public boolean isSimulated(int button) {
      return this.heldButtons.containsKey(button);
   }

   private void releaseButton(int button) {
      if (this.isSimulated(button)) {
         new MouseAccessor(mc.field_1729).invokeMouseButton(mc.method_22683().method_4490(), button, 0, 0);
         this.heldButtons.remove(button);
      }

      if (button == attackButton) {
         this.suppressAttack = false;
      }

      if (button == useButton) {
         this.suppressUse = false;
      }
   }

   private void tickButton(int button) {
      if (this.isSimulated(button)) {
         int remainingTicks = (Integer)this.heldButtons.get(button);
         if (remainingTicks > 0) {
            this.heldButtons.replace(button, remainingTicks - 1);
         } else {
            this.releaseButton(button);
         }
      }
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (!mc.method_1569()) {
         this.releaseButton(attackButton);
         this.releaseButton(useButton);
         this.suppressAttack = false;
         this.suppressUse = false;
      } else {
         this.tickButton(attackButton);
         this.tickButton(useButton);
      }
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.suppressUse) {
         if (!this.isKeyUp(new KeyBindingAccessor(mc.field_1690.field_1904).getBoundKey().method_1444())) {
            this.suppressUse = false;
            return;
         }

         event.cancel();
         if (!this.isSimulated(useButton)) {
            this.suppressUse = false;
         }
      }
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (this.suppressAttack) {
         if (!this.isKeyUp(new KeyBindingAccessor(mc.field_1690.field_1886).getBoundKey().method_1444())) {
            this.suppressAttack = false;
            return;
         }

         event.cancel();
         if (!this.isSimulated(attackButton)) {
            this.suppressAttack = false;
         }
      }
   }

   @Subscribe
   public void onHandleBlockBreaking(HandleBlockBreakingEvent event) {
      if (this.suppressAttack) {
         if (!this.isKeyUp(new KeyBindingAccessor(mc.field_1690.field_1886).getBoundKey().method_1444())) {
            this.suppressAttack = false;
            return;
         }

         event.cancel();
         if (!this.isSimulated(attackButton)) {
            this.suppressAttack = false;
         }
      }
   }

   private boolean isKeyUp(int keyCode) {
      if (keyCode < 0) {
         return true;
      } else {
         return keyCode <= 8
            ? GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), keyCode) != 1
            : GLFW.glfwGetKey(mc.method_22683().method_4490(), keyCode) != 1;
      }
   }
}
