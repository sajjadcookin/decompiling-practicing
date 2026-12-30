package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.network.PacketSender;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_2720;
import net.minecraft.class_2856;
import net.minecraft.class_2856.class_2857;

public class AntiResourcePack extends Module {
   public AntiResourcePack() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2720 packet) {
         event.cancel();
         PacketSender.sendPacket(new class_2856(packet.comp_2158(), class_2857.field_13016));
         PacketSender.sendPacket(new class_2856(packet.comp_2158(), class_2857.field_13017));
      }
   }
}
