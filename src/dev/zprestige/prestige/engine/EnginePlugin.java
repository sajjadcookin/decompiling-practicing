package dev.zprestige.prestige.engine;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class EnginePlugin implements IMixinConfigPlugin {
   private static final String HOOKS = "Lnet/lenni0451/classtransform/annotations/injection/";
   private TransformerManager manager;
   private String namespace = "named";
   private int expectedTargets;

   public static String runtimeNamespace() {
      String forced = System.getProperty("prestige.engine.namespace");
      if (forced != null) {
         return forced;
      } else {
         String reported;
         try {
            reported = FabricLoader.getInstance().getMappingResolver().getCurrentRuntimeNamespace();
         } catch (Throwable var3) {
            return "named";
         }

         if (!reported.equals("named") && !reported.equals("intermediary")) {
            System.out.println("[Engine] runtime reports namespace '" + reported + "'; the classes use intermediary names, so using intermediary");
            return "intermediary";
         } else {
            return reported;
         }
      }
   }

   public void onLoad(String mixinPackage) {
      try {
         this.namespace = runtimeNamespace();
         List<String> transformers = lines("prestige-engine/transformers.list");
         this.expectedTargets = lines(this.namespace.equals("named") ? "prestige-engine/targets.named.list" : "prestige-engine/targets.intermediary.list")
            .size();
         this.manager = createManager(this.namespace, transformers);
         if (this.manager.getTransformedClasses().size() != this.expectedTargets) {
            throw new IllegalStateException("Expected " + this.expectedTargets + " Minecraft targets, got " + this.manager.getTransformedClasses().size());
         } else {
            EngineState.installed = true;
            System.out.println("[Engine] namespace=" + this.namespace + " REGISTERED=" + transformers.size() + " TARGETS=" + this.expectedTargets);
         }
      } catch (Exception var3) {
         throw new IllegalStateException("Unable to prepare the Prestige game hooks", var3);
      }
   }

   public static TransformerManager createManager(String namespace, List<String> transformers) throws IOException {
      ClassLoader loader = EnginePlugin.class.getClassLoader();
      byte[] tiny = namespace.equals("named") ? null : resource("prestige-engine/mappings.tiny");
      TransformerManager manager = new TransformerManager(
         new EnginePlugin.ResourceClassProvider(loader, new HashSet<>(transformers), tiny), tiny == null ? null : new ByteArrayInputStream(tiny)
      );
      manager.setFailStrategy(FailStrategy.CONTINUE);

      for (String name : transformers) {
         manager.addTransformer(name);
      }

      return manager;
   }

   public static byte[] resource(String name) throws IOException {
      byte[] var2;
      try (InputStream in = EnginePlugin.class.getClassLoader().getResourceAsStream(name)) {
         if (in == null) {
            throw new IllegalStateException("Missing engine resource: " + name);
         }

         var2 = in.readAllBytes();
      }

      return var2;
   }

   public static List<String> lines(String name) throws IOException {
      return new String(resource(name), StandardCharsets.UTF_8).lines().map(String::trim).filter(s -> !s.isEmpty()).toList();
   }

   public void preApply(String targetName, ClassNode target, String mixin, IMixinInfo info) {
      if (!this.manager.getTransformedClasses().contains(targetName)) {
         throw new IllegalStateException("Unexpected target: " + targetName);
      } else if (!EngineState.transformed.add(targetName)) {
         throw new IllegalStateException("Duplicate transformation: " + targetName);
      } else {
         ClassWriter writer = new ClassWriter(0);
         target.accept(writer);
         ClassNode[] liveTarget = new ClassNode[]{target};
         this.manager.addRawTransformer(targetName, (engine, parsed) -> {
            if (liveTarget[0] == null) {
               return parsed;
            } else if (!parsed.name.equals(liveTarget[0].name)) {
               throw new IllegalStateException("Unexpected target for " + targetName);
            } else {
               ClassNode live = liveTarget[0];
               liveTarget[0] = null;
               return live;
            }
         });

         try {
            byte[] verified = this.manager.transform(targetName, writer.toByteArray(), true);
            if (verified == null) {
               throw new IllegalStateException("Transformation failed for " + targetName + "; see ClassTransform diagnostics");
            }

            ClassNode calculated = new ClassNode();
            new ClassReader(verified).accept(calculated, 6);

            for (MethodNode method : target.methods) {
               MethodNode sizing = calculated.methods.stream().filter(m -> m.name.equals(method.name) && m.desc.equals(method.desc)).findFirst().orElseThrow();
               method.maxLocals = sizing.maxLocals;
               method.maxStack = sizing.maxStack;
            }
         } finally {
            liveTarget[0] = null;
         }

         System.out.println("[Engine] TRANSFORMED=" + targetName);
      }
   }

   public List<String> getMixins() {
      String prefix = this.namespace.equals("named") ? "N" : "I";
      List<String> out = new ArrayList<>();

      for (int i = 0; i < this.expectedTargets; i++) {
         out.add(String.format("%s%02d", prefix, i));
      }

      return out;
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String target, String mixin) {
      return true;
   }

   public void acceptTargets(Set<String> own, Set<String> other) {
   }

   public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
   }

   private static final class ResourceClassProvider implements IClassProvider {
      private final ClassLoader loader;
      private final Set<String> transformers;
      private final Map<String, String> namedToIntermediary;

      ResourceClassProvider(ClassLoader loader, Set<String> transformers, byte[] tiny) {
         this.loader = loader;
         this.transformers = transformers;
         this.namedToIntermediary = classNames(tiny);
      }

      private static Map<String, String> classNames(byte[] tiny) {
         Map<String, String> out = new HashMap<>();
         if (tiny == null) {
            return out;
         } else {
            for (String line : new String(tiny, StandardCharsets.UTF_8).split("\n")) {
               String[] f = line.split("\t");
               if (f.length >= 3 && f[0].equals("c")) {
                  out.put(f[2].trim(), f[1].trim());
               }
            }

            return out;
         }
      }

      @Override
      public byte[] getClass(String name) throws ClassNotFoundException {
         String slashed = name.replace('.', '/');
         InputStream in = this.loader.getResourceAsStream(slashed + ".class");
         if (in == null) {
            String intermediary = this.namedToIntermediary.get(slashed);
            if (intermediary != null) {
               slashed = intermediary;
               in = this.loader.getResourceAsStream(intermediary + ".class");
            }
         }

         if (in == null) {
            throw new ClassNotFoundException(name + " (missing resource " + slashed + ".class)");
         } else {
            try {
               InputStream stream = in;

               byte[] var6;
               try {
                  byte[] bytes = stream.readAllBytes();
                  var6 = this.transformers.contains(slashed.replace('/', '.')) ? gate(bytes) : bytes;
               } catch (Throwable var8) {
                  if (in != null) {
                     try {
                        stream.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }
                  }

                  throw var8;
               }

               if (in != null) {
                  in.close();
               }

               return var6;
            } catch (IOException var9) {
               throw new ClassNotFoundException(name, var9);
            }
         }
      }

      @Override
      public Map<String, Supplier<byte[]>> getAllClasses() {
         throw new UnsupportedOperationException("Wildcard class enumeration is not used by the engine");
      }

      private static byte[] gate(byte[] bytes) {
         ClassNode node = new ClassNode();
         new ClassReader(bytes).accept(node, 0);
         int count = 0;

         for (MethodNode method : node.methods) {
            if (hasHook(method)) {
               if (Type.getReturnType(method.desc).getSort() != 0) {
                  System.out.println("[Engine] note: non-void callback not gated: " + node.name + "." + method.name);
               } else {
                  InsnList gate = new InsnList();
                  LabelNode run = new LabelNode();
                  gate.add(new FieldInsnNode(178, "dev/zprestige/prestige/engine/EngineState", "ready", "Z"));
                  gate.add(new JumpInsnNode(154, run));
                  gate.add(new InsnNode(177));
                  gate.add(run);
                  gate.add(new FrameNode(3, 0, null, 0, null));
                  gate.add(new LdcInsnNode(node.name.substring(node.name.lastIndexOf(47) + 1) + "." + method.name));
                  gate.add(new MethodInsnNode(184, "dev/zprestige/prestige/engine/EngineState", "onCallback", "(Ljava/lang/String;)V", false));
                  method.instructions.insert(gate);
                  count++;
               }
            }
         }

         if (count == 0) {
            return bytes;
         } else {
            ClassWriter writer = new ClassWriter(1);
            node.accept(writer);
            return writer.toByteArray();
         }
      }

      private static boolean hasHook(MethodNode m) {
         return hasHook(m.visibleAnnotations) || hasHook(m.invisibleAnnotations);
      }

      private static boolean hasHook(List<AnnotationNode> list) {
         if (list == null) {
            return false;
         } else {
            for (AnnotationNode a : list) {
               if (a.desc.equals("Lnet/lenni0451/classtransform/annotations/injection/CInject;")
                  || a.desc.equals("Lnet/lenni0451/classtransform/annotations/injection/CModifyArgs;")) {
                  return true;
               }
            }

            return false;
         }
      }
   }
}
