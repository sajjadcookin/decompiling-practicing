package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.injection.CModifyExpressionValue;
import net.lenni0451.classtransform.exceptions.InvalidTargetException;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CModifyExpressionValueAnnotationHandler extends RemovingTargetAnnotationHandler<CModifyExpressionValue> {
   public CModifyExpressionValueAnnotationHandler() {
      super(CModifyExpressionValue.class, CModifyExpressionValue::method);
   }

   public void transform(
      CModifyExpressionValue annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      AnnotationCoprocessorList coprocessors = transformerManager.getCoprocessors();
      transformerMethod = coprocessors.preprocess(transformerManager, transformedClass, target, transformer, transformerMethod);
      Map<String, IInjectionTarget> injectionTargets = transformerManager.getInjectionTargets();
      IInjectionTarget injectionTarget = injectionTargets.get(annotation.target().value().toUpperCase(Locale.ROOT));
      if (injectionTarget == null) {
         throw new InvalidTargetException(transformerMethod, transformer, annotation.target().target(), injectionTargets.keySet());
      } else if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
         throw TransformerException.wrongStaticAccess(transformerMethod, transformer, Modifier.isStatic(target.access));
      } else {
         List<AbstractInsnNode> injectionInstructions = injectionTarget.getTargets(injectionTargets, target, annotation.target(), annotation.slice());
         if (injectionInstructions == null) {
            throw TransformerException.invalidMemberDeclaration(transformerMethod, transformer, annotation.target().target());
         } else if (injectionInstructions.isEmpty() && !annotation.target().optional()) {
            throw new TransformerException(transformerMethod, transformer, "target '" + annotation.target().target() + "' could not be found")
               .help("e.g. Ljava/lang/String;toString()V, Ljava/lang/Integer;MAX_VALUE:I");
         } else {
            List<MethodInsnNode> transformerMethodCalls = new ArrayList<>();
            MethodNode copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CModifyExpressionValue");

            for (AbstractInsnNode injectionInstruction : injectionInstructions) {
               if (injectionInstruction instanceof MethodInsnNode methodInsnNode) {
                  if (injectionInstruction.getOpcode() == 183 && ((MethodInsnNode)injectionInstruction).name.equals("<init>")) {
                     this.modifyNew(transformedClass, target, transformer, transformerMethod, methodInsnNode, transformerMethodCalls);
                  } else {
                     this.modifyInvoke(transformedClass, target, transformer, transformerMethod, methodInsnNode, transformerMethodCalls);
                  }
               } else {
                  if (!(injectionInstruction instanceof FieldInsnNode)) {
                     throw new InvalidTargetException(transformerMethod, transformer, annotation.target().value(), Arrays.asList("INVOKE", "FIELD", "NEW"));
                  }

                  this.modifyField(transformedClass, target, transformer, transformerMethod, (FieldInsnNode)injectionInstruction, transformerMethodCalls);
               }
            }

            coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
         }
      }
   }

   private void modifyInvoke(
      ClassNode targetClass,
      MethodNode targetMethod,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodInsnNode targetNode,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type wrappedType = Types.returnType(targetNode);
      if (wrappedType.equals(Type.VOID_TYPE)) {
         throw new TransformerException(transformerMethod, transformer, "target method returns void");
      } else {
         boolean castReturnValue = this.checkDescriptor(transformer, transformerMethod, wrappedType);
         InsnList insns = this.getModifyInstructions(targetClass, targetMethod, transformerMethod, wrappedType, castReturnValue, transformerMethodCalls);
         targetMethod.instructions.insert(targetNode, insns);
      }
   }

   private void modifyField(
      ClassNode targetClass,
      MethodNode targetMethod,
      ClassNode transformer,
      MethodNode transformerMethod,
      FieldInsnNode targetNode,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type wrappedType = Types.type(targetNode.desc);
      boolean castReturnValue = this.checkDescriptor(transformer, transformerMethod, wrappedType);
      InsnList insns = this.getModifyInstructions(targetClass, targetMethod, transformerMethod, wrappedType, castReturnValue, transformerMethodCalls);
      if (targetNode.getOpcode() != 181 && targetNode.getOpcode() != 179) {
         targetMethod.instructions.insert(targetNode, insns);
      } else {
         targetMethod.instructions.insertBefore(targetNode, insns);
      }
   }

   private void modifyNew(
      ClassNode targetClass,
      MethodNode targetMethod,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodInsnNode targetNode,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      Type wrappedType = Types.type(targetNode.owner);
      boolean castReturnValue = this.checkDescriptor(transformer, transformerMethod, wrappedType);
      InsnList insns = this.getModifyInstructions(targetClass, targetMethod, transformerMethod, wrappedType, castReturnValue, transformerMethodCalls);
      targetMethod.instructions.insert(targetNode, insns);
   }

   private boolean checkDescriptor(ClassNode transformer, MethodNode transformerMethod, Type expectedType) {
      Type returnType = Types.returnType(transformerMethod);
      Type[] argumentTypes = Types.argumentTypes(transformerMethod);
      if (argumentTypes.length != 1) {
         throw new TransformerException(transformerMethod, transformer, "does not have exactly one argument")
            .help(Codifier.of(transformerMethod).returnType(expectedType).params(null, expectedType));
      } else if (!ASMUtils.compareType(expectedType, argumentTypes[0])) {
         throw new TransformerException(transformerMethod, transformer, "does not have the right argument type")
            .help(Codifier.of(transformerMethod).returnType(expectedType).params(null, expectedType));
      } else if (!ASMUtils.compareType(expectedType, returnType)) {
         throw new TransformerException(transformerMethod, transformer, "does not have the right return type")
            .help(Codifier.of(transformerMethod).returnType(expectedType).params(null, expectedType));
      } else {
         return !returnType.equals(expectedType);
      }
   }

   private InsnList getModifyInstructions(
      ClassNode targetClass,
      MethodNode targetMethod,
      MethodNode transformerMethod,
      Type wrappedType,
      boolean castReturnValue,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      InsnList insns = new InsnList();
      MethodInsnNode transformerCall;
      if (Modifier.isStatic(targetMethod.access)) {
         transformerCall = new MethodInsnNode(184, targetClass.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(targetClass.access));
      } else {
         insns.add(new VarInsnNode(25, 0));
         insns.add(ASMUtils.swap(wrappedType, Types.T_Object));
         transformerCall = new MethodInsnNode(
            Modifier.isInterface(targetClass.access) ? 185 : 182, targetClass.name, transformerMethod.name, transformerMethod.desc
         );
      }

      insns.add(transformerCall);
      transformerMethodCalls.add(transformerCall);
      if (castReturnValue) {
         insns.add(ASMUtils.getCast(wrappedType));
      }

      return insns;
   }
}
