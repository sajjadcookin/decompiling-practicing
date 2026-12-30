package dev.zprestige.prestige.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.data.CameraMatrices;
import dev.zprestige.prestige.event.FloatingItemTickEvent;
import dev.zprestige.prestige.event.HurtCamEvent;
import dev.zprestige.prestige.event.ReachEvent;
import dev.zprestige.prestige.render.GlStateSnapshot;
import dev.zprestige.prestige.render.Render2D;
import dev.zprestige.prestige.util.HookBridge;
import java.util.List;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.minecraft.class_10209;
import net.minecraft.class_1041;
import net.minecraft.class_11228;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1533;
import net.minecraft.class_1675;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_9779;
import org.joml.Matrix4f;

@CTransformer({class_757.class})
public class GameRendererMixin {
   @CShadow("client")
   public class_310 client;
   @CShadow("guiRenderer")
   private class_11228 guiRenderer;

   @CInject(
      method = {"render"},
      target = {@CTarget("TAIL")}
   )
   public void renderHudPassAtRenderTail(class_9779 tickCounter, boolean tick) {
      List<Runnable> delayedActions = HookBridge.drainHudRenderTasks();
      boolean renderWork = Prestige.eventBus != null && HookBridge.hasHudRenderWork();
      if (!renderWork && delayedActions.isEmpty()) {
         HookBridge.advanceFrameCounter();
         HookBridge.fireIdleFrameEvent();
      } else {
         GlStateSnapshot cap = HookBridge.captureHudGlState();
         boolean renderFailed = false;

         label98: {
            try {
               renderFailed = true;
               HookBridge.runHudRenderTasks(delayedActions);
               if (renderWork) {
                  class_1041 window = this.client.method_22683();
                  Matrix4f proj = HookBridge.getProjectionMatrix(
                     HookBridge.createProjectionMatrixAccessor(HookBridge.getGuiProjectionMatrix(HookBridge.createGuiRendererAccessor(this.guiRenderer))),
                     (float)window.method_4489() / window.method_4495(),
                     (float)window.method_4506() / window.method_4495()
                  );
                  CameraMatrices context = HookBridge.createHudRenderContext(
                     proj, HookBridge.createHudModelViewMatrix().setTranslation(0.0F, 0.0F, -10000.0F), null
                  );
                  HookBridge.renderHudPass(context);
                  renderFailed = false;
                  break label98;
               }

               HookBridge.advanceFrameCounterAfterTasks();
               HookBridge.fireIdleFrameEventAfterTasks();
               renderFailed = false;
            } finally {
               if (renderFailed) {
                  HookBridge.restoreHudGlStateOnError(cap);
               }
            }

            HookBridge.restoreHudGlStateAfterTasks(cap);
            return;
         }

         HookBridge.restoreHudGlState(cap);
      }
   }

   @CInject(
      target = {@CTarget("HEAD")},
      method = {"renderWorld"}
   )
   private void captureCameraMatricesAtRenderWorldHead(class_9779 tickCounter) {
      if (HookBridge.shouldCaptureCameraMatrices()) {
         class_4184 camera = this.client.field_1773.method_19418();
         class_4587 matrixStack = HookBridge.createCameraMatrixStack();
         RenderSystem.getModelViewStack().pushMatrix().mul(matrixStack.method_23760().method_23761());

         try {
            matrixStack.method_22907(class_7833.field_40714.rotationDegrees(camera.method_19329()));
            matrixStack.method_22907(class_7833.field_40716.rotationDegrees(camera.method_19330() + 180.0F));
            Render2D.modelViewMatrix.set(RenderSystem.getModelViewMatrix());
            Render2D.cameraRotationMatrix.set(matrixStack.method_23760().method_23761());
         } finally {
            RenderSystem.getModelViewStack().popMatrix();
         }
      }
   }

   @CInject(
      target = {@CTarget("HEAD")},
      method = {"tiltViewWhenHurt"},
      cancellable = true
   )
   private void cancelHurtCamAtTiltViewWhenHurtHead(class_4587 matrices, float tickDelta, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasHurtCamListeners(Prestige.eventBus, HurtCamEvent.class)) {
         HurtCamEvent event = HookBridge.createHurtCamEvent();
         if (HookBridge.postHurtCamEvent(event)) {
            ci.cancel();
         }
      }
   }

   @CInject(
      target = {@CTarget("HEAD")},
      method = {"tick"}
   )
   private void addExtraFloatingItemTicksAtTickHead() {
      if (Prestige.eventBus != null && HookBridge.hasFloatingItemTickListeners(Prestige.eventBus, FloatingItemTickEvent.class)) {
         FloatingItemTickEvent event = HookBridge.createFloatingItemTickEvent(0);
         HookBridge.postFloatingItemTickEvent(event);

         for (int i = 0; i < HookBridge.getExtraFloatingItemTicks(event); i++) {
            HookBridge.getOverlayRenderer(HookBridge.createGameRendererAccessor((class_757)this)).method_70937();
         }
      }
   }

   @CInject(
      method = {"updateCrosshairTarget"},
      target = {@CTarget("HEAD")},
      cancellable = true
   )
   public void applyReachAtUpdateCrosshairTargetHead(float tickDelta, InjectionCallback ci) {
      if (Prestige.eventBus != null && HookBridge.hasReachListeners(Prestige.eventBus, ReachEvent.class)) {
         class_1297 entity2 = this.client.method_1560();
         if (entity2 != null && this.client.field_1687 != null && this.client.field_1724 != null) {
            class_10209.method_64146().method_15396("pick");
            this.client.field_1692 = null;
            double reach = HookBridge.getBaseReachDistance();
            ReachEvent reachEvent = HookBridge.createReachEvent(0.0F);
            boolean call = HookBridge.postReachEvent(reachEvent);
            if (call) {
               reach += HookBridge.getExtraReach(reachEvent);
            }

            this.client.field_1765 = entity2.method_5745(reach, tickDelta, false);
            class_243 vec3d = entity2.method_5836(tickDelta);
            boolean bl = false;
            double entityReachSq = reach;
            if (this.client.field_1724.method_68878()) {
               entityReachSq = 6.0;
               reach = 6.0;
            } else {
               if (reach > 3.0 && !call) {
                  bl = true;
               }

               reach = reach;
            }

            entityReachSq *= entityReachSq;
            if (this.client.field_1765 != null) {
               entityReachSq = this.client.field_1765.method_17784().method_1025(vec3d);
            }

            class_243 vec3d2 = entity2.method_5828(1.0F);
            class_243 vec3d3 = vec3d.method_1031(vec3d2.field_1352 * reach, vec3d2.field_1351 * reach, vec3d2.field_1350 * reach);
            class_238 box = entity2.method_5829().method_18804(vec3d2.method_1021(reach)).method_1009(1.0, 1.0, 1.0);
            class_3966 entityHitResult = class_1675.method_18075(entity2, vec3d, vec3d3, box, HookBridge.getTargetableEntityPredicate(), entityReachSq);
            if (entityHitResult != null) {
               class_1297 entity22 = entityHitResult.method_17782();
               class_243 vec3d4 = entityHitResult.method_17784();
               double entityDistanceSq = vec3d.method_1025(vec3d4);
               if (bl && entityDistanceSq > 9.0) {
                  this.client.field_1765 = class_3965.method_17778(
                     vec3d4, class_2350.method_10142(vec3d2.field_1352, vec3d2.field_1351, vec3d2.field_1350), class_2338.method_49638(vec3d4)
                  );
               } else if (entityDistanceSq < entityReachSq || this.client.field_1765 == null) {
                  this.client.field_1765 = entityHitResult;
                  if (entity22 instanceof class_1309 || entity22 instanceof class_1533) {
                     this.client.field_1692 = entity22;
                  }
               }
            }

            class_10209.method_64146().method_15407();
            ci.cancel();
         }
      }
   }
}
