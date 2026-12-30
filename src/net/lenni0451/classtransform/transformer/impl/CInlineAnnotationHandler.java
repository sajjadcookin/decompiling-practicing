package net.lenni0451.classtransform.transformer.impl;

import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.utils.MethodInliner;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class CInlineAnnotationHandler extends AnnotationHandler {
   @Override
   public void transform(TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer) {
      for (MethodNode methodNode : transformedClass.methods.stream().filter(AnnotationUtils::matchesAnnotation).toList()) {
         MethodInliner.wrappedInline(transformedClass, methodNode, transformedClass.name);
      }
   }
}
