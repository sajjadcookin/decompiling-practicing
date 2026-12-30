package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.EnumSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public class ShortWindCharge extends Module implements RotationProvider {
   private EnumSetting mode;
   private RangeSetting minDelay;
   private BoolSetting switchBack;
   private BoolSetting autoJump;
   private FloatSetting pitch1;
   private FloatSetting smoothing;
   private StopWatch stageTimer = new StopWatch();
   private float originalPitch = 0.0F;
   private int stage = 0;
   private int previousSlot = 0;
   private boolean throwPending;

   public ShortWindCharge() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1755 == null && mc.method_1569()) {
         if (this.throwPending) {
            if (mc.field_1724.method_24828() && this.autoJump.getValue()) {
               JumpKeyPresser.pressJump();
            }

            PlayerInteractions.interactItem(class_1268.field_5808);
            this.throwPending = false;
         }

         if (!this.mode.getValue().equals("Silent")) {
            return null;
         } else if (this.previousSlot != -1) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.previousSlot = -1;
            this.toggle();
            return null;
         } else {
            float throwPitch = this.pitch1.getValue() - 1.0F + RandomUtil.RANDOM.nextFloat() * 2.0F;
            int windChargeSlot = this.findWindChargeSlot();
            if (windChargeSlot == -1) {
               return null;
            } else {
               this.previousSlot = InventoryUtil.getSelectedSlot();
               if (mc.field_1724.method_24828() && this.autoJump.getValue()) {
                  JumpKeyPresser.pressJump();
               }

               InventoryUtil.runWithSlot(windChargeSlot, () -> {
                  float previousPitch = mc.field_1724.method_36455();
                  mc.field_1724.method_36457(throwPitch);
                  PlayerInteractions.interactItem(class_1268.field_5808);
                  mc.field_1724.method_36457(previousPitch);
               }, false);
               return new Rotation(mc.field_1724.method_36454(), throwPitch);
            }
         }
      } else {
         return null;
      }
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1755 == null && mc.method_1569() && this.mode.getValue().equals("Legit") && this.stageTimer.hasElapsed(this.minDelay.getValue())) {
         switch (this.stage) {
            case 0:
               if (isWindCharge(mc.field_1724.method_6047())) {
                  this.advanceStage();
                  return;
               }

               int windChargeSlot = this.findWindChargeSlot();
               if (windChargeSlot == -1) {
                  this.toggle();
                  return;
               }

               this.previousSlot = InventoryUtil.getSelectedSlot();
               InventoryUtil.selectSlot(windChargeSlot);
               this.advanceStage();
               break;
            case 1:
               if (RotationUtil.smoothRotate(
                  new Rotation(0.0F, this.pitch1.getValue() - 1.0F + RandomUtil.RANDOM.nextFloat() * 2.0F), this.smoothing.getValue() / 2.0F, 0.0F, 0.5F
               )) {
                  this.throwPending = true;
                  this.advanceStage();
               }
               break;
            case 2:
               if (this.throwPending) {
                  return;
               }

               if (RotationUtil.smoothRotatePitch(new Rotation(0.0F, this.originalPitch), this.smoothing.getValue() / 2.0F, 0.0F, 0.5F)) {
                  if (!this.switchBack.getValue()) {
                     this.toggle();
                  } else {
                     this.advanceStage();
                  }
               }
               break;
            case 3:
               if (this.switchBack.getValue()) {
                  InventoryUtil.selectSlot(this.previousSlot);
                  this.toggle();
               }
         }
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
      this.stageTimer.reset();
      this.originalPitch = mc.field_1724.method_36455();
      this.stage = 0;
      this.stageTimer.reset();
      this.minDelay.reroll();
   }

   private void advanceStage() {
      this.stageTimer.reset();
      this.minDelay.reroll();
      this.stage++;
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private int findWindChargeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909().equals(class_1802.field_49098)) {
            return slot;
         }
      }

      return -1;
   }

   public static boolean isWindCharge(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49098);
   }
}
