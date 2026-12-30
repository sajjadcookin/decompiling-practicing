package net.lenni0451.classtransform.transformer.coprocessor.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CLocalVariable;
import net.lenni0451.classtransform.transformer.IAnnotationCoprocessor;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.CoprocessorUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.AnnotationParser;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.annotations.IParsedAnnotation;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CLocalVariableCoprocessor implements IAnnotationCoprocessor {
   private CoprocessorUtils.AnnotatedParameter[] parameters;
   private boolean isAnyModifiable;

   @Override
   public MethodNode preprocess(
      TransformerManager transformerManager, ClassNode transformedClass, MethodNode transformedMethod, ClassNode transformer, MethodNode transformerMethod
   ) {
      this.parameters = CoprocessorUtils.getAnnotatedParameters(transformerMethod, CLocalVariable.class);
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
         CLocalVariableCoprocessor.LocalVariable[] localVariables = this.getLocalVariables(transformerManager, transformedMethod);
         int targetArrayIndex = ASMUtils.getFreeVarIndex(transformedMethod);
         InsnList before = new InsnList();
         InsnList after = new InsnList();
         before.add(ASMUtils.intPush(localVariables.length));
         before.add(new TypeInsnNode(189, Types.internalName(Object.class)));
         if (this.isAnyModifiable) {
            before.add(new InsnNode(89));
            before.add(new VarInsnNode(58, targetArrayIndex));
         }

         for (int i = 0; i < localVariables.length; i++) {
            CLocalVariableCoprocessor.LocalVariable localVariable = localVariables[i];
            before.add(new InsnNode(89));
            before.add(ASMUtils.intPush(i));
            before.add(new VarInsnNode(localVariable.type.getOpcode(21), localVariable.variableIndex));
            AbstractInsnNode cast = ASMUtils.getPrimitiveToObject(localVariable.parameter.getType());
            if (cast != null) {
               before.add(cast);
            }

            before.add(new InsnNode(83));
         }

         if (this.isAnyModifiable) {
            for (int i = 0; i < localVariables.length; i++) {
               CLocalVariableCoprocessor.LocalVariable localVariable = localVariables[i];
               if (localVariable.annotation.modifiable()) {
                  after.add(new VarInsnNode(25, targetArrayIndex));
                  after.add(ASMUtils.intPush(i));
                  after.add(new InsnNode(50));
                  InsnList cast = ASMUtils.getCast(localVariable.parameter.getType());
                  after.add(cast);
                  after.add(new VarInsnNode(localVariable.type.getOpcode(54), localVariable.variableIndex));
               }
            }
         }

         for (MethodInsnNode transformerCall : transformerMethodCalls) {
            transformerCall.desc = transformerMethod.desc;
            transformedMethod.instructions.insertBefore(transformerCall, ASMUtils.cloneInsnList(before));
            transformedMethod.instructions.insert(transformerCall, ASMUtils.cloneInsnList(after));
         }
      }
   }

   private CLocalVariableCoprocessor.LocalVariable[] getLocalVariables(TransformerManager transformerManager, MethodNode methodNode) {
      List<CLocalVariableCoprocessor.LocalVariable> localVariables = new ArrayList<>();

      for (CoprocessorUtils.AnnotatedParameter parameter : this.parameters) {
         if (parameter != null) {
            CLocalVariable annotation = AnnotationParser.parse(
               CLocalVariable.class, transformerManager, AnnotationUtils.listToMap(parameter.getAnnotation().values)
            );
            IParsedAnnotation parsedAnnotation = (IParsedAnnotation)annotation;
            this.isAnyModifiable = this.isAnyModifiable | annotation.modifiable();
            boolean nameSet = parsedAnnotation.wasSet("name");
            boolean ordinalSet = parsedAnnotation.wasSet("ordinal");
            boolean indexSet = parsedAnnotation.wasSet("index");
            Integer variableIndex = null;
            if (nameSet || !ordinalSet && !indexSet && parameter.getName() != null) {
               String name = nameSet ? annotation.name() : parameter.getName();
               if (methodNode.localVariables == null) {
                  if (!indexSet) {
                     throw new IllegalStateException("Local variables are not available to get the index by name");
                  }
               } else {
                  for (LocalVariableNode localVariable : methodNode.localVariables) {
                     if (localVariable.name.equals(name)) {
                        variableIndex = localVariable.index;
                        break;
                     }
                  }
               }
            }

            if (ordinalSet && variableIndex == null) {
               if (methodNode.localVariables == null) {
                  if (!indexSet) {
                     throw new IllegalStateException("Local variables are not available to get the index by ordinal");
                  }
               } else {
                  int ordinal = annotation.ordinal();
                  int i = 0;

                  for (LocalVariableNode localVariablex : methodNode.localVariables) {
                     if (localVariablex.desc.equals(parameter.getType().getDescriptor())) {
                        if (i == ordinal) {
                           variableIndex = localVariablex.index;
                           break;
                        }

                        i++;
                     }
                  }
               }
            }

            if (indexSet && variableIndex == null) {
               variableIndex = annotation.index();
            }

            if (variableIndex == null) {
               throw new IllegalArgumentException("No index, ordinal or name was set for annotated parameter " + parameter.getAnnotationIndex());
            }

            Type variableType = null;
            if (parsedAnnotation.wasSet("loadOpcode")) {
               variableType = this.getType(annotation.loadOpcode());
            } else {
               for (AbstractInsnNode instruction : methodNode.instructions) {
                  if (instruction instanceof VarInsnNode && ((VarInsnNode)instruction).var == variableIndex) {
                     Type opcodeType = this.getType(instruction.getOpcode());
                     if (variableType == null) {
                        variableType = opcodeType;
                     } else if (!opcodeType.equals(variableType)) {
                        throw new IllegalStateException("Local variable " + variableIndex + " has multiple types. Please specify the correct opcode.");
                     }
                  } else if (instruction instanceof IincInsnNode && ((IincInsnNode)instruction).var == variableIndex) {
                     if (variableType == null) {
                        variableType = Type.INT_TYPE;
                     } else if (!Type.INT_TYPE.equals(variableType)) {
                        throw new IllegalStateException("Local variable " + variableIndex + " has multiple types. Please specify the correct opcode.");
                     }
                  }
               }

               if (variableType == null) {
                  throw new IllegalStateException("Local variable " + variableIndex + " could not be resolved");
               }
            }

            localVariables.add(new CLocalVariableCoprocessor.LocalVariable(variableIndex, variableType, parameter, annotation));
         }
      }

      localVariables.sort(Comparator.comparingInt(o -> o.parameter.getAnnotationIndex()));
      return localVariables.toArray(new CLocalVariableCoprocessor.LocalVariable[0]);
   }

   private Type getType(int opcode) {
      switch (opcode) {
         case 21:
         case 54:
            return Type.INT_TYPE;
         case 22:
         case 55:
            return Type.LONG_TYPE;
         case 23:
         case 56:
            return Type.FLOAT_TYPE;
         case 24:
         case 57:
            return Type.DOUBLE_TYPE;
         case 25:
         case 58:
            return Types.type(Object.class);
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         default:
            throw new IllegalStateException("Unknown opcode " + opcode);
      }
   }

   private static class LocalVariable {
      private final int variableIndex;
      private final Type type;
      private final CoprocessorUtils.AnnotatedParameter parameter;
      private final CLocalVariable annotation;

      private LocalVariable(int variableIndex, Type type, CoprocessorUtils.AnnotatedParameter parameter, CLocalVariable annotation) {
         this.variableIndex = variableIndex;
         this.type = type;
         this.parameter = parameter;
         this.annotation = annotation;
      }
   }
}
