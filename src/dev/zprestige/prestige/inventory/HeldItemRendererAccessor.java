package dev.zprestige.prestige.inventory;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_1799;
import net.minecraft.class_759;

public class HeldItemRendererAccessor {
   private final class_759 renderer;

   public HeldItemRendererAccessor(class_759 heldItemRenderer) {
      this.renderer = heldItemRenderer;
   }

   public void setMainHandEquipProgress(float progress) {
      FieldAccessor.bindMapped(this.renderer, "equipProgressMainHand", class_759.class, float.class).set(progress);
   }

   public void setOffHandEquipProgress(float progress) {
      FieldAccessor.bindMapped(this.renderer, "equipProgressOffHand", class_759.class, float.class).set(progress);
   }

   public float getMainHandEquipProgress() {
      return (Float)FieldAccessor.bindMapped(this.renderer, "equipProgressMainHand", class_759.class, float.class).get();
   }

   public float getOffHandEquipProgress() {
      return (Float)FieldAccessor.bindMapped(this.renderer, "equipProgressOffHand", class_759.class, float.class).get();
   }

   public void setMainHandStack(class_1799 stack) {
      FieldAccessor.bindMapped(this.renderer, "mainHand", class_759.class, class_1799.class).set(stack);
   }

   public void setOffHandStack(class_1799 stack) {
      FieldAccessor.bindMapped(this.renderer, "offHand", class_759.class, class_1799.class).set(stack);
   }
}
