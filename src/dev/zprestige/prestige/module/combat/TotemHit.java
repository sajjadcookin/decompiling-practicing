package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.AttackEntityEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;

public class TotemHit extends Module {
   private static final long LAST_HOTBAR_SLOT = -2304674206878531576L;

   public TotemHit() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onAttackEntity(AttackEntityEvent event) {
      class_1297 target = event.getTarget();
      if (target != null && target instanceof class_1657 && mc.field_1724.method_6047().method_7909() == class_1802.field_8288) {
         Integer swordSlot = null;

         for (int slot = 0; slot <= 8; slot++) {
            if (InventoryUtil.isSword(mc.field_1724.method_31548().method_5438(slot))) {
               swordSlot = slot;
               break;
            }
         }

         if (swordSlot == null) {
            return;
         }

         event.cancel();
         InventoryUtil.runWithSlot(swordSlot, () -> PlayerInteractions.attackEntity(event.getTarget()), true);
      }
   }
}
