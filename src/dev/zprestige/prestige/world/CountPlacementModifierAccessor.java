package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_6017;
import net.minecraft.class_6793;

public class CountPlacementModifierAccessor {
   private final class_6793 modifier;
   private static final String COUNT_FIELD = "count";

   public CountPlacementModifierAccessor(class_6793 countModifier) {
      this.modifier = countModifier;
   }

   public class_6017 getCount() {
      return (class_6017)FieldAccessor.bindMapped(this.modifier, "count", class_6793.class, class_6017.class).get();
   }
}
