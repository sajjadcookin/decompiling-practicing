package net.lenni0451.classtransform.transformer.impl.general.membercopy;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.lenni0451.classtransform.utils.ASMComparator;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodNode;

public class InitializerMerger {
   public static void mergeInitializers(ClassNode transformedClass, ClassNode transformer) {
      Map<String, InsnList> fieldInitializers = null;

      for (MethodNode method : transformer.methods) {
         if (method.name.equals("<init>")) {
            Map<String, InsnList> initializers = getFieldInitializers(transformer, method);
            if (fieldInitializers == null) {
               fieldInitializers = initializers;
            } else {
               Set<String> diff = diff(fieldInitializers.keySet(), initializers.keySet());
               if (!diff.isEmpty()) {
                  throw new IllegalStateException(
                     "Class " + transformer.name + " has different field initializers in multiple constructor methods. Field differences: " + diff
                  );
               }

               for (String fieldName : fieldInitializers.keySet()) {
                  InsnList instructions1 = fieldInitializers.get(fieldName);
                  InsnList instructions2 = initializers.get(fieldName);
                  if (!ASMComparator.equals(instructions1, instructions2)) {
                     throw new IllegalStateException(
                        "Class "
                           + transformer.name
                           + " has different field initializers in multiple constructor methods. Field instruction difference: "
                           + fieldName
                     );
                  }
               }
            }
         }
      }

      if (fieldInitializers != null && !fieldInitializers.isEmpty()) {
         for (MethodNode methodx : transformedClass.methods) {
            if (methodx.name.equals("<init>")) {
               mergeFieldInitializers(transformer, transformedClass, methodx, fieldInitializers);
            }
         }
      }

      MethodNode staticBlock = ASMUtils.getMethod(transformer, "<clinit>", Types.MD_Void);
      if (staticBlock != null) {
         mergeFieldInitializers(transformer, transformedClass, getOrCreateClinit(transformedClass), getFieldInitializers(transformer, staticBlock));
      }
   }

   private static Map<String, InsnList> getFieldInitializers(ClassNode owner, MethodNode method) {
      AbstractInsnNode firstInstruction;
      if (method.name.equals("<init>")) {
         firstInstruction = ASMUtils.getFirstConstructorInstruction(owner.superName, method);
      } else {
         firstInstruction = method.instructions.getFirst();
      }

      if (firstInstruction == null) {
         return Collections.emptyMap();
      } else {
         Map<String, InsnList> fieldInitializers = new LinkedHashMap<>();
         InsnList lastInstructions = new InsnList();
         Map<LabelNode, LabelNode> labels = ASMUtils.cloneLabels(method.instructions);

         for (int i = method.instructions.indexOf(firstInstruction); i < method.instructions.size(); i++) {
            AbstractInsnNode instruction = method.instructions.get(i);
            if (!(instruction instanceof LineNumberNode) && !(instruction instanceof FrameNode)) {
               lastInstructions.add(instruction.clone(labels));
               if (instruction instanceof FieldInsnNode && (instruction.getOpcode() == 181 || instruction.getOpcode() == 179)) {
                  FieldInsnNode fieldInsnNode = (FieldInsnNode)instruction;
                  if (!fieldInsnNode.owner.equals(owner.name)) {
                     throw new IllegalStateException(
                        "Can't copy field initializer from "
                           + owner.nestHostClass
                           + " of field belonging to "
                           + fieldInsnNode.owner
                           + " to another class. Please use @CInject into the constructor instead."
                     );
                  }

                  fieldInitializers.put(fieldInsnNode.name + ":" + fieldInsnNode.desc, lastInstructions);
                  lastInstructions = new InsnList();
               }
            }
         }

         return fieldInitializers;
      }
   }

   private static void mergeFieldInitializers(ClassNode source, ClassNode target, MethodNode initializer, Map<String, InsnList> fieldInitializers) {
      if (!fieldInitializers.isEmpty()) {
         AbstractInsnNode firstInstruction;
         if (initializer.name.equals("<init>")) {
            firstInstruction = ASMUtils.getFirstConstructorInstruction(target.superName, initializer);
         } else {
            firstInstruction = initializer.instructions.getFirst();
         }

         if (firstInstruction == null) {
            firstInstruction = new InsnNode(177);
            initializer.instructions.add(firstInstruction);
         }

         if (firstInstruction.getOpcode() >= 172 && firstInstruction.getOpcode() <= 177) {
            AbstractInsnNode newFirstInstruction = new InsnNode(0);
            initializer.instructions.insertBefore(firstInstruction, newFirstInstruction);
            firstInstruction = newFirstInstruction;
         }

         for (AbstractInsnNode instruction : initializer.instructions.toArray()) {
            if (instruction instanceof FieldInsnNode && (instruction.getOpcode() == 181 || instruction.getOpcode() == 179)) {
               FieldInsnNode fieldInsnNode = (FieldInsnNode)instruction;
               if (fieldInsnNode.owner.equals(target.name)) {
                  InsnList instructions = fieldInitializers.remove(fieldInsnNode.name + ":" + fieldInsnNode.desc);
                  if (instructions != null) {
                     initializer.instructions.insert(instruction, remapInstructions(instructions, source.name, target.name));
                  }
               }
            }
         }

         for (InsnList instructions : fieldInitializers.values()) {
            initializer.instructions.insert(firstInstruction, remapInstructions(instructions, source.name, target.name));
         }
      }
   }

   private static InsnList remapInstructions(InsnList instructions, String fromName, String toName) {
      ClassNode tempClassHolder = new ClassNode();
      tempClassHolder.visit(0, 0, "temp", null, Types.IN_Object, null);
      MethodNode tempMethodHolder = new MethodNode(0, "temp", Types.MD_Void, null, null);
      tempMethodHolder.instructions = instructions;
      Remapper.remapAndAdd(fromName, toName, tempClassHolder, tempMethodHolder);
      return ((MethodNode)tempClassHolder.methods.get(0)).instructions;
   }

   private static MethodNode getOrCreateClinit(ClassNode classNode) {
      for (MethodNode method : classNode.methods) {
         if (method.name.equals("<clinit>")) {
            return method;
         }
      }

      MethodNode staticBlock = new MethodNode(8, "<clinit>", Types.MD_Void, null, null);
      staticBlock.instructions.add(new InsnNode(177));
      classNode.methods.add(staticBlock);
      return staticBlock;
   }

   private static Set<String> diff(Set<String> set1, Set<String> set2) {
      Set<String> diff = new HashSet<>();

      for (String s : set1) {
         if (!set2.contains(s)) {
            diff.add(s);
         }
      }

      for (String sx : set2) {
         if (!set1.contains(sx)) {
            diff.add(sx);
         }
      }

      return diff;
   }
}
