package dev.zprestige.prestige.network;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.render.MinecraftAccess;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.class_1657;
import net.minecraft.class_2663;

public class TotemPopManager implements MinecraftAccess {
   private final Object2IntMap popCounts = new Object2IntOpenHashMap();
   private final HashSet presentPlayers = new HashSet();
   private static final long TOTEM_POP_STATUS = 5903295852427870243L;

   public TotemPopManager() {
      Prestige.eventBus.register(this);
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2663 statusPacket && statusPacket.method_11470() == 35) {
         mc.execute(() -> {
            if (mc.field_1687 != null && statusPacket.method_11469(mc.field_1687) instanceof class_1657 player) {
               int pops = this.popCounts.getOrDefault(player.method_5667(), 0);
               this.popCounts.put(player.method_5667(), ++pops);
            }
         });
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (mc.field_1687 == null) {
         this.popCounts.clear();
      } else if (!this.popCounts.isEmpty()) {
         this.presentPlayers.clear();

         for (class_1657 player : mc.field_1687.method_18456()) {
            UUID uuid = player.method_5667();
            this.presentPlayers.add(uuid);
            if (player.field_6213 > 0 || player.method_6032() <= 0.0F || player.method_29504()) {
               this.popCounts.removeInt(uuid);
            }
         }

         if (!this.popCounts.isEmpty()) {
            this.popCounts.keySet().retainAll(this.presentPlayers);
         }
      }
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.popCounts.clear();
   }

   public int getPopCount(class_1657 player) {
      return this.popCounts.getOrDefault(player.method_5667(), 0);
   }
}
