package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.injection.CRedirect;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.transformer.coprocessor.AnnotationCoprocessorList;
import net.lenni0451.classtransform.transformer.impl.redirect.CRedirectField;
import net.lenni0451.classtransform.transformer.impl.redirect.CRedirectInvoke;
import net.lenni0451.classtransform.transformer.impl.redirect.CRedirectNew;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class CRedirectAnnotationHandler extends RemovingTargetAnnotationHandler<CRedirect> {
   private final CRedirectInvoke redirectInvoke = new CRedirectInvoke();
   private final CRedirectField redirectField = new CRedirectField();
   private final CRedirectNew redirectNew = new CRedirectNew();

   public CRedirectAnnotationHandler() {
      super(CRedirect.class, CRedirect::method);
   }

   public void transform(
      CRedirect annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      try {
         AnnotationCoprocessorList coprocessors = transformerManager.getCoprocessors();
         transformerMethod = coprocessors.preprocess(transformerManager, transformedClass, target, transformer, transformerMethod);
         Map<String, IInjectionTarget> injectionTargets = transformerManager.getInjectionTargets();
         IInjectionTarget injectionTarget = injectionTargets.get(annotation.target().value().toUpperCase(Locale.ROOT));
         if (injectionTarget == null) {
            TransformerManager.g(
               "[CRedirectAnnotationHandler] Invalid target '"
                  + annotation.target().target()
                  + "' for method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + TransformerManager.modsList
            );
            return;
         }

         if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
            TransformerManager.g(
               "[CRedirectAnnotationHandler] Wrong static access for method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + ". Expected static="
                  + Modifier.isStatic(target.access)
                  + TransformerManager.modsList
            );
            return;
         }

         List<AbstractInsnNode> injectionInstructions = injectionTarget.getTargets(injectionTargets, target, annotation.target(), annotation.slice());
         if (injectionInstructions == null) {
            TransformerManager.g(
               "[CRedirectAnnotationHandler] Invalid member declaration '"
                  + annotation.target().target()
                  + "' for method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + TransformerManager.modsList
            );
            return;
         }

         if (injectionInstructions.isEmpty() && !annotation.target().optional()) {
            TransformerManager.g(
               "[CRedirectAnnotationHandler] Target '"
                  + annotation.target().target()
                  + "' could not be found for method "
                  + transformerMethod.name
                  + " in "
                  + transformer.name
                  + TransformerManager.modsList
            );
            return;
         }

         List<MethodInsnNode> transformerMethodCalls = new ArrayList<>();
         MethodNode copiedTransformerMethod = this.renameAndCopy(transformerMethod, target, transformer, transformedClass, "CRedirect");

         for (AbstractInsnNode injectionInstruction : injectionInstructions) {
            if (injectionInstruction instanceof MethodInsnNode) {
               if (injectionInstruction.getOpcode() == 183 && ((MethodInsnNode)injectionInstruction).name.equals("<init>")) {
                  this.redirectNew.inject(transformedClass, target, transformer, transformerMethod, injectionInstruction, transformerMethodCalls);
               } else {
                  this.redirectInvoke.inject(transformedClass, target, transformer, transformerMethod, injectionInstruction, transformerMethodCalls);
               }
            } else if (injectionInstruction instanceof FieldInsnNode) {
               this.redirectField.inject(transformedClass, target, transformer, transformerMethod, injectionInstruction, transformerMethodCalls);
            } else {
               TransformerManager.g(
                  "[CRedirectAnnotationHandler] Invalid target type '"
                     + annotation.target().value()
                     + "' for method "
                     + transformerMethod.name
                     + " in "
                     + transformer.name
                     + ". Expected INVOKE, FIELD, or NEW"
                     + TransformerManager.modsList
               );
            }
         }

         coprocessors.postprocess(transformerManager, transformedClass, target, transformerMethodCalls, transformer, copiedTransformerMethod);
      } catch (Exception var15) {
         TransformerManager.g(
            "[CRedirectAnnotationHandler] Failed to redirect for method "
               + transformerMethod.name
               + " in "
               + transformer.name
               + " : "
               + var15.getMessage()
               + TransformerManager.modsList
         );
      }
   }
}
