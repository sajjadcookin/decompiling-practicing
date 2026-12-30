package dev.zprestige.prestige.render;

import dev.zprestige.prestige.data.ProgramUniforms;
import java.awt.Color;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

public class AuraOutlineShader extends PostShader {
   private final Color color = Color.WHITE;
   private final int quality = 5;
   private final float radius = 15.0F;
   private final float fill = 0.0F;
   private final float lineWidth = 2.0F;
   private final float haloOpacity = 0.7F;
   private final float coreBoost = 0.8F;

   public AuraOutlineShader() {
      super("shaders/post.vert", "shaders/aura_outline.frag");
   }

   @Override
   public MappedMeshBuilder getPipelineBuffer(BufferSource buffers, int textureId) {
      return buffers.getBuffer(
         this.pipelineCache
            .computeIfAbsent(
               textureId,
               cacheKey -> {
                  VertexLayout format = VertexLayouts.POSITION_COLOR_UV;
                  RenderStateElement[] states = new RenderStateElement[]{
                     RenderStateElement.target(this.maskFramebuffer.glId),
                     RenderStateElement.shader(CoreShaders.POS_COLOR_TEX),
                     RenderStateElement.capability(2884, false, true),
                     RenderStateElement.blend(true, true),
                     RenderStateElement.depthFunc(519, 515),
                     RenderStateElement.onApply(pass -> {
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, textureId);
                     })
                  };
                  return new DrawPipeline(format, 4, true, states);
               }
            )
      );
   }

   @Override
   public void setDefaultUniforms(ProgramUniforms uniforms) {
      uniforms.setVec4("color", this.color.getRed() / 255.0F, this.color.getGreen() / 255.0F, this.color.getBlue() / 255.0F, this.color.getAlpha() / 255.0F)
         .setInt("quality", 5)
         .setFloat("radius", 15.0F)
         .setFloat("fill", 0.0F)
         .setFloat("lineWidth", 2.0F)
         .setFloat("haloOpacity", 0.7F)
         .setFloat("coreBoost", 0.8F);
   }

   @Override
   public FullscreenPassChain createCompositePasses() {
      return new FullscreenPassChain()
         .addDynamicPass(
            this.getShader(),
            pass -> {
               GL13.glActiveTexture(33984);
               GL11.glBindTexture(3553, this.maskTexture.glId);
               if ((RenderCore.getFrameCount() & 1L) == 0L) {
                  GL30.glGenerateMipmap(3553);
               }

               GL11.glTexParameteri(3553, 10241, 9985);
               this.applyUniforms();
               ProgramUniforms.of(this.getShader().getProgramId())
                  .setVec2("oneTexel", this.maskWidth > 0 ? 1.0F / this.maskWidth : 0.0F, this.maskHeight > 0 ? 1.0F / this.maskHeight : 0.0F);
            },
            RenderCore::getMainFramebufferId
         );
   }

   static {
      CoreShaders.POS_COLOR_TEX.setUniformInt("texSampler", 0);
   }
}
