package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.IntSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.AntiBotQueryEvent;
import dev.zprestige.prestige.event.BotCheckEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.GameJoinEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1934;
import net.minecraft.class_2777;
import net.minecraft.class_640;

public class AntiBot extends Module {
   private MultiSetting mode;
   private IntSetting validationThreshold;
   private IntSetting tabListGrace;
   private IntSetting pingGrace;
   private static final UUID NIL_UUID = new UUID(0L, 0L);
   private Map positionPacketCounts = new IdentityHashMap();

   public AntiBot() {
      Bootstrap.pre(this);
      this.pingGrace.visibleWhen(ignored -> this.mode.isSelected("Ping"));
      this.tabListGrace.visibleWhen(ignored -> this.mode.isSelected("TabList"));
      this.validationThreshold.visibleWhen(ignored -> this.mode.isSelected("Packet"));
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.mode.isSelected("Packet") && event.getPacket() instanceof class_2777) {
         int entityId = ((class_2777)event.getPacket()).comp_3237();
         mc.execute(() -> {
            if (mc.field_1687 != null) {
               class_1297 entity = mc.field_1687.method_8469(entityId);
               if (entity != null) {
                  if (entity instanceof class_1657 player && !Prestige.botFilter.getValidatedPlayers().contains(entity)) {
                     int threshold = this.validationThreshold.getValue();
                     int packetCount = this.positionPacketCounts.getOrDefault(player, 0) + 1;
                     if (packetCount >= threshold) {
                        Prestige.botFilter.markValidated(player);
                        this.positionPacketCounts.remove(player);
                     } else {
                        this.positionPacketCounts.put(player, packetCount);
                     }
                  }
               }
            }
         });
      }
   }

   @Override
   public void onDisable() {
      this.positionPacketCounts.clear();
   }

   @Subscribe
   public void onGameJoin(GameJoinEvent event) {
      this.positionPacketCounts.clear();
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (!this.positionPacketCounts.isEmpty()) {
         this.positionPacketCounts.keySet().removeIf(player -> !((class_1657)player).method_5805());
      }
   }

   @Subscribe
   public void onAntiBotQuery(AntiBotQueryEvent event) {
      event.cancel();
   }

   @Subscribe
   public void onBotCheck(BotCheckEvent event) {
      class_1657 player = event.getPlayer();
      UUID uuid = player.method_5667();
      if (!this.mode.isSelected("UUID") || !uuid.equals(NIL_UUID) && uuid.version() == 4) {
         class_640 listEntry = mc.method_1562() != null ? mc.method_1562().method_2871(uuid) : null;
         if (this.mode.isSelected("TabList") && player.field_6012 * 50L >= this.tabListGrace.getValue().intValue() && listEntry == null) {
            event.cancel();
         } else if (this.mode.isSelected("Ping") && listEntry != null) {
            class_1934 gameMode = listEntry.method_2958();
            if ((gameMode == class_1934.field_9215 || gameMode == class_1934.field_9216)
               && listEntry.method_2959() == 0
               && player.field_6012 * 50L >= this.pingGrace.getValue().intValue()) {
               event.cancel();
            }
         }
      } else {
         event.cancel();
      }
   }
}
