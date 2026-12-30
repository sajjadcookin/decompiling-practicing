package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.injection.CModifyConstant;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.IParsedAnnotation;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CModifyConstantAnnotationHandler extends RemovingTargetAnnotationHandler<CModifyConstant> implements IInjectionTarget {
   public CModifyConstantAnnotationHandler() {
      super(CModifyConstant.class, CModifyConstant::method);
   }

   public void transform(
      CModifyConstant annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      AnnotationCoprocessorList coprocessors = transformerManager.getCoprocessors();
      transformerMethod = coprocessors.preprocess(transformerManager, transformedClass, target, transformer, transformerMethod);
      IParsedAnnotation parsedAnnotation = (IParsedAnnotation)annotation;
      boolean hasNullValue = parsedAnnotation.wasSet("nullValue");
      boolean hasIntValue = parsedAnnotation.wasSet("intValue");
      boolean hasLongValue = parsedAnnotation.wasSet("longValue");
      boolean hasFloatValue = parsedAnnotation.wasSet("floatValue");
      boolean hasDoubleValue = parsedAnnotation.wasSet("doubleValue");
      boolean hasStringValue = parsedAnnotation.wasSet("stringValue");
      boolean hasTypeValue = parsedAnnotation.wasSet("typeValue");
      if (this.getTrueCount(hasNullValue, hasIntValue, hasLongValue, hasFloatValue, hasDoubleValue, hasStringValue, hasTypeValue) != 1) {
         throw new TransformerException(transformerMethod, transformer, "must have exactly one target constant");
      } else {
         Type constantType;
         if (hasNullValue) {
            constantType = null;
         } else if (hasIntValue) {
            constantType = Type.INT_TYPE;
         } else if (hasLongValue) {
            constantType = Type.LONG_TYPE;
         } else if (hasFloatValue) {
            constantType = Type.FLOAT_TYPE;
         } else if (hasDoubleValue) {
            constantType = Type.DOUBLE_TYPE;
         } else if (hasStringValue) {
            constantType = Types.type(String.class);
         } else {
            if (!hasTypeValue) {
               throw new IllegalStateException("Unknown return type wanted because of unknown constant. If you see this, please report this to the developer.");
            }

            constantType = Types.type(Class.class);
         }

         if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
            throw TransformerException.wrongStaticAccess(transformerMethod, transformer, Modifier.isStatic(target.access));
         } else {
            Type[] transformerArguments = Types.argumentTypes(transformerMethod.desc);
            if (constantType != null) {
               if (transformerArguments.length != 0 && (transformerArguments.length != 1 || !transformerArguments[0].equals(constantType))) {
                  throw new TransformerException(transformerMethod, transformer, "must have no arguments or the constant as argument")
                     .help(Codifier.of(transformerMethod).param(null).param(constantType));
               }

               if (!Types.returnType(transformerMethod.desc).equals(constantType)) {
                  throw new TransformerException(transformerMethod, transformer, "must have return type of modified constant")
                     .help(Codifier.of(transformerMethod).returnType(constantType));
               }
            } else {
               if (transformerArguments.length != 0) {
                  throw new TransformerException(transformerMethod, transformer, "must have no arguments").help(Codifier.of(transformerMethod).param(null));
               }

               Type methodReturnType = Types.returnType(transformerMethod.desc);
               if (methodReturnType.equals(Type.VOID_TYPE) || methodReturnType.getDescriptor().length() == 1) {
                  throw new TransformerException(transformerMethod, transformer, "must have any object return type")
                     .help(Codifier.of(transformerMethod).returnType(Types.type(Object.class)));
               }
            }

            MethodNode copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CModifyConstant");
            List<AbstractInsnNode> toReplace = new ArrayList<>();

            for (AbstractInsnNode instruction : this.getSlice(transformerManager.getInjectionTargets(), target, annotation.slice())) {
               if (hasNullValue) {
                  if (instruction.getOpcode() == 1 && annotation.nullValue()) {
                     toReplace.add(instruction);
                  }
               } else if (hasIntValue) {
                  Number number = ASMUtils.getNumber(instruction);
                  if ((number instanceof Byte || number instanceof Short || number instanceof Integer) && number.intValue() == annotation.intValue()) {
                     toReplace.add(instruction);
                  }
               } else if (hasLongValue) {
                  Number number = ASMUtils.getNumber(instruction);
                  if (number instanceof Long && number.longValue() == annotation.longValue()) {
                     toReplace.add(instruction);
                  }
               } else if (hasFloatValue) {
                  Number number = ASMUtils.getNumber(instruction);
                  if (number instanceof Float && number.floatValue() == annotation.floatValue()) {
                     toReplace.add(instruction);
                  }
               } else if (hasDoubleValue) {
                  Number number = ASMUtils.getNumber(instruction);
                  if (number instanceof Double && number.doubleValue() == annotation.doubleValue()) {
                     toReplace.add(instruction);
                  }
               } else if (hasStringValue) {
                  if (instruction.getOpcode() == 18 && ((LdcInsnNode)instruction).cst.equals(annotation.stringValue())) {
                     toReplace.add(instruction);
                  }
               } else if (hasTypeValue
                  && instruction.getOpcode() == 18
                  && ((LdcInsnNode)instruction).cst.equals(Types.type(parsedAnnotation.getValues().get("typeValue")))) {
                  toReplace.add(instruction);
               }
            }

            if (toReplace.isEmpty() && !annotation.optional()) {
               throw new TransformerException(transformerMethod, transformer, "target constant could not be found").help("e.g. intValue = 0");
            } else {
               List<MethodInsnNode> transformerMethodCalls = new ArrayList<>();

               for (int i = 0; i < toReplace.size(); i++) {
                  AbstractInsnNode instructionx = toReplace.get(i);
                  if (annotation.ordinal() == -1 || i == annotation.ordinal()) {
                     MethodInsnNode invoke;
                     if (!Modifier.isStatic(transformerMethod.access)) {
                        target.instructions.insertBefore(instructionx, new VarInsnNode(25, 0));
                        invoke = new MethodInsnNode(
                           Modifier.isInterface(transformedClass.access) ? 185 : 182, transformedClass.name, transformerMethod.name, transformerMethod.desc
                        );
                     } else {
                        invoke = new MethodInsnNode(
                           184, transformedClass.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(transformedClass.access)
                        );
                     }

                     if (transformerArguments.length == 1) {
                        target.instructions.insert(instructionx, invoke);
                     } else {
                        target.instructions.set(instructionx, invoke);
                     }

                     transformerMethodCalls.add(invoke);
                  }
               }

               coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
            }
         }
      }
   }

   private int getTrueCount(boolean... booleans) {
      int count = 0;

      for (boolean b : booleans) {
         if (b) {
            count++;
         }
      }

      return count;
   }

   @Override
   public List<AbstractInsnNode> getTargets(Map<String, IInjectionTarget> injectionTargets, MethodNode method, CTarget target, CSlice slice) {
      return null;
   }
}
