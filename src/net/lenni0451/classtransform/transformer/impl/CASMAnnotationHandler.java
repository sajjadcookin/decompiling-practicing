package net.lenni0451.classtransform.transformer.impl;

import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.exceptions.MethodNotFoundException;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.transformer.types.RemovingAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.ClassDefiner;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class CASMAnnotationHandler extends RemovingAnnotationHandler<CASM> {
   private final CASM.Shift shift;

   public CASMAnnotationHandler(CASM.Shift shift) {
      super(CASM.class);
      this.shift = shift;
   }

   public void transform(
      CASM annotation, TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer, MethodNode transformerMethod
   ) {
      if (!Modifier.isStatic(transformerMethod.access)) {
         throw TransformerException.wrongStaticAccess(transformerMethod, transformer, true);
      } else {
         Type[] args = Types.argumentTypes(transformerMethod.desc);
         Type returnType = Types.returnType(transformerMethod.desc);
         if (!returnType.equals(Type.VOID_TYPE)) {
            throw TransformerException.mustReturnVoid(transformerMethod, transformer);
         } else {
            if (annotation.value().length == 0) {
               if (args.length != 1 || !Types.type(ClassNode.class).equals(args[0])) {
                  throw TransformerException.wrongArguments(transformerMethod, transformer, ClassNode.class);
               }

               ClassDefiner<?> classDefiner = this.isolateMethod(transformer, transformerMethod);

               try {
                  Object instance = classDefiner.newInstance();
                  Method isolatedMethod = classDefiner.getClazz().getDeclaredMethod(transformerMethod.name, ClassNode.class);
                  isolatedMethod.setAccessible(true);
                  isolatedMethod.invoke(instance, transformedClass);
               } catch (Throwable var19) {
                  throw new TransformerException(transformerMethod, transformer, "failed to call isolated method (ClassNode)").setCause(var19);
               }
            } else {
               if (args.length != 1 || !Types.type(MethodNode.class).equals(args[0])) {
                  throw TransformerException.wrongArguments(transformerMethod, transformer, MethodNode.class);
               }

               ClassDefiner<?> classDefiner = this.isolateMethod(transformer, transformerMethod);

               for (String targetCombi : annotation.value()) {
                  List<MethodNode> targets = ASMUtils.getMethodsFromCombi(transformedClass, targetCombi);
                  if (targets.isEmpty()) {
                     throw new MethodNotFoundException(transformedClass, transformer, targetCombi);
                  }

                  for (MethodNode target : targets) {
                     try {
                        Object instance = classDefiner.newInstance();
                        Method isolatedMethod = classDefiner.getClazz().getDeclaredMethod(transformerMethod.name, MethodNode.class);
                        isolatedMethod.setAccessible(true);
                        isolatedMethod.invoke(instance, target);
                     } catch (Throwable var18) {
                        throw new TransformerException(transformerMethod, transformer, "failed to call isolated method (MethodNode)").setCause(var18);
                     }
                  }
               }
            }
         }
      }
   }

   public boolean shouldExecute(CASM annotation) {
      return annotation.shift().equals(this.shift);
   }

   private ClassDefiner<?> isolateMethod(ClassNode transformer, MethodNode transformerMethod) {
      try {
         ClassNode classNode = new ClassNode();
         classNode.visit(transformer.version, 1, ClassDefiner.generateClassName("IsolatedASMTransformer"), null, "java/lang/Object", null);
         MethodVisitor init = classNode.visitMethod(1, "<init>", Types.MD_Void, null, null);
         init.visitCode();
         init.visitVarInsn(25, 0);
         init.visitMethodInsn(183, Types.IN_Object, "<init>", Types.MD_Void, false);
         init.visitInsn(177);
         final List<MethodNode> methodsToCopy = new ArrayList<>();
         methodsToCopy.add(transformerMethod);
         MethodVisitor methodVisitor = new MethodVisitor(589824) {
            public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
               if (owner.equals(transformer.name)) {
                  MethodNode method = ASMUtils.getMethod(transformer, name, desc);
                  if (method == null) {
                     throw new IllegalStateException("CASM transformer called method '" + name + "' not found");
                  }

                  methodsToCopy.add(method);
               }
            }

            public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
               if (owner.equals(transformer.name)) {
                  throw new IllegalStateException("CASM transformer must not access fields in the transformer class");
               }
            }

            public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object... bootstrapMethodArguments) {
               if (bootstrapMethodHandle.getOwner().equals(Types.internalName(LambdaMetafactory.class))) {
                  throw new IllegalStateException("CASM transformer can not access LambdaMetafactory");
               }
            }
         };

         while (!methodsToCopy.isEmpty()) {
            List<MethodNode> methods = new ArrayList<>(methodsToCopy);
            methodsToCopy.clear();

            for (MethodNode methodNode : methods) {
               Remapper.remapAndAdd(transformer, classNode, methodNode);
               methodNode.accept(methodVisitor);
            }
         }

         return ClassDefiner.defineAnonymousClass(ASMUtils.toStacklessBytes(classNode));
      } catch (Throwable var9) {
         throw new IllegalStateException("Failed to isolate method '" + transformerMethod.name + "' of transformer '" + transformer.name + "'", var9);
      }
   }
}
