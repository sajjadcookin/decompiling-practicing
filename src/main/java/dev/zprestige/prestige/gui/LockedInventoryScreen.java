package dev.zprestige.prestige.gui;

import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public class LockedInventoryScreen extends InventoryScreen {
   public LockedInventoryScreen(PlayerEntity player) {
      super(player);
   }

   public boolean handleHotbarKeyPressed(KeyInput input) {
      return false;
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      return false;
   }
}
