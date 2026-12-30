package net.lenni0451.classtransform.transformer.impl.general;

import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InnerClassNode;
import org.objectweb.asm.tree.MethodNode;

public class InnerClassGeneralHandler extends AnnotationHandler {
   @Override
   public void transform(TransformerManager transformerManager, ClassNode injectedClass, ClassNode transformer) {
      ClassNode fInjectedClass = ASMUtils.cloneClass(injectedClass);
      ClassNode fTransformer = ASMUtils.cloneClass(transformer);
      boolean hasInnerClasses = false;

      for (InnerClassNode innerClass : transformer.innerClasses) {
         if (innerClass.outerName == null) {
            hasInnerClasses = true;
            transformerManager.addRawTransformer(ASMUtils.dot(innerClass.name), (tm, transformedClass) -> {
               for (FieldNode field : transformedClass.fields) {
                  field.access = ASMUtils.setAccess(field.access, 1);
               }

               for (MethodNode method : transformedClass.methods) {
                  method.access = ASMUtils.setAccess(method.access, 1);
               }

               transformedClass.access = ASMUtils.setAccess(transformedClass.access, 1);
               transformedClass.outerClass = null;
               MapRemapper remapper = new MapRemapper();
               remapper.addClassMapping(fTransformer.name, fInjectedClass.name);
               SyntheticMethodGeneralHandler.fillSyntheticMappings(fTransformer, fInjectedClass, remapper);
               return Remapper.remap(transformedClass, remapper);
            });
         }
      }

      if (hasInnerClasses) {
         this.makeFieldsPublic(transformer);
         this.makeMethodsPublic(transformer);
      }
   }

   private void makeFieldsPublic(ClassNode transformer) {
      for (FieldNode field : transformer.fields) {
         field.access = ASMUtils.setAccess(field.access, 1);
         AnnotationUtils.findAnnotation(field, CShadow.class).ifPresent(annotation -> {
            Map<String, Object> values = AnnotationUtils.listToMap(annotation.values);
            values.put("makePublic", true);
            annotation.values = AnnotationUtils.mapToList(values);
         });
      }
   }

   private void makeMethodsPublic(ClassNode transformer) {
      for (MethodNode method : transformer.methods) {
         method.access = ASMUtils.setAccess(method.access, 1);
         method.access &= -65;
         AnnotationUtils.findAnnotation(method, CShadow.class).ifPresent(annotation -> {
            Map<String, Object> values = AnnotationUtils.listToMap(annotation.values);
            values.put("makePublic", true);
            annotation.values = AnnotationUtils.mapToList(values);
         });
      }
   }
}
