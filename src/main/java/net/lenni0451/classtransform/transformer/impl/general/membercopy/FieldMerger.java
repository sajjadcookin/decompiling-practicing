package net.lenni0451.classtransform.transformer.impl.general.membercopy;

import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;

public class FieldMerger {
   public static void mergeFields(ClassNode transformedClass, ClassNode transformer) {
      for (FieldNode field : transformer.fields) {
         if (ASMUtils.hasField(transformedClass, field.name, field.desc)) {
         }

         Remapper.remapAndAdd(transformer, transformedClass, field);
      }
   }
}
