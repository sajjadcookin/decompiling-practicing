package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_310;

public class ItemUseCooldownAccessor {
   private final class_310 client;

   public ItemUseCooldownAccessor(class_310 minecraftClient) {
      this.client = minecraftClient;
   }

   public int getItemUseCooldown() {
      return (Integer)FieldAccessor.bindMapped(this.client, "itemUseCooldown", class_310.class, int.class).get();
   }

   public void setItemUseCooldown(int ticks) {
      FieldAccessor.bindMapped(this.client, "itemUseCooldown", class_310.class, int.class).set(ticks);
   }
}
