package net.lenni0451.classtransform.transformer.coprocessor.impl;

import java.util.ArrayList;
import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CShared;
import net.lenni0451.classtransform.transformer.IAnnotationCoprocessor;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.CoprocessorUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.AnnotationParser;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.attributes.SharedVariableAttribute;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CSharedCoprocessor implements IAnnotationCoprocessor {
   private CoprocessorUtils.AnnotatedParameter[] parameters;

   @Override
   public MethodNode preprocess(
      TransformerManager transformerManager, ClassNode transformedClass, MethodNode transformedMethod, ClassNode transformer, MethodNode transformerMethod
   ) {
      this.parameters = CoprocessorUtils.getAnnotatedParameters(transformerMethod, CShared.class);
      if (this.parameters == null) {
         return transformerMethod;
      } else {
         transformedMethod.signature = null;
         CoprocessorUtils.mergeParametersToArray(transformerMethod, this.parameters);
         return transformerMethod;
      }
   }

   @Override
   public MethodNode transform(
      TransformerManager transformerManager, ClassNode transformedClass, MethodNode transformedMethod, ClassNode transformer, MethodNode transformerMethod
   ) {
      if (this.parameters == null) {
         return transformerMethod;
      } else {
         ASMUtils.cutParameters(transformerMethod, 1);
         return transformerMethod;
      }
   }

   @Override
   public void postprocess(
      TransformerManager transformerManager,
      ClassNode transformedClass,
      MethodNode transformedMethod,
      List<MethodInsnNode> transformerMethodCalls,
      ClassNode transformer,
      MethodNode transformerMethod
   ) {
      if (this.parameters != null) {
         ASMUtils.addParameters(transformerMethod, Types.type(Object[].class));
         SharedVariableAttribute attribute = this.getAttribute(transformedMethod);
         CSharedCoprocessor.ParsedSharedVariable[] parsedSharedVariables = this.initializeSharedVariables(
            transformerManager, transformer, attribute, transformedMethod
         );
         int targetArrayIndex = ASMUtils.getFreeVarIndex(transformedMethod);
         InsnList before = new InsnList();
         InsnList after = new InsnList();
         before.add(ASMUtils.intPush(parsedSharedVariables.length));
         before.add(new TypeInsnNode(189, Types.internalName(Object.class)));
         before.add(new InsnNode(89));
         before.add(new VarInsnNode(58, targetArrayIndex));

         for (int i = 0; i < parsedSharedVariables.length; i++) {
            CSharedCoprocessor.ParsedSharedVariable parsedSharedVariable = parsedSharedVariables[i];
            before.add(new InsnNode(89));
            before.add(ASMUtils.intPush(i));
            before.add(new VarInsnNode(parsedSharedVariable.parameter.getType().getOpcode(21), parsedSharedVariable.sharedVariable.getVariableIndex()));
            AbstractInsnNode cast = ASMUtils.getPrimitiveToObject(parsedSharedVariable.parameter.getType());
            if (cast != null) {
               before.add(cast);
            }

            before.add(new InsnNode(83));
         }

         for (int i = 0; i < parsedSharedVariables.length; i++) {
            CSharedCoprocessor.ParsedSharedVariable parsedSharedVariable = parsedSharedVariables[i];
            after.add(new VarInsnNode(25, targetArrayIndex));
            after.add(ASMUtils.intPush(i));
            after.add(new InsnNode(50));
            InsnList cast = ASMUtils.getCast(parsedSharedVariable.sharedVariable.getType());
            after.add(cast);
            after.add(new VarInsnNode(parsedSharedVariable.parameter.getType().getOpcode(54), parsedSharedVariable.sharedVariable.getVariableIndex()));
         }

         for (MethodInsnNode transformerCall : transformerMethodCalls) {
            transformerCall.desc = transformerMethod.desc;
            transformedMethod.instructions.insertBefore(transformerCall, ASMUtils.cloneInsnList(before));
            transformedMethod.instructions.insert(transformerCall, ASMUtils.cloneInsnList(after));
         }
      }
   }

   private SharedVariableAttribute getAttribute(MethodNode methodNode) {
      if (methodNode.attrs == null) {
         methodNode.attrs = new ArrayList();
      }

      attribute = null;

      for (Attribute attr : methodNode.attrs) {
         if (attr instanceof SharedVariableAttribute attribute) {
            break;
         }

         if (attr.type.equals("ClassTransformSharedVariable")) {
            SharedVariableAttribute newAttr;
            try {
               newAttr = new SharedVariableAttribute(attr);
            } catch (Throwable var7) {
               newAttr = new SharedVariableAttribute();
            }

            methodNode.attrs.remove(attr);
            methodNode.attrs.add(newAttr);
            attribute = newAttr;
            break;
         }
      }

      if (attribute == null) {
         attribute = new SharedVariableAttribute();
         methodNode.attrs.add(attribute);
      }

      return attribute;
   }

   private CSharedCoprocessor.ParsedSharedVariable[] initializeSharedVariables(
      TransformerManager transformerManager, ClassNode transformer, SharedVariableAttribute attribute, MethodNode transformedMethod
   ) {
      List<CSharedCoprocessor.ParsedSharedVariable> parsedSharedVariables = new ArrayList<>();

      for (CoprocessorUtils.AnnotatedParameter parameter : this.parameters) {
         if (parameter != null) {
            CShared annotation = AnnotationParser.parse(CShared.class, transformerManager, AnnotationUtils.listToMap(parameter.getAnnotation().values));
            SharedVariableAttribute.SharedVariable sharedVariable = attribute.getVariableIndex(transformer.name, annotation.value(), annotation.global());
            if (sharedVariable == null) {
               sharedVariable = attribute.addVariable(
                  transformer.name, annotation.value(), ASMUtils.getFreeVarIndex(transformedMethod), parameter.getType(), annotation.global()
               );
               transformedMethod.instructions.insert(this.getDefaultInstructions(parameter.getType(), sharedVariable.getVariableIndex()));
            } else if (!ASMUtils.compareType(sharedVariable.getType(), parameter.getType())) {
               throw new IllegalArgumentException(
                  "Shared variable '" + annotation.value() + "' has the wrong type: " + parameter.getType() + " != " + sharedVariable.getType()
               );
            }

            parsedSharedVariables.add(new CSharedCoprocessor.ParsedSharedVariable(parameter, sharedVariable));
         }
      }

      return parsedSharedVariables.toArray(new CSharedCoprocessor.ParsedSharedVariable[0]);
   }

   private InsnList getDefaultInstructions(Type type, int index) {
      InsnList insns = new InsnList();
      switch (type.getSort()) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
            insns.add(new InsnNode(3));
            break;
         case 6:
            insns.add(new InsnNode(11));
            break;
         case 7:
            insns.add(new InsnNode(9));
            break;
         case 8:
            insns.add(new InsnNode(14));
            break;
         case 9:
         case 10:
            insns.add(new InsnNode(1));
            break;
         default:
            throw new IllegalArgumentException("Unknown type: " + type);
      }

      insns.add(new VarInsnNode(type.getOpcode(54), index));
      return insns;
   }

   private static class ParsedSharedVariable {
      private final CoprocessorUtils.AnnotatedParameter parameter;
      private final SharedVariableAttribute.SharedVariable sharedVariable;

      private ParsedSharedVariable(CoprocessorUtils.AnnotatedParameter parameter, SharedVariableAttribute.SharedVariable sharedVariable) {
         this.parameter = parameter;
         this.sharedVariable = sharedVariable;
      }
   }
}
