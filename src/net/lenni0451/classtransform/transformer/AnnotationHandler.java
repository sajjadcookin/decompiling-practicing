package net.lenni0451.classtransform.transformer;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.InjectionInfo;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.AnnotationParser;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public abstract class AnnotationHandler {
   public abstract void transform(TransformerManager var1, ClassNode var2, ClassNode var3);

   protected <T extends Annotation> T getAnnotation(Class<T> annotationClass, ClassNode classNode, TransformerManager transformerManager) {
      T annotation = this.getAnnotation(annotationClass, classNode.visibleAnnotations, transformerManager);
      if (annotation == null) {
         annotation = this.getAnnotation(annotationClass, classNode.invisibleAnnotations, transformerManager);
      }

      return annotation;
   }

   protected <T extends Annotation> T getAnnotation(Class<T> annotationClass, FieldNode field, TransformerManager transformerManager) {
      T annotation = this.getAnnotation(annotationClass, field.visibleAnnotations, transformerManager);
      if (annotation == null) {
         annotation = this.getAnnotation(annotationClass, field.invisibleAnnotations, transformerManager);
      }

      return annotation;
   }

   protected <T extends Annotation> T getAnnotation(Class<T> annotationClass, MethodNode method, TransformerManager transformerManager) {
      T annotation = this.getAnnotation(annotationClass, method.visibleAnnotations, transformerManager);
      if (annotation == null) {
         annotation = this.getAnnotation(annotationClass, method.invisibleAnnotations, transformerManager);
      }

      return annotation;
   }

   protected <T extends Annotation> T getAnnotation(Class<T> annotationClass, List<AnnotationNode> annotations, TransformerManager transformerManager) {
      if (annotations != null) {
         for (AnnotationNode annotation : annotations) {
            if (annotation.desc.equals(Types.typeDescriptor(annotationClass))) {
               return AnnotationParser.parse(annotationClass, transformerManager, AnnotationUtils.listToMap(annotation.values));
            }
         }
      }

      return null;
   }

   protected void prepareForCopy(ClassNode transformer, FieldNode field) {
      AnnotationNode injectionInfo = new AnnotationNode(Types.typeDescriptor(InjectionInfo.class));
      injectionInfo.values = Arrays.asList("transformer", transformer.name, "originalName", field.name + ":" + field.desc);
      if (field.invisibleAnnotations == null) {
         field.invisibleAnnotations = new ArrayList();
      }

      field.invisibleAnnotations.add(injectionInfo);
   }

   protected void prepareForCopy(ClassNode transformer, MethodNode method) {
      AnnotationNode injectionInfo = new AnnotationNode(Types.typeDescriptor(InjectionInfo.class));
      injectionInfo.values = Arrays.asList("transformer", transformer.name, "originalName", method.name + method.desc);
      if (method.invisibleAnnotations == null) {
         method.invisibleAnnotations = new ArrayList();
      }

      method.invisibleAnnotations.add(injectionInfo);
   }

   protected MethodNode renameAndCopy(MethodNode injectionMethod, MethodNode targetMethod, ClassNode transformer, ClassNode transformedClass, String extra) {
      this.prepareForCopy(transformer, injectionMethod);
      int i = 0;
      String baseName = injectionMethod.name + "$" + targetMethod.name.replaceAll("[<>]", "") + "$" + extra;

      do {
         injectionMethod.name = baseName + i++;
      } while (this.hasMethod(transformer, injectionMethod.name));

      return Remapper.remapAndAdd(transformer, transformer, injectionMethod);
   }

   private boolean hasMethod(ClassNode node, String name) {
      for (MethodNode method : node.methods) {
         if (method.name.equals(name)) {
            return true;
         }
      }

      return false;
   }
}
