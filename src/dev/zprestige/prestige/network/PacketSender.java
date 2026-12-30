package dev.zprestige.prestige.network;

import dev.zprestige.prestige.render.MinecraftAccess;
import net.minecraft.class_2596;

public class PacketSender implements MinecraftAccess {
   public static void sendPacket(class_2596 packet) {
      if (mc.method_1562() != null) {
         mc.method_1562().method_52787(packet);
      }
   }
}
