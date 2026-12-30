package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.engine.EngineState;
import dev.zprestige.prestige.inject.NativeBridge;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.ui.mc.Overlay;
import java.util.ArrayList;
import java.util.List;

public class SelfDestruct extends Module {
   public SelfDestruct() {
      Bootstrap.pre(this);
   }

   @Override
   public void onEnable() {
      if (!Prestige.selfDestructed) {
         Prestige.selfDestructed = true;
         System.out.println("[Prestige] Self Destruct started");
         Overlay.shutdown();
         List<Module> modules = new ArrayList<>(Prestige.moduleManager.getModules());

         for (Module module : modules) {
            if (module != this) {
               try {
                  if (module.isEnabled()) {
                     module.toggle();
                  }
               } catch (Throwable var5) {
                  var5.printStackTrace();
               }
            }
         }

         EngineState.ready = false;
         mc.method_63588(() -> this.dispose(modules));
      }
   }

   private void dispose(List<Module> modules) {
      Prestige.eventBus.unregister(this);
      Prestige.eventBus.unregister(Prestige.moduleManager);

      for (Module module : modules) {
         try {
            module.dispose();
            module.getKeybind().setValue(-1);
         } catch (Throwable var5) {
            var5.printStackTrace();
         }
      }

      Prestige.moduleManager.setModules(new ArrayList());
      if (dev.zprestige.prestige.inject.Bootstrap.isInjected()) {
         unhook();
      } else {
         System.out.println("[Prestige] Self Destruct finished");
      }
   }

   private static void unhook() {
      try {
         if (dev.zprestige.prestige.inject.Bootstrap.uninstall() == 0) {
            NativeBridge.release();
            System.out.println("[Prestige] Self Destruct finished");
         } else {
            System.out.println("[Prestige] Self Destruct left hooks installed. Restart the game to clear them.");
         }
      } catch (UnsatisfiedLinkError var1) {
      } catch (Throwable var2) {
         var2.printStackTrace();
      }
   }

   @Override
   protected boolean requiresWorldOnEnable() {
      return false;
   }

   @Override
   public boolean isPersistent() {
      return false;
   }
}
