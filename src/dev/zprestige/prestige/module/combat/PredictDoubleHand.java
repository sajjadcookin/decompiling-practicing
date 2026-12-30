package dev.zprestige.prestige.module.combat;

import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Gamemode;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.combat.TargetSelector;
import dev.zprestige.prestige.combat.ThreatAssessor;
import dev.zprestige.prestige.event.FrameEvent;
import dev.zprestige.prestige.event.PacketSendEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.render.ThreatAssessment;
import dev.zprestige.prestige.type.ThreatType;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1802;
import net.minecraft.class_2886;

public class PredictDoubleHand extends Module {
   private MultiSetting triggers;
   private MultiSetting pause;
   private RangeSetting reswapDelay;
   private FloatSetting sensitivity;
   private StopWatch reswapTimer = new StopWatch();
   private long lastCheckedTick = Long.MIN_VALUE;

   public PredictDoubleHand() {
      Bootstrap.pre(this);
   }

   @Override
   public Set getGamemodes() {
      return Set.of(Gamemode.Crystal);
   }

   @Subscribe
   public void onPacketSend(PacketSendEvent event) {
      if ((!this.pause.isSelected("Auto Crystal") || !AutoCrystal.active)
         && (!this.pause.isSelected("Auto Hit Crystal") || !AutoHitCrystal.active)
         && this.triggers.isSelected("Pearl")
         && event.getPacket() instanceof class_2886
         && mc.field_1724.method_6047().method_7909() == class_1802.field_8634
         && !InventoryUtil.isHolding(class_1802.field_8288)) {
         Integer totemSlot = InventoryUtil.findHotbarSlot(class_1802.field_8288);
         if (totemSlot != null) {
            InventoryUtil.selectSlot(totemSlot);
         }
      }
   }

   @Subscribe
   public void onFrame(FrameEvent event) {
      if ((!this.pause.isSelected("Auto Crystal") || !AutoCrystal.active)
         && (!this.pause.isSelected("Auto Hit Crystal") || !AutoHitCrystal.active)
         && this.reswapTimer.hasElapsedRandom(this.reswapDelay)
         && mc.field_1755 == null
         && mc.method_1569()) {
         long worldTime = mc.field_1687.method_75260();
         if (worldTime != this.lastCheckedTick) {
            this.lastCheckedTick = worldTime;
            if (!InventoryUtil.isHolding(class_1802.field_8288)) {
               Integer totemSlot = InventoryUtil.findHotbarSlot(class_1802.field_8288);
               if (totemSlot != null) {
                  class_1657 enemy = TargetSelector.getClosestEnemy();
                  if (enemy != null) {
                     float health = mc.field_1724.method_6032() + mc.field_1724.method_6067();
                     if (!(mc.field_1724.method_5739(enemy) > 10.0F)
                        && (!this.pause.isSelected("Shield") || !InventoryUtil.isHolding(class_1802.field_8255) || !mc.field_1724.method_6115())) {
                        EnumSet threatTypes = EnumSet.noneOf(ThreatType.class);
                        if (this.triggers.isSelected("Anchors")) {
                           threatTypes.add(ThreatType.ANCHOR);
                        }

                        if (this.triggers.isSelected("Crystals")) {
                           threatTypes.add(ThreatType.CRYSTAL);
                        }

                        if (this.triggers.isSelected("Obsidian")) {
                           threatTypes.add(ThreatType.OBSIDIAN);
                        }

                        if (this.triggers.isSelected("Mace")) {
                           threatTypes.add(ThreatType.MACE);
                        }

                        if (!threatTypes.isEmpty()) {
                           ThreatAssessment threat = ThreatAssessor.findBiggestThreat(enemy, threatTypes, this.sensitivity.getValue());
                           if (threat.hasThreat() && threat.isLethal(health)) {
                              this.switchToTotem(totemSlot);
                              return;
                           }
                        }

                        if (this.triggers.isSelected("Sword Pop")
                           && (InventoryUtil.isSword(enemy.method_6047()) || enemy.method_6047().method_7909() instanceof class_1743)
                           && health < 1.0F) {
                           this.switchToTotem(totemSlot);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void switchToTotem(int totemSlot) {
      if (!mc.field_1724.method_6115()) {
         InventoryUtil.selectSlot(totemSlot);
         this.reswapDelay.reroll();
         this.reswapTimer.reset();
      }
   }
}
