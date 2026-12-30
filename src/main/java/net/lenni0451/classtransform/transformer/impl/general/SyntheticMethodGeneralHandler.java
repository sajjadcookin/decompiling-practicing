package net.lenni0451.classtransform.transformer.impl.general;

import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class SyntheticMethodGeneralHandler extends AnnotationHandler {
   static void fillSyntheticMappings(ClassNode source, ClassNode target, MapRemapper remapper) {
      for (MethodNode method : source.methods) {
         if ((method.access & 4096) != 0) {
            String newName = getUniqueName(target, source, method);
            remapper.addMethodMapping(source.name, method.name, method.desc, newName);
         }
      }
   }

   private static String getUniqueName(ClassNode target, ClassNode owner, MethodNode method) {
      int id = 0;

      String current;
      do {
         current = method.name + "$" + getSimpleName(owner) + id;
      } while (ASMUtils.hasMethod(target, current, method.desc));

      return current;
   }

   private static String getSimpleName(ClassNode node) {
      int index = node.name.lastIndexOf(47);
      return index == -1 ? node.name : node.name.substring(index + 1);
   }

   @Override
   public void transform(TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer) {
      MapRemapper remapper = new MapRemapper();
      fillSyntheticMappings(transformer, transformedClass, remapper);
      ClassNode remapped = Remapper.remap(transformer, remapper);
      Remapper.merge(transformer, remapped);
   }
}
