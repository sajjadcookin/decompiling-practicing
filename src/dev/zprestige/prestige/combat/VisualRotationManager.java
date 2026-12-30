package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PlayerRenderStateEvent;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.type.EventPhase;
import net.minecraft.class_3532;

public class VisualRotationManager implements MinecraftAccess {
   private boolean initialized = false;
   private float renderYaw;
   private float renderPitch;
   private float prevRenderYaw;
   private float prevRenderPitch;
   private boolean applied = false;
   private float savedYaw;
   private float savedPitch;
   private float savedBodyYaw;
   private float savedHeadYaw;
   private float savedLastYaw;
   private float savedLastPitch;
   private float savedLastBodyYaw;
   private float savedLastHeadYaw;

   public VisualRotationManager() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 == null) {
         this.initialized = false;
      } else if (!this.initialized) {
         this.renderYaw = mc.field_1724.method_36454();
         this.renderPitch = mc.field_1724.method_36455();
         this.prevRenderYaw = this.renderYaw;
         this.prevRenderPitch = this.renderPitch;
         this.initialized = true;
      } else {
         Rotation targetRotation = Prestige.silentRotationManager.getServerRotation();
         if (targetRotation == null) {
            this.renderYaw = mc.field_1724.method_36454();
            this.renderPitch = mc.field_1724.method_36455();
            this.prevRenderYaw = this.renderYaw;
            this.prevRenderPitch = this.renderPitch;
         } else {
            this.prevRenderYaw = this.renderYaw;
            this.prevRenderPitch = this.renderPitch;
            float yawDelta = class_3532.method_15393(targetRotation.getYaw() - this.renderYaw);
            float pitchDelta = targetRotation.getPitch() - this.renderPitch;
            this.renderYaw = class_3532.method_15393(this.renderYaw + yawDelta * 0.4F);
            this.renderPitch = class_3532.method_15363(this.renderPitch + pitchDelta * 0.4F, -90.0F, 90.0F);
         }
      }
   }

   @Subscribe
   public void onPlayerRenderState(PlayerRenderStateEvent event) {
      if (event.entity == mc.field_1724 && this.initialized) {
         if (event.getPhase() == EventPhase.PRE) {
            if (this.applied) {
               return;
            }

            if (Prestige.silentRotationManager.getServerRotation() == null) {
               return;
            }

            float yawDiff = Math.abs(class_3532.method_15393(this.renderYaw - mc.field_1724.method_36454()));
            float pitchDiff = Math.abs(this.renderPitch - mc.field_1724.method_36455());
            if (yawDiff < 0.5F && pitchDiff < 0.5F) {
               return;
            }

            this.savedYaw = mc.field_1724.method_36454();
            this.savedPitch = mc.field_1724.method_36455();
            this.savedBodyYaw = mc.field_1724.field_6283;
            this.savedHeadYaw = mc.field_1724.field_6241;
            this.savedLastYaw = mc.field_1724.field_5982;
            this.savedLastPitch = mc.field_1724.field_6004;
            this.savedLastBodyYaw = mc.field_1724.field_6220;
            this.savedLastHeadYaw = mc.field_1724.field_6259;
            mc.field_1724.method_36456(this.renderYaw);
            mc.field_1724.method_36457(this.renderPitch);
            mc.field_1724.field_6283 = this.renderYaw;
            mc.field_1724.field_6241 = this.renderYaw;
            mc.field_1724.field_5982 = this.prevRenderYaw;
            mc.field_1724.field_6004 = this.prevRenderPitch;
            mc.field_1724.field_6220 = this.prevRenderYaw;
            mc.field_1724.field_6259 = this.prevRenderYaw;
            this.applied = true;
         } else if (event.getPhase() == EventPhase.POST && this.applied) {
            mc.field_1724.method_36456(this.savedYaw);
            mc.field_1724.method_36457(this.savedPitch);
            mc.field_1724.field_6283 = this.savedBodyYaw;
            mc.field_1724.field_6241 = this.savedHeadYaw;
            mc.field_1724.field_5982 = this.savedLastYaw;
            mc.field_1724.field_6004 = this.savedLastPitch;
            mc.field_1724.field_6220 = this.savedLastBodyYaw;
            mc.field_1724.field_6259 = this.savedLastHeadYaw;
            this.applied = false;
         }
      }
   }

   public boolean isRotationApplied() {
      return this.applied;
   }
}
