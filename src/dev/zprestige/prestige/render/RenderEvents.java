package dev.zprestige.prestige.render;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface RenderEvents {
   Logger LOGGER = LoggerFactory.getLogger(RenderEvents.class);
   RenderEvents.RenderEvent HUD_RENDER = new RenderEvents.RenderEvent();
   RenderEvents.RenderEvent WORLD_RENDER = new RenderEvents.RenderEvent();
   RenderEvents.RenderEvent AFTER_HUD_RENDER = new RenderEvents.RenderEvent();

   public static final class RenderEvent {
      private final CopyOnWriteArrayList<RenderCallback> listeners = new CopyOnWriteArrayList<>();
      private final RenderCallback invoker = (buffers, context) -> {
         for (RenderCallback listener : this.listeners) {
            try {
               listener.onRender(buffers, context);
            } catch (Throwable var6) {
               RenderEvents.LOGGER.error("Render listener failed", var6);
            }
         }
      };

      public void register(RenderCallback listener) {
         this.listeners.add(Objects.requireNonNull(listener));
      }

      public RenderCallback invoker() {
         return this.invoker;
      }
   }
}
