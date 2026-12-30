package imgui.sdl3;

import imgui.ImDrawData;
import imgui.ImFontAtlas;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImVec4;
import imgui.type.ImInt;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import org.lwjgl.sdl.SDLGPU;
import org.lwjgl.sdl.SDL_GPUBufferBinding;
import org.lwjgl.sdl.SDL_GPUBufferCreateInfo;
import org.lwjgl.sdl.SDL_GPUBufferRegion;
import org.lwjgl.sdl.SDL_GPUColorTargetBlendState;
import org.lwjgl.sdl.SDL_GPUColorTargetDescription;
import org.lwjgl.sdl.SDL_GPUGraphicsPipelineCreateInfo;
import org.lwjgl.sdl.SDL_GPUGraphicsPipelineTargetInfo;
import org.lwjgl.sdl.SDL_GPURasterizerState;
import org.lwjgl.sdl.SDL_GPUSamplerCreateInfo;
import org.lwjgl.sdl.SDL_GPUShaderCreateInfo;
import org.lwjgl.sdl.SDL_GPUTextureCreateInfo;
import org.lwjgl.sdl.SDL_GPUTextureRegion;
import org.lwjgl.sdl.SDL_GPUTextureSamplerBinding;
import org.lwjgl.sdl.SDL_GPUTextureTransferInfo;
import org.lwjgl.sdl.SDL_GPUTransferBufferCreateInfo;
import org.lwjgl.sdl.SDL_GPUTransferBufferLocation;
import org.lwjgl.sdl.SDL_GPUVertexAttribute;
import org.lwjgl.sdl.SDL_GPUVertexBufferDescription;
import org.lwjgl.sdl.SDL_GPUVertexInputState;
import org.lwjgl.sdl.SDL_GPUViewport;
import org.lwjgl.sdl.SDL_Rect;
import org.lwjgl.sdl.SDL_GPUVertexBufferDescription.Buffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class ImGuiImplSdlGpu3 {
   private ImGuiImplSdlGpu3.InitInfo initInfo;
   private long vertexShader;
   private long fragmentShader;
   private long pipeline;
   private long samplerLinear;
   private long fontTexture;
   private long vertexBuffer;
   private long indexBuffer;
   private long vertexTransferBuffer;
   private long indexTransferBuffer;
   private int vertexBufferSize;
   private int indexBufferSize;

   public final boolean init(ImGuiImplSdlGpu3.InitInfo info) {
      if (info != null && info.device != 0L) {
         this.initInfo = info;
         ImGuiIO io = ImGui.getIO();
         io.setBackendRendererName("imgui_impl_sdlgpu3 (lwjgl)");
         io.addBackendFlags(8);
         this.createDeviceObjects();
         return true;
      } else {
         throw new IllegalArgumentException("ImGuiImplSdlGpu3.init: InitInfo.device must be a valid SDL_GPUDevice handle");
      }
   }

   public final void shutdown() {
      this.destroyDeviceObjects();
      ImGuiIO io = ImGui.getIO();
      io.setBackendRendererName(null);
      io.removeBackendFlags(1032);
      this.initInfo = null;
   }

   public final void newFrame() {
      if (this.initInfo != null) {
         if (this.pipeline == 0L) {
            this.createDeviceObjects();
         }

         if (this.fontTexture == 0L) {
            this.createFontsTexture(0L);
         }
      }
   }

   public final void createDeviceObjects() {
      if (this.initInfo != null) {
         long device = this.initInfo.device;
         int formats = SDLGPU.SDL_GetGPUShaderFormats(device);
         byte[] vertexBytes;
         byte[] fragmentBytes;
         int chosenFormat;
         if ((formats & 2) != 0) {
            vertexBytes = ImGuiImplSdlGpu3Shaders.SPIRV_VERTEX;
            fragmentBytes = ImGuiImplSdlGpu3Shaders.SPIRV_FRAGMENT;
            chosenFormat = 2;
         } else if ((formats & 4) != 0) {
            vertexBytes = ImGuiImplSdlGpu3Shaders.DXBC_VERTEX;
            fragmentBytes = ImGuiImplSdlGpu3Shaders.DXBC_FRAGMENT;
            chosenFormat = 4;
         } else {
            if ((formats & 32) == 0) {
               throw new IllegalStateException("ImGuiImplSdlGpu3: SDL_GPU device does not support any shader format known to the backend");
            }

            vertexBytes = ImGuiImplSdlGpu3Shaders.METALLIB_VERTEX;
            fragmentBytes = ImGuiImplSdlGpu3Shaders.METALLIB_FRAGMENT;
            chosenFormat = 32;
         }

         String entrypointName = chosenFormat == 32 ? "main0" : "main";
         this.vertexShader = this.createShader(device, vertexBytes, chosenFormat, 0, 0, 1, entrypointName);
         this.fragmentShader = this.createShader(device, fragmentBytes, chosenFormat, 1, 1, 0, entrypointName);
         MemoryStack stack = MemoryStack.stackPush();

         try {
            Buffer vertexBufferDescriptions = SDL_GPUVertexBufferDescription.calloc(1, stack);
            ((SDL_GPUVertexBufferDescription)vertexBufferDescriptions.get(0)).slot(0).pitch(ImDrawData.sizeOfImDrawVert()).input_rate(0).instance_step_rate(0);
            org.lwjgl.sdl.SDL_GPUVertexAttribute.Buffer vertexAttributes = SDL_GPUVertexAttribute.calloc(3, stack);
            ((SDL_GPUVertexAttribute)vertexAttributes.get(0)).location(0).buffer_slot(0).format(10).offset(0);
            ((SDL_GPUVertexAttribute)vertexAttributes.get(1)).location(1).buffer_slot(0).format(10).offset(8);
            ((SDL_GPUVertexAttribute)vertexAttributes.get(2)).location(2).buffer_slot(0).format(20).offset(16);
            SDL_GPUColorTargetBlendState blendState = SDL_GPUColorTargetBlendState.calloc(stack)
               .enable_blend(true)
               .src_color_blendfactor(7)
               .dst_color_blendfactor(8)
               .color_blend_op(1)
               .src_alpha_blendfactor(2)
               .dst_alpha_blendfactor(8)
               .alpha_blend_op(1)
               .color_write_mask((byte)15)
               .enable_color_write_mask(false);
            org.lwjgl.sdl.SDL_GPUColorTargetDescription.Buffer colorTargets = SDL_GPUColorTargetDescription.calloc(1, stack);
            ((SDL_GPUColorTargetDescription)colorTargets.get(0)).format(this.initInfo.colorTargetFormat).blend_state(blendState);
            SDL_GPUGraphicsPipelineCreateInfo info = SDL_GPUGraphicsPipelineCreateInfo.calloc(stack)
               .vertex_shader(this.vertexShader)
               .fragment_shader(this.fragmentShader)
               .primitive_type(0)
               .props(0);
            SDL_GPUVertexInputState vertexInputState = info.vertex_input_state();
            vertexInputState.vertex_buffer_descriptions(vertexBufferDescriptions);
            vertexInputState.num_vertex_buffers(1);
            vertexInputState.vertex_attributes(vertexAttributes);
            vertexInputState.num_vertex_attributes(3);
            SDL_GPURasterizerState rasterizer = info.rasterizer_state();
            rasterizer.fill_mode(0);
            rasterizer.cull_mode(0);
            rasterizer.front_face(0);
            rasterizer.enable_depth_bias(false);
            rasterizer.enable_depth_clip(false);
            info.multisample_state().sample_count(this.initInfo.msaaSamples);
            SDL_GPUGraphicsPipelineTargetInfo targetInfo = info.target_info();
            targetInfo.color_target_descriptions(colorTargets);
            targetInfo.num_color_targets(1);
            targetInfo.has_depth_stencil_target(false);
            this.pipeline = SDLGPU.SDL_CreateGPUGraphicsPipeline(device, info);
            if (this.pipeline == 0L) {
               throw new IllegalStateException("SDL_CreateGPUGraphicsPipeline failed");
            }

            SDL_GPUSamplerCreateInfo samplerInfo = SDL_GPUSamplerCreateInfo.calloc(stack)
               .min_filter(1)
               .mag_filter(1)
               .mipmap_mode(1)
               .address_mode_u(2)
               .address_mode_v(2)
               .address_mode_w(2)
               .mip_lod_bias(0.0F)
               .min_lod(-1000.0F)
               .max_lod(1000.0F)
               .enable_anisotropy(false)
               .enable_compare(false);
            this.samplerLinear = SDLGPU.SDL_CreateGPUSampler(device, samplerInfo);
         } catch (Throwable var19) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var18) {
                  var19.addSuppressed(var18);
               }
            }

            throw var19;
         }

         if (stack != null) {
            stack.close();
         }
      }
   }

   private long createShader(long device, byte[] code, int format, int stage, int numSamplers, int numUniformBuffers, String entrypointName) {
      ByteBuffer codeBuffer = MemoryUtil.memAlloc(code.length);

      long var15;
      try {
         ((java.nio.Buffer)codeBuffer.put(code)).flip();
         MemoryStack stack = MemoryStack.stackPush();

         try {
            ByteBuffer entrypoint = stack.UTF8(entrypointName);
            SDL_GPUShaderCreateInfo info = SDL_GPUShaderCreateInfo.calloc(stack)
               .code(codeBuffer)
               .entrypoint(entrypoint)
               .format(format)
               .stage(stage)
               .num_samplers(numSamplers)
               .num_storage_textures(0)
               .num_storage_buffers(0)
               .num_uniform_buffers(numUniformBuffers)
               .props(0);
            long handle = SDLGPU.SDL_CreateGPUShader(device, info);
            if (handle == 0L) {
               throw new IllegalStateException("SDL_CreateGPUShader failed (stage=" + stage + ")");
            }

            var15 = handle;
         } catch (Throwable var22) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var21) {
                  var22.addSuppressed(var21);
               }
            }

            throw var22;
         }

         if (stack != null) {
            stack.close();
         }
      } finally {
         MemoryUtil.memFree(codeBuffer);
      }

      return var15;
   }

   public void createFontsTexture(long uploadCommandBuffer) {
      if (this.initInfo != null) {
         long device = this.initInfo.device;
         ImFontAtlas atlas = ImGui.getIO().getFonts();
         ImInt width = new ImInt();
         ImInt height = new ImInt();
         ByteBuffer pixels = atlas.getTexDataAsRGBA32(width, height);
         int w = width.get();
         int h = height.get();
         int sizeInBytes = w * h * 4;
         MemoryStack stack = MemoryStack.stackPush();

         try {
            SDL_GPUTextureCreateInfo texInfo = SDL_GPUTextureCreateInfo.calloc(stack)
               .type(0)
               .format(4)
               .usage(1)
               .width(w)
               .height(h)
               .layer_count_or_depth(1)
               .num_levels(1)
               .sample_count(0)
               .props(0);
            this.fontTexture = SDLGPU.SDL_CreateGPUTexture(device, texInfo);
            if (this.fontTexture == 0L) {
               throw new IllegalStateException("SDL_CreateGPUTexture failed for font atlas");
            }

            SDL_GPUTransferBufferCreateInfo tbInfo = SDL_GPUTransferBufferCreateInfo.calloc(stack).usage(0).size(sizeInBytes).props(0);
            long transferBuffer = SDLGPU.SDL_CreateGPUTransferBuffer(device, tbInfo);
            if (transferBuffer == 0L) {
               throw new IllegalStateException("SDL_CreateGPUTransferBuffer failed for font atlas");
            }

            ByteBuffer mapped = SDLGPU.SDL_MapGPUTransferBuffer(device, transferBuffer, false, sizeInBytes);
            if (mapped == null) {
               SDLGPU.SDL_ReleaseGPUTransferBuffer(device, transferBuffer);
               throw new IllegalStateException("SDL_MapGPUTransferBuffer failed for font atlas");
            }

            ByteBuffer src = pixels.duplicate();
            ((java.nio.Buffer)src).limit(Math.min(src.capacity(), sizeInBytes));
            mapped.put(src);
            SDLGPU.SDL_UnmapGPUTransferBuffer(device, transferBuffer);
            long cmd = uploadCommandBuffer;
            boolean ownsCommandBuffer = uploadCommandBuffer == 0L;
            if (ownsCommandBuffer) {
               cmd = SDLGPU.SDL_AcquireGPUCommandBuffer(device);
            }

            long copyPass = SDLGPU.SDL_BeginGPUCopyPass(cmd);
            SDL_GPUTextureTransferInfo srcInfo = SDL_GPUTextureTransferInfo.calloc(stack)
               .transfer_buffer(transferBuffer)
               .offset(0)
               .pixels_per_row(w)
               .rows_per_layer(h);
            SDL_GPUTextureRegion dstRegion = SDL_GPUTextureRegion.calloc(stack).texture(this.fontTexture).mip_level(0).layer(0).x(0).y(0).z(0).w(w).h(h).d(1);
            SDLGPU.SDL_UploadToGPUTexture(copyPass, srcInfo, dstRegion, false);
            SDLGPU.SDL_EndGPUCopyPass(copyPass);
            if (ownsCommandBuffer) {
               SDLGPU.SDL_SubmitGPUCommandBuffer(cmd);
            }

            SDLGPU.SDL_ReleaseGPUTransferBuffer(device, transferBuffer);
         } catch (Throwable var27) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var26) {
                  var27.addSuppressed(var26);
               }
            }

            throw var27;
         }

         if (stack != null) {
            stack.close();
         }

         atlas.setTexID(this.fontTexture);
      }
   }

   public final void destroyDeviceObjects() {
      if (this.initInfo != null) {
         long device = this.initInfo.device;
         if (this.fontTexture != 0L) {
            SDLGPU.SDL_ReleaseGPUTexture(device, this.fontTexture);
            this.fontTexture = 0L;
            ImGui.getIO().getFonts().setTexID(0L);
         }

         if (this.vertexBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUBuffer(device, this.vertexBuffer);
            this.vertexBuffer = 0L;
         }

         if (this.indexBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUBuffer(device, this.indexBuffer);
            this.indexBuffer = 0L;
         }

         if (this.vertexTransferBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUTransferBuffer(device, this.vertexTransferBuffer);
            this.vertexTransferBuffer = 0L;
         }

         if (this.indexTransferBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUTransferBuffer(device, this.indexTransferBuffer);
            this.indexTransferBuffer = 0L;
         }

         if (this.samplerLinear != 0L) {
            SDLGPU.SDL_ReleaseGPUSampler(device, this.samplerLinear);
            this.samplerLinear = 0L;
         }

         if (this.pipeline != 0L) {
            SDLGPU.SDL_ReleaseGPUGraphicsPipeline(device, this.pipeline);
            this.pipeline = 0L;
         }

         if (this.vertexShader != 0L) {
            SDLGPU.SDL_ReleaseGPUShader(device, this.vertexShader);
            this.vertexShader = 0L;
         }

         if (this.fragmentShader != 0L) {
            SDLGPU.SDL_ReleaseGPUShader(device, this.fragmentShader);
            this.fragmentShader = 0L;
         }

         this.vertexBufferSize = 0;
         this.indexBufferSize = 0;
      }
   }

   public void prepareDrawData(long drawDataPtr, long commandBufferPtr) {
      if (drawDataPtr != 0L && commandBufferPtr != 0L && this.initInfo != null) {
         ImDrawData drawData = new ImDrawData(drawDataPtr);
         if (drawData.getCmdListsCount() > 0 && drawData.getTotalVtxCount() > 0) {
            long device = this.initInfo.device;
            int vertexSize = drawData.getTotalVtxCount() * ImDrawData.sizeOfImDrawVert();
            int indexSize = drawData.getTotalIdxCount() * ImDrawData.sizeOfImDrawIdx();
            this.ensureVertexBuffer(device, vertexSize);
            this.ensureIndexBuffer(device, indexSize);
            ByteBuffer vMapped = SDLGPU.SDL_MapGPUTransferBuffer(device, this.vertexTransferBuffer, true, this.vertexBufferSize);
            ByteBuffer iMapped = SDLGPU.SDL_MapGPUTransferBuffer(device, this.indexTransferBuffer, true, this.indexBufferSize);
            if (vMapped != null && iMapped != null) {
               int vOffsetBytes = 0;
               int iOffsetBytes = 0;

               for (int n = 0; n < drawData.getCmdListsCount(); n++) {
                  ByteBuffer vtx = drawData.getCmdListVtxBufferData(n);
                  int vlen = vtx.remaining();
                  ((java.nio.Buffer)vMapped).position(vOffsetBytes);
                  vMapped.put(vtx);
                  vOffsetBytes += vlen;
                  ByteBuffer idx = drawData.getCmdListIdxBufferData(n);
                  int ilen = idx.remaining();
                  ((java.nio.Buffer)iMapped).position(iOffsetBytes);
                  iMapped.put(idx);
                  iOffsetBytes += ilen;
               }

               SDLGPU.SDL_UnmapGPUTransferBuffer(device, this.vertexTransferBuffer);
               SDLGPU.SDL_UnmapGPUTransferBuffer(device, this.indexTransferBuffer);
               long copyPass = SDLGPU.SDL_BeginGPUCopyPass(commandBufferPtr);
               MemoryStack stack = MemoryStack.stackPush();

               try {
                  SDL_GPUTransferBufferLocation vSrc = SDL_GPUTransferBufferLocation.calloc(stack).transfer_buffer(this.vertexTransferBuffer).offset(0);
                  SDL_GPUBufferRegion vDst = SDL_GPUBufferRegion.calloc(stack).buffer(this.vertexBuffer).offset(0).size(vertexSize);
                  SDLGPU.SDL_UploadToGPUBuffer(copyPass, vSrc, vDst, true);
                  SDL_GPUTransferBufferLocation iSrc = SDL_GPUTransferBufferLocation.calloc(stack).transfer_buffer(this.indexTransferBuffer).offset(0);
                  SDL_GPUBufferRegion iDst = SDL_GPUBufferRegion.calloc(stack).buffer(this.indexBuffer).offset(0).size(indexSize);
                  SDLGPU.SDL_UploadToGPUBuffer(copyPass, iSrc, iDst, true);
               } catch (Throwable var22) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable var21) {
                        var22.addSuppressed(var21);
                     }
                  }

                  throw var22;
               }

               if (stack != null) {
                  stack.close();
               }

               SDLGPU.SDL_EndGPUCopyPass(copyPass);
            } else {
               if (vMapped != null) {
                  SDLGPU.SDL_UnmapGPUTransferBuffer(device, this.vertexTransferBuffer);
               }

               if (iMapped != null) {
                  SDLGPU.SDL_UnmapGPUTransferBuffer(device, this.indexTransferBuffer);
               }
            }
         }
      }
   }

   private void ensureVertexBuffer(long device, int sizeNeeded) {
      if (this.vertexBufferSize < sizeNeeded || this.vertexBuffer == 0L) {
         int newSize = Math.max(sizeNeeded, this.vertexBufferSize == 0 ? 16384 : this.vertexBufferSize * 2);
         if (this.vertexBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUBuffer(device, this.vertexBuffer);
         }

         if (this.vertexTransferBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUTransferBuffer(device, this.vertexTransferBuffer);
         }

         MemoryStack stack = MemoryStack.stackPush();

         try {
            this.vertexBuffer = SDLGPU.SDL_CreateGPUBuffer(device, SDL_GPUBufferCreateInfo.calloc(stack).usage(1).size(newSize).props(0));
            this.vertexTransferBuffer = SDLGPU.SDL_CreateGPUTransferBuffer(
               device, SDL_GPUTransferBufferCreateInfo.calloc(stack).usage(0).size(newSize).props(0)
            );
         } catch (Throwable var9) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (stack != null) {
            stack.close();
         }

         this.vertexBufferSize = newSize;
      }
   }

   private void ensureIndexBuffer(long device, int sizeNeeded) {
      if (this.indexBufferSize < sizeNeeded || this.indexBuffer == 0L) {
         int newSize = Math.max(sizeNeeded, this.indexBufferSize == 0 ? 16384 : this.indexBufferSize * 2);
         if (this.indexBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUBuffer(device, this.indexBuffer);
         }

         if (this.indexTransferBuffer != 0L) {
            SDLGPU.SDL_ReleaseGPUTransferBuffer(device, this.indexTransferBuffer);
         }

         MemoryStack stack = MemoryStack.stackPush();

         try {
            this.indexBuffer = SDLGPU.SDL_CreateGPUBuffer(device, SDL_GPUBufferCreateInfo.calloc(stack).usage(2).size(newSize).props(0));
            this.indexTransferBuffer = SDLGPU.SDL_CreateGPUTransferBuffer(device, SDL_GPUTransferBufferCreateInfo.calloc(stack).usage(0).size(newSize).props(0));
         } catch (Throwable var9) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (stack != null) {
            stack.close();
         }

         this.indexBufferSize = newSize;
      }
   }

   public final void renderDrawData(long drawDataPtr, long commandBufferPtr, long renderPassPtr) {
      this.renderDrawData(drawDataPtr, commandBufferPtr, renderPassPtr, 0L);
   }

   public final void renderDrawData(long drawDataPtr, long commandBufferPtr, long renderPassPtr, long pipelineOverride) {
      if (drawDataPtr != 0L && commandBufferPtr != 0L && renderPassPtr != 0L && this.initInfo != null) {
         ImDrawData drawData = new ImDrawData(drawDataPtr);
         if (drawData.getCmdListsCount() > 0 && drawData.getTotalVtxCount() > 0) {
            int fbWidth = (int)(drawData.getDisplaySizeX() * drawData.getFramebufferScaleX());
            int fbHeight = (int)(drawData.getDisplaySizeY() * drawData.getFramebufferScaleY());
            if (fbWidth > 0 && fbHeight > 0) {
               long usePipeline = pipelineOverride != 0L ? pipelineOverride : this.pipeline;
               MemoryStack stack = MemoryStack.stackPush();

               try {
                  SDL_GPUViewport viewport = SDL_GPUViewport.calloc(stack).x(0.0F).y(0.0F).w(fbWidth).h(fbHeight).min_depth(0.0F).max_depth(1.0F);
                  SDLGPU.SDL_SetGPUViewport(renderPassPtr, viewport);
                  SDLGPU.SDL_BindGPUGraphicsPipeline(renderPassPtr, usePipeline);
                  org.lwjgl.sdl.SDL_GPUBufferBinding.Buffer vBindings = SDL_GPUBufferBinding.calloc(1, stack);
                  ((SDL_GPUBufferBinding)vBindings.get(0)).buffer(this.vertexBuffer).offset(0);
                  SDLGPU.SDL_BindGPUVertexBuffers(renderPassPtr, 0, vBindings);
                  SDL_GPUBufferBinding iBinding = SDL_GPUBufferBinding.calloc(stack).buffer(this.indexBuffer).offset(0);
                  int indexElementSize = ImDrawData.sizeOfImDrawIdx() == 2 ? 0 : 1;
                  SDLGPU.SDL_BindGPUIndexBuffer(renderPassPtr, iBinding, indexElementSize);
                  float scaleX = 2.0F / drawData.getDisplaySizeX();
                  float scaleY = 2.0F / drawData.getDisplaySizeY();
                  FloatBuffer ubo = stack.mallocFloat(4);
                  ubo.put(0, scaleX);
                  ubo.put(1, scaleY);
                  ubo.put(2, -1.0F - drawData.getDisplayPosX() * scaleX);
                  ubo.put(3, -1.0F - drawData.getDisplayPosY() * scaleY);
                  SDLGPU.SDL_PushGPUVertexUniformData(commandBufferPtr, 0, ubo);
                  float clipOffX = drawData.getDisplayPosX();
                  float clipOffY = drawData.getDisplayPosY();
                  float clipScaleX = drawData.getFramebufferScaleX();
                  float clipScaleY = drawData.getFramebufferScaleY();
                  int globalVtxOffset = 0;
                  int globalIdxOffset = 0;
                  org.lwjgl.sdl.SDL_GPUTextureSamplerBinding.Buffer samplerBinding = SDL_GPUTextureSamplerBinding.calloc(1, stack);
                  SDL_Rect scissorRect = SDL_Rect.calloc(stack);
                  ImVec4 clipRect = new ImVec4();

                  for (int n = 0; n < drawData.getCmdListsCount(); n++) {
                     int cmdCount = drawData.getCmdListCmdBufferSize(n);

                     for (int cmdIdx = 0; cmdIdx < cmdCount; cmdIdx++) {
                        drawData.getCmdListCmdBufferClipRect(clipRect, n, cmdIdx);
                        float clipMinX = (clipRect.x - clipOffX) * clipScaleX;
                        float clipMinY = (clipRect.y - clipOffY) * clipScaleY;
                        float clipMaxXf = (clipRect.z - clipOffX) * clipScaleX;
                        float clipMaxYf = (clipRect.w - clipOffY) * clipScaleY;
                        float clipMinXc = Math.max(0.0F, clipMinX);
                        float clipMinYc = Math.max(0.0F, clipMinY);
                        float clipMaxXc = Math.min((float)fbWidth, clipMaxXf);
                        float clipMaxYc = Math.min((float)fbHeight, clipMaxYf);
                        if (!(clipMaxXc <= clipMinXc) && !(clipMaxYc <= clipMinYc)) {
                           scissorRect.x((int)clipMinXc).y((int)clipMinYc).w((int)(clipMaxXc - clipMinXc)).h((int)(clipMaxYc - clipMinYc));
                           SDLGPU.SDL_SetGPUScissor(renderPassPtr, scissorRect);
                           long texId = drawData.getCmdListCmdBufferTextureId(n, cmdIdx);
                           ((SDL_GPUTextureSamplerBinding)samplerBinding.get(0)).texture(texId == 0L ? this.fontTexture : texId).sampler(this.samplerLinear);
                           SDLGPU.SDL_BindGPUFragmentSamplers(renderPassPtr, 0, samplerBinding);
                           int elemCount = drawData.getCmdListCmdBufferElemCount(n, cmdIdx);
                           int idxOffset = drawData.getCmdListCmdBufferIdxOffset(n, cmdIdx);
                           int vtxOffset = drawData.getCmdListCmdBufferVtxOffset(n, cmdIdx);
                           SDLGPU.SDL_DrawGPUIndexedPrimitives(renderPassPtr, elemCount, 1, globalIdxOffset + idxOffset, globalVtxOffset + vtxOffset, 0);
                        }
                     }

                     globalVtxOffset += drawData.getCmdListVtxBufferSize(n);
                     globalIdxOffset += drawData.getCmdListIdxBufferSize(n);
                  }
               } catch (Throwable var48) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable var47) {
                        var48.addSuppressed(var47);
                     }
                  }

                  throw var48;
               }

               if (stack != null) {
                  stack.close();
               }
            }
         }
      }
   }

   public void updateTexture(long imTextureDataPtr) {
   }

   public final ImGuiImplSdlGpu3.InitInfo getInitInfo() {
      return this.initInfo;
   }

   public static final class InitInfo {
      public long device;
      public int colorTargetFormat = 0;
      public int msaaSamples = 0;
      public int swapchainComposition = 0;
      public int presentMode = 0;

      public ImGuiImplSdlGpu3.InitInfo setDevice(long device) {
         this.device = device;
         return this;
      }

      public ImGuiImplSdlGpu3.InitInfo setColorTargetFormat(int colorTargetFormat) {
         this.colorTargetFormat = colorTargetFormat;
         return this;
      }

      public ImGuiImplSdlGpu3.InitInfo setMsaaSamples(int msaaSamples) {
         this.msaaSamples = msaaSamples;
         return this;
      }

      public ImGuiImplSdlGpu3.InitInfo setSwapchainComposition(int swapchainComposition) {
         this.swapchainComposition = swapchainComposition;
         return this;
      }

      public ImGuiImplSdlGpu3.InitInfo setPresentMode(int presentMode) {
         this.presentMode = presentMode;
         return this;
      }
   }
}
