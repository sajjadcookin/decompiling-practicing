package net.lenni0451.classtransform.utils.mappings;

import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.tree.ClassTree;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public class SuperMappingFiller {
   public static void fillTransformerSuperMembers(ClassNode transformer, MapRemapper remapper, ClassTree classTree, IClassProvider classProvider) throws ClassNotFoundException {
      List<Object> annotation = AnnotationUtils.findAnnotation(transformer, CTransformer.class)
         .map(a -> a.values)
         .orElseThrow(() -> new IllegalStateException("Transformer does not have CTransformer annotation"));

      for (int i = 0; i < annotation.size(); i += 2) {
         String key = (String)annotation.get(i);
         Object value = annotation.get(i + 1);
         if (key.equals("value")) {
            for (Type type : (List)value) {
               fillSuperMembers(type.getInternalName(), remapper, classTree, classProvider);
            }
         } else if (key.equals("name")) {
            for (String className : (List)value) {
               fillSuperMembers(ASMUtils.slash(className), remapper, classTree, classProvider);
            }
         }
      }
   }

   public static void fillSuperMembers(String className, MapRemapper remapper, ClassTree classTree, IClassProvider classProvider) throws ClassNotFoundException {
      ClassTree.TreePart treePart = classTree.getTreePart(classProvider, remapper.mapSafe(className));
      Set<ClassNode> superClasses = treePart.getParsedSuperClasses(classProvider, false).stream().map(ClassTree.TreePart::getNode).collect(Collectors.toSet());
      fillSuperMembers(treePart.getNode(), superClasses, remapper);
   }

   public static void fillSuperMembers(ClassNode node, Set<ClassNode> superClasses, MapRemapper remapper) {
      MapRemapper reverseRemapper = remapper.reverse();
      Set<String> mappedFields = new HashSet<>();
      Set<String> mappedMethods = new HashSet<>();

      for (ClassNode superClass : superClasses) {
         for (FieldNode field : superClass.fields) {
            if (!Modifier.isPrivate(field.access)) {
               String mappedName = reverseRemapper.mapFieldName(superClass.name, field.name, field.desc);
               if (!field.name.equals(mappedName)) {
                  String mappedOwner = reverseRemapper.mapSafe(node.name);
                  String mappedDesc = reverseRemapper.mapDesc(field.desc);
                  if (mappedFields.add(field.name + field.desc)) {
                     remapper.addFieldMapping(mappedOwner, mappedName, mappedDesc, field.name, true);
                  }
               }
            }
         }

         for (MethodNode method : superClass.methods) {
            if (!Modifier.isPrivate(method.access) && !method.name.startsWith("<")) {
               String mappedName = reverseRemapper.mapMethodName(superClass.name, method.name, method.desc);
               if (!method.name.equals(mappedName)) {
                  String mappedOwner = reverseRemapper.mapSafe(node.name);
                  String mappedDesc = reverseRemapper.mapMethodDesc(method.desc);
                  if (mappedMethods.add(method.name + method.desc)) {
                     remapper.addMethodMapping(mappedOwner, mappedName, mappedDesc, method.name, true);
                  }
               }
            }
         }
      }
   }

   public static void fillAllSuperMembers(MapRemapper remapper, ClassTree classTree, IClassProvider classProvider) {
      SuperMappingFiller.CachedMapRemapper cachedRemapper = new SuperMappingFiller.CachedMapRemapper(remapper);

      for (String clazz : remapper.getMentionedClasses()) {
         String obfClass = remapper.mapSafe(clazz);

         try {
            ClassTree.TreePart treePart = classTree.getTreePart(classProvider, obfClass);
            Set<ClassTree.TreePart> superClassParts = treePart.getParsedSuperClasses(classProvider, false);
            Set<ClassNode> superClasses = new LinkedHashSet<>();

            for (ClassTree.TreePart part : superClassParts) {
               superClasses.add(part.getNode());
            }

            fillSuperMembers(treePart.getNode(), superClasses, cachedRemapper);
         } catch (Throwable var12) {
         }
      }
   }

   private static class CachedMapRemapper extends MapRemapper {
      private final MapRemapper remapper;
      private final MapRemapper reverse;

      public CachedMapRemapper(MapRemapper remapper) {
         super(Collections.emptyMap());
         this.remapper = remapper;
         this.reverse = new MapRemapper(remapper.reverse().getMappings());
      }

      @Override
      public void addFieldMapping(String owner, String name, String desc, String target, boolean skipIfExists) {
         this.remapper.addFieldMapping(owner, name, desc, target, skipIfExists);
      }

      @Override
      public void addMethodMapping(String owner, String name, String desc, String target, boolean skipIfExists) {
         this.remapper.addMethodMapping(owner, name, desc, target, skipIfExists);
      }

      @Override
      public MapRemapper reverse() {
         return this.reverse;
      }
   }
}
