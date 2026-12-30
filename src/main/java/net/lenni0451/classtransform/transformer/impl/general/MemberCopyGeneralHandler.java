package net.lenni0451.classtransform.transformer.impl.general;

import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.transformer.impl.general.membercopy.FieldMerger;
import net.lenni0451.classtransform.transformer.impl.general.membercopy.InitializerMerger;
import net.lenni0451.classtransform.transformer.impl.general.membercopy.InterfaceMerger;
import net.lenni0451.classtransform.transformer.impl.general.membercopy.MethodMerger;
import org.objectweb.asm.tree.ClassNode;

public class MemberCopyGeneralHandler extends AnnotationHandler {
   private final boolean pre;

   public MemberCopyGeneralHandler(boolean pre) {
      this.pre = pre;
   }

   @Override
   public void transform(TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer) {
      if (this.pre) {
         InterfaceMerger.mergeInterfaces(transformedClass, transformer);
         FieldMerger.mergeFields(transformedClass, transformer);
         InitializerMerger.mergeInitializers(transformedClass, transformer);
      } else {
         MethodMerger.mergeMethods(transformedClass, transformer);
      }
   }
}
