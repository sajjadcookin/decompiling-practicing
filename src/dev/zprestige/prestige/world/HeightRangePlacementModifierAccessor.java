package dev.zprestige.prestige.world;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_6122;
import net.minecraft.class_6795;

public class HeightRangePlacementModifierAccessor {
   private final class_6795 modifier;
   private static final String HEIGHT_FIELD = "height";

   public HeightRangePlacementModifierAccessor(class_6795 heightModifier) {
      this.modifier = heightModifier;
   }

   public class_6122 getHeight() {
      return (class_6122)FieldAccessor.bindMapped(this.modifier, "height", class_6795.class, class_6122.class).get();
   }
}
