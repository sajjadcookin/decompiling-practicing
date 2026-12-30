package dev.zprestige.prestige.module.spear;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.network.PacketSender;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Set;
import net.minecraft.class_12125;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2846;
import net.minecraft.class_3489;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9304;
import net.minecraft.class_9334;
import net.minecraft.class_2846.class_2847;

public class InstantLunge extends Module {
   private BoolSetting swapBack;
   private RangeSetting swapBackDelay;
   private int previousSlot = -1;
   private StopWatch swapBackTimer = new StopWatch();

   public InstantLunge() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Spear);
   }

   @Override
   public boolean isPersistent() {
      return false;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      int lungeSpearSlot = this.findLungeSpearSlot();
      if (this.previousSlot != -1) {
         if (this.swapBackTimer.hasElapsedRandom(this.swapBackDelay)) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.previousSlot = -1;
            this.toggle();
         }
      } else if (lungeSpearSlot != -1 && !mc.field_1724.method_6115() && mc.field_1724.method_7344().method_7586() >= 6) {
         if (InventoryUtil.getSelectedSlot() == lungeSpearSlot) {
            PacketSender.sendPacket(new class_2846(class_2847.field_63165, class_2338.field_10980, class_2350.field_11033));
            this.toggle();
         } else {
            this.previousSlot = InventoryUtil.getSelectedSlot();
            InventoryUtil.selectSlot(lungeSpearSlot);
            class_12125 piercingWeapon = (class_12125)mc.field_1724.method_6047().method_58694(class_9334.field_63631);
            if (piercingWeapon != null && !mc.field_1761.method_2928()) {
               mc.field_1761.method_75407(piercingWeapon);
               mc.field_1724.method_6104(class_1268.field_5808);
            }

            if (!this.swapBack.getValue()) {
               this.previousSlot = -1;
               this.toggle();
            } else {
               this.swapBackTimer.reset();
               this.swapBackDelay.reroll();
            }
         }
      }
   }

   private int findLungeSpearSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_31573(class_3489.field_63257) && getEnchantmentLevel(stack, class_1893.field_63420) > 0) {
            return slot;
         }
      }

      return -1;
   }

   public static int getEnchantmentLevel(class_1799 stack, class_5321 enchantmentKey) {
      if (stack.method_7960()) {
         return 0;
      } else {
         Object2IntArrayMap enchantmentLevels = new Object2IntArrayMap();
         collectEnchantments(stack, enchantmentLevels);
         return findEnchantmentLevel(enchantmentLevels, enchantmentKey);
      }
   }

   public static int findEnchantmentLevel(Object2IntMap enchantmentLevels, class_5321 enchantmentKey) {
      for (Entry entry : Object2IntMaps.fastIterable(enchantmentLevels)) {
         if (((class_6880)entry.getKey()).method_40225(enchantmentKey)) {
            return entry.getIntValue();
         }
      }

      return 0;
   }

   public static void collectEnchantments(class_1799 stack, Object2IntMap enchantmentLevels) {
      enchantmentLevels.clear();
      if (!stack.method_7960()) {
         for (Entry entry : stack.method_7909() == class_1802.field_8598
            ? ((class_9304)stack.method_58695(class_9334.field_49643, class_9304.field_49385)).method_57539()
            : stack.method_58657().method_57539()) {
            enchantmentLevels.put((class_6880)entry.getKey(), entry.getIntValue());
         }
      }
   }
}
