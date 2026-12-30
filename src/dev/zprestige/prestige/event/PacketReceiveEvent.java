package dev.zprestige.prestige.event;

import net.minecraft.class_2596;

public class PacketReceiveEvent extends Event {
   private final class_2596 packet;

   public PacketReceiveEvent(class_2596 receivedPacket) {
      this.packet = receivedPacket;
   }

   public class_2596 getPacket() {
      return this.packet;
   }
}
