package dev.zprestige.prestige.config;

import dev.zprestige.prestige.client.Prestige;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.Identifier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.Resource;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourcePack.ResultConsumer;
import org.jetbrains.annotations.Nullable;

public class ClasspathResourcePack implements ResourcePack {
   @Nullable
   public InputSupplier openRoot(String[] segments) {
      return null;
   }

   @Nullable
   public InputSupplier open(ResourceType type, Identifier id) {
      return null;
   }

   public void findResources(ResourceType type, String namespace, String prefix, ResultConsumer consumer) {
   }

   public Set getNamespaces(ResourceType type) {
      return Set.of();
   }

   @Nullable
   public Object parseMetadata(ResourceMetadataSerializer metadataSerializer) throws IOException {
      return null;
   }

   public String getId() {
      return "Prestige";
   }

   public Optional getKnownPackInfo() {
      return super.getKnownPackInfo();
   }

   public ResourcePackInfo getInfo() {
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

   public static Resource createAssetResource(Identifier id) {
      return new Resource(new ClasspathResourcePack(), () -> openOrThrow("assets/prestige/" + id.getPath()));
   }

   public static Resource createResource(String path) {
      return new Resource(new ClasspathResourcePack(), () -> openOrThrow(path));
   }

   public static InputSupplier createInputSupplier(String path) {
      return () -> openOrThrow(path);
   }
}
