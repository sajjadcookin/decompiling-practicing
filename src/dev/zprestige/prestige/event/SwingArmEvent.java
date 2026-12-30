package dev.zprestige.prestige.event;

import net.minecraft.class_1306;
import net.minecraft.class_4587;

public class SwingArmEvent extends Event {
   private final class_4587 matrices;
   private final class_1306 arm;
   private final float swingProgress;
   private final float equipProgress;

   public SwingArmEvent(class_4587 matrixStack, class_1306 swingingArm, float initialSwingProgress, float initialEquipProgress) {
      this.matrices = matrixStack;
      this.arm = swingingArm;
      this.swingProgress = initialSwingProgress;
      this.equipProgress = initialEquipProgress;
   }

   public class_4587 getMatrices() {
      return this.matrices;
   }

   public class_1306 getArm() {
      return this.arm;
   }

   public float getSwingProgress() {
      return this.swingProgress;
   }

   public float getEquipProgress() {
      return this.equipProgress;
   }
}
