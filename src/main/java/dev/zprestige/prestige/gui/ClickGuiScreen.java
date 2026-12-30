package dev.zprestige.prestige.gui;

import dev.zprestige.prestige.Native;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

public class ClickGuiScreen extends BaseScreen implements MinecraftAccess {
   private boolean nativeGuiShown = false;
   private boolean guiClosed = false;

   public void resetClosedState() {
      this.guiClosed = false;
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      if (this.nativeGuiShown && !Native.isMenuOpen()) {
         this.close();
      } else if (!this.nativeGuiShown && !this.guiClosed) {
         if (!Native.isMenuOpen()) {
            Native.toggleMenu();
         }

         this.nativeGuiShown = true;
      }
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      this.close();
      return super.mouseClicked(click, doubled);
   }

   public boolean shouldPause() {
      return false;
   }

   public void blur() {
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      super.renderBackground(context, mouseX, mouseY, deltaTicks);
   }

   public void close() {
      this.guiClosed = true;
      this.nativeGuiShown = false;
      if (Native.isMenuOpen()) {
         Native.toggleMenu();
      }

      super.close();
   }
}
