package dev.zprestige.prestige.module.movement;

import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.RangeSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.client.Prestige;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.inventory.InventoryUtil;
import dev.zprestige.prestige.inventory.PlayerInteractions;
import dev.zprestige.prestige.render.RandomUtil;
import dev.zprestige.prestige.render.Rotation;
import dev.zprestige.prestige.render.RotationProvider;
import dev.zprestige.prestige.render.StopWatch;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1802;
import net.minecraft.class_8143;

public class AutoShortPearl extends Module implements RotationProvider {
   private RangeSetting delay;
   private StopWatch hitTimer = new StopWatch();
   private boolean throwPending = false;
   private static final String PLAYER_ATTACK_MSG_ID = "player";

   public AutoShortPearl() {
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.field_1687 != null && mc.field_1724 != null && event.getPacket() instanceof class_8143 damagePacket) {
         class_1297 damagedEntity = mc.field_1687.method_8469(damagePacket.comp_1267());
         if (damagedEntity == null || damagedEntity != mc.field_1724) {
            return;
         }

         String damageMsgId = damagePacket.method_49071(mc.field_1687).method_48792().comp_1242();
         if ("player".equals(damageMsgId)) {
            this.throwPending = true;
            this.hitTimer.reset();
            this.delay.reroll();
         }
      }
   }

   @Override
   public Rotation provideRotation() {
      if (mc.field_1724 == null) {
         return null;
      } else if (this.throwPending && this.hitTimer.hasElapsed(this.delay.getValue()) && mc.method_1569() && mc.field_1755 == null) {
         float throwPitch = 89.0F + RandomUtil.RANDOM.nextFloat() * 2.0F;
         InventoryUtil.runWithItem(class_1802.field_8634, () -> {
            float realPitch = mc.field_1724.method_36455();
            mc.field_1724.method_36457(throwPitch);
            PlayerInteractions.interactItem(class_1268.field_5808);
            mc.field_1724.method_36457(realPitch);
         }, true);
         this.throwPending = false;
         return new Rotation(mc.field_1724.method_36454(), throwPitch);
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      Prestige.silentRotationManager.addRotationProvider(this);
   }

   @Override
   public void onDisable() {
      this.throwPending = false;
      Prestige.silentRotationManager.removeRotationProvider(this);
   }
}
