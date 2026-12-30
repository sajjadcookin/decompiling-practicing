package net.lenni0451.classtransform.transformer.impl.general.membercopy;

import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class MethodMerger {
   public static void mergeMethods(ClassNode transformedClass, ClassNode transformer) {
      for (MethodNode method : transformer.methods) {
         if (!method.name.startsWith("<") && !AnnotationUtils.hasAnnotation(method, CASM.class)) {
            if (ASMUtils.hasMethod(transformedClass, method.name, method.desc)) {
            }

            Remapper.remapAndAdd(transformer, transformedClass, method);
         }
      }
   }
}
