package dev.zprestige.prestige.inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.stream.Stream;

final class TransformCache {
   private static final long MAX_AGE_MILLIS = 1209600000L;
   private final Path dir;
   private final byte[] payloadId;

   private TransformCache(Path dir, byte[] payloadId) {
      this.dir = dir;
      this.payloadId = payloadId;
   }

   static TransformCache open() {
      try {
         Path jar = Path.of(Bootstrap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         if (!Files.isRegularFile(jar)) {
            return null;
         } else {
            Path dir = Path.of(System.getProperty("java.io.tmpdir"), "PrestigeLoader", "cache");
            Files.createDirectories(dir);
            prune(dir);
            return new TransformCache(dir, MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar)));
         }
      } catch (Throwable var2) {
         return null;
      }
   }

   byte[] get(String target, byte[] original) {
      try {
         Path file = this.file(target, original);
         if (!Files.isRegularFile(file)) {
            return null;
         } else {
            byte[] bytes = Files.readAllBytes(file);
            if (bytes.length >= 4 && (bytes[0] & 255) == 202 && (bytes[1] & 255) == 254 && (bytes[2] & 255) == 186 && (bytes[3] & 255) == 190) {
               Files.setLastModifiedTime(file, FileTime.from(Instant.now()));
               return bytes;
            } else {
               return null;
            }
         }
      } catch (Throwable var5) {
         return null;
      }
   }

   void put(String target, byte[] original, byte[] transformed) {
      try {
         Path file = this.file(target, original);
         Path temp = file.resolveSibling(file.getFileName() + ".tmp");
         Files.write(temp, transformed);
         Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (Throwable var6) {
      }
   }

   private Path file(String target, byte[] original) throws Exception {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      digest.update(this.payloadId);
      digest.update(target.getBytes(StandardCharsets.UTF_8));
      digest.update((byte)0);
      digest.update(original);
      StringBuilder name = new StringBuilder();

      for (byte b : digest.digest()) {
         name.append(String.format("%02x", b));
      }

      return this.dir.resolve(name + ".class");
   }

   private static void prune(Path dir) {
      try (Stream<Path> files = Files.list(dir)) {
         long limit = System.currentTimeMillis() - 1209600000L;
         files.forEach(file -> {
            try {
               if (Files.getLastModifiedTime(file).toMillis() < limit) {
                  Files.deleteIfExists(file);
               }
            } catch (IOException var4) {
            }
         });
      } catch (Throwable var6) {
      }
   }
}
