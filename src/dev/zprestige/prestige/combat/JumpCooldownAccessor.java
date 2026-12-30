package dev.zprestige.prestige.combat;

import dev.zprestige.prestige.reflect.FieldAccessor;
import net.minecraft.class_1309;

public class JumpCooldownAccessor {
   private final class_1309 entity;
   private static final String JUMPING_COOLDOWN_FIELD = "jumpingCooldown";

   public JumpCooldownAccessor(class_1309 livingEntity) {
      this.entity = livingEntity;
   }

   public void setJumpingCooldown(int ticks) {
      FieldAccessor.bindMapped(this.entity, "jumpingCooldown", class_1309.class, int.class).set(ticks);
   }
}
