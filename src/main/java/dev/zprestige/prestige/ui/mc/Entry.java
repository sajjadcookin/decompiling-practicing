package dev.zprestige.prestige.ui.mc;

import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.ui.Input;
import dev.zprestige.prestige.ui.bridge.Bridge;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class Entry {
   static boolean prev;
   private static int cachedVk = -1;
   private static int cachedGlfw;
   static boolean bridgeTried;

   public void initialize() {
      try {
         Skid.run();
      } catch (Throwable var2) {
         System.out.println("[prestige-ui] splash " + var2);
      }

      System.out.println("[prestige-ui] loaded (menu key opens the menu)");
   }

   static int menuGlfwKey() {
      int vk = Input.menuKey;
      if (vk != cachedVk) {
         cachedGlfw = -1;

         for (int g = 32; g <= 348 && cachedGlfw < 0; g++) {
            if (Input.toVk(g) == vk) {
               cachedGlfw = g;
            }
         }

         cachedVk = vk;
      }

      return cachedGlfw;
   }

   public void tick(MinecraftClient mc) {
      if (!Prestige.selfDestructed) {
         if (!bridgeTried) {
            bridgeTried = true;
            Bridge.bind();
         }

         try {
            long h = mc.getWindow().getHandle();
            int key = menuGlfwKey();
            boolean down = key >= 0 && GLFW.glfwGetKey(h, key) == 1;
            boolean justClosed = System.nanoTime() - Overlay.lastCloseNanos < 400000000L;
            if (down && !prev && !Overlay.visible && !justClosed) {
               Overlay.open();
            }

            prev = down;
            Overlay.tick(mc);
         } catch (Throwable var7) {
            System.out.println("[prestige-ui] tick " + var7);
         }
      }
   }
}
