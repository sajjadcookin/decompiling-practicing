package dev.zprestige.prestige.data;

import dev.zprestige.prestige.world.MeshBuilder;
import net.minecraft.class_4588;

public record OutlineCaptureConsumer(MeshBuilder writer) implements class_4588 {
   public class_4588 method_22912(float x, float y, float z) {
      this.writer.putVertex(x, y, z);
      return this;
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      this.writer.putColor(-16776961);
      return this;
   }

   public class_4588 method_39415(int argb) {
      this.writer.putColor(-16776961);
      return this;
   }

   public class_4588 method_75298(float width) {
      return this;
   }

   public class_4588 method_22913(float u, float v) {
      this.writer.putFloats(new float[]{u, v});
      return this;
   }

   public class_4588 method_60796(int u, int v) {
      return this;
   }

   public class_4588 method_22921(int u, int v) {
      return this;
   }

   public class_4588 method_22914(float x, float y, float z) {
      return this;
   }
}
