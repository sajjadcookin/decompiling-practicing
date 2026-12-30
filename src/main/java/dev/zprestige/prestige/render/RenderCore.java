package dev.zprestige.prestige.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.zprestige.prestige.data.CameraMatrices;
import java.lang.ref.Cleaner;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenderCore {
   private static final Logger LOGGER = LoggerFactory.getLogger(RenderCore.class);
   public static final Cleaner CLEANER = Cleaner.create();
   public static final BufferSource BUFFER_SOURCE = new BufferSource();
   private static final List TASK_QUEUE = new ArrayList();
   public static CameraMatrices worldContext = null;
   private static Thread renderThread;
   private static long frameCount = -9223372036854775807L;

   public static int getMainFramebufferId() {
      return ((GlTexture)Objects.requireNonNull(MinecraftClient.getInstance().getFramebuffer().getColorAttachment()))
         .getOrCreateFramebuffer(((GlBackend)RenderSystem.getDevice()).getBufferManager(), MinecraftClient.getInstance().getFramebuffer().getDepthAttachment());
   }

   public static int getMainColorTextureId() {
      return ((GlTexture)Objects.requireNonNull(MinecraftClient.getInstance().getFramebuffer().getColorAttachment())).getGlId();
   }

   public static float getScaleFactor() {
      return MinecraftClient.getInstance().getWindow().getScaleFactor();
   }

   public static int getFramebufferHeight() {
      return MinecraftClient.getInstance().getWindow().getFramebufferHeight();
   }

   public static Vector3d toCameraRelative(CameraMatrices context, double x, double y, double z) {
      return toCameraRelative(context, x, y, z, new Vector3d());
   }

   public static Vector3d toCameraRelative(CameraMatrices context, double x, double y, double z, Vector3d dest) {
      Vec3d cameraPos = context.camera().getCameraPos();
      return dest.set(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
   }

   public static void queueTask(Runnable task) {
      synchronized (TASK_QUEUE) {
         TASK_QUEUE.add(task);
      }
   }

   public static List drainTasks() {
      synchronized (TASK_QUEUE) {
         if (TASK_QUEUE.isEmpty()) {
            return List.of();
         } else {
            ArrayList drained = new ArrayList(TASK_QUEUE);
            TASK_QUEUE.clear();
            return drained;
         }
      }
   }

   public static void runTasks(List tasks) {
      for (Runnable task : tasks) {
         try {
            task.run();
         } catch (Throwable var4) {
            LOGGER.error("Render thread task failed", var4);
         }
      }
   }

   public static void renderWorld(CameraMatrices context) {
      Render2D.currentContext = context;
      Render2D.currentBuffers = BUFFER_SOURCE;
      worldContext = context;

      try {
         RenderEvents.WORLD_RENDER.invoker().onRender(BUFFER_SOURCE, context);
         BUFFER_SOURCE.flush(context);
      } catch (Throwable var2) {
         LOGGER.error("World render failed", var2);
      }
   }

   public static void renderHud(CameraMatrices context) {
      nextFrame();
      if (MinecraftAccess.mc.world != null && MinecraftAccess.mc.player != null) {
         Render2D.currentContext = context;
         Render2D.currentBuffers = BUFFER_SOURCE;

         try {
            RenderEvents.HUD_RENDER.invoker().onRender(BUFFER_SOURCE, context);
            BUFFER_SOURCE.flush(context);
            RenderEvents.AFTER_HUD_RENDER.invoker().onRender(BUFFER_SOURCE, context);
            BUFFER_SOURCE.flush(context);
         } catch (Throwable var2) {
            LOGGER.error("HUD render failed", var2);
         }
      }
   }

   public static void runOnRenderThread(Runnable task) {
      if (Thread.currentThread() == renderThread) {
         task.run();
      } else {
         queueTask(task);
      }
   }

   public static Object callOnRenderThread(Supplier supplier) {
      if (renderThread != null && Thread.currentThread() != renderThread) {
         CompletableFuture future = new CompletableFuture();
         queueTask(() -> {
            try {
               future.complete(supplier.get());
            } catch (Throwable var3x) {
               future.completeExceptionally(var3x);
            }
         });

         try {
            return future.get(30L, TimeUnit.SECONDS);
         } catch (InterruptedException var4) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("interrupted waiting on render thread", var4);
         } catch (TimeoutException var5) {
            throw new RuntimeException("timed out waiting for render thread to execute supplier", var5);
         } catch (ExecutionException var6) {
            Object cause = var6.getCause() == null ? var6 : var6.getCause();
            if (cause instanceof RuntimeException) {
               throw (RuntimeException)cause;
            } else {
               throw new RuntimeException((Throwable)cause);
            }
         }
      } else {
         return supplier.get();
      }
   }

   public static void setRenderThread(Thread thread) {
      renderThread = thread;
   }

   public static Thread getRenderThread() {
      return renderThread;
   }

   public static long getFrameCount() {
      return frameCount;
   }

   public static void nextFrame() {
      frameCount++;
   }
}
