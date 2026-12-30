package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.CameraRotationEvent;
import dev.zprestige.prestige.event.MouseUpdateEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_5498;

public class FreeLook extends Module {
   private BoolSetting thirdPerson;
   private float cameraYaw = 0.0F;
   private float cameraPitch = 0.0F;
   private class_5498 previousPerspective = null;

   public FreeLook() {
      Bootstrap.pre(this);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Subscribe
   public void onMouseUpdate(MouseUpdateEvent event) {
      this.cameraYaw = (float)(this.cameraYaw + event.getDeltaX() * 0.1F);
      this.cameraPitch = (float)(this.cameraPitch + event.getDeltaY() * 0.1F);
      this.cameraPitch = Math.max(-90.0F, Math.min(90.0F, this.cameraPitch));
      event.cancel();
   }

   @Subscribe
   public void onCameraRotation(CameraRotationEvent event) {
      event.setYaw(this.cameraYaw);
      event.setPitch(this.cameraPitch);
      event.cancel();
   }

   @Override
   public void onEnable() {
      this.cameraYaw = mc.field_1724.method_36454();
      this.cameraPitch = mc.field_1724.method_36455();
      this.previousPerspective = mc.field_1690.method_31044();
      if (this.thirdPerson.getValue()) {
         mc.field_1690.method_31043(class_5498.field_26665);
      }
   }

   @Override
   public void onDisable() {
      if (this.previousPerspective != null) {
         mc.field_1690.method_31043(this.previousPerspective);
         this.previousPerspective = null;
      }
   }
}
