package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.lenni0451.classtransform.InjectionCallback;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CInjectAnnotationHandler extends RemovingTargetAnnotationHandler<CInject> {
   public CInjectAnnotationHandler() {
      super(CInject.class, CInject::method);
   }

   public void transform(
      CInject annotation,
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
               "[CInjectAnnotationHandler] Wrong static access for method "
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
         if (arguments.length == 0) {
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
               return;
            }

            hasArgs = true;
            hasCallback = true;
         }

         if (!Types.returnType(transformerMethod.desc).equals(Type.VOID_TYPE)) {
            TransformerManager.g(
               "[CInjectAnnotationHandler] Method " + transformerMethod.name + " in " + transformer.name + " must return void" + TransformerManager.modsList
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
                  "[CInjectAnnotationHandler] Invalid target '"
                     + injectTarget.value()
                     + "' for method "
                     + transformerMethod.name
                     + " in "
                     + transformer.name
                     + TransformerManager.modsList
               );
            } else {
               List<AbstractInsnNode> targetInstructions = injectionTarget.getTargets(injectionTargets, target, injectTarget, annotation.slice());
               CTarget.Shift shift = injectionTarget.getShift(injectTarget);
               if (targetInstructions == null) {
                  TransformerManager.g(
                     "[CInjectAnnotationHandler] Invalid "
                        + injectTarget.value()
                        + " member declaration for method "
                        + transformerMethod.name
                        + " in "
                        + transformer.name
                        + TransformerManager.modsList
                  );
               } else if (targetInstructions.isEmpty() && !injectTarget.optional()) {
                  TransformerManager.g(
                     "[CInjectAnnotationHandler] Target '"
                        + injectTarget.value()
                        + "' could not be found for method "
                        + transformerMethod.name
                        + " in "
                        + transformer.name
                        + TransformerManager.modsList
                  );
               } else {
                  for (AbstractInsnNode instruction : targetInstructions) {
                     AbstractInsnNode effectiveInstruction = instruction;
                     boolean insertAfter = shift != CTarget.Shift.BEFORE;
                     if (target.name.equals("<init>") && injectTarget.value().equalsIgnoreCase("HEAD")) {
                        for (AbstractInsnNode node = target.instructions.getFirst(); node != null; node = node.getNext()) {
                           if (node.getOpcode() == 183 && node instanceof MethodInsnNode && ((MethodInsnNode)node).name.equals("<init>")) {
                              effectiveInstruction = node;
                              insertAfter = true;
                              break;
                           }
                        }
                     }

                     InsnList instructions;
                     if ((effectiveInstruction.getOpcode() < 172 || effectiveInstruction.getOpcode() > 177) && effectiveInstruction.getOpcode() != 191) {
                        instructions = this.getCallInstructions(
                           transformedClass, target, transformerMethod, annotation.cancellable(), hasArgs, hasCallback, transformerMethodCalls
                        );
                     } else {
                        instructions = this.getReturnInstructions(
                           transformedClass, target, transformerMethod, annotation.cancellable(), hasArgs, hasCallback, transformerMethodCalls
                        );
                     }

                     if (insertAfter) {
                        target.instructions.insert(effectiveInstruction, instructions);
                     } else {
                        target.instructions.insertBefore(effectiveInstruction, instructions);
                     }
                  }
               }
            }
         }

         coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
      } catch (Exception var26) {
         TransformerManager.g(
            "[CInjectAnnotationHandler] Failed to inject method "
               + transformerMethod.name
               + " in "
               + transformer.name
               + " : "
               + var26.getMessage()
               + TransformerManager.modsList
         );
      }
   }

   private InsnList getCallInstructions(
      ClassNode classNode,
      MethodNode target,
      MethodNode source,
      boolean cancellable,
      boolean hasArgs,
      boolean hasCallback,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type returnType = Types.returnType(target.desc);
      int callbackVar = ASMUtils.getFreeVarIndex(target);
      int flagVar = callbackVar + 1;
      InsnList instructions = this.getLoadInstructions(target, hasArgs);
      this.createCallback(instructions, cancellable, hasCallback, callbackVar, Type.VOID_TYPE, 0);
      this.callInjectionMethod(instructions, classNode, target, source, transformerMethodCalls);
      this.getCancelInstructions(instructions, cancellable, hasCallback, callbackVar, returnType, -1, flagVar);
      return instructions;
   }

   private InsnList getReturnInstructions(
      ClassNode classNode,
      MethodNode target,
      MethodNode source,
      boolean cancellable,
      boolean hasArgs,
      boolean hasCallback,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type returnType = Types.returnType(target.desc);
      boolean isVoid = returnType.equals(Type.VOID_TYPE);
      int callbackVar = ASMUtils.getFreeVarIndex(target);
      int returnVar = callbackVar + 1;
      int flagVar = returnVar + (isVoid ? 0 : returnType.getSize());
      InsnList instructions = this.getLoadInstructions(target, hasArgs);
      this.createCallback(instructions, cancellable, hasCallback, callbackVar, returnType, returnVar);
      this.callInjectionMethod(instructions, classNode, target, source, transformerMethodCalls);
      this.getCancelInstructions(instructions, cancellable, hasCallback, callbackVar, returnType, returnVar, flagVar);
      if (!isVoid && hasCallback) {
         instructions.insert(new VarInsnNode(ASMUtils.getStoreOpcode(returnType), returnVar));
         if (!cancellable) {
            instructions.add(new VarInsnNode(ASMUtils.getLoadOpcode(returnType), returnVar));
         }
      }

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

   private void createCallback(InsnList instructions, boolean cancellable, boolean hasCallback, int callbackVar, Type returnType, int returnVar) {
      if (hasCallback) {
         instructions.add(new InsnNode(cancellable ? 4 : 3));
         if (!Type.VOID_TYPE.equals(returnType)) {
            instructions.add(new VarInsnNode(ASMUtils.getLoadOpcode(returnType), returnVar));
            AbstractInsnNode convertOpcode = ASMUtils.getPrimitiveToObject(returnType);
            if (convertOpcode != null) {
               instructions.add(convertOpcode);
            }

            instructions.add(
               new MethodInsnNode(
                  184, Types.internalName(InjectionCallback.class), "obtain", Types.methodDescriptor(InjectionCallback.class, boolean.class, Object.class)
               )
            );
         } else {
            instructions.add(
               new MethodInsnNode(184, Types.internalName(InjectionCallback.class), "obtain", Types.methodDescriptor(InjectionCallback.class, boolean.class))
            );
         }

         instructions.add(new VarInsnNode(58, callbackVar));
         instructions.add(new VarInsnNode(25, callbackVar));
      }
   }

   private void callInjectionMethod(
      InsnList instructions, ClassNode classNode, MethodNode target, MethodNode source, List<MethodInsnNode> transformerMethodCalls
   ) {
      boolean isInterface = Modifier.isInterface(classNode.access);
      InsnList loadLocals = new InsnList();
      InsnList postExecuteInstructions = new InsnList();
      MethodInsnNode transformerCall;
      if (Modifier.isStatic(target.access)) {
         transformerCall = new MethodInsnNode(184, classNode.name, source.name, source.desc, isInterface);
      } else {
         transformerCall = new MethodInsnNode(isInterface ? 185 : 182, classNode.name, source.name, source.desc, isInterface);
         instructions.insert(new VarInsnNode(25, 0));
      }

      instructions.add(loadLocals);
      instructions.add(transformerCall);
      instructions.add(postExecuteInstructions);
      transformerMethodCalls.add(transformerCall);
   }

   private void getCancelInstructions(
      InsnList instructions, boolean cancellable, boolean hasCallback, int callbackVar, Type returnType, int returnVar, int flagVar
   ) {
      if (hasCallback) {
         boolean willCancel = returnVar >= 0;
         boolean nonVoid = !Type.VOID_TYPE.equals(returnType);
         if (cancellable && (!willCancel || nonVoid)) {
            LabelNode jump = new LabelNode();
            LabelNode end = new LabelNode();
            instructions.add(new VarInsnNode(25, callbackVar));
            instructions.add(new MethodInsnNode(182, Types.internalName(InjectionCallback.class), "isCancelled", Types.methodDescriptor(boolean.class)));
            if (nonVoid) {
               instructions.add(new JumpInsnNode(153, jump));
               instructions.add(new VarInsnNode(25, callbackVar));
               instructions.add(new MethodInsnNode(182, Types.internalName(InjectionCallback.class), "getReturnValue", Types.methodDescriptor(Object.class)));
               instructions.add(new VarInsnNode(25, callbackVar));
               instructions.add(
                  new MethodInsnNode(184, Types.internalName(InjectionCallback.class), "release", Types.methodDescriptor(void.class, InjectionCallback.class))
               );
               instructions.add(ASMUtils.getCast(returnType));
               if (willCancel) {
                  instructions.add(new JumpInsnNode(167, end));
               } else {
                  instructions.add(new InsnNode(ASMUtils.getReturnOpcode(returnType)));
               }

               instructions.add(jump);
               if (willCancel) {
                  instructions.add(new VarInsnNode(ASMUtils.getLoadOpcode(returnType), returnVar));
                  instructions.add(end);
               }
            } else {
               instructions.add(new VarInsnNode(54, flagVar));
               instructions.add(new VarInsnNode(25, callbackVar));
               instructions.add(
                  new MethodInsnNode(184, Types.internalName(InjectionCallback.class), "release", Types.methodDescriptor(void.class, InjectionCallback.class))
               );
               instructions.add(new VarInsnNode(21, flagVar));
               instructions.add(new JumpInsnNode(153, jump));
               instructions.add(new InsnNode(177));
               instructions.add(jump);
            }
         } else {
            instructions.add(new VarInsnNode(25, callbackVar));
            instructions.add(
               new MethodInsnNode(184, Types.internalName(InjectionCallback.class), "release", Types.methodDescriptor(void.class, InjectionCallback.class))
            );
         }
      }
   }
}
