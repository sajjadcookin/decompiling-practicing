package dev.zprestige.prestige.event;

import java.util.function.Predicate;
import net.minecraft.entity.Entity;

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
      return entity -> !((Entity)entity).isSpectator() && ((Entity)entity).canHit();
   }
}
