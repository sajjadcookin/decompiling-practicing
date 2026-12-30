package net.lenni0451.classtransform.utils;

import net.lenni0451.classtransform.InjectionCallback;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class InjectionCallbackReplacer {
   public static void replaceCallback(ClassNode classNode) {
      for (MethodNode method : classNode.methods) {
         replaceParameters(method);
         replaceConstructor(method);
         replaceInvokes(method);
      }
   }

   private static void replaceParameters(MethodNode methodNode) {
      Type injectionCallback = Types.type(InjectionCallback.class);
      Type objectArray = Types.type(Object[].class);
      if (methodNode.signature != null && methodNode.signature.contains(injectionCallback.getDescriptor())) {
         methodNode.signature = methodNode.signature.replace(injectionCallback.getDescriptor(), objectArray.getDescriptor());
      }

      methodNode.desc = replaceParameter(methodNode.desc, injectionCallback, objectArray);

      for (AbstractInsnNode insn : methodNode.instructions) {
         if (insn instanceof MethodInsnNode methodInsn) {
            methodInsn.desc = replaceParameter(methodInsn.desc, injectionCallback, objectArray);
         }
      }
   }

   private static void replaceConstructor(MethodNode methodNode) {
      for (AbstractInsnNode insn : methodNode.instructions.toArray()) {
         if (insn.getOpcode() == 187) {
            TypeInsnNode typeInsn = (TypeInsnNode)insn;
            if (typeInsn.desc.equals(Types.internalName(InjectionCallback.class))) {
               InsnList replacement = new InsnList();
               replacement.add(ASMUtils.intPush(4));
               replacement.add(new TypeInsnNode(189, Types.internalName(Object.class)));
               methodNode.instructions.insertBefore(typeInsn, replacement);
               methodNode.instructions.remove(typeInsn);
            }
         } else if (insn.getOpcode() == 183) {
            MethodInsnNode methodInsn = (MethodInsnNode)insn;
            if (methodInsn.owner.equals(Types.internalName(InjectionCallback.class))) {
               if (!methodInsn.name.equals("<init>")) {
                  throw new UnsupportedOperationException("Unknown InjectionCallback constructor: " + methodInsn.name);
               }

               InsnList replacement = new InsnList();
               if (methodInsn.desc.equals(Types.methodDescriptor(void.class, boolean.class))) {
                  replacement.add(new InsnNode(95));
                  replacement.add(new InsnNode(90));
                  replacement.add(new InsnNode(95));
                  replacement.add(ASMUtils.intPush(0));
                  replacement.add(new InsnNode(95));
                  replacement.add(ASMUtils.getPrimitiveToObject(Type.BOOLEAN_TYPE));
                  replacement.add(new InsnNode(83));
                  replacement.add(new InsnNode(89));
                  replacement.add(ASMUtils.intPush(1));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "FALSE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
                  replacement.add(ASMUtils.intPush(3));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "FALSE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
               } else {
                  if (!methodInsn.desc.equals(Types.methodDescriptor(void.class, boolean.class, Object.class))) {
                     throw new UnsupportedOperationException("Unknown InjectionCallback constructor: " + methodInsn.desc);
                  }

                  replacement.add(new InsnNode(91));
                  replacement.add(new InsnNode(87));
                  replacement.add(new InsnNode(95));
                  replacement.add(new InsnNode(91));
                  replacement.add(new InsnNode(95));
                  replacement.add(ASMUtils.intPush(0));
                  replacement.add(new InsnNode(95));
                  replacement.add(ASMUtils.getPrimitiveToObject(Type.BOOLEAN_TYPE));
                  replacement.add(new InsnNode(83));
                  replacement.add(new InsnNode(95));
                  replacement.add(new InsnNode(90));
                  replacement.add(new InsnNode(95));
                  replacement.add(ASMUtils.intPush(2));
                  replacement.add(new InsnNode(95));
                  replacement.add(new InsnNode(83));
                  replacement.add(new InsnNode(89));
                  replacement.add(ASMUtils.intPush(1));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "FALSE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
                  replacement.add(ASMUtils.intPush(3));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "TRUE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
               }

               methodNode.instructions.insertBefore(methodInsn, replacement);
               methodNode.instructions.remove(methodInsn);
            }
         }
      }
   }

   private static void replaceInvokes(MethodNode methodNode) {
      for (AbstractInsnNode insn : methodNode.instructions.toArray()) {
         if (insn.getOpcode() == 182) {
            MethodInsnNode methodInsn = (MethodInsnNode)insn;
            if (methodInsn.owner.equals(Types.internalName(InjectionCallback.class))) {
               InsnList replacement = new InsnList();
               if (methodInsn.name.equals("isCancelled")) {
                  replacement.add(ASMUtils.intPush(1));
                  replacement.add(new InsnNode(50));
                  replacement.add(ASMUtils.getCast(Type.BOOLEAN_TYPE));
               } else if (methodInsn.name.equals("setCancelled")) {
                  int arrayIndex = ASMUtils.getFreeVarIndex(methodNode);
                  int booleanIndex = arrayIndex + 1;
                  replacement.add(new VarInsnNode(54, booleanIndex));
                  replacement.add(new VarInsnNode(58, arrayIndex));
                  LabelNode elseLabel = new LabelNode();
                  replacement.add(new VarInsnNode(21, booleanIndex));
                  replacement.add(new JumpInsnNode(153, elseLabel));
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(0));
                  replacement.add(new InsnNode(50));
                  replacement.add(ASMUtils.getCast(Type.BOOLEAN_TYPE));
                  replacement.add(new JumpInsnNode(154, elseLabel));
                  replacement.add(new TypeInsnNode(187, Types.internalName(IllegalArgumentException.class)));
                  replacement.add(new InsnNode(89));
                  replacement.add(new LdcInsnNode("Cannot cancel a non-cancellable callback"));
                  replacement.add(
                     new MethodInsnNode(
                        183, Types.internalName(IllegalArgumentException.class), "<init>", Types.methodDescriptor(void.class, String.class), false
                     )
                  );
                  replacement.add(new InsnNode(191));
                  replacement.add(elseLabel);
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(1));
                  replacement.add(new VarInsnNode(21, booleanIndex));
                  replacement.add(ASMUtils.getPrimitiveToObject(Type.BOOLEAN_TYPE));
                  replacement.add(new InsnNode(83));
               } else if (methodInsn.name.equals("isCancellable")) {
                  replacement.add(ASMUtils.intPush(0));
                  replacement.add(new InsnNode(50));
                  replacement.add(ASMUtils.getCast(Type.BOOLEAN_TYPE));
               } else if (!methodInsn.name.equals("getReturnValue") && !methodInsn.name.equals("castReturnValue")) {
                  if (!methodInsn.name.equals("setReturnValue")) {
                     throw new UnsupportedOperationException("Unknown InjectionCallback method: " + methodInsn.name);
                  }

                  int arrayIndex = ASMUtils.getFreeVarIndex(methodNode);
                  int objectIndex = arrayIndex + 1;
                  replacement.add(new VarInsnNode(58, objectIndex));
                  replacement.add(new VarInsnNode(58, arrayIndex));
                  LabelNode elseLabel = new LabelNode();
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(0));
                  replacement.add(new InsnNode(50));
                  replacement.add(ASMUtils.getCast(Type.BOOLEAN_TYPE));
                  replacement.add(new JumpInsnNode(154, elseLabel));
                  replacement.add(new TypeInsnNode(187, Types.internalName(IllegalStateException.class)));
                  replacement.add(new InsnNode(89));
                  replacement.add(new LdcInsnNode("Cannot cancel a non-cancellable callback"));
                  replacement.add(
                     new MethodInsnNode(183, Types.internalName(IllegalStateException.class), "<init>", Types.methodDescriptor(void.class, String.class), false)
                  );
                  replacement.add(new InsnNode(191));
                  replacement.add(elseLabel);
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(1));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "TRUE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(2));
                  replacement.add(new VarInsnNode(25, objectIndex));
                  replacement.add(new InsnNode(83));
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(3));
                  replacement.add(new FieldInsnNode(178, Types.internalName(Boolean.class), "TRUE", Types.typeDescriptor(Boolean.class)));
                  replacement.add(new InsnNode(83));
               } else {
                  int arrayIndex = ASMUtils.getFreeVarIndex(methodNode);
                  replacement.add(new VarInsnNode(58, arrayIndex));
                  LabelNode elseLabel = new LabelNode();
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(3));
                  replacement.add(new InsnNode(50));
                  replacement.add(ASMUtils.getCast(Type.BOOLEAN_TYPE));
                  replacement.add(new JumpInsnNode(154, elseLabel));
                  replacement.add(new TypeInsnNode(187, Types.internalName(IllegalStateException.class)));
                  replacement.add(new InsnNode(89));
                  replacement.add(new LdcInsnNode("Return value not set"));
                  replacement.add(
                     new MethodInsnNode(183, Types.internalName(IllegalStateException.class), "<init>", Types.methodDescriptor(void.class, String.class), false)
                  );
                  replacement.add(new InsnNode(191));
                  replacement.add(elseLabel);
                  replacement.add(new VarInsnNode(25, arrayIndex));
                  replacement.add(ASMUtils.intPush(2));
                  replacement.add(new InsnNode(50));
               }

               methodNode.instructions.insertBefore(methodInsn, replacement);
               methodNode.instructions.remove(methodInsn);
            }
         }
      }
   }

   private static String replaceParameter(String methodDescriptor, Type toReplace, Type replacement) {
      Type returnType = Types.returnType(methodDescriptor);
      Type[] parameterTypes = Types.argumentTypes(methodDescriptor);
      if (returnType.equals(toReplace)) {
         returnType = replacement;
      }

      for (int i = 0; i < parameterTypes.length; i++) {
         if (parameterTypes[i].equals(toReplace)) {
            parameterTypes[i] = replacement;
         }
      }

      return Types.methodDescriptor(returnType, parameterTypes);
   }
}
