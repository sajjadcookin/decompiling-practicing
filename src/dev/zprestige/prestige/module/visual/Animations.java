package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.HandSwingDurationEvent;
import dev.zprestige.prestige.event.Render3DEvent;
import dev.zprestige.prestige.event.SwingArmEvent;
import dev.zprestige.prestige.inventory.HeldItemRendererAccessor;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1306;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

public class Animations extends Module {
   private IntSetting mode;
   private BoolSetting slow;
   private static final long SLOW_SWING_DURATION = 5714003492503289866L;

   public Animations() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onRender3D(Render3DEvent event) {
      if (mc.field_1724 != null) {
         HeldItemRendererAccessor heldItemRenderer = new HeldItemRendererAccessor(mc.method_1561().method_43336());
         if (heldItemRenderer.getMainHandEquipProgress() <= 1.0F) {
            heldItemRenderer.setMainHandEquipProgress(1.0F);
            heldItemRenderer.setMainHandStack(mc.field_1724.method_6047());
         }

         if (heldItemRenderer.getOffHandEquipProgress() <= 1.0F) {
            heldItemRenderer.setOffHandEquipProgress(1.0F);
            heldItemRenderer.setOffHandStack(mc.field_1724.method_6079());
         }
      }
   }

   @Subscribe
   public void onHandSwingDuration(HandSwingDurationEvent event) {
      if (this.slow.getValue()) {
         event.duration = 10;
         event.cancel();
      }
   }

   @Subscribe
   public void onSwingArm(SwingArmEvent event) {
      class_4587 matrices = event.getMatrices();
      class_1306 arm = event.getArm();
      float swingProgress = event.getSwingProgress();
      int side = arm == class_1306.field_6183 ? 1 : -1;
      switch (this.mode.getValue()) {
         case 1:
            this.applyEquipOffset(matrices, arm, 0.0F);
            float swingSin = class_3532.method_15374(swingProgress * swingProgress * (float) Math.PI);
            matrices.method_22907(class_7833.field_40716.rotationDegrees(side * (45.0F + swingSin * -20.0F)));
            float swingRootSin = class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI);
            matrices.method_22907(class_7833.field_40718.rotationDegrees(side * swingRootSin * -10.0F));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(swingRootSin * -80.0F));
            matrices.method_22907(class_7833.field_40716.rotationDegrees(side * -45.0F));
            break;
         case 2:
            this.applyEquipOffset(matrices, arm, 0.0F);
            matrices.method_22907(class_7833.field_40716.rotationDegrees(side * 45.0F));
            float mildSwingRootSin = class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI);
            matrices.method_22907(class_7833.field_40718.rotationDegrees(side * mildSwingRootSin * -10.0F));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(mildSwingRootSin * -40.0F));
            matrices.method_22907(class_7833.field_40716.rotationDegrees(side * -45.0F));
            break;
         case 3:
            this.applyEquipOffset(matrices, arm, 0.0F);
            if (arm == class_1306.field_6183 && InventoryUtil.isSword(mc.field_1724.method_6047())) {
               matrices.method_46416(0.0F, 0.1F, -0.2F);
               matrices.method_22907(class_7833.field_40716.rotationDegrees(side * 65.0F));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(side * -100.0F));
               matrices.method_22907(class_7833.field_40718.rotationDegrees(side * 20.0F));
               matrices.method_22907(class_7833.field_40716.rotationDegrees(side * -220.0F));
               float blockSwingRootSin = class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI);
               matrices.method_22907(class_7833.field_40718.rotationDegrees(side * blockSwingRootSin * -40.0F));
               matrices.method_22907(class_7833.field_40716.rotationDegrees(side * -45.0F));
            } else {
               float fallbackSwingSin = class_3532.method_15374(swingProgress * swingProgress * (float) Math.PI);
               matrices.method_22907(class_7833.field_40716.rotationDegrees(side * (45.0F + fallbackSwingSin * -20.0F)));
               float fallbackSwingRootSin = class_3532.method_15374(class_3532.method_15355(swingProgress) * (float) Math.PI);
               matrices.method_22907(class_7833.field_40718.rotationDegrees(side * fallbackSwingRootSin * -20.0F));
               matrices.method_22907(class_7833.field_40714.rotationDegrees(fallbackSwingRootSin * -80.0F));
               matrices.method_22907(class_7833.field_40716.rotationDegrees(side * -45.0F));
            }
      }

      event.cancel();
   }

   private void applyEquipOffset(class_4587 matrices, class_1306 arm, float equipProgress) {
      matrices.method_46416((arm == class_1306.field_6183 ? 1 : -1) * 0.56F, -0.52F + equipProgress * -0.6F, -0.72F);
   }
}
