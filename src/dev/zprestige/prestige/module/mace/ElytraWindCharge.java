package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.PositionUtil;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2848;
import net.minecraft.class_3675;
import net.minecraft.class_2848.class_2849;

public class ElytraWindCharge extends Module implements RotationProvider {
   private boolean equippingElytra;
   private int slotToRestore = 0;
   private StopWatch glideTimer = new StopWatch();
   private StopWatch windChargeTimer = new StopWatch();
   private static final long LAST_HOTBAR_SLOT = -1612205855334203384L;

   public ElytraWindCharge() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (!this.equippingElytra && (InventoryUtil.isHolding(class_1802.field_22028) || InventoryUtil.isHolding(class_1802.field_8058))) {
         this.toggle();
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1755 == null && mc.method_1569()) {
         this.equippingElytra = false;
         if (this.slotToRestore != -1) {
            InventoryUtil.selectSlot(this.slotToRestore);
            this.slotToRestore = -1;
            return null;
         } else if (mc.field_1724.method_6118(class_1304.field_6174).method_7909() != class_1802.field_8833) {
            if (InventoryUtil.isHolding(class_1802.field_8833)) {
               this.equippingElytra = true;
               PlayerInteractions.interactItem(class_1268.field_5808);
            } else {
               Integer elytraSlot = InventoryUtil.findHotbarSlot(class_1802.field_8833);
               if (elytraSlot != null) {
                  InventoryUtil.selectSlot(elytraSlot);
               }
            }

            return null;
         } else if (mc.field_1724.method_24828()) {
            mc.field_1690.field_1903.method_23481(true);
            return null;
         } else {
            mc.field_1690.field_1903.method_23481(false);
            if (!PositionUtil.isPlayerGliding()) {
               if (!mc.field_1724.method_24828() && this.glideTimer.hasElapsed(400.0F)) {
                  PlayerInteractions.startGliding();
                  mc.field_1724.field_3944.method_52787(new class_2848(mc.field_1724, class_2849.field_12982));
                  mc.field_1690.field_1903.method_23481(true);
                  this.glideTimer.reset();
               }

               return null;
            } else if (!this.windChargeTimer.hasElapsed(400.0F)) {
               return null;
            } else {
               class_243 velocity = mc.field_1724.method_18798();
               double yawRadians = Math.toRadians(mc.field_1724.method_36454());
               class_243 forward = new class_243(-Math.sin(yawRadians), 0.0, Math.cos(yawRadians)).method_1029();
               float forwardSpeed = (float)(velocity.field_1352 * forward.field_1352 + velocity.field_1350 * forward.field_1350);
               float minTriggerHeight = 0.4F;
               float maxTriggerHeight = 1.2F;
               float triggerHeight = maxTriggerHeight - (maxTriggerHeight - minTriggerHeight) * Math.max(0.0F, Math.min(1.0F, forwardSpeed));
               if (PositionUtil.getHeightAboveGround(mc.field_1724) > triggerHeight) {
                  return null;
               } else {
                  float throwPitch = 87.0F + RandomUtil.RANDOM.nextFloat() * 3.0F;
                  int windChargeSlot = this.findWindChargeSlot();
                  if (windChargeSlot == -1) {
                     return null;
                  } else {
                     this.slotToRestore = InventoryUtil.getSelectedSlot();
                     InventoryUtil.runWithSlot(windChargeSlot, () -> {
                        float previousPitch = mc.field_1724.method_36455();
                        mc.field_1724.method_36457(throwPitch);
                        PlayerInteractions.interactItem(class_1268.field_5808);
                        mc.field_1724.method_36457(previousPitch);
                     }, false);
                     this.windChargeTimer.reset();
                     return new Rotation(mc.field_1724.method_36454(), throwPitch);
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
      if (!class_3675.method_15987(mc.method_22683(), mc.field_1690.field_1903.method_1429().method_1444())) {
         mc.field_1690.field_1903.method_23481(false);
      }
   }

   private int findWindChargeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909().equals(class_1802.field_49098)) {
            return slot;
         }
      }

      return -1;
   }
}
