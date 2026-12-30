package dev.zprestige.prestige.module.mace;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.AutoAttackEvent;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_6880;

public class BreachSwap extends Module {
   private FloatSetting chance;
   private int previousSlot = -1;
   private int swapBackTicks = 0;
   private static final long LAST_HOTBAR_SLOT = 5554404204296011784L;

   public BreachSwap() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Mace);
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.swapBackTicks == 0) {
         if (this.previousSlot != -1) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.previousSlot = -1;
         }
      } else {
         this.swapBackTicks--;
      }
   }

   @Subscribe
   public void onAutoAttack(AutoAttackEvent event) {
      if (RandomUtil.RANDOM.nextFloat() * 100.0F > this.chance.getValue()) {
         this.swapBackTicks = 1;
      }

      if (this.swapBackTicks <= 0 && !(mc.field_1724.field_6017 > 1.5) && this.previousSlot == -1 && InventoryUtil.isSword(mc.field_1724.method_6047())) {
         this.previousSlot = InventoryUtil.getSelectedSlot();
         int maceSlot = this.findBestBreachMaceSlot();
         if (maceSlot != -1) {
            InventoryUtil.selectSlot(maceSlot);
            this.swapBackTicks = 1;
         }
      }
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (RandomUtil.RANDOM.nextFloat() * 100.0F > this.chance.getValue()) {
         this.swapBackTicks = 1;
      }

      if (this.swapBackTicks <= 0 && !(mc.field_1724.field_6017 > 1.5) && this.previousSlot == -1 && InventoryUtil.isSword(mc.field_1724.method_6047())) {
         this.previousSlot = InventoryUtil.getSelectedSlot();
         int maceSlot = this.findBestBreachMaceSlot();
         if (maceSlot != -1) {
            InventoryUtil.selectSlot(maceSlot);
            this.swapBackTicks = 1;
         }
      }
   }

   public int findBestBreachMaceSlot() {
      ArrayList maceSlots = new ArrayList();

      for (int slot = 0; slot <= 8; slot++) {
         if (InventoryUtil.isMace(mc.field_1724.method_31548().method_5438(slot))) {
            maceSlots.add(slot);
         }
      }

      int bestLevel = -1;
      int bestSlot = -1;

      for (int maceSlot : maceSlots) {
         int level = this.getBreachLevel(maceSlot);
         if (level > bestLevel) {
            bestLevel = level;
            bestSlot = maceSlot;
         }
      }

      return bestSlot;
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
