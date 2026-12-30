package dev.zprestige.prestige.render;

import dev.zprestige.prestige.data.OutlineCaptureConsumer;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.class_11391;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_4588;
import net.minecraft.class_4720;
import net.minecraft.class_12247.class_12337;

public class RenderLayerUtil {
   public static Optional getTextureId(class_1921 layer) {
      class_12247 setup = new RenderLayerAccessor(layer).getRenderSetup();
      if (setup == null) {
         return Optional.empty();
      } else {
         Map textures = setup.method_75926();
         ArrayList textureIds = new ArrayList();

         for (Entry entry : textures.entrySet()) {
            if (((class_12337)entry.getValue()).comp_5226() instanceof class_11391 glView) {
               textureIds.add(glView.method_71638().method_68427());
            }
         }

         return textureIds.isEmpty() ? Optional.empty() : Optional.of((Integer)textureIds.get(0));
      }
   }

   public static class_4588 withOutlineBuffer(class_4588 consumer, int textureId) {
      return class_4720.method_24037(
         consumer, new OutlineCaptureConsumer(EspShaderManager.getActiveShader().getMaskBuffer(RenderCore.BUFFER_SOURCE, textureId))
      );
   }
}
