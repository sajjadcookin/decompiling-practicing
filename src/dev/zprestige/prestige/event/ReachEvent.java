package dev.zprestige.prestige.event;

import java.util.function.Predicate;
import net.minecraft.class_1297;

public class ReachEvent extends Event {
   private float extraReach;

   public ReachEvent(float initialExtra) {
      this.extraReach = initialExtra;
   }

   public float getExtraReach() {
      return this.extraReach;
   }

   public void setExtraReach(float value) {
      this.extraReach = value;
   }

   public static Predicate getHittableFilter() {
      return entity -> !((class_1297)entity).method_7325() && ((class_1297)entity).method_5863();
   }
}
