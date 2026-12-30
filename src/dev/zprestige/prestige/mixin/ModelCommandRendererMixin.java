package dev.zprestige.prestige.mixin;

import dev.zprestige.prestige.module.visual.ESP;
import dev.zprestige.prestige.render.EspShaderManager;
import dev.zprestige.prestige.render.MinecraftAccess;
import dev.zprestige.prestige.util.HookBridge;
import java.util.Optional;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.lenni0451.classtransform.annotations.injection.CRedirect;
import net.minecraft.class_11683;
import net.minecraft.class_1921;
import net.minecraft.class_3879;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4618;
import net.minecraft.class_583;
import net.minecraft.class_11661.class_11670;
import net.minecraft.class_4597.class_4598;

@CTransformer({class_11683.class})
public class ModelCommandRendererMixin {
   @CInject(
      method = {"render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V"},
      target = {@CTarget("HEAD")}
   )
   private void captureRenderLayerAtRenderHead(
      class_11670<?> model, class_1921 renderLayer, class_4588 vertexConsumer, class_4618 outlineVertexConsumers, class_4598 crumblingOverlayVertexConsumers
   ) {
      if (EspShaderManager.enabled) {
         ESP.CURRENT_RENDER_LAYER.set(renderLayer);
      }
   }

   @CInject(
      method = {"render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V"},
      target = {@CTarget("RETURN")}
   )
   private void clearRenderLayerAtRenderReturn() {
      ESP.CURRENT_RENDER_LAYER.remove();
   }

   @CRedirect(
      method = {"render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V"},
      target = @CTarget(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/Model;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V",
         ordinal = 0
      )
   )
   private void redirectModelRenderWithEspOutline(class_3879 model, class_4587 matrices, class_4588 originalConsumer, int light, int overlay, int color) {
      class_4588 consumer = originalConsumer;
      class_1921 layer = (class_1921)ESP.CURRENT_RENDER_LAYER.get();
      if (EspShaderManager.enabled
         && layer != null
         && model instanceof class_583<?> entityModel
         && (layer.method_24295() || layer.method_23289().isPresent())
         && HookBridge.getEspPostShader() != null
         && HookBridge.isEspModelForGlow(entityModel)
         && (MinecraftAccess.mc.field_1755 == null || MinecraftAccess.mc.field_1755 instanceof class_408)) {
         Optional<Integer> textureId = HookBridge.getRenderLayerTextureId(layer);
         Integer id = textureId.orElse(null);
         if (id != null) {
            consumer = HookBridge.wrapWithOutlineConsumer(originalConsumer, id);
         }
      }

      model.method_62100(matrices, consumer, light, overlay, color);
   }
}
