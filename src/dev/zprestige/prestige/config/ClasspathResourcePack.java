package dev.zprestige.prestige.config;

import dev.zprestige.prestige.client.Prestige;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import net.minecraft.class_2960;
import net.minecraft.class_3262;
import net.minecraft.class_3264;
import net.minecraft.class_3298;
import net.minecraft.class_7367;
import net.minecraft.class_7677;
import net.minecraft.class_9224;
import net.minecraft.class_3262.class_7664;
import org.jetbrains.annotations.Nullable;

public class ClasspathResourcePack implements class_3262 {
   @Nullable
   public class_7367 method_14410(String[] segments) {
      return null;
   }

   @Nullable
   public class_7367 method_14405(class_3264 type, class_2960 id) {
      return null;
   }

   public void method_14408(class_3264 type, String namespace, String prefix, class_7664 consumer) {
   }

   public Set method_14406(class_3264 type) {
      return Set.of();
   }

   @Nullable
   public Object method_14407(class_7677 metadataSerializer) throws IOException {
      return null;
   }

   public String method_14409() {
      return "Prestige";
   }

   public Optional method_56929() {
      return super.method_56929();
   }

   public class_9224 method_56926() {
      return null;
   }

   public void close() {
   }

   private static InputStream openOrThrow(String path) throws IOException {
      InputStream stream = Prestige.class.getClassLoader().getResourceAsStream(path);
      if (stream == null) {
         throw new FileNotFoundException(path);
      } else {
         return stream;
      }
   }

   public static class_3298 createAssetResource(class_2960 id) {
      return new class_3298(new ClasspathResourcePack(), () -> openOrThrow("assets/prestige/" + id.method_12832()));
   }

   public static class_3298 createResource(String path) {
      return new class_3298(new ClasspathResourcePack(), () -> openOrThrow(path));
   }

   public static class_7367 createInputSupplier(String path) {
      return () -> openOrThrow(path);
   }
}
