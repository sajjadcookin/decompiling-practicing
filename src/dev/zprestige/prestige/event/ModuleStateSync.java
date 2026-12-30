package dev.zprestige.prestige.event;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Native;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.render.RenderEvents;

public class ModuleStateSync {
   private boolean hudDrawn = false;

   public ModuleStateSync() {
      Prestige.eventBus.register(this);
      RenderEvents.HUD_RENDER.register((renderer, context) -> {
         try {
            this.hudDrawn = Prestige.hudEditorScreen.renderHud(renderer, context);
         } catch (Throwable var4) {
            this.hudDrawn = false;
            Prestige.logRenderError(var4);
         }
      });
   }

   @Subscribe
   public void onPreTick(PreTickEvent event) {
      Native.onClientTick();

      for (Module module : Prestige.moduleManager.getModules()) {
         boolean enabled = module.isEnabled();

         try {
            if (enabled && !module.getLastEnabled()) {
               module.applyState();
            }

            if (!enabled && module.getLastEnabled()) {
               module.applyState();
            }
         } catch (Throwable var6) {
            var6.printStackTrace();
         }

         module.setLastEnabled(enabled);
      }
   }

   @Subscribe
   public void onRenderStatusEffects(RenderStatusEffectsEvent event) {
      if (this.hudDrawn) {
         event.cancel();
      }
   }
}
