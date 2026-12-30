package dev.zprestige.prestige.inject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.ASMUtils;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class InPlaceTransformer {
   public static final String HOOK_PACKAGE = "dev/zprestige/prestige/hooks/";
   private static final String MH = "java/lang/invoke/MethodHandle";
   private final TransformerManager manager;
   private final ClassLoader loader;
   private final AtomicInteger sequence = new AtomicInteger();

   public InPlaceTransformer(TransformerManager manager, ClassLoader loader) {
      this.manager = manager;
      this.loader = loader;
   }

   public InPlaceTransformer.Result transform(String dottedName, byte[] current) throws Exception {
      byte[] out = this.manager.transform(dottedName, current, false);
      if (out == null) {
         throw new IllegalStateException("ClassTransform failed for " + dottedName);
      } else {
         ClassNode before = read(current);
         ClassNode after = read(out);
         Set<String> beforeFields = new HashSet<>();
         before.fields.forEach(f -> beforeFields.add(f.name + ":" + f.desc));

         for (FieldNode f : after.fields) {
            if (!beforeFields.contains(f.name + ":" + f.desc)) {
               throw new IllegalStateException(dottedName + ": transformer added field " + f.name + " (cannot be redefined in place)");
            }
         }

         Map<String, MethodNode> existing = new HashMap<>();
         before.methods.forEach(mx -> existing.put(mx.name + mx.desc, mx));
         Map<String, MethodNode> moved = new LinkedHashMap<>();

         for (MethodNode m : after.methods) {
            if (!existing.containsKey(m.name + m.desc)) {
               moved.put(m.name + m.desc, m);
            }
         }

         if (!after.interfaces.equals(before.interfaces)) {
            throw new IllegalStateException(dottedName + ": transformer changed the interface list");
         } else if (moved.isEmpty()) {
            return new InPlaceTransformer.Result(this.writeTarget(current, before, after, existing), Map.of(), 0);
         } else {
            String helperName = "dev/zprestige/prestige/hooks/H"
               + this.sequence.getAndIncrement()
               + "_"
               + after.name.substring(after.name.lastIndexOf(47) + 1).replace('$', '_');
            ClassNode helper = new ClassNode();
            helper.version = after.version;
            helper.access = 49;
            helper.name = helperName;
            helper.superName = "java/lang/Object";
            Map<String, Boolean> movedInstance = new HashMap<>();

            for (MethodNode mx : moved.values()) {
               movedInstance.put(mx.name + mx.desc, (mx.access & 8) == 0);
            }

            for (MethodNode mx : moved.values()) {
               boolean instance = movedInstance.get(mx.name + mx.desc);
               String desc = instance ? "(L" + after.name + ";" + mx.desc.substring(1) : mx.desc;
               MethodNode copy = new MethodNode(589824, 9, mx.name, desc, null, mx.exceptions.toArray(new String[0]));
               mx.accept(copy);
               copy.access = 9;
               copy.desc = desc;
               copy.visibleAnnotations = null;
               copy.invisibleAnnotations = null;
               copy.visibleParameterAnnotations = null;
               copy.invisibleParameterAnnotations = null;
               copy.visibleTypeAnnotations = null;
               copy.invisibleTypeAnnotations = null;
               helper.methods.add(copy);
            }

            InPlaceTransformer.Accessors accessors = new InPlaceTransformer.Accessors(helper);

            for (MethodNode mx : helper.methods) {
               this.rewrite(mx, after.name, helperName, movedInstance, accessors, true, dottedName);
            }

            for (MethodNode mx : after.methods) {
               if (!moved.containsKey(mx.name + mx.desc)) {
                  this.rewrite(mx, after.name, helperName, movedInstance, accessors, false, dottedName);
               }
            }

            accessors.finish();
            after.methods.removeIf(mxx -> moved.containsKey(mxx.name + mxx.desc));
            Map<String, byte[]> helpers = new LinkedHashMap<>();
            helpers.put(helperName.replace('/', '.'), ASMUtils.toBytes(helper, this.manager.getClassTree(), this.manager.getClassProvider()));
            return new InPlaceTransformer.Result(this.writeTarget(current, before, after, existing), helpers, moved.size());
         }
      }
   }

   private byte[] writeTarget(byte[] current, ClassNode before, ClassNode after, Map<String, MethodNode> originals) {
      List<MethodNode> changed = new ArrayList<>();

      for (MethodNode method : after.methods) {
         MethodNode original = originals.get(method.name + method.desc);
         if (original == null) {
            throw new IllegalStateException("Unexpected method " + method.name + method.desc);
         }

         if (!Arrays.equals(methodBytes(original), methodBytes(method))) {
            changed.add(method);
         }
      }

      if (changed.isEmpty()) {
         return current;
      } else {
         after.methods = changed;
         ClassNode computed = read(ASMUtils.toBytes(after, this.manager.getClassTree(), this.manager.getClassProvider()));
         Map<String, MethodNode> replacements = new HashMap<>();
         computed.methods.forEach(m -> replacements.put(m.name + m.desc, m));
         before.methods.replaceAll(m -> replacements.getOrDefault(m.name + m.desc, m));
         ClassWriter writer = new ClassWriter(new ClassReader(current), 0);
         before.accept(writer);
         return writer.toByteArray();
      }
   }

   private static byte[] methodBytes(MethodNode method) {
      ClassWriter writer = new ClassWriter(0);
      writer.visit(65, 1, "MethodComparison", null, "java/lang/Object", null);
      MethodVisitor visitor = writer.visitMethod(method.access, method.name, method.desc, method.signature, method.exceptions.toArray(String[]::new));
      method.accept(new MethodVisitor(589824, visitor) {
         public void visitFrame(int type, int locals, Object[] local, int stackSize, Object[] stack) {
         }

         public void visitMaxs(int maxStack, int maxLocals) {
            super.visitMaxs(0, 0);
         }
      });
      writer.visitEnd();
      return writer.toByteArray();
   }

   private static ClassNode read(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      return node;
   }

   private void rewrite(
      MethodNode method,
      String targetName,
      String helperName,
      Map<String, Boolean> moved,
      InPlaceTransformer.Accessors accessors,
      boolean inHelper,
      String context
   ) throws ReflectiveOperationException {
      AbstractInsnNode insn = method.instructions.getFirst();

      while (insn != null) {
         AbstractInsnNode next = insn.getNext();
         if (insn instanceof MethodInsnNode call) {
            Boolean instance = call.owner.equals(targetName) ? moved.get(call.name + call.desc) : null;
            if (instance != null) {
               call.setOpcode(184);
               call.owner = helperName;
               call.itf = false;
               if (instance) {
                  call.desc = "(L" + targetName + ";" + call.desc.substring(1);
               }
            } else if (inHelper && !call.name.equals("<init>")) {
               if (call.getOpcode() == 183 && !call.owner.equals(targetName)) {
                  throw new IllegalStateException(context + ": handler " + method.name + " calls super method " + call.owner + "." + call.name);
               }

               if (!this.accessible(call.owner, call.name, call.desc, true)) {
                  accessors.route(method, call, call.getOpcode() == 184 ? 5 : 4, helperName);
               }
            }
         } else if (inHelper && insn instanceof FieldInsnNode field && !this.accessible(field.owner, field.name, field.desc, false)) {
            int kind = switch (field.getOpcode()) {
               case 178 -> 2;
               default -> 3;
               case 180 -> 0;
               case 181 -> 1;
            };
            accessors.route(method, field, kind, helperName);
         }

         insn = next;
      }
   }

   private boolean accessible(String ownerInternal, String name, String desc, boolean method) throws ReflectiveOperationException {
      if (ownerInternal.startsWith("[")) {
         return true;
      } else {
         Class<?> owner;
         try {
            owner = Class.forName(ownerInternal.replace('/', '.'), false, this.loader);
         } catch (ClassNotFoundException var11) {
            return true;
         }

         if (!Modifier.isPublic(owner.getModifiers())) {
            return false;
         } else {
            for (Class<?> c = owner; c != null; c = c.getSuperclass()) {
               if (method) {
                  for (Method m : c.getDeclaredMethods()) {
                     if (m.getName().equals(name) && Type.getMethodDescriptor(m).equals(desc)) {
                        return Modifier.isPublic(m.getModifiers()) && Modifier.isPublic(c.getModifiers());
                     }
                  }
               } else {
                  for (Field f : c.getDeclaredFields()) {
                     if (f.getName().equals(name)) {
                        return Modifier.isPublic(f.getModifiers()) && Modifier.isPublic(c.getModifiers());
                     }
                  }
               }
            }

            if (method) {
               for (Class<?> i : owner.getInterfaces()) {
                  if (this.accessible(i.getName().replace('.', '/'), name, desc, true)) {
                     return true;
                  }
               }
            }

            return true;
         }
      }
   }

   private static final class Accessors {
      private final ClassNode helper;
      private final Map<String, String> byKey = new HashMap<>();
      private final List<Object[]> entries = new ArrayList<>();

      Accessors(ClassNode helper) {
         this.helper = helper;
      }

      void route(MethodNode in, AbstractInsnNode insn, int kind, String helperName) {
         String owner;
         String name;
         String desc;
         if (insn instanceof FieldInsnNode f) {
            owner = f.owner;
            name = f.name;
            desc = f.desc;
         } else {
            MethodInsnNode m = (MethodInsnNode)insn;
            owner = m.owner;
            name = m.name;
            desc = m.desc;
         }

         String key = kind + ":" + owner + "." + name + desc;
         String accessor = this.byKey.get(key);
         if (accessor == null) {
            accessor = "acc$" + this.byKey.size();
            this.byKey.put(key, accessor);
            String accessorDesc = accessorDescriptor(kind, desc);
            MethodNode node = new MethodNode(589824, 9, accessor, accessorDesc, null, null);
            node.visitFieldInsn(178, helperName, "mh$" + (this.byKey.size() - 1), "Ljava/lang/invoke/MethodHandle;");
            int slot = 0;

            for (Type arg : Type.getArgumentTypes(accessorDesc)) {
               node.visitVarInsn(arg.getOpcode(21), slot);
               slot += arg.getSize();
            }

            node.visitMethodInsn(182, "java/lang/invoke/MethodHandle", "invokeExact", accessorDesc, false);
            node.visitInsn(Type.getReturnType(accessorDesc).getOpcode(172));
            this.helper.methods.add(node);
            this.entries.add(new Object[]{this.byKey.size() - 1, owner.replace('/', '.'), name, desc, kind});
         }

         in.instructions.set(insn, new MethodInsnNode(184, helperName, accessor, accessorDescriptor(kind, desc), false));
      }

      private static String accessorDescriptor(int kind, String desc) {
         return switch (kind) {
            case 0 -> "(Ljava/lang/Object;)" + desc;
            case 1 -> "(Ljava/lang/Object;" + desc + ")V";
            case 2 -> "()" + desc;
            case 3 -> "(" + desc + ")V";
            case 4 -> "(Ljava/lang/Object;" + desc.substring(1);
            default -> desc;
         };
      }

      void finish() {
         if (!this.entries.isEmpty()) {
            MethodNode clinit = new MethodNode(589824, 8, "<clinit>", "()V", null, null);

            for (Object[] e : this.entries) {
               String field = "mh$" + e[0];
               this.helper.fields.add(new FieldNode(589824, 26, field, "Ljava/lang/invoke/MethodHandle;", null, null));
               clinit.visitLdcInsn(e[1]);
               clinit.visitLdcInsn(e[2]);
               clinit.visitLdcInsn(e[3]);
               clinit.visitIntInsn(16, (Integer)e[4]);
               clinit.visitMethodInsn(
                  184,
                  "dev/zprestige/prestige/inject/Access",
                  "resolve",
                  "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/invoke/MethodHandle;",
                  false
               );
               clinit.visitFieldInsn(179, this.helper.name, field, "Ljava/lang/invoke/MethodHandle;");
            }

            clinit.visitInsn(177);
            this.helper.methods.add(clinit);
         }
      }
   }

   public record Result(byte[] target, Map<String, byte[]> helpers, int movedMethods) {
   }
}
