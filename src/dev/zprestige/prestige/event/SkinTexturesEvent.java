package dev.zprestige.prestige.event;

import net.minecraft.class_8685;

public class SkinTexturesEvent extends Event {
   private class_8685 skinTextures;
   private final String playerName;

   public SkinTexturesEvent(class_8685 textures, String name) {
      this.skinTextures = textures;
      this.playerName = name;
   }

   public class_8685 getSkinTextures() {
      return this.skinTextures;
   }

   public void setSkinTextures(class_8685 newTextures) {
      this.skinTextures = newTextures;
   }

   public String getPlayerName() {
      return this.playerName;
   }
}
