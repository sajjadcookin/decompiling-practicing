package net.lenni0451.classtransform.transformer.impl;

import java.util.Map;
import java.util.Map.Entry;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.transformer.AnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public class CShadowAnnotationHandler extends AnnotationHandler {
   @Override
   public void transform(TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer) {
      for (MethodNode method : transformer.methods) {
         for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof FieldInsnNode fieldInsn) {
               FieldNode field = ASMUtils.getField(transformer, fieldInsn.name, fieldInsn.desc);
               if (field != null && this.hasAnnotation(field, CShadow.class)) {
                  Map<String, String> mappedTarget = transformerManager.getMapper().getRemapper().getMappings();
                  String mappedName = null;

                  for (Entry<String, String> entry : mappedTarget.entrySet()) {
                     if (entry.getValue().equals(transformedClass.name)) {
                        mappedName = entry.getKey();
                        break;
                     }
                  }

                  String mappedDesc = null;
                  if (fieldInsn.desc.length() <= 2) {
                     mappedDesc = fieldInsn.desc;
                  } else {
                     String targetDesc = fieldInsn.desc.substring(1, fieldInsn.desc.length() - 1);

                     for (Entry<String, String> entryx : mappedTarget.entrySet()) {
                        if (entryx.getValue().equals(targetDesc)) {
                           mappedDesc = entryx.getKey();
                           break;
                        }
                     }

                     if (mappedDesc == null) {
                        mappedDesc = targetDesc;
                     }

                     mappedDesc = "L" + mappedDesc + ";";
                  }

                  String fieldName = transformerManager.getMapper().getRemapper().getMappings().get(mappedName + "." + fieldInsn.name + ":" + mappedDesc);
                  if (fieldName == null) {
                     fieldName = fieldInsn.name;
                  }

                  fieldInsn.name = fieldName;
                  fieldInsn.owner = transformedClass.name;
               }
            }
         }
      }
   }

   private boolean hasAnnotation(FieldNode field, Class<?> annotationClass) {
      if (field.visibleAnnotations != null) {
         for (AnnotationNode annotation : field.visibleAnnotations) {
            if (annotation.desc.equals("L" + annotationClass.getName().replace('.', '/') + ";")) {
               return true;
            }
         }
      }

      if (field.invisibleAnnotations != null) {
         for (AnnotationNode annotationx : field.invisibleAnnotations) {
            if (annotationx.desc.equals("L" + annotationClass.getName().replace('.', '/') + ";")) {
               return true;
            }
         }
      }

      return false;
   }
}
