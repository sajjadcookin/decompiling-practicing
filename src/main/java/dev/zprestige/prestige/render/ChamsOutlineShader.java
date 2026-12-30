package dev.zprestige.prestige.render;

import dev.zprestige.prestige.data.ProgramUniforms;
import java.awt.Color;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class ChamsOutlineShader extends PostShader {
   private final Color color = Color.WHITE;

   public ChamsOutlineShader() {
      super("shaders/post.vert", "shaders/chams_outline.frag");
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
         .setFloat("opacity", 0.5F)
         .setFloat("rimWidth", 2.0F);
   }

   @Override
   public FullscreenPassChain createCompositePasses() {
      return new FullscreenPassChain().addDynamicPass(this.getShader(), pass -> {
         GL13.glActiveTexture(33984);
         GL11.glBindTexture(3553, this.maskTexture.glId);
         this.applyUniforms();
         ProgramUniforms.of(this.getShader().getProgramId()).setVec2("oneTexel", 1.0F / this.maskWidth, 1.0F / this.maskHeight);
      }, RenderCore::getMainFramebufferId);
   }

   static {
      CoreShaders.POS_COLOR_TEX.setUniformInt("texSampler", 0);
   }
}
