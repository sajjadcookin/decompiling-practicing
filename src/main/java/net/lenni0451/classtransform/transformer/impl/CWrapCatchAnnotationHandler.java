package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.injection.CWrapCatch;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.CTargetImpl;
import net.lenni0451.classtransform.utils.Codifier;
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
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CWrapCatchAnnotationHandler extends RemovingTargetAnnotationHandler<CWrapCatch> {
   public CWrapCatchAnnotationHandler() {
      super(CWrapCatch.class, CWrapCatch::value);
   }

   public void transform(
      CWrapCatch annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      AnnotationCoprocessorList coprocessors = transformerManager.getCoprocessors();
      transformerMethod = coprocessors.preprocess(transformerManager, transformedClass, target, transformer, transformerMethod);
      if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
         throw TransformerException.wrongStaticAccess(transformerMethod, transformer, Modifier.isStatic(target.access));
      } else {
         Type[] args = Types.argumentTypes(transformerMethod.desc);
         Type returnType = Types.returnType(transformerMethod.desc);
         if (args.length != 1) {
            throw new TransformerException(transformerMethod, transformer, "must have one argument (Exception to catch)")
               .help(Codifier.of(transformerMethod).params(null, Types.type(Exception.class)));
         } else {
            MethodNode copiedTransformerMethod = null;
            List<MethodInsnNode> transformerMethodCalls = new ArrayList<>();
            if (annotation.target().isEmpty()) {
               Type targetReturnType = Types.returnType(target.desc);
               if (!ASMUtils.compareType(targetReturnType, returnType)) {
                  throw new TransformerException(transformerMethod, transformer, "must have the same return type as the target method")
                     .help(Codifier.of(transformerMethod).returnType(targetReturnType));
               }

               boolean cast = !targetReturnType.equals(returnType);
               Type exceptionType = args[0];
               copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CWrapCatch");
               LabelNode start = new LabelNode();
               LabelNode end_handler = new LabelNode();
               target.instructions.insertBefore(target.instructions.getFirst(), start);
               target.instructions.add(end_handler);
               MethodInsnNode transformerCall;
               if (Modifier.isStatic(target.access)) {
                  transformerCall = new MethodInsnNode(
                     184, transformedClass.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(transformedClass.access)
                  );
               } else {
                  target.instructions.add(new VarInsnNode(25, 0));
                  target.instructions.add(new InsnNode(95));
                  transformerCall = new MethodInsnNode(
                     Modifier.isInterface(transformedClass.access) ? 185 : 182, transformedClass.name, transformerMethod.name, transformerMethod.desc
                  );
               }

               target.instructions.add(transformerCall);
               if (cast) {
                  target.instructions.add(new TypeInsnNode(192, Types.returnType(target.desc).getInternalName()));
               }

               target.instructions.add(new InsnNode(ASMUtils.getReturnOpcode(returnType)));
               target.tryCatchBlocks.add(new TryCatchBlockNode(start, end_handler, end_handler, exceptionType.getInternalName()));
               transformerMethodCalls.add(transformerCall);
            } else {
               Map<String, IInjectionTarget> injectionTargets = transformerManager.getInjectionTargets();

               for (AbstractInsnNode instruction : injectionTargets.get("INVOKE")
                  .getTargets(injectionTargets, target, CTargetImpl.invoke(annotation.target(), annotation.ordinal()), annotation.slice())) {
                  Type instructionReturnType = Types.returnType(((MethodInsnNode)instruction).desc);
                  if (!ASMUtils.compareType(instructionReturnType, returnType)) {
                     throw new TransformerException(transformerMethod, transformer, "must have the same return type as the target instruction")
                        .help(Codifier.of(transformerMethod).returnType(instructionReturnType));
                  }

                  boolean castx = !instructionReturnType.equals(returnType);
                  Type exceptionTypex = args[0];
                  if (copiedTransformerMethod == null) {
                     copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CWrapCatch");
                  }

                  InsnList insertAfter = new InsnList();
                  LabelNode startx = new LabelNode();
                  LabelNode endHandler = new LabelNode();
                  LabelNode jumpAfter = new LabelNode();
                  target.instructions.insertBefore(instruction, startx);
                  insertAfter.add(new JumpInsnNode(167, jumpAfter));
                  insertAfter.add(endHandler);
                  MethodInsnNode transformerCallx;
                  if (Modifier.isStatic(target.access)) {
                     transformerCallx = new MethodInsnNode(
                        184, transformedClass.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(transformedClass.access)
                     );
                  } else {
                     insertAfter.add(new VarInsnNode(25, 0));
                     insertAfter.add(new InsnNode(95));
                     transformerCallx = new MethodInsnNode(
                        Modifier.isInterface(transformedClass.access) ? 185 : 182, transformedClass.name, transformerMethod.name, transformerMethod.desc
                     );
                  }

                  insertAfter.add(transformerCallx);
                  if (castx) {
                     insertAfter.add(new TypeInsnNode(192, Types.returnType(target.desc).getInternalName()));
                  }

                  insertAfter.add(new InsnNode(ASMUtils.getReturnOpcode(returnType)));
                  insertAfter.add(jumpAfter);
                  target.instructions.insert(instruction, insertAfter);
                  target.tryCatchBlocks.add(new TryCatchBlockNode(startx, endHandler, endHandler, exceptionTypex.getInternalName()));
                  transformerMethodCalls.add(transformerCallx);
               }
            }

            coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
         }
      }
   }
}
