package net.lenni0451.classtransform.mappings;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.lenni0451.classtransform.exceptions.FieldNotFoundException;
import net.lenni0451.classtransform.exceptions.MethodNotFoundException;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.FillType;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.MemberDeclaration;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

class InfoFiller {
   static void fillInfo(
      MapRemapper remapper, Object holder, AnnotationRemap remap, Method method, Map<String, Object> values, ClassNode target, ClassNode transformer
   ) {
      FillType fillType = FillType.REPLACE;
      if (!fillType.equals(FillType.SKIP)) {
         Object value = values.get(method.getName());
         if (method.getReturnType().equals(String.class)) {
            String current = (String)value;
            if (!fillType.equals(FillType.KEEP_EMPTY)) {
               List<String> names = getNames(remapper, holder, remap, current, target, transformer);
               if (names.size() != 1) {
                  throw new MethodNotFoundException(target, transformer, current);
               }

               values.put(method.getName(), names.get(0));
            }
         } else if (method.getReturnType().equals(String[].class)) {
            List<String> current = (List<String>)value;
            if (current == null) {
               current = new ArrayList<>();
            }

            if (current.isEmpty()) {
               if (!fillType.equals(FillType.KEEP_EMPTY)) {
                  current.addAll(getMethodNames(remapper, holder, remap, null, target, transformer));
               }
            } else {
               List<String> newValues = new ArrayList<>();

               for (String name : current) {
                  newValues.addAll(getNames(remapper, holder, remap, name, target, transformer));
               }

               current = newValues;
            }

            values.put(method.getName(), current);
         }
      }
   }

   private static List<String> getNames(MapRemapper remapper, Object holder, AnnotationRemap remap, String current, ClassNode target, ClassNode transformer) {
      if (holder instanceof MethodNode) {
         return getMethodNames(remapper, holder, remap, current, target, transformer);
      } else if (holder instanceof FieldNode) {
         return getFieldNames(remapper, holder, remap, current, target, transformer);
      } else {
         throw new IllegalArgumentException("Unknown holder type '" + holder.getClass().getName() + "' from transformer '" + transformer.name + "'");
      }
   }

   private static List<String> getMethodNames(
      MapRemapper remapper, Object holder, AnnotationRemap remap, String current, ClassNode target, ClassNode transformer
   ) {
      List<String> names = new ArrayList<>();
      if (current == null) {
         MethodNode methodNode = (MethodNode)holder;
         current = methodNode.name + methodNode.desc;
      }

      if (!remapper.isEmpty()) {
         String originalTarget = remapper.reverse().mapSafe(target.name);
         if (remap.allowClassPrefix()) {
            MemberDeclaration fullDeclaration = ASMUtils.splitMemberDeclaration(current);
            if (fullDeclaration != null) {
               if (!originalTarget.equals(fullDeclaration.getOwner())) {
                  return Collections.singletonList(current);
               }

               current = fullDeclaration.getName() + fullDeclaration.getDesc();
            }
         }

         if (current.contains("(")) {
            String unmappedMethodName = current.substring(0, current.indexOf(40));
            String unmappedMethodDesc = current.substring(current.indexOf(40));
            unmappedMethodDesc = remapper.reverse().mapMethodDesc(unmappedMethodDesc);
            String mappedMethodName = remapper.mapMethodName(originalTarget, unmappedMethodName, unmappedMethodDesc);
            String mappedMethodDesc = remapper.mapMethodDesc(unmappedMethodDesc);
            MethodNode methodNode = ASMUtils.getMethod(target, mappedMethodName, mappedMethodDesc);
            if (methodNode == null) {
               throw new MethodNotFoundException(target, transformer, mappedMethodName + mappedMethodDesc);
            }

            names.add(methodNode.name + methodNode.desc);
         } else {
            String partialMapping = originalTarget + "." + current + "(";

            for (String mapping : remapper.getStartingMappings(partialMapping)) {
               String unmappedMethodDesc = mapping.substring(partialMapping.length() - 1);
               String mappedMethodName = remapper.map(mapping);
               String mappedMethodDesc = remapper.mapMethodDesc(unmappedMethodDesc);
               MethodNode methodNode = ASMUtils.getMethod(target, mappedMethodName, mappedMethodDesc);
               if (methodNode != null) {
                  names.add(methodNode.name + methodNode.desc);
               }
            }
         }
      } else if (remap.allowClassPrefix()) {
         MemberDeclaration fullDeclaration = ASMUtils.splitMemberDeclaration(current);
         if (fullDeclaration != null) {
            if (!target.name.equals(fullDeclaration.getOwner())) {
               return Collections.singletonList(current);
            }

            current = fullDeclaration.getName() + fullDeclaration.getDesc();
         }
      }

      if (names.isEmpty()) {
         List<MethodNode> methods = ASMUtils.getMethodsFromCombi(target, current);
         if (methods.isEmpty()) {
            throw new MethodNotFoundException(target, transformer, current);
         }

         for (MethodNode method : methods) {
            names.add(method.name + method.desc);
         }
      }

      return names;
   }

   private static List<String> getFieldNames(
      MapRemapper remapper, Object holder, AnnotationRemap remap, String current, ClassNode target, ClassNode transformer
   ) {
      List<String> names = new ArrayList<>();
      if (current == null) {
         FieldNode fieldNode = (FieldNode)holder;
         current = fieldNode.name + ":" + fieldNode.desc;
      }

      if (!remapper.isEmpty()) {
         String originalTarget = remapper.reverse().mapSafe(target.name);
         if (remap.allowClassPrefix()) {
            MemberDeclaration fullDeclaration = ASMUtils.splitMemberDeclaration(current);
            if (fullDeclaration != null) {
               if (!originalTarget.equals(fullDeclaration.getOwner())) {
                  return Collections.singletonList(current);
               }

               current = fullDeclaration.getName() + fullDeclaration.getDesc();
            }
         }

         if (current.contains(":")) {
            String unmappedName = current.substring(0, current.indexOf(58));
            String unmappedDescriptor = current.substring(current.indexOf(":") + 1);
            String mappedFieldName = remapper.mapFieldName(originalTarget, unmappedName, unmappedDescriptor);
            String mappedDescriptor = remapper.mapDesc(unmappedDescriptor);
            FieldNode fieldNode = ASMUtils.getField(target, mappedFieldName, mappedDescriptor);
            if (fieldNode == null) {
               throw new FieldNotFoundException(target, transformer, mappedFieldName + ":" + mappedDescriptor);
            }

            names.add(fieldNode.name + ":" + fieldNode.desc);
         } else {
            String partialMapping = originalTarget + "." + current + ":";

            for (String mapping : remapper.getStartingMappings(partialMapping)) {
               String unmappedDescriptor = mapping.substring(partialMapping.length());
               String mappedFieldName = remapper.map(mapping);
               String mappedDescriptor = null;
               if (!unmappedDescriptor.isEmpty()) {
                  mappedDescriptor = remapper.mapDesc(unmappedDescriptor);
               }

               FieldNode fieldNode = ASMUtils.getField(target, mappedFieldName, mappedDescriptor);
               if (fieldNode == null) {
                  throw new FieldNotFoundException(target, transformer, mappedFieldName + ":" + mappedDescriptor);
               }

               names.add(fieldNode.name + ":" + fieldNode.desc);
            }
         }
      } else if (remap.allowClassPrefix()) {
         MemberDeclaration fullDeclaration = ASMUtils.splitMemberDeclaration(current);
         if (fullDeclaration != null) {
            if (!target.name.equals(fullDeclaration.getOwner())) {
               return Collections.singletonList(current);
            }

            current = fullDeclaration.getName() + fullDeclaration.getDesc();
         }
      }

      if (names.isEmpty()) {
         List<FieldNode> fields = ASMUtils.getFieldsFromCombi(target, current);
         if (fields.isEmpty()) {
            throw new FieldNotFoundException(target, transformer, current);
         }

         for (FieldNode field : fields) {
            names.add(field.name + ":" + field.desc);
         }
      }

      return names;
   }
}
