package dev.zprestige.prestige.event;

import net.minecraft.class_2596;

public class PacketSendEvent extends Event {
   private final class_2596 packet;

   public PacketSendEvent(class_2596 sentPacket) {
      this.packet = sentPacket;
   }

   public class_2596 getPacket() {
      return this.packet;
   }
}
