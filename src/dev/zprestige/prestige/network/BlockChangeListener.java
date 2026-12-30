package dev.zprestige.prestige.network;

import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.math.BlockChangeTracker;
import dev.zprestige.prestige.render.MinecraftAccess;
import java.util.Map.Entry;
import net.minecraft.class_1747;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2664;
import net.minecraft.class_2885;
import net.minecraft.class_3965;

public final class BlockChangeListener implements MinecraftAccess {
   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      long now = System.currentTimeMillis();
      if (mc.method_18854()) {
         handleReceive(event, now);
      } else {
         mc.execute(() -> handleReceive(event, now));
      }
   }

   private static void handleReceive(PacketReceiveEvent event, long now) {
      if (event.getPacket() instanceof class_2626 blockUpdate) {
         if (blockUpdate.method_11308() != null
            && (blockUpdate.method_11308().method_26215() || blockUpdate.method_11308().method_26204() == class_2246.field_10036)) {
            BlockChangeTracker.markCleared(blockUpdate.method_11309(), now);
         }
      } else if (event.getPacket() instanceof class_2637 deltaUpdate) {
         deltaUpdate.method_30621((pos, state) -> {
            if (state.method_26215() || state.method_26204() == class_2246.field_10036) {
               BlockChangeTracker.markCleared(pos, now);
            }
         });
      } else if (event.getPacket() instanceof class_2664 explosion) {
         class_243 center = explosion.comp_2883();
         BlockChangeTracker.EXPLOSIONS.put(class_2338.method_49637(center.field_1352, center.field_1351, center.field_1350), now);
      }

      pruneOldEntries(now);
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof class_2885 interactPacket
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1724.method_5998(interactPacket.method_12546()).method_7909() instanceof class_1747) {
         class_3965 hitResult = interactPacket.method_12543();
         class_2338 clickedPos = hitResult.method_17777();
         if (mc.field_1687.method_8320(clickedPos).method_26204() != class_2246.field_23152) {
            long now = System.currentTimeMillis();
            BlockChangeTracker.PLACED_BLOCKS.put(clickedPos.method_10093(hitResult.method_17780()).method_10062(), now);
            if (mc.field_1687.method_8320(clickedPos).method_45474()) {
               BlockChangeTracker.PLACED_BLOCKS.put(clickedPos.method_10062(), now);
            }

            pruneOldEntries(now);
         }
      }
   }

   private static void pruneOldEntries(long now) {
      if (BlockChangeTracker.CLEARED_BLOCKS.size() > 256) {
         BlockChangeTracker.CLEARED_BLOCKS.entrySet().removeIf(clearedEntry -> now - (Long)((Entry)clearedEntry).getValue() > 2000L);
      }

      if (BlockChangeTracker.EXPLOSIONS.size() > 64) {
         BlockChangeTracker.EXPLOSIONS.entrySet().removeIf(explosionEntry -> now - (Long)((Entry)explosionEntry).getValue() > 2000L);
      }

      if (BlockChangeTracker.PLACED_BLOCKS.size() > 256) {
         BlockChangeTracker.PLACED_BLOCKS.entrySet().removeIf(placedEntry -> now - (Long)((Entry)placedEntry).getValue() > 2000L);
      }
   }
}
