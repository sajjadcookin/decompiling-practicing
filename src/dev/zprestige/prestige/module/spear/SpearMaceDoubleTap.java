package dev.zprestige.prestige.module.spear;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_2663;
import net.minecraft.class_3966;
import net.minecraft.class_6880;

public class SpearMaceDoubleTap extends Module {
   private FloatSetting triggerFallDistance;
   private StopWatch maceSwapTimer = new StopWatch();
   private boolean pendingMaceHit = false;
   private static final long LAST_HOTBAR_SLOT = 5793104364755222536L;

   public SpearMaceDoubleTap() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Spear, Gamemode.Mace);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.pendingMaceHit && !this.maceSwapTimer.hasElapsed(1000.0F)) {
         if (!(mc.field_1765 instanceof class_3966)) {
            return;
         }

         PlayerInteractions.attackEntity(((class_3966)mc.field_1765).method_17782());
      }

      this.pendingMaceHit = false;
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof class_2663 && ((class_2663)event.getPacket()).method_11470() == 2) {
         mc.execute(() -> {
            if (mc.field_1724 != null && mc.field_1687 != null) {
               int maceSlot = this.findBestMaceSlot();
               if (maceSlot != -1 && mc.field_1724.field_6017 > this.triggerFallDistance.getValue().floatValue()) {
                  mc.field_1724.method_6075();
                  InventoryUtil.selectSlot(maceSlot);
                  this.maceSwapTimer.reset();
                  this.pendingMaceHit = true;
               }
            }
         });
      }
   }

   public int findBestMaceSlot() {
      ArrayList maceSlots = new ArrayList();

      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isMace(mc.field_1724.method_31548().method_5438(slot))) {
            maceSlots.add(slot);
         }
      }

      int bestLevel = -1;
      int bestSlot = -1;

      for (int maceSlot : maceSlots) {
         int enchantLevel;
         if (mc.field_1724.field_6017 <= 7.0) {
            enchantLevel = this.getBreachLevel(maceSlot);
         } else {
            enchantLevel = this.getDensityLevel(maceSlot);
         }

         if (enchantLevel > bestLevel) {
            bestLevel = enchantLevel;
            bestSlot = maceSlot;
         }
      }

      return bestSlot;
   }

   public int getDensityLevel(int slot) {
      class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
      if (stack != null) {
         float level = class_1890.method_8225(
            (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_50157.method_58273()).get())
               .method_10223(class_1893.field_50157.method_29177())
               .get(),
            stack
         );
         return (int)level;
      } else {
         return 0;
      }
   }

   public int getBreachLevel(int slot) {
      class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
      if (stack != null) {
         float level = class_1890.method_8225(
            (class_6880)((class_2378)mc.field_1687.method_30349().method_46759(class_1893.field_50158.method_58273()).get())
               .method_10223(class_1893.field_50158.method_29177())
               .get(),
            stack
         );
         return (int)level;
      } else {
         return 0;
      }
   }
}
