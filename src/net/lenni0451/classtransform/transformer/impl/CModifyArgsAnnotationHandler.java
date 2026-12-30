package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.injection.CModifyArgs;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.CArgs;
import net.lenni0451.classtransform.utils.MemberDeclaration;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CModifyArgsAnnotationHandler extends RemovingTargetAnnotationHandler<CModifyArgs> {
   public CModifyArgsAnnotationHandler() {
      super(CModifyArgs.class, CModifyArgs::method);
   }

   public void transform(
      CModifyArgs annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      try {
         AnnotationCoprocessorList coprocessors = transformerManager.getCoprocessors();
         transformerMethod = coprocessors.preprocess(transformerManager, transformedClass, target, transformer, transformerMethod);
         if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
            TransformerManager.g(
               "[CModifyArgsAnnotationHandler] Wrong static access for method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + ". Expected static="
                  + Modifier.isStatic(target.access)
                  + TransformerManager.modsList
            );
            return;
         }

         Type[] arguments = Types.argumentTypes(transformerMethod.desc);
         Type[] targetArguments = Types.argumentTypes(target.desc);
         boolean hasArgs;
         boolean hasCallback;
         if (arguments.length == 1 && ASMUtils.compareType(arguments[0], Types.type(CArgs.class))) {
            hasArgs = false;
            hasCallback = false;
         } else if (arguments.length == 0) {
            hasArgs = false;
            hasCallback = false;
         } else if (arguments.length == 1 && ASMUtils.compareType(arguments[0], Types.type(InjectionCallback.class))) {
            hasArgs = false;
            hasCallback = true;
         } else if (ASMUtils.compareTypes(targetArguments, arguments)) {
            hasArgs = true;
            hasCallback = false;
         } else {
            if (!ASMUtils.compareTypes(targetArguments, arguments, false, Types.type(InjectionCallback.class))) {
               TransformerManager.g(
                  "[CModifyArgsAnnotationHandler] Method "
                     + transformerMethod.name
                     + " in "
                     + transformer.name
                     + " must have the same arguments as target method or no arguments with optional InjectionCallback"
                     + TransformerManager.modsList
               );
               return;
            }

            hasArgs = true;
            hasCallback = true;
         }

         if (!Types.returnType(transformerMethod.desc).equals(Type.VOID_TYPE)) {
            TransformerManager.g(
               "[CModifyArgsAnnotationHandler] Method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + " must return void"
                  + TransformerManager.modsList
            );
            return;
         }

         MethodNode copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CInject");
         Map<String, IInjectionTarget> injectionTargets = transformerManager.getInjectionTargets();
         List<MethodInsnNode> transformerMethodCalls = new ArrayList<>();

         for (CTarget injectTarget : annotation.target()) {
            IInjectionTarget injectionTarget = injectionTargets.get(injectTarget.value().toUpperCase(Locale.ROOT));
            if (injectionTarget == null) {
               TransformerManager.g(
                  "[CModifyArgsAnnotationHandler] Invalid target '"
                     + injectTarget.value()
                     + "' for method "
                     + transformerMethod.name
                     + " in "
                     + transformer.name
                     + TransformerManager.modsList
               );
            } else {
               List<AbstractInsnNode> targetInstructions = injectionTarget.getTargets(injectionTargets, target, injectTarget, annotation.slice());
               if (targetInstructions == null) {
                  TransformerManager.g(
                     "[CModifyArgsAnnotationHandler] Invalid "
                        + injectTarget.value()
                        + " member declaration for method "
                        + transformerMethod.name
                        + " in "
                        + transformer.name
                        + TransformerManager.modsList
                  );
               } else if (targetInstructions.isEmpty() && !injectTarget.optional()) {
                  TransformerManager.g(
                     "[CModifyArgsAnnotationHandler] Target '"
                        + injectTarget.value()
                        + "' could not be found for method "
                        + transformerMethod.name
                        + " in "
                        + transformer.name
                        + TransformerManager.modsList
                  );
               } else {
                  for (AbstractInsnNode instruction : targetInstructions) {
                     InsnList instructions = this.getCallInstructions(
                        transformedClass, target, (MethodInsnNode)instruction, transformerMethod, hasArgs, hasCallback, transformerMethodCalls
                     );
                     target.instructions.insertBefore(instruction, instructions);
                  }
               }
            }
         }

         coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
      } catch (Exception var22) {
         TransformerManager.g(
            "[CModifyArgsAnnotationHandler] Failed to modify args for method "
               + transformerMethod.name
               + " in "
               + transformer.name
               + " : "
               + var22.getMessage()
               + TransformerManager.modsList
         );
      }
   }

   private InsnList getCallInstructions(
      ClassNode classNode,
      MethodNode target,
      MethodInsnNode invokeTarget,
      MethodNode source,
      boolean hasArgs,
      boolean hasCallback,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type returnType = Types.returnType(target.desc);
      int callbackVar = ASMUtils.getFreeVarIndex(target);
      InsnList instructions = this.getLoadInstructions(target, hasArgs);
      this.callInjectionMethod(instructions, invokeTarget, classNode, target, source, transformerMethodCalls);
      return instructions;
   }

   private InsnList getLoadInstructions(MethodNode methodNode, boolean hasArgs) {
      if (!hasArgs) {
         return new InsnList();
      } else {
         InsnList instructions = new InsnList();
         Type[] parameter = Types.argumentTypes(methodNode.desc);
         int index = Modifier.isStatic(methodNode.access) ? 0 : 1;

         for (Type type : parameter) {
            if (type.equals(Type.BOOLEAN_TYPE)) {
               instructions.add(new VarInsnNode(21, index));
               index++;
            } else if (type.equals(Type.BYTE_TYPE)) {
               instructions.add(new VarInsnNode(21, index));
               index++;
            } else if (type.equals(Type.SHORT_TYPE)) {
               instructions.add(new VarInsnNode(21, index));
               index++;
            } else if (type.equals(Type.CHAR_TYPE)) {
               instructions.add(new VarInsnNode(21, index));
               index++;
            } else if (type.equals(Type.INT_TYPE)) {
               instructions.add(new VarInsnNode(21, index));
               index++;
            } else if (type.equals(Type.LONG_TYPE)) {
               instructions.add(new VarInsnNode(22, index));
               index += 2;
            } else if (type.equals(Type.FLOAT_TYPE)) {
               instructions.add(new VarInsnNode(23, index));
               index++;
            } else if (type.equals(Type.DOUBLE_TYPE)) {
               instructions.add(new VarInsnNode(24, index));
               index += 2;
            } else {
               instructions.add(new VarInsnNode(25, index));
               index++;
            }
         }

         return instructions;
      }
   }

   private void callInjectionMethod(
      InsnList instructions,
      MethodInsnNode invokeTarget,
      ClassNode classNode,
      MethodNode target,
      MethodNode source,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      boolean isInterface = Modifier.isInterface(classNode.access);
      new InsnList();
      new InsnList();
      Type[] targetArgTypes = Type.getArgumentTypes(invokeTarget.desc);
      InsnList createArgsInstructions = this.createCArgsWithArguments(
         targetArgTypes, invokeTarget.getOpcode() != 184, target, classNode, source, transformerMethodCalls
      );
      instructions.add(createArgsInstructions);
   }

   public List<AbstractInsnNode> getTargets(MethodNode method, CTarget target, CSlice slice) {
      List<AbstractInsnNode> targets = new ArrayList<>();
      MemberDeclaration memberDeclaration = ASMUtils.splitMemberDeclaration(target.target());
      if (memberDeclaration == null) {
         return null;
      } else {
         int i = 0;

         for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (instruction instanceof MethodInsnNode methodInsnNode
               && methodInsnNode.owner.equals(memberDeclaration.getOwner())
               && methodInsnNode.name.equals(memberDeclaration.getName())
               && methodInsnNode.desc.equals(memberDeclaration.getDesc())) {
               if (target.ordinal() == -1 || target.ordinal() == i) {
                  targets.add(instruction);
               }

               i++;
            }
         }

         return targets;
      }
   }

   private InsnList createCArgsWithArguments(
      Type[] argTypes, boolean hasInstanceReceiver, MethodNode target, ClassNode classNode, MethodNode source, List<MethodInsnNode> transformerMethodCalls
   ) {
      InsnList instructions = new InsnList();
      boolean isInterface = Modifier.isInterface(classNode.access);
      int totalArgs = argTypes.length;
      int currentVar = ASMUtils.getFreeVarIndex(target);
      int[] argLocalVars = new int[argTypes.length];

      for (int i = argTypes.length - 1; i >= 0; i--) {
         argLocalVars[i] = currentVar;
         instructions.add(this.createStoreInstruction(argTypes[i], currentVar));
         currentVar += argTypes[i].getSize();
      }

      int instanceReceiverVar = -1;
      if (hasInstanceReceiver) {
         instanceReceiverVar = currentVar;
         instructions.add(new VarInsnNode(58, currentVar));
         currentVar++;
      }

      int argsVar = currentVar;
      instructions.add(new LdcInsnNode(totalArgs));
      instructions.add(
         new MethodInsnNode(184, Types.type(CArgs.class).getInternalName(), "obtain", "(I)L" + Types.type(CArgs.class).getInternalName() + ";", false)
      );
      instructions.add(new VarInsnNode(58, currentVar));

      for (int i = 0; i < argTypes.length; i++) {
         instructions.add(new VarInsnNode(25, argsVar));
         instructions.add(new LdcInsnNode(i));
         Type argType = argTypes[i];
         instructions.add(this.createLoadInstruction(argType, argLocalVars[i]));
         if (argType.getSort() != 10 && argType.getSort() != 9) {
            instructions.add(this.createBoxingInstructions(argType));
         }

         instructions.add(new MethodInsnNode(182, Types.type(CArgs.class).getInternalName(), "set", "(ILjava/lang/Object;)V", false));
      }

      MethodInsnNode transformerCall;
      if (Modifier.isStatic(target.access)) {
         transformerCall = new MethodInsnNode(184, classNode.name, source.name, source.desc, isInterface);
      } else {
         instructions.add(new VarInsnNode(25, 0));
         transformerCall = new MethodInsnNode(isInterface ? 185 : 182, classNode.name, source.name, source.desc, isInterface);
      }

      instructions.add(new VarInsnNode(25, argsVar));
      instructions.add(transformerCall);
      transformerMethodCalls.add(transformerCall);
      if (hasInstanceReceiver) {
         instructions.add(new VarInsnNode(25, instanceReceiverVar));
      }

      for (int i = 0; i < argTypes.length; i++) {
         Type argType = argTypes[i];
         instructions.add(new VarInsnNode(25, argsVar));
         instructions.add(new LdcInsnNode(i));
         instructions.add(new MethodInsnNode(182, Types.type(CArgs.class).getInternalName(), "get", "(I)Ljava/lang/Object;", false));
         if (argType.getSort() != 10 && argType.getSort() != 9) {
            instructions.add(this.createUnboxingInstructions(argType));
         } else {
            instructions.add(new TypeInsnNode(192, argType.getInternalName()));
         }
      }

      instructions.add(new VarInsnNode(25, argsVar));
      instructions.add(
         new MethodInsnNode(184, Types.type(CArgs.class).getInternalName(), "release", "(L" + Types.type(CArgs.class).getInternalName() + ";)V", false)
      );
      return instructions;
   }

   private InsnList createUnboxingInstructions(Type primitiveType) {
      InsnList instructions = new InsnList();
      switch (primitiveType.getSort()) {
         case 1:
            instructions.add(new TypeInsnNode(192, "java/lang/Boolean"));
            instructions.add(new MethodInsnNode(182, "java/lang/Boolean", "booleanValue", "()Z", false));
            break;
         case 2:
            instructions.add(new TypeInsnNode(192, "java/lang/Character"));
            instructions.add(new MethodInsnNode(182, "java/lang/Character", "charValue", "()C", false));
            break;
         case 3:
            instructions.add(new TypeInsnNode(192, "java/lang/Byte"));
            instructions.add(new MethodInsnNode(182, "java/lang/Byte", "byteValue", "()B", false));
            break;
         case 4:
            instructions.add(new TypeInsnNode(192, "java/lang/Short"));
            instructions.add(new MethodInsnNode(182, "java/lang/Short", "shortValue", "()S", false));
            break;
         case 5:
            instructions.add(new TypeInsnNode(192, "java/lang/Integer"));
            instructions.add(new MethodInsnNode(182, "java/lang/Integer", "intValue", "()I", false));
            break;
         case 6:
            instructions.add(new TypeInsnNode(192, "java/lang/Float"));
            instructions.add(new MethodInsnNode(182, "java/lang/Float", "floatValue", "()F", false));
            break;
         case 7:
            instructions.add(new TypeInsnNode(192, "java/lang/Long"));
            instructions.add(new MethodInsnNode(182, "java/lang/Long", "longValue", "()J", false));
            break;
         case 8:
            instructions.add(new TypeInsnNode(192, "java/lang/Double"));
            instructions.add(new MethodInsnNode(182, "java/lang/Double", "doubleValue", "()D", false));
      }

      return instructions;
   }

   private AbstractInsnNode createStoreInstruction(Type type, int var) {
      switch (type.getSort()) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
            return new VarInsnNode(54, var);
         case 6:
            return new VarInsnNode(56, var);
         case 7:
            return new VarInsnNode(55, var);
         case 8:
            return new VarInsnNode(57, var);
         default:
            return new VarInsnNode(58, var);
      }
   }

   private AbstractInsnNode createLoadInstruction(Type type, int var) {
      switch (type.getSort()) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
            return new VarInsnNode(21, var);
         case 6:
            return new VarInsnNode(23, var);
         case 7:
            return new VarInsnNode(22, var);
         case 8:
            return new VarInsnNode(24, var);
         default:
            return new VarInsnNode(25, var);
      }
   }

   private InsnList createBoxingInstructions(Type primitiveType) {
      InsnList instructions = new InsnList();
      switch (primitiveType.getSort()) {
         case 1:
            instructions.add(new MethodInsnNode(184, "java/lang/Boolean", "valueOf", "(Z)Ljava/lang/Boolean;", false));
            break;
         case 2:
            instructions.add(new MethodInsnNode(184, "java/lang/Character", "valueOf", "(C)Ljava/lang/Character;", false));
            break;
         case 3:
            instructions.add(new MethodInsnNode(184, "java/lang/Byte", "valueOf", "(B)Ljava/lang/Byte;", false));
            break;
         case 4:
            instructions.add(new MethodInsnNode(184, "java/lang/Short", "valueOf", "(S)Ljava/lang/Short;", false));
            break;
         case 5:
            instructions.add(new MethodInsnNode(184, "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", false));
            break;
         case 6:
            instructions.add(new MethodInsnNode(184, "java/lang/Float", "valueOf", "(F)Ljava/lang/Float;", false));
            break;
         case 7:
            instructions.add(new MethodInsnNode(184, "java/lang/Long", "valueOf", "(J)Ljava/lang/Long;", false));
            break;
         case 8:
            instructions.add(new MethodInsnNode(184, "java/lang/Double", "valueOf", "(D)Ljava/lang/Double;", false));
      }

      return instructions;
   }
}
