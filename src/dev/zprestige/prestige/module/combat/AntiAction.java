package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.DoAttackEvent;
import dev.zprestige.prestige.event.DoItemUseEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import dev.zprestige.prestige.world.BlockUtil;
import dev.zprestige.prestige.world.PositionUtil;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_3965;
import net.minecraft.class_3966;

public class AntiAction extends Module {
   private BoolSetting doubleGlowstone;
   private BoolSetting openEChest;
   private BoolSetting placeGlowstone;
   private BoolSetting groundFirework;
   private BoolSetting swordShield;

   public AntiAction() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onDoItemUse(DoItemUseEvent event) {
      if (this.groundFirework.getValue()
         && InventoryUtil.isHolding(class_1802.field_8639)
         && !PositionUtil.isPlayerGliding()
         && !mc.field_1724.method_6079().method_31574(class_1802.field_8399)) {
         event.cancel();
      } else if (mc.field_1765 instanceof class_3965 blockHit && blockHit.method_17777() != null) {
         boolean targetingAnchor = BlockUtil.isOf(blockHit.method_17777(), class_2246.field_23152);
         if (targetingAnchor
            && this.doubleGlowstone.getValue()
            && !mc.field_1724.method_5715()
            && InventoryUtil.isHolding(class_1802.field_8801)
            && BlockUtil.getAnchorCharges(blockHit.method_17777()) != 0) {
            event.cancel();
         }

         if (BlockUtil.isOf(blockHit.method_17777(), class_2246.field_10443)
            && this.openEChest.getValue()
            && !mc.field_1724.method_5715()
            && (this.isCombatItem(mc.field_1724.method_6047()) || this.isCombatItem(mc.field_1724.method_6079()))) {
            event.cancel();
         }

         if (InventoryUtil.isHolding(class_1802.field_8801)
            && (!targetingAnchor || mc.field_1724.method_5715())
            && this.placeGlowstone.getValue()
            && BlockUtil.isClickableBlock(blockHit.method_17777())) {
            event.cancel();
         }
      }
   }

   private boolean isCombatItem(class_1799 stack) {
      if (stack.method_7960()) {
         return false;
      } else {
         return !InventoryUtil.isSword(stack) && !InventoryUtil.isAxe(stack) && !InventoryUtil.isMace(stack)
            ? stack.method_31574(class_1802.field_8301)
               || stack.method_31574(class_1802.field_8281)
               || stack.method_31574(class_1802.field_22421)
               || stack.method_31574(class_1802.field_8288)
               || stack.method_31574(class_1802.field_8287)
               || stack.method_31574(class_1802.field_8801)
            : true;
      }
   }

   @Subscribe
   public void onDoAttack(DoAttackEvent event) {
      if (mc.field_1765 instanceof class_3966 entityHit
         && entityHit.method_17782() instanceof class_1657 player
         && this.swordShield.getValue()
         && InventoryUtil.isSword(mc.field_1724.method_6047())
         && player.method_6115()
         && player.method_6030().method_31574(class_1802.field_8255)) {
         event.cancel();
      }
   }
}
