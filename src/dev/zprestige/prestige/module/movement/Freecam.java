package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.CameraPositionEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SendMovementPacketsEvent;
import dev.zprestige.prestige.math.UiMath;
import dev.zprestige.prestige.render.KeyBindingAccessor;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.render.ShapeRenderer;
import dev.zprestige.prestige.type.EventPhase;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import net.minecraft.class_243;
import net.minecraft.class_2848;
import net.minecraft.class_3532;
import net.minecraft.class_2848.class_2849;
import org.lwjgl.glfw.GLFW;

public class Freecam extends Module {
   private FloatSetting speed;
   private BoolSetting renderPrevious;
   private class_243 cameraPos = class_243.field_1353;
   private class_243 prevCameraPos = class_243.field_1353;
   private class_243 frozenPos = class_243.field_1353;
   private float frozenYaw = 0.0F;
   private float frozenPitch = 0.0F;
   private class_243 savedVelocity = class_243.field_1353;

   public Freecam() {
      Bootstrap.pre(this);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public void onEnable() {
      if (mc.field_1724 != null) {
         this.cameraPos = mc.field_1724.method_33571();
         this.prevCameraPos = this.cameraPos;
         this.frozenPos = PositionUtil.getPlayerPos();
         this.frozenYaw = mc.field_1724.method_36454();
         this.frozenPitch = mc.field_1724.method_36455();
         this.savedVelocity = mc.field_1724.method_18798();
         mc.field_1724.method_18799(class_243.field_1353);
      }
   }

   @Override
   public void onDisable() {
      if (mc.field_1724 != null) {
         mc.field_1724.method_18799(this.savedVelocity);
      }

      this.savedVelocity = class_243.field_1353;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1724 != null && mc.field_1755 == null) {
         mc.field_1690.field_1894.method_23481(false);
         mc.field_1690.field_1881.method_23481(false);
         mc.field_1690.field_1913.method_23481(false);
         mc.field_1690.field_1849.method_23481(false);
         mc.field_1690.field_1903.method_23481(false);
         mc.field_1690.field_1832.method_23481(false);
         mc.field_1724.method_5660(false);
         float degToRad = (float) (Math.PI / 180.0);
         float pi = (float) Math.PI;
         float cosYaw = class_3532.method_15362(-mc.field_1724.method_36454() * degToRad - pi);
         class_243 forward = new class_243(-class_3532.method_15374(-mc.field_1724.method_36454() * degToRad - pi), 0.0, -cosYaw);
         class_243 up = new class_243(0.0, 1.0, 0.0);
         class_243 left = up.method_1036(forward);
         class_243 right = forward.method_1036(up);
         class_243 motion = class_243.field_1353;
         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1894).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1019(forward);
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1881).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1020(forward);
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1913).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1019(left);
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1849).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1019(right);
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1903).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1031(0.0, this.speed.getValue().floatValue(), 0.0);
         }

         if (GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1832).getBoundKey().method_1444()) == 1) {
            motion = motion.method_1031(0.0, -this.speed.getValue(), 0.0);
         }

         motion = motion.method_1029()
            .method_1021(
               this.speed.getValue()
                  * (
                     GLFW.glfwGetKey(mc.method_22683().method_4490(), new KeyBindingAccessor(mc.field_1690.field_1867).getBoundKey().method_1444()) == 1
                        ? 2.0F
                        : 1.0F
                  )
            );
         this.prevCameraPos = this.cameraPos;
         this.cameraPos = this.cameraPos.method_1019(motion);
      }
   }

   @Subscribe
   public void onSendMovementPackets(SendMovementPacketsEvent event) {
      if (event.getPhase() == EventPhase.PRE && mc.field_1724 != null) {
         mc.field_1724.method_5814(this.frozenPos.field_1352, this.frozenPos.field_1351, this.frozenPos.field_1350);
         mc.field_1724.method_18799(class_243.field_1353);
         event.setYaw(this.frozenYaw);
         event.setPitch(this.frozenPitch);
         event.cancel();
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2848 commandPacket) {
         class_2849 commandMode = commandPacket.method_12365();
         if (commandMode == class_2849.field_12981 || commandMode == class_2849.field_12985) {
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onCameraPosition(CameraPositionEvent event) {
      float tickDelta = Render2D.getTickDelta();
      event.setX(class_3532.method_16439(tickDelta, (float)this.prevCameraPos.field_1352, (float)this.cameraPos.field_1352));
      event.setY(class_3532.method_16439(tickDelta, (float)this.prevCameraPos.field_1351, (float)this.cameraPos.field_1351));
      event.setZ(class_3532.method_16439(tickDelta, (float)this.prevCameraPos.field_1350, (float)this.cameraPos.field_1350));
      event.cancel();
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (this.renderPrevious.getValue() && mc.field_1724 != null) {
         float bodyX = (float)this.frozenPos.field_1352;
         float bodyY = (float)this.frozenPos.field_1351;
         float bodyZ = (float)this.frozenPos.field_1350;
         ShapeRenderer.drawFilledBox(
            event.context,
            event.renderer,
            bodyX - 0.3F,
            bodyY,
            bodyZ - 0.3F,
            bodyX + 0.3F,
            bodyY + mc.field_1724.method_17682(),
            bodyZ + 0.3F,
            UiMath.withAlpha(UiMath.getAccentColor(), 0.1F)
         );
         ShapeRenderer.drawBoxOutline(
            event.context,
            event.renderer,
            bodyX - 0.3F,
            bodyY,
            bodyZ - 0.3F,
            bodyX + 0.3F,
            bodyY + mc.field_1724.method_17682(),
            bodyZ + 0.3F,
            UiMath.getAccentColor()
         );
      }
   }
}
