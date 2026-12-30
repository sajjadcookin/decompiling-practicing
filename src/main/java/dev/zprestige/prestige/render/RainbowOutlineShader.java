package dev.zprestige.prestige.render;

import dev.zprestige.prestige.data.ProgramUniforms;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class RainbowOutlineShader extends PostShader {
   private final float rainbowSpeed = 0.5F;
   private final float saturation = 0.2F;
   private final float brightness = 1.0F;
   private final float glowSize = 1.0F;

   public RainbowOutlineShader() {
      super("shaders/post.vert", "shaders/rainbow_outline.frag");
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
      uniforms.setFloat("time", (float)(System.currentTimeMillis() - START_TIME_MS) / 1000.0F)
         .setFloat("rainbowSpeed", 0.5F)
         .setFloat("saturation", 0.2F)
         .setFloat("brightness", 1.0F)
         .setFloat("size", 1.0F);
   }

   @Override
   public FullscreenPassChain createCompositePasses() {
      return new FullscreenPassChain()
         .addDynamicPass(
            this.getShader(),
            pass -> {
               GL13.glActiveTexture(33984);
               GL11.glBindTexture(3553, this.maskTexture.glId);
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
