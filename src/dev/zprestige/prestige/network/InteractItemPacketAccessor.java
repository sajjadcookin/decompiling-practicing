package dev.zprestige.prestige.network;

import dev.zprestige.prestige.reflect.FieldAccessor;
import dev.zprestige.prestige.reflect.MappedField;
import net.minecraft.class_2886;

public class InteractItemPacketAccessor {
   private static final MappedField YAW_FIELD = FieldAccessor.mappedField(class_2886.class, "yaw", float.class);
   private static final MappedField PITCH_FIELD = FieldAccessor.mappedField(class_2886.class, "pitch", float.class);
   private final class_2886 packet;

   public InteractItemPacketAccessor(class_2886 interactPacket) {
      this.packet = interactPacket;
   }

   public void setYaw(float yaw) {
      YAW_FIELD.setFloat(this.packet, yaw);
   }

   public void setPitch(float pitch) {
      PITCH_FIELD.setFloat(this.packet, pitch);
   }
}
