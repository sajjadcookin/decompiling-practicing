package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.JumpKeyPresser;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2596;
import net.minecraft.class_2708;
import net.minecraft.class_8042;

public class PearlWindCharge extends Module implements RotationProvider {
   private BoolSetting autoSwap;
   private BoolSetting jump;
   private boolean pearlThrown;
   private boolean pearlLanded;
   private static final long LAST_HOTBAR_SLOT = 5771087529172271112L;

   public PearlWindCharge() {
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
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
      this.pearlThrown = false;
      this.pearlLanded = false;
   }

   @Override
   public Rotation provideRotation() {
      if (!this.pearlThrown) {
         if (this.autoSwap.getValue() && !InventoryUtil.isHolding(class_1802.field_8634)) {
            int pearlSlot = InventoryUtil.findHotbarSlot(class_1802.field_8634);
            if (pearlSlot == -1) {
               this.toggle();
               return null;
            } else {
               InventoryUtil.selectSlot(pearlSlot);
               return null;
            }
         } else {
            if (InventoryUtil.isHolding(class_1802.field_8634)) {
               PlayerInteractions.interactItem(class_1268.field_5808);
               this.pearlThrown = true;
            }

            return null;
         }
      } else {
         if (this.pearlLanded) {
            int windChargeSlot = this.findWindChargeSlot();
            if (windChargeSlot != -1) {
               float previousPitch = mc.field_1724.method_36455();
               mc.field_1724.method_36457(90.0F);
               InventoryUtil.selectSlot(windChargeSlot);
               PlayerInteractions.interactItem(class_1268.field_5808);
               if (this.jump.getValue() && mc.field_1724.method_24828()) {
                  JumpKeyPresser.pressJump();
               }

               mc.field_1724.method_36457(previousPitch);
               this.toggle();
               return new Rotation(mc.field_1724.method_36454(), 90.0F);
            }

            this.toggle();
         }

         return null;
      }
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2708) {
         this.pearlLanded = true;
      }

      if (event.getPacket() instanceof class_8042 bundle) {
         for (class_2596 bundledPacket : bundle.method_48324()) {
            if (bundledPacket instanceof class_2708) {
               this.pearlLanded = true;
               break;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      Prestige.silentRotationManager.removeRotationProvider(this);
   }

   private int findWindChargeSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (isWindCharge(mc.field_1724.method_31548().method_5438(slot))) {
            return slot;
         }
      }

      return -1;
   }

   public static boolean isWindCharge(class_1799 stack) {
      return stack.method_7909().equals(class_1802.field_49098);
   }
}
