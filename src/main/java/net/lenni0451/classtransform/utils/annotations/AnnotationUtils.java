package net.lenni0451.classtransform.utils.annotations;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.lenni0451.classtransform.annotations.CInline;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.lenni0451.classtransform.annotations.injection.CModifyArgs;
import net.lenni0451.classtransform.annotations.injection.CModifyConstant;
import net.lenni0451.classtransform.annotations.injection.CModifyExpressionValue;
import net.lenni0451.classtransform.annotations.injection.COverride;
import net.lenni0451.classtransform.annotations.injection.CRecordComponent;
import net.lenni0451.classtransform.annotations.injection.CRedirect;
import net.lenni0451.classtransform.annotations.injection.CWrapCatch;
import net.lenni0451.classtransform.annotations.injection.CWrapCondition;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public class AnnotationUtils {
   public static Map<String, Object> listToMap(List<Object> list) {
      Map<String, Object> map = new HashMap<>();
      if (list != null) {
         for (int i = 0; i < list.size(); i += 2) {
            map.put((String)list.get(i), list.get(i + 1));
         }
      }

      return map;
   }

   public static List<Object> mapToList(Map<String, Object> map) {
      List<Object> list = new ArrayList<>();
      if (map != null) {
         for (Entry<String, Object> entry : map.entrySet()) {
            list.add(entry.getKey());
            list.add(entry.getValue());
         }
      }

      return list;
   }

   public static AnnotationNode clone(AnnotationNode node) {
      AnnotationNode clone = new AnnotationNode(node.desc);
      if (node.values != null) {
         clone.values = new ArrayList(node.values);
         List<Object> values = clone.values;
         values.replaceAll(AnnotationUtils::cloneObject);
      }

      return clone;
   }

   private static Object cloneObject(Object object) {
      if (object == null) {
         return null;
      } else if (object instanceof AnnotationNode) {
         return clone((AnnotationNode)object);
      } else if (object.getClass().isArray()) {
         Object clone = Array.newInstance(object.getClass().getComponentType(), Array.getLength(object));

         for (int i = 0; i < Array.getLength(object); i++) {
            Array.set(clone, i, cloneObject(Array.get(object, i)));
         }

         return clone;
      } else if (!(object instanceof List<?> list)) {
         return object;
      } else {
         List<Object> clone = new ArrayList<>(list.size());

         for (Object value : list) {
            clone.add(cloneObject(value));
         }

         return clone;
      }
   }

   public static void forEachVisible(ClassNode classNode, Consumer<AnnotationNode> annotationConsumer) {
      if (classNode.visibleAnnotations != null) {
         for (AnnotationNode annotation : classNode.visibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEachVisible(FieldNode fieldNode, Consumer<AnnotationNode> annotationConsumer) {
      if (fieldNode.visibleAnnotations != null) {
         for (AnnotationNode annotation : fieldNode.visibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEachVisible(MethodNode methodNode, Consumer<AnnotationNode> annotationConsumer) {
      if (methodNode.visibleAnnotations != null) {
         for (AnnotationNode annotation : methodNode.visibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEachInvisible(ClassNode classNode, Consumer<AnnotationNode> annotationConsumer) {
      if (classNode.invisibleAnnotations != null) {
         for (AnnotationNode annotation : classNode.invisibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEachInvisible(FieldNode fieldNode, Consumer<AnnotationNode> annotationConsumer) {
      if (fieldNode.invisibleAnnotations != null) {
         for (AnnotationNode annotation : fieldNode.invisibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEachInvisible(MethodNode methodNode, Consumer<AnnotationNode> annotationConsumer) {
      if (methodNode.invisibleAnnotations != null) {
         for (AnnotationNode annotation : methodNode.invisibleAnnotations) {
            annotationConsumer.accept(annotation);
         }
      }
   }

   public static void forEach(ClassNode classNode, Consumer<AnnotationNode> annotationConsumer) {
      forEachVisible(classNode, annotationConsumer);
      forEachInvisible(classNode, annotationConsumer);
   }

   public static void forEach(FieldNode fieldNode, Consumer<AnnotationNode> annotationConsumer) {
      forEachVisible(fieldNode, annotationConsumer);
      forEachInvisible(fieldNode, annotationConsumer);
   }

   public static void forEach(MethodNode methodNode, Consumer<AnnotationNode> annotationConsumer) {
      forEachVisible(methodNode, annotationConsumer);
      forEachInvisible(methodNode, annotationConsumer);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(ClassNode classNode, Class<?> annotationClass) {
      return findAnnotation(classNode.visibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(ClassNode classNode, String annotationDescriptor) {
      return findAnnotation(classNode.visibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      return findAnnotation(fieldNode.visibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      return findAnnotation(fieldNode.visibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      return findAnnotation(methodNode.visibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findVisibleAnnotation(MethodNode methodNode, String annotationDescriptor) {
      return findAnnotation(methodNode.visibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode[]> findVisibleParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      return findParameterAnnotations(methodNode.visibleParameterAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode[]> findVisibleParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      return findParameterAnnotations(methodNode.visibleParameterAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(ClassNode classNode, Class<?> annotationClass) {
      return findAnnotation(classNode.invisibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(ClassNode classNode, String annotationDescriptor) {
      return findAnnotation(classNode.invisibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      return findAnnotation(fieldNode.invisibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      return findAnnotation(fieldNode.invisibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      return findAnnotation(methodNode.invisibleAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode> findInvisibleAnnotation(MethodNode methodNode, String annotationDescriptor) {
      return findAnnotation(methodNode.invisibleAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode[]> findInvisibleParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      return findParameterAnnotations(methodNode.invisibleParameterAnnotations, annotationClass);
   }

   public static Optional<AnnotationNode[]> findInvisibleParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      return findParameterAnnotations(methodNode.invisibleParameterAnnotations, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findAnnotation(ClassNode classNode, Class<?> annotationClass) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(classNode, annotationClass);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(classNode, annotationClass);
   }

   public static Optional<AnnotationNode> findAnnotation(ClassNode classNode, String annotationDescriptor) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(classNode, annotationDescriptor);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(classNode, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(fieldNode, annotationClass);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(fieldNode, annotationClass);
   }

   public static Optional<AnnotationNode> findAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(fieldNode, annotationDescriptor);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(fieldNode, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(methodNode, annotationClass);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(methodNode, annotationClass);
   }

   public static Optional<AnnotationNode> findAnnotation(MethodNode methodNode, String annotationDescriptor) {
      Optional<AnnotationNode> annotationNode = findVisibleAnnotation(methodNode, annotationDescriptor);
      return annotationNode.isPresent() ? annotationNode : findInvisibleAnnotation(methodNode, annotationDescriptor);
   }

   public static Optional<AnnotationNode[]> findParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      Optional<AnnotationNode[]> annotationNode = findVisibleParameterAnnotations(methodNode, annotationClass);
      return annotationNode.isPresent() ? annotationNode : findInvisibleParameterAnnotations(methodNode, annotationClass);
   }

   public static Optional<AnnotationNode[]> findParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      Optional<AnnotationNode[]> annotationNode = findVisibleParameterAnnotations(methodNode, annotationDescriptor);
      return annotationNode.isPresent() ? annotationNode : findInvisibleParameterAnnotations(methodNode, annotationDescriptor);
   }

   public static Optional<AnnotationNode> findAnnotation(List<AnnotationNode> annotations, Class<?> annotationClass) {
      return findAnnotation(annotations, Types.typeDescriptor(annotationClass));
   }

   public static Optional<AnnotationNode> findAnnotation(List<AnnotationNode> annotations, String annotationDescriptor) {
      if (annotations == null) {
         return Optional.empty();
      } else {
         for (AnnotationNode annotation : annotations) {
            if (annotation.desc.equals(annotationDescriptor)) {
               return Optional.of(annotation);
            }
         }

         return Optional.empty();
      }
   }

   public static Optional<AnnotationNode[]> findParameterAnnotations(List<AnnotationNode>[] annotations, Class<?> annotationClass) {
      return findParameterAnnotations(annotations, Types.typeDescriptor(annotationClass));
   }

   public static Optional<AnnotationNode[]> findParameterAnnotations(List<AnnotationNode>[] annotations, String annotationDescriptor) {
      if (annotations == null) {
         return Optional.empty();
      } else {
         AnnotationNode[] annotationNodes = new AnnotationNode[annotations.length];
         boolean found = false;

         for (int i = 0; i < annotations.length; i++) {
            Optional<AnnotationNode> annotationNode = findAnnotation(annotations[i], annotationDescriptor);
            annotationNodes[i] = annotationNode.orElse(null);
            if (annotationNode.isPresent()) {
               found = true;
            }
         }

         return !found ? Optional.empty() : Optional.of(annotationNodes);
      }
   }

   public static boolean hasVisibleAnnotation(ClassNode classNode, Class<?> annotationClass) {
      return findVisibleAnnotation(classNode, annotationClass).isPresent();
   }

   public static boolean hasVisibleAnnotation(ClassNode classNode, String annotationDescriptor) {
      return findVisibleAnnotation(classNode, annotationDescriptor).isPresent();
   }

   public static boolean hasVisibleAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      return findVisibleAnnotation(fieldNode, annotationClass).isPresent();
   }

   public static boolean hasVisibleAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      return findVisibleAnnotation(fieldNode, annotationDescriptor).isPresent();
   }

   public static boolean hasVisibleAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      return findVisibleAnnotation(methodNode, annotationClass).isPresent();
   }

   public static boolean hasVisibleAnnotation(MethodNode methodNode, String annotationDescriptor) {
      return findVisibleAnnotation(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasVisibleParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      return findVisibleParameterAnnotations(methodNode, annotationClass).isPresent();
   }

   public static boolean hasVisibleParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      return findVisibleParameterAnnotations(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasInvisibleAnnotation(ClassNode classNode, Class<?> annotationClass) {
      return findInvisibleAnnotation(classNode, annotationClass).isPresent();
   }

   public static boolean hasInvisibleAnnotation(ClassNode classNode, String annotationDescriptor) {
      return findInvisibleAnnotation(classNode, annotationDescriptor).isPresent();
   }

   public static boolean hasInvisibleAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      return findInvisibleAnnotation(fieldNode, annotationClass).isPresent();
   }

   public static boolean hasInvisibleAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      return findInvisibleAnnotation(fieldNode, annotationDescriptor).isPresent();
   }

   public static boolean hasInvisibleAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      return findInvisibleAnnotation(methodNode, annotationClass).isPresent();
   }

   public static boolean hasInvisibleAnnotation(MethodNode methodNode, String annotationDescriptor) {
      return findInvisibleAnnotation(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasInvisibleParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      return findInvisibleParameterAnnotations(methodNode, annotationClass).isPresent();
   }

   public static boolean hasInvisibleParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      return findInvisibleParameterAnnotations(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasAnnotation(ClassNode classNode, Class<?> annotationClass) {
      return findAnnotation(classNode, annotationClass).isPresent();
   }

   public static boolean hasAnnotation(ClassNode classNode, String annotationDescriptor) {
      return findAnnotation(classNode, annotationDescriptor).isPresent();
   }

   public static boolean hasAnnotation(FieldNode fieldNode, Class<?> annotationClass) {
      return findAnnotation(fieldNode, annotationClass).isPresent();
   }

   public static boolean hasAnnotation(FieldNode fieldNode, String annotationDescriptor) {
      return findAnnotation(fieldNode, annotationDescriptor).isPresent();
   }

   public static boolean hasAnnotation(MethodNode methodNode, Class<?> annotationClass) {
      return findAnnotation(methodNode, annotationClass).isPresent();
   }

   public static boolean matchesAnnotation(MethodNode methodNode) {
      Class<?>[] interfaces = new Class[]{
         CASM.class,
         CInject.class,
         CModifyConstant.class,
         CModifyExpressionValue.class,
         COverride.class,
         CRecordComponent.class,
         CRedirect.class,
         CWrapCatch.class,
         CWrapCondition.class,
         CModifyArgs.class,
         CInline.class
      };
      return Arrays.stream(interfaces).anyMatch(anInterface -> findAnnotation(methodNode, (Class<?>)anInterface).isPresent());
   }

   public static boolean hasAnnotation(MethodNode methodNode, String annotationDescriptor) {
      return findAnnotation(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasParameterAnnotations(MethodNode methodNode, Class<?> annotationClass) {
      return findParameterAnnotations(methodNode, annotationClass).isPresent();
   }

   public static boolean hasParameterAnnotations(MethodNode methodNode, String annotationDescriptor) {
      return findParameterAnnotations(methodNode, annotationDescriptor).isPresent();
   }

   public static boolean hasAnnotation(List<AnnotationNode> annotations, Class<?> annotationClass) {
      return findAnnotation(annotations, annotationClass).isPresent();
   }

   public static boolean hasAnnotation(List<AnnotationNode> annotations, String annotationDescriptor) {
      return findAnnotation(annotations, annotationDescriptor).isPresent();
   }

   public static boolean hasParameterAnnotations(List<AnnotationNode>[] annotations, Class<?> annotationClass) {
      return findParameterAnnotations(annotations, annotationClass).isPresent();
   }

   public static boolean hasParameterAnnotations(List<AnnotationNode>[] annotations, String annotationDescriptor) {
      return findParameterAnnotations(annotations, annotationDescriptor).isPresent();
   }
}
