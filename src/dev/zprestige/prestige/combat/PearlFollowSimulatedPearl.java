package dev.zprestige.prestige.combat;

import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1665;
import net.minecraft.class_1675;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

public final class PearlFollowSimulatedPearl extends class_1665 {
   public boolean landed;

   public PearlFollowSimulatedPearl(class_1937 worldIn, class_1309 shooter, class_1799 pearlStack) {
      super(class_1299.field_6122, shooter, worldIn, pearlStack, pearlStack);
   }

   public void method_5773() {
      class_239 hitResult = class_1675.method_49997(this, candidate -> this.method_26958(candidate));
      if (hitResult.method_17783() != class_240.field_1333) {
         this.method_7488(hitResult);
      } else {
         this.method_61409();
         if (!this.landed) {
            class_243 motion = this.method_18798();
            double nextX = this.method_23317() + motion.field_1352;
            double nextY = this.method_23318() + motion.field_1351;
            double nextZ = this.method_23321() + motion.field_1350;
            this.method_26962();
            this.method_18799(motion.method_1021(this.method_5799() ? 0.8F : 0.99F));
            if (!this.method_5740()) {
               class_243 currentMotion = this.method_18798();
               this.method_18800(currentMotion.field_1352, currentMotion.field_1351 - 0.03, currentMotion.field_1350);
            }

            this.method_5814(nextX, nextY, nextZ);
         }
      }
   }

   public void method_24920(class_3965 blockHitResult) {
      this.landed = true;
      this.method_33574(blockHitResult.method_17784());
   }

   public void method_7454(class_3966 entityHitResult) {
      this.landed = true;
      this.method_33574(entityHitResult.method_17784());
   }

   public class_1799 method_7445() {
      return null;
   }

   public class_1799 method_57314() {
      return null;
   }

   public void method_7485(double x, double y, double z, float power, float uncertainty) {
      class_243 scaledMotion = new class_243(x, y, z).method_1029().method_1021(power);
      this.method_18799(scaledMotion);
      this.method_36456((float)(class_3532.method_15349(scaledMotion.field_1352, scaledMotion.field_1350) * 180.0 / (float) Math.PI));
      this.method_36457((float)(class_3532.method_15349(scaledMotion.field_1351, scaledMotion.method_37267()) * 180.0 / (float) Math.PI));
      this.field_5982 = this.method_36454();
      this.field_6004 = this.method_36455();
   }
}
