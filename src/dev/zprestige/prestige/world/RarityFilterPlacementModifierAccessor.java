package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_6799;

public class RarityFilterPlacementModifierAccessor {
   private final class_6799 modifier;
   private static final String CHANCE_FIELD = "chance";

   public RarityFilterPlacementModifierAccessor(class_6799 rarityModifier) {
      this.modifier = rarityModifier;
   }

   public int getChance() {
      return (Integer)FieldAccessor.bindMapped(this.modifier, "chance", class_6799.class, int.class).get();
   }
}
