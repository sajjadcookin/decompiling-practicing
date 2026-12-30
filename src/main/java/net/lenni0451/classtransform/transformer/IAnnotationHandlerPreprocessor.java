package net.lenni0451.classtransform.transformer;

import org.objectweb.asm.tree.ClassNode;

@FunctionalInterface
public interface IAnnotationHandlerPreprocessor {
   void process(ClassNode var1);

   default ClassNode replace(ClassNode node) {
      return node;
   }
}
