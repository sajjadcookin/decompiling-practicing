package dev.zprestige.prestige.world;

import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1665;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class SimulatedBowArrow extends class_1665 {
   public boolean hitEntity = false;
   public boolean inFlight = false;

   public SimulatedBowArrow(class_1299 arrowType, class_1309 shooter, class_1937 simulationWorld, class_1799 arrowStack) {
      super(arrowType, shooter, simulationWorld, arrowStack, arrowStack);
   }

   public void method_5773() {
      class_243 motion = this.method_18798();
      if (this.field_6004 == 0.0F && this.field_5982 == 0.0F) {
         this.method_36456((float)(class_3532.method_15349(motion.field_1352, motion.field_1350) * 180.0 / (float) Math.PI));
         this.method_36457((float)(class_3532.method_15349(motion.field_1351, motion.method_37267()) * 180.0 / (float) Math.PI));
         this.field_5982 = this.method_36454();
         this.field_6004 = this.method_36455();
      }

      class_2338 currentBlockPos = this.method_24515();
      class_1937 currentWorld = this.method_73183();
      class_2680 currentState = currentWorld.method_8320(currentBlockPos);
      if (!currentState.method_26215()) {
         class_265 collisionShape = currentState.method_26220(currentWorld, currentBlockPos);
         if (!collisionShape.method_1110()) {
            for (class_238 shapeBox : collisionShape.method_1090()) {
               if (shapeBox.method_996(currentBlockPos).method_1006(PositionUtil.getEntityPos(this))) {
                  this.method_24830(true);
                  break;
               }
            }
         }
      }

      if (this.field_7574 > 0) {
         this.field_7574--;
      }

      if (this.method_5721() || currentState.method_27852(class_2246.field_27879)) {
         this.method_5646();
      }

      if (this.method_24828()) {
         this.inFlight = false;
      } else {
         this.field_7576 = 0;
         class_243 startPos = PositionUtil.getEntityPos(this);
         class_243 endPos = startPos.method_1019(motion);
         class_3965 blockHit = currentWorld.method_17742(new class_3959(startPos, endPos, class_3960.field_17558, class_242.field_1348, this));
         if (blockHit.method_17783() != class_240.field_1333) {
            endPos = blockHit.method_17784();
         }

         class_3966 entityHit = this.method_7434(startPos, endPos);
         if (entityHit != null) {
            this.method_7488(entityHit);
            this.field_64356 = true;
         }
      }

      motion = this.method_18798();
      double motionX = motion.field_1352;
      double motionY = motion.field_1351;
      double motionZ = motion.field_1350;
      double nextX = this.method_23317() + motionX;
      double nextY = this.method_23318() + motionY;
      double nextZ = this.method_23321() + motionZ;
      double horizontalMotion = motion.method_37267();
      this.method_36456((float)(class_3532.method_15349(motionX, motionZ) * 180.0 / (float) Math.PI));
      this.method_36457((float)(class_3532.method_15349(motionY, horizontalMotion) * 180.0 / (float) Math.PI));
      this.method_36457(method_26960(this.field_6004, this.method_36455()));
      this.method_36456(method_26960(this.field_5982, this.method_36454()));
      float drag = 0.99F;
      if (this.method_5799()) {
         drag = this.method_7436();
      }

      this.method_18799(motion.method_1021(drag));
      if (!this.method_5740()) {
         class_243 currentMotion = this.method_18798();
         this.method_18800(currentMotion.field_1352, currentMotion.field_1351 - 0.05F, currentMotion.field_1350);
      }

      this.method_5814(nextX, nextY, nextZ);
      this.method_61409();
   }

   public void method_7485(double x, double y, double z, float power, float uncertainty) {
      class_243 launchVelocity = new class_243(x, y, z).method_1029().method_1021(power);
      this.method_18799(launchVelocity);
      this.method_36456((float)(class_3532.method_15349(launchVelocity.field_1352, launchVelocity.field_1350) * 180.0 / (float) Math.PI));
      this.method_36457((float)(class_3532.method_15349(launchVelocity.field_1351, launchVelocity.method_37267()) * 180.0 / (float) Math.PI));
      this.field_5982 = this.method_36454();
      this.field_6004 = this.method_36455();
   }

   public void method_7454(class_3966 entityHitResult) {
      this.inFlight = false;
      this.hitEntity = true;
   }

   public void method_24920(class_3965 blockHitResult) {
      this.inFlight = false;
   }

   public class_1799 method_7445() {
      return null;
   }

   public class_1799 method_57314() {
      return null;
   }
}
