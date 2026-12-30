package dev.zprestige.prestige.module.misc;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Category;
import dev.zprestige.prestige.FloatSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.MultiSetting;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.ClientTickEvent;
import dev.zprestige.prestige.event.PacketReceiveEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import net.minecraft.class_10255;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1511;
import net.minecraft.class_1531;
import net.minecraft.class_1533;
import net.minecraft.class_1688;
import net.minecraft.class_2604;
import net.minecraft.class_2693;
import net.minecraft.class_7743;

public class AntiTrap extends Module {
   private MultiSetting entities;
   private FloatSetting range;
   private BoolSetting cancelSpawnPackets;
   private BoolSetting discardExisting;
   private BoolSetting antiSign;

   public AntiTrap() {
      super("AntiTrap", "Hides entities commonly used to bait trap-TPAs (armor stands, minecarts, etc).", Category.Misc.ordinal());
      Bootstrap.pre(this);
   }

   @Subscribe
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.antiSign.getValue() && event.getPacket() instanceof class_2693) {
         event.cancel();
      } else if (this.cancelSpawnPackets.getValue()
         && event.getPacket() instanceof class_2604 spawnPacket
         && mc.field_1724 != null
         && this.isTrapEntityType(spawnPacket.method_11169())) {
         double dx = spawnPacket.method_11175() - mc.field_1724.method_23317();
         double dy = spawnPacket.method_11174() - mc.field_1724.method_23318();
         double dz = spawnPacket.method_11176() - mc.field_1724.method_23321();
         float maxDistance = this.range.getValue();
         if (!(dx * dx + dy * dy + dz * dz > maxDistance * maxDistance)) {
            event.cancel();
         }
      }
   }

   @Subscribe
   public void onClientTick(ClientTickEvent event) {
      if (this.antiSign.getValue() && mc.field_1755 instanceof class_7743) {
         mc.method_1507(null);
      }

      if (this.discardExisting.getValue() && mc.field_1687 != null && mc.field_1724 != null) {
         float maxDistance = this.range.getValue();
         double maxDistanceSq = maxDistance * maxDistance;
         double playerX = mc.field_1724.method_23317();
         double playerY = mc.field_1724.method_23318();
         double playerZ = mc.field_1724.method_23321();

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (this.isTrapEntity(entity)) {
               double dx = entity.method_23317() - playerX;
               double dy = entity.method_23318() - playerY;
               double dz = entity.method_23321() - playerZ;
               if (!(dx * dx + dy * dy + dz * dz > maxDistanceSq)) {
                  entity.method_31472();
               }
            }
         }
      }
   }

   private boolean isTrapEntity(class_1297 entity) {
      if (this.entities.isSelected("Armor Stands") && entity instanceof class_1531) {
         return true;
      } else if (this.entities.isSelected("Minecarts") && entity instanceof class_1688) {
         return true;
      } else if (this.entities.isSelected("Item Frames") && entity instanceof class_1533) {
         return true;
      } else {
         return this.entities.isSelected("Boats") && entity instanceof class_10255
            ? true
            : this.entities.isSelected("End Crystals") && entity instanceof class_1511;
      }
   }

   private boolean isTrapEntityType(class_1299 entityType) {
      if (this.entities.isSelected("Armor Stands") && entityType == class_1299.field_6131) {
         return true;
      } else if (this.entities.isSelected("Minecarts") && this.isMinecartType(entityType)) {
         return true;
      } else if (!this.entities.isSelected("Item Frames") || entityType != class_1299.field_6043 && entityType != class_1299.field_28401) {
         return this.entities.isSelected("Boats") && this.isBoatType(entityType)
            ? true
            : this.entities.isSelected("End Crystals") && entityType == class_1299.field_6110;
      } else {
         return true;
      }
   }

   private boolean isMinecartType(class_1299 entityType) {
      return entityType == class_1299.field_6096
         || entityType == class_1299.field_6126
         || entityType == class_1299.field_6136
         || entityType == class_1299.field_6080
         || entityType == class_1299.field_6058
         || entityType == class_1299.field_6142
         || entityType == class_1299.field_6053;
   }

   private boolean isBoatType(class_1299 entityType) {
      return entityType == class_1299.field_54410
         || entityType == class_1299.field_54416
         || entityType == class_1299.field_54420
         || entityType == class_1299.field_54412
         || entityType == class_1299.field_54408
         || entityType == class_1299.field_54406
         || entityType == class_1299.field_54414
         || entityType == class_1299.field_54422
         || entityType == class_1299.field_54562
         || entityType == class_1299.field_54563
         || entityType == class_1299.field_54419
         || entityType == class_1299.field_54411
         || entityType == class_1299.field_54417
         || entityType == class_1299.field_54421
         || entityType == class_1299.field_54413
         || entityType == class_1299.field_54415
         || entityType == class_1299.field_54407
         || entityType == class_1299.field_54409
         || entityType == class_1299.field_54423
         || entityType == class_1299.field_54418;
   }
}
