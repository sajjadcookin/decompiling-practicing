package net.lenni0451.classtransform.utils;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CoprocessorUtils {
   public static CoprocessorUtils.AnnotatedParameter[] getAnnotatedParameters(MethodNode methodNode, Class<?> annotationClass) {
      Optional<AnnotationNode[]> optionalAnnotations = AnnotationUtils.findParameterAnnotations(methodNode, annotationClass);
      if (!optionalAnnotations.isPresent()) {
         return null;
      } else {
         AnnotationNode[] annotations = optionalAnnotations.get();
         Type[] types = Types.argumentTypes(methodNode.desc);
         int[] indices = ASMUtils.getParameterIndices(methodNode);
         if (types.length != annotations.length) {
            throw new RuntimeException("Parameter count does not match annotation count");
         } else {
            CoprocessorUtils.AnnotatedParameter[] annotatedParameters = new CoprocessorUtils.AnnotatedParameter[annotations.length];
            int x = 0;

            for (int i = 0; i < annotations.length; i++) {
               AnnotationNode annotation = annotations[i];
               if (annotation != null) {
                  String name = null;
                  if (methodNode.localVariables != null) {
                     for (LocalVariableNode localVariable : methodNode.localVariables) {
                        if (localVariable.index == indices[i]) {
                           name = localVariable.name;
                           break;
                        }
                     }
                  }

                  annotatedParameters[i] = new CoprocessorUtils.AnnotatedParameter(x++, indices[i], name, types[i], annotation);
               }
            }

            return annotatedParameters;
         }
      }
   }

   public static void mergeParametersToArray(MethodNode methodNode, CoprocessorUtils.AnnotatedParameter[] annotatedParameters) {
      Type[] types = Types.argumentTypes(methodNode.desc);
      int[] typeIndices = ASMUtils.getParameterIndices(methodNode);
      Map<Integer, Integer> indexMappings = new HashMap<>();
      Map<Integer, CoprocessorUtils.AnnotatedParameter> arrayMappings = new HashMap<>();
      List<Integer> parametersToRemove = new ArrayList<>();
      int currentIndex = Modifier.isStatic(methodNode.access) ? 0 : 1;

      for (int i = 0; i < types.length; i++) {
         Type type = types[i];
         int index = typeIndices[i];
         CoprocessorUtils.AnnotatedParameter parameter = annotatedParameters[i];
         if (parameter == null) {
            indexMappings.put(index, currentIndex);
            currentIndex += type.getSize();
         } else {
            parametersToRemove.add(i);
            arrayMappings.put(index, parameter);
         }
      }

      ASMUtils.removeParameters(methodNode, parametersToRemove.stream().mapToInt(ix -> ix).toArray());
      ASMUtils.addParameters(methodNode, Types.type(Object[].class));

      for (AbstractInsnNode insn : methodNode.instructions.toArray()) {
         if (insn instanceof VarInsnNode varInsnNode) {
            if (indexMappings.containsKey(varInsnNode.var)) {
               varInsnNode.var = indexMappings.get(varInsnNode.var);
            } else if (arrayMappings.containsKey(varInsnNode.var)) {
               CoprocessorUtils.AnnotatedParameter parameter = arrayMappings.get(varInsnNode.var);
               InsnList insns = new InsnList();
               if (varInsnNode.getOpcode() >= 54 && varInsnNode.getOpcode() <= 58) {
                  AbstractInsnNode objectCast = ASMUtils.getPrimitiveToObject(parameter.type);
                  if (objectCast != null) {
                     insns.add(objectCast);
                  }

                  insns.add(new VarInsnNode(25, currentIndex));
                  insns.add(new InsnNode(95));
                  insns.add(ASMUtils.intPush(parameter.annotationIndex));
                  insns.add(new InsnNode(95));
                  insns.add(new InsnNode(83));
               } else {
                  if (varInsnNode.getOpcode() < 21 || varInsnNode.getOpcode() > 25) {
                     throw new IllegalStateException("Unknown var insn opcode: " + varInsnNode.getOpcode());
                  }

                  insns.add(new VarInsnNode(25, currentIndex));
                  insns.add(ASMUtils.intPush(parameter.annotationIndex));
                  insns.add(new InsnNode(50));
                  insns.add(ASMUtils.getCast(parameter.type));
               }

               methodNode.instructions.insert(varInsnNode, insns);
               methodNode.instructions.remove(varInsnNode);
            }
         } else if (insn instanceof IincInsnNode iincInsnNode) {
            if (indexMappings.containsKey(iincInsnNode.var)) {
               iincInsnNode.var = indexMappings.get(iincInsnNode.var);
            } else if (arrayMappings.containsKey(iincInsnNode.var)) {
               CoprocessorUtils.AnnotatedParameter parameter = arrayMappings.get(iincInsnNode.var);
               InsnList insns = new InsnList();
               insns.add(new VarInsnNode(25, currentIndex));
               insns.add(ASMUtils.intPush(parameter.annotationIndex));
               insns.add(new InsnNode(92));
               insns.add(new InsnNode(50));
               insns.add(ASMUtils.getCast(Type.INT_TYPE));
               insns.add(ASMUtils.intPush(iincInsnNode.incr));
               insns.add(new InsnNode(96));
               insns.add(ASMUtils.getPrimitiveToObject(Type.INT_TYPE));
               insns.add(new InsnNode(83));
               methodNode.instructions.insert(iincInsnNode, insns);
               methodNode.instructions.remove(iincInsnNode);
            }
         }
      }
   }

   public static class AnnotatedParameter {
      private final int annotationIndex;
      private final int index;
      private final String name;
      private final Type type;
      private final AnnotationNode annotation;

      private AnnotatedParameter(int annotationIndex, int index, String name, Type type, AnnotationNode annotation) {
         this.annotationIndex = annotationIndex;
         this.index = index;
         this.name = name;
         this.type = type;
         this.annotation = annotation;
      }

      public int getAnnotationIndex() {
         return this.annotationIndex;
      }

      public int getIndex() {
         return this.index;
      }

      public String getName() {
         return this.name;
      }

      public Type getType() {
         return this.type;
      }

      public AnnotationNode getAnnotation() {
         return this.annotation;
      }
   }
}
