package imgui.sdl3;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImGuiImplSdlGpu3Shaders {
   public static final byte[] SPIRV_VERTEX = load("spirv_vertex.bin");
   public static final byte[] SPIRV_FRAGMENT = load("spirv_fragment.bin");
   public static final byte[] DXBC_VERTEX = load("dxbc_vertex.bin");
   public static final byte[] DXBC_FRAGMENT = load("dxbc_fragment.bin");
   public static final byte[] METALLIB_VERTEX = load("metallib_vertex.bin");
   public static final byte[] METALLIB_FRAGMENT = load("metallib_fragment.bin");

   private ImGuiImplSdlGpu3Shaders() {
   }

   private static byte[] load(String name) {
      String resource = "/imgui/sdl3/shaders/" + name;

      try {
         InputStream in = ImGuiImplSdlGpu3Shaders.class.getResourceAsStream(resource);

         byte[] var6;
         try {
            if (in == null) {
               throw new IllegalStateException("Missing classpath resource: " + resource);
            }

            ByteArrayOutputStream buf = new ByteArrayOutputStream();

            try {
               byte[] chunk = new byte[4096];

               int n;
               while ((n = in.read(chunk)) > 0) {
                  buf.write(chunk, 0, n);
               }

               var6 = buf.toByteArray();
            } catch (Throwable var9) {
               try {
                  buf.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            buf.close();
         } catch (Throwable var10) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var7) {
                  var10.addSuppressed(var7);
               }
            }

            throw var10;
         }

         if (in != null) {
            in.close();
         }

         return var6;
      } catch (IOException var11) {
         throw new IllegalStateException("Failed to load shader resource: " + resource, var11);
      }
   }
}
