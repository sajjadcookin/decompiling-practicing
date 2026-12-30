package dev.zprestige.prestige.network;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_2824;
import net.minecraft.class_2868;
import net.minecraft.class_2885;
import net.minecraft.class_2886;

public class SilentSlotManager implements MinecraftAccess {
   private int spoofedSlot = -1;
   private boolean sendingOwnPacket;

   public SilentSlotManager() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.spoofedSlot != -1) {
         this.restoreSlot();
      }
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (this.spoofedSlot != -1) {
         if (event.getPacket() instanceof class_2868 && !this.sendingOwnPacket) {
            event.cancel();
            return;
         }

         if (event.getPacket() instanceof class_2886
            || event.getPacket() instanceof class_2885
            || event.getPacket() instanceof class_2824 && mc.field_1724 != null && InventoryUtil.isSword(mc.field_1724.method_6047())) {
            this.restoreSlot();
         }
      }
   }

   public void spoofSlot(int slot) {
      this.spoofedSlot = slot;
      this.sendingOwnPacket = true;

      try {
         PacketSender.sendPacket(new class_2868(slot));
      } finally {
         this.sendingOwnPacket = false;
      }
   }

   public void restoreSlot() {
      if (this.spoofedSlot != -1) {
         this.sendingOwnPacket = true;

         try {
            PacketSender.sendPacket(new class_2868(InventoryUtil.getSelectedSlot()));
         } finally {
            this.sendingOwnPacket = false;
            this.spoofedSlot = -1;
         }
      }
   }

   public int getSpoofedSlot() {
      return this.spoofedSlot;
   }
}
