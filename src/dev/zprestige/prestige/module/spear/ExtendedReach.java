package dev.zprestige.prestige.module.spear;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.ExtendedReachAttackEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.RotationUtil;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Set;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3489;
import net.minecraft.class_3966;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9304;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;

public class ExtendedReach extends Module {
   private FloatSetting chance;
   private MultiSetting weapons;
   private BoolSetting worksWithTriggerbot;
   public static ExtendedReach instance;
   private int previousSlot = -1;
   private int ticksUntilSwapBack = 0;

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Spear);
   }

   public ExtendedReach() {
      Bootstrap.pre(this);
      instance = this;
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.ticksUntilSwapBack == 0) {
         if (this.previousSlot != -1) {
            InventoryUtil.selectSlot(this.previousSlot);
            this.previousSlot = -1;
         }
      } else {
         this.ticksUntilSwapBack--;
      }
   }

   @Subscribe
   public void onExtendedReachAttack(ExtendedReachAttackEvent event) {
      this.swapToSpear();
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      this.swapToSpear();
   }

   public void swapToSpear() {
      if (findExtendedReachTarget() != null) {
         if (RandomUtil.RANDOM.nextFloat() * 100.0F > this.chance.getValue()) {
            this.ticksUntilSwapBack = 1;
         }

         if (this.ticksUntilSwapBack <= 0 && !(mc.field_1724.field_6017 > 1.5) && this.previousSlot == -1 && this.isHoldingSelectedWeapon()) {
            this.previousSlot = InventoryUtil.getSelectedSlot();
            int spearSlot = findNonLungeSpearSlot();
            if (spearSlot != -1) {
               InventoryUtil.selectSlot(spearSlot);
               this.ticksUntilSwapBack = 1;
            }
         }
      }
   }

   private boolean isHoldingSelectedWeapon() {
      return this.weapons.isSelected("Sword") && InventoryUtil.isSword(mc.field_1724.method_6047())
         || this.weapons.isSelected("Axe") && InventoryUtil.isAxe(mc.field_1724.method_6047())
         || this.weapons.isSelected("Mace") && InventoryUtil.isMace(mc.field_1724.method_6047());
   }

   private static int findNonLungeSpearSlot() {
      for (int slot = 0; slot < 9; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (stack.method_31573(class_3489.field_63257) && getEnchantmentLevel(stack, class_1893.field_63420) == 0) {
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

   public static class_1297 findExtendedReachTarget() {
      if (!instance.isEnabled()) {
         return null;
      } else if (findNonLungeSpearSlot() == -1) {
         return null;
      } else if (mc.field_1724.method_7261(0.0F) < 1.0F) {
         return null;
      } else if (mc.field_1765 instanceof class_3966) {
         return null;
      } else {
         class_239 hitResult = RotationUtil.raycastRotationWithRange(new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455()), 4.75F);
         if (hitResult.method_17783() != class_240.field_1333) {
            return null;
         } else {
            class_243 rayEnd = hitResult.method_17784();
            class_1297 target = null;

            for (class_1297 entity : mc.field_1687.method_18112()) {
               if (entity != mc.field_1724
                  && !(entity.method_5739(mc.field_1724) > 6.0F)
                  && mc.field_1724.method_6057(entity)
                  && entity.method_5829().method_993(mc.field_1724.method_33571(), rayEnd)) {
                  target = entity;
                  break;
               }
            }

            return target;
         }
      }
   }
}
