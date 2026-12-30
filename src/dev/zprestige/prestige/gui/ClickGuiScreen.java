package dev.zprestige.prestige.gui;

import dev.zprestige.prestige.Native;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_11909;
import net.minecraft.class_332;

public class ClickGuiScreen extends BaseScreen implements MinecraftAccess {
   private boolean nativeGuiShown = false;
   private boolean guiClosed = false;

   public void resetClosedState() {
      this.guiClosed = false;
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      if (this.nativeGuiShown && !Native.isMenuOpen()) {
         this.method_25419();
      } else if (!this.nativeGuiShown && !this.guiClosed) {
         if (!Native.isMenuOpen()) {
            Native.toggleMenu();
         }

         this.nativeGuiShown = true;
      }
   }

   public boolean method_25402(class_11909 click, boolean doubled) {
      this.method_25419();
      return super.method_25402(click, doubled);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_48267() {
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float deltaTicks) {
      super.method_25420(context, mouseX, mouseY, deltaTicks);
   }

   public void method_25419() {
      this.guiClosed = true;
      this.nativeGuiShown = false;
      if (Native.isMenuOpen()) {
         Native.toggleMenu();
      }

      super.method_25419();
   }
}
