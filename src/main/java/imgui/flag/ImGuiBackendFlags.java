package imgui.flag;

public final class ImGuiBackendFlags {
   public static final int None = 0;
   public static final int HasGamepad = 1;
   public static final int HasMouseCursors = 2;
   public static final int HasSetMousePos = 4;
   public static final int RendererHasVtxOffset = 8;
   public static final int RendererHasTextures = 16;
   public static final int RendererHasViewports = 1024;
   public static final int PlatformHasViewports = 2048;
   public static final int HasMouseHoveredViewport = 4096;
   public static final int HasParentViewport = 8192;

   private ImGuiBackendFlags() {
   }
}
