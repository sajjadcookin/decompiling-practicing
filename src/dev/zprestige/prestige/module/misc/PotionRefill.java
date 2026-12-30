package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Set;
import net.minecraft.class_1294;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_490;

public class PotionRefill extends Module {
   private BoolSetting healthPotOnly;
   private RangeSetting delay;
   private StopWatch refillTimer = new StopWatch();

   public PotionRefill() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.UHC);
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if (mc.field_1755 instanceof class_490) {
         if (this.findEmptyHotbarSlot() != null && this.refillTimer.hasElapsedRandom(this.delay)) {
            Integer potionSlot = InventoryUtil.findSplashPotion(9, 35, this.healthPotOnly.getValue() ? class_1294.field_5915 : null);
            if (potionSlot == null) {
               return;
            }

            InventoryUtil.clickSlot(potionSlot, 0, class_1713.field_7794);
            this.delay.reroll();
            this.refillTimer.reset();
         }
      } else {
         this.delay.reroll();
         this.refillTimer.reset();
      }
   }

   private Integer findEmptyHotbarSlot() {
      for (int slot = 0; slot <= 8; slot++) {
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() == class_1802.field_8162) {
            return slot;
         }
      }

      return null;
   }
}
