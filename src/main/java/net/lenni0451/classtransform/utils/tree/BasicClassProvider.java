package net.lenni0451.classtransform.utils.tree;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.minecraft.client.MinecraftClient;

public class BasicClassProvider implements IClassProvider {
   protected ClassLoader classLoader;

   public BasicClassProvider() {
      this(BasicClassProvider.class.getClassLoader());
   }

   public BasicClassProvider(ClassLoader classLoader) {
      if (classLoader == null) {
         this.classLoader = BasicClassProvider.class.getClassLoader();
      } else {
         this.classLoader = classLoader;
      }
   }

   @Override
   public byte[] getClass(String name) throws ClassNotFoundException {
      try {
         byte[] var6;
         try (InputStream is = MinecraftClient.getInstance().getClass().getClassLoader().getResourceAsStream(ASMUtils.slash(name) + ".class")) {
            Objects.requireNonNull(is, "Class input stream is null");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];

            int len;
            while ((len = is.read(buf)) > 0) {
               baos.write(buf, 0, len);
            }

            var6 = baos.toByteArray();
         }

         return var6;
      } catch (Throwable var9) {
         throw new ClassNotFoundException(name, var9);
      }
   }

   @Override
   public Map<String, Supplier<byte[]>> getAllClasses() {
      throw new UnsupportedOperationException("Not implemented");
   }
}
