package dev.zprestige.prestige.inject;

import dev.zprestige.prestige.engine.EnginePlugin;
import dev.zprestige.prestige.engine.EngineState;
import dev.zprestige.prestige.fabric.FabricEntrypoints;
import dev.zprestige.prestige.hooks.Definer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.ToIntBiFunction;
import net.fabricmc.loader.api.FabricLoader;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;
import net.lenni0451.classtransform.utils.mappings.SuperMappingFiller;
import net.minecraft.client.MinecraftClient;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public final class Bootstrap {
   private static boolean started;
   private static final Map<Class<?>, byte[]> ORIGINALS = new ConcurrentHashMap<>();

   private Bootstrap() {
   }

   public static synchronized void start() {
      if (!started) {
         started = true;
         if (FabricLoader.getInstance().isModLoaded("prestige")) {
            log("Prestige is already loaded as a Fabric mod, skipping injection");
         } else {
            try {
               log("waiting for the Minecraft client");
               waitForClient();
               Bootstrap.Report report = install(NativeBridge::classBytes, NativeBridge::redefine, nativeBatch());
               log(
                  "hooks installed: "
                     + report.redefined
                     + " classes, "
                     + report.moved
                     + " handlers moved, "
                     + report.unchanged
                     + " unchanged"
                     + (report.failed.isEmpty() ? "" : ", FAILED " + report.failed)
               );
               if (report.redefined == 0) {
                  throw new IllegalStateException("no hooks installed");
               }

               if (!report.failed.isEmpty()) {
                  log("continuing with " + report.redefined + " hooked classes; skipped " + report.failed);
               }

               log("initialising Prestige on the client thread");
               MinecraftClient.getInstance().execute(Bootstrap::initClient);
            } catch (Throwable var1) {
               log("start failed: " + var1);
               var1.printStackTrace(System.out);
            }
         }
      }
   }

   private static void waitForClient() throws InterruptedException {
      for (int i = 0; i < 6000; i++) {
         MinecraftClient client = MinecraftClient.getInstance();
         if (client != null && client.getWindow() != null) {
            return;
         }

         Thread.sleep(50L);
      }

      throw new IllegalStateException("Minecraft client did not start");
   }

   public static Bootstrap.Report install(Function<Class<?>, byte[]> classBytes, ToIntBiFunction<Class<?>, byte[]> redefine) throws Exception {
      return install(classBytes, redefine, null);
   }

   private static Bootstrap.Batch nativeBatch() {
      try {
         NativeBridge.classBytesBatch(new Class[0]);
      } catch (UnsatisfiedLinkError var1) {
         return null;
      } catch (Throwable var2) {
      }

      return new Bootstrap.Batch() {
         @Override
         public byte[][] classBytes(Class<?>[] types) {
            return NativeBridge.classBytesBatch(types);
         }

         @Override
         public int redefine(Class<?>[] types, byte[][] bytes) {
            return NativeBridge.redefineBatch(types, bytes);
         }
      };
   }

   public static Bootstrap.Report install(Function<Class<?>, byte[]> classBytes, ToIntBiFunction<Class<?>, byte[]> redefine, Bootstrap.Batch batch) throws Exception {
      String namespace = EnginePlugin.runtimeNamespace();
      log("runtime namespace " + namespace + " (the loader reports " + FabricLoader.getInstance().getMappingResolver().getCurrentRuntimeNamespace() + ")");
      List<String> transformers = new ArrayList<>(EnginePlugin.lines("prestige-engine/transformers.list"));
      transformers.addAll(EnginePlugin.lines("prestige-engine/inject-transformers.list"));
      TransformerManager manager = EnginePlugin.createManager(namespace, transformers);
      ClassLoader loader = Bootstrap.class.getClassLoader();
      InPlaceTransformer transformer = new InPlaceTransformer(manager, loader);
      EngineState.installed = true;
      Bootstrap.Report report = new Bootstrap.Report();
      List<String> targets = new ArrayList<>(manager.getTransformedClasses());
      int total = targets.size();
      log("transforming " + total + " hook targets");
      long start = System.nanoTime();
      Class<?>[] types = new Class[total];

      for (int i = 0; i < total; i++) {
         try {
            types[i] = Class.forName(targets.get(i), false, loader);
         } catch (Throwable var30) {
            fail(report, targets.get(i), var30);
         }
      }

      byte[][] originals = new byte[total][];
      if (batch != null) {
         Class<?>[] resolved = Arrays.stream(types).filter(Objects::nonNull).toArray(Class[]::new);
         byte[][] captured = resolved.length == 0 ? null : batch.classBytes(resolved);
         if (captured != null && captured.length == resolved.length) {
            int next = 0;

            for (int i = 0; i < total; i++) {
               if (types[i] != null) {
                  originals[i] = captured[next++];
               }
            }
         }
      }

      for (int ix = 0; ix < total; ix++) {
         if (types[ix] != null && originals[ix] == null) {
            originals[ix] = classBytes.apply(types[ix]);
         }
      }

      long captured = System.nanoTime();
      MapRemapper mappings = manager.getMapper().getRemapper();
      if (!mappings.isEmpty()) {
         Map<Class<?>, ClassNode> declarations = new HashMap<>();

         for (Class<?> type : types) {
            if (type != null) {
               try {
                  Set<ClassNode> parents = new LinkedHashSet<>();
                  collectParents(type.getSuperclass(), declarations, parents);

                  for (Class<?> iface : type.getInterfaces()) {
                     collectParents(iface, declarations, parents);
                  }

                  ClassNode target = new ClassNode();
                  target.name = Type.getInternalName(type);
                  SuperMappingFiller.fillSuperMembers(target, parents, mappings);
               } catch (LinkageError var32) {
                  log("could not inspect inherited mappings for " + type.getName() + ": " + var32);
               }
            }
         }
      }

      InPlaceTransformer.Result[] results = new InPlaceTransformer.Result[total];
      TransformCache cache = TransformCache.open();
      int cacheHits = 0;

      for (int ixx = 0; ixx < total; ixx++) {
         if (types[ixx] != null) {
            String target = targets.get(ixx);
            if (originals[ixx] == null) {
               fail(report, target, new IllegalStateException("no class bytes"));
            } else {
               try {
                  byte[] hit = cache == null ? null : cache.get(target, originals[ixx]);
                  if (hit != null) {
                     results[ixx] = new InPlaceTransformer.Result(hit, Map.of(), 0);
                     cacheHits++;
                  } else {
                     results[ixx] = transformer.transform(target, originals[ixx]);
                     if (results[ixx].target() == originals[ixx]) {
                        log("no bytecode changes for " + target);
                        report.unchanged++;
                        results[ixx] = null;
                     } else if (cache != null && results[ixx].helpers().isEmpty()) {
                        cache.put(target, originals[ixx], results[ixx].target());
                     }
                  }
               } catch (Throwable var29) {
                  fail(report, target, var29);
               }
            }
         }
      }

      long transformed = System.nanoTime();
      List<Integer> ready = new ArrayList<>();

      for (int ixxx = 0; ixxx < total; ixxx++) {
         if (results[ixxx] != null) {
            try {
               for (byte[] helper : results[ixxx].helpers().values()) {
                  Definer.define(helper);
               }

               ready.add(ixxx);
            } catch (Throwable var31) {
               fail(report, targets.get(ixxx), var31);
            }
         }
      }

      boolean redefinedAll = false;
      if (batch != null && !ready.isEmpty()) {
         Class<?>[] batchTypes = ready.stream().map(ixxxx -> types[ixxxx]).toArray(Class[]::new);
         byte[][] batchBytes = ready.stream().map(ixxxx -> results[ixxxx].target()).toArray(byte[][]::new);
         redefinedAll = batch.redefine(batchTypes, batchBytes) == 0;
      }

      for (int ixxxx : ready) {
         try {
            if (!redefinedAll) {
               int code = redefine.applyAsInt(types[ixxxx], results[ixxxx].target());
               if (code != 0) {
                  throw new IllegalStateException("redefine returned JVMTI error " + code);
               }
            }

            ORIGINALS.put(types[ixxxx], originals[ixxxx]);
            report.redefined++;
            report.moved = report.moved + results[ixxxx].movedMethods();
         } catch (Throwable var28) {
            fail(report, targets.get(ixxxx), var28);
         }
      }

      long end = System.nanoTime();
      log(
         String.format(
            "timing: bytes %d ms, transform %d ms (%d of %d from cache), redefine %d ms%s",
            (captured - start) / 1000000L,
            (transformed - captured) / 1000000L,
            cacheHits,
            total,
            (end - transformed) / 1000000L,
            batch == null ? " [per-class natives]" : (redefinedAll ? "" : " [batch redefine refused, per-class]")
         )
      );
      return report;
   }

   private static void collectParents(Class<?> type, Map<Class<?>, ClassNode> declarations, Set<ClassNode> parents) {
      if (type != null && type.getName().startsWith("net.minecraft.")) {
         ClassNode declaration = declarations.computeIfAbsent(type, parent -> {
            ClassNode node = new ClassNode();
            node.name = Type.getInternalName(parent);

            for (Method method : parent.getDeclaredMethods()) {
               node.methods.add(new MethodNode(method.getModifiers(), method.getName(), Type.getMethodDescriptor(method), null, null));
            }

            for (Field field : parent.getDeclaredFields()) {
               node.fields.add(new FieldNode(field.getModifiers(), field.getName(), Type.getDescriptor(field.getType()), null, null));
            }

            return node;
         });
         if (parents.add(declaration)) {
            collectParents(type.getSuperclass(), declarations, parents);

            for (Class<?> iface : type.getInterfaces()) {
               collectParents(iface, declarations, parents);
            }
         }
      }
   }

   private static void fail(Bootstrap.Report report, String target, Throwable t) {
      report.failed.add(target);
      log("hook failed for " + target + ": " + t);
      t.printStackTrace(System.out);
   }

   public static boolean isInjected() {
      return !ORIGINALS.isEmpty();
   }

   public static int uninstall() {
      int failed = 0;

      for (Entry<Class<?>, byte[]> entry : ORIGINALS.entrySet()) {
         try {
            int code = NativeBridge.redefine(entry.getKey(), entry.getValue());
            if (code != 0) {
               throw new IllegalStateException("JVMTI error " + code);
            }

            ORIGINALS.remove(entry.getKey());
         } catch (Throwable var4) {
            failed++;
            log("could not restore " + entry.getKey().getName() + ": " + var4);
         }
      }

      log("hooks removed" + (failed == 0 ? "" : ", " + failed + " classes could not be restored"));
      return failed;
   }

   private static void initClient() {
      try {
         FabricEntrypoints entrypoints = new FabricEntrypoints();
         entrypoints.onInitialize();
         entrypoints.onInitializeClient();
         log("client initialised");
      } catch (Throwable var1) {
         log("client init failed: " + var1);
         var1.printStackTrace(System.out);
      }
   }

   private static void log(String message) {
      System.out.println("[Prestige-Inject] " + message);

      try {
         NativeBridge.log(message);
      } catch (UnsatisfiedLinkError var2) {
      }
   }

   public interface Batch {
      byte[][] classBytes(Class<?>[] var1);

      int redefine(Class<?>[] var1, byte[][] var2);
   }

   public static final class Report {
      public int redefined;
      public int moved;
      public int unchanged;
      public final List<String> failed = new ArrayList<>();
   }
}
