package net.lenni0451.classtransform.mappings;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import net.lenni0451.classtransform.mappings.dynamic.IDynamicRemapper;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.MemberDeclaration;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.annotations.AnnotationUtils;
import net.lenni0451.classtransform.utils.log.Logger;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import net.lenni0451.classtransform.utils.mappings.SuperMappingFiller;
import net.lenni0451.classtransform.utils.tree.ClassTree;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public abstract class AMapper {
   private final MapperConfig config;
   protected final MapRemapper remapper;
   private boolean initialized = false;
   private ClassTree superMappingsTree = null;

   public AMapper(MapperConfig config) {
      this.config = config;
      this.remapper = new MapRemapper();
   }

   public final synchronized void load() {
      if (!this.initialized) {
         try {
            this.init();
            this.initialized = true;
         } catch (Throwable var2) {
            throw new RuntimeException("Unable to initialize mappings", var2);
         }
      }
   }

   public final String mapClassName(String className) {
      return ASMUtils.dot(this.remapper.mapType(ASMUtils.slash(className)));
   }

   @Deprecated
   public final ClassNode mapClass(ClassTree classTree, IClassProvider classProvider, ClassNode target, ClassNode transformer) {
      try {
         Field field = ClassTree.class.getDeclaredField("transformerManager");
         field.setAccessible(true);
         TransformerManager transformerManager = (TransformerManager)field.get(classTree);
         if (transformerManager == null) {
            transformerManager = new TransformerManager(classProvider, null);
            field = TransformerManager.class.getDeclaredField("classTree");
            field.setAccessible(true);
            field.set(transformerManager, classTree);
         }

         return this.mapClass(transformerManager, target, transformer);
      } catch (Throwable var7) {
         throw var7;
      }
   }

   public final ClassNode mapClass(TransformerManager transformerManager, ClassNode target, ClassNode transformer) {
      this.fillTransformerSuperMappings(transformerManager, transformer);
      List<AMapper.AnnotationHolder> annotationsToRemap = new ArrayList<>();
      this.checkAnnotations(transformer, transformer.visibleAnnotations, annotationsToRemap);
      this.checkAnnotations(transformer, transformer.invisibleAnnotations, annotationsToRemap);

      for (FieldNode field : transformer.fields) {
         this.checkAnnotations(field, field.visibleAnnotations, annotationsToRemap);
         this.checkAnnotations(field, field.invisibleAnnotations, annotationsToRemap);
      }

      for (MethodNode method : transformer.methods) {
         this.checkAnnotations(method, method.visibleAnnotations, annotationsToRemap);
         this.checkAnnotations(method, method.invisibleAnnotations, annotationsToRemap);
      }

      for (AMapper.AnnotationHolder annotation : annotationsToRemap) {
         Class<?> annotationClass;
         try {
            annotationClass = Class.forName(Types.type(annotation.annotation.desc).getClassName());
         } catch (ClassNotFoundException var10) {
            continue;
         }

         try {
            Map<String, Object> annotationMap = AnnotationUtils.listToMap(annotation.annotation.values);
            if (annotationClass.equals(AnnotationNode.class) && !annotationMap.containsKey("allowClassPrefix")) {
               annotationMap.put("allowClassPrefix", false);
            }

            this.mapAnnotation(annotation.holder, annotationClass, annotationMap, transformerManager, target, transformer);
            annotation.annotation.values = AnnotationUtils.mapToList(annotationMap);
         } catch (ClassNotFoundException var9) {
            throw new RuntimeException("Unable to remap annotation '" + annotation.annotation.desc + "' from transformer '" + transformer.name + "'", var9);
         }
      }

      return this.config.remapTransformer ? Remapper.remap(transformer, this.remapper) : transformer;
   }

   public MapRemapper getRemapper() {
      return this.remapper;
   }

   protected abstract void init() throws Throwable;

   protected List<String> readLines(File f) throws IOException {
      return this.readLines(new FileInputStream(f));
   }

   protected List<String> readLines(InputStream is) throws IOException {
      List var3;
      try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
         var3 = br.lines().collect(Collectors.toList());
      }

      return var3;
   }

   private ClassTree getSuperMappingsTree(TransformerManager transformerManager) {
      if (!transformerManager.getClassTree().canTransform()) {
         return transformerManager.getClassTree();
      } else {
         if (this.superMappingsTree == null) {
            this.superMappingsTree = new ClassTree();
         }

         return this.superMappingsTree;
      }
   }

   private void fillTransformerSuperMappings(TransformerManager transformerManager, ClassNode transformer) {
      if (this.config.fillSuperMappings) {
         try {
            SuperMappingFiller.fillTransformerSuperMembers(
               transformer, this.remapper, this.getSuperMappingsTree(transformerManager), transformerManager.getClassProvider()
            );
         } catch (Throwable var4) {
            if (FailStrategy.CONTINUE.equals(this.config.superMappingsFailStrategy)) {
               Logger.warn("Unable to fill super mappings for class '{}'. Trying without", transformer.name, var4);
            } else {
               if (FailStrategy.CANCEL.equals(this.config.superMappingsFailStrategy)) {
                  throw new RuntimeException("Unable to fill super mappings for class '" + transformer.name + "'", var4);
               }

               if (FailStrategy.EXIT.equals(this.config.superMappingsFailStrategy)) {
                  System.exit(-1);
               }
            }
         }
      }
   }

   private void fillSuperMembers(String className, TransformerManager transformerManager) {
      if (this.config.fillSuperMappings) {
         try {
            SuperMappingFiller.fillSuperMembers(className, this.remapper, this.getSuperMappingsTree(transformerManager), transformerManager.getClassProvider());
         } catch (Throwable var4) {
            if (FailStrategy.CONTINUE.equals(this.config.superMappingsFailStrategy)) {
               Logger.warn("Unable to fill super mappings for class '{}'. Trying without", className, var4);
            } else {
               if (FailStrategy.CANCEL.equals(this.config.superMappingsFailStrategy)) {
                  throw new RuntimeException("Unable to fill super mappings for class '" + className + "'", var4);
               }

               if (FailStrategy.EXIT.equals(this.config.superMappingsFailStrategy)) {
                  System.exit(-1);
               }
            }
         }
      }
   }

   private void mapAnnotation(
      Object holder, Class<?> annotation, Map<String, Object> values, TransformerManager transformerManager, ClassNode target, ClassNode transformer
   ) throws ClassNotFoundException {
      for (Method method : annotation.getDeclaredMethods()) {
         AnnotationRemap remap = method.getDeclaredAnnotation(AnnotationRemap.class);
         if (remap != null) {
            RemapType remapType = remap.value();
            if (remapType.equals(RemapType.DYNAMIC)) {
               try {
                  IDynamicRemapper dynamicRemapper = remap.dynamicRemapper().getDeclaredConstructor().newInstance();
                  remapType = dynamicRemapper.dynamicRemap(this, annotation, values, method, transformerManager, target, transformer);
                  if (remapType == null || remapType.equals(RemapType.DYNAMIC)) {
                     continue;
                  }
               } catch (Throwable var21) {
                  throw new RuntimeException("Unable to create instance of dynamic remapper '" + remap.dynamicRemapper().getName() + "'", var21);
               }
            }

            if (remapType.equals(RemapType.SHORT_MEMBER)) {
               InfoFiller.fillInfo(this.remapper, holder, remap, method, values, target, transformer);
            }

            if (!this.remapper.isEmpty()) {
               Object value = values.get(method.getName());
               if (value != null) {
                  if (remapType.equals(RemapType.ANNOTATION)) {
                     if (value instanceof AnnotationNode node) {
                        Type type = Type.getType(node.desc);
                        Map<String, Object> nodeMap = AnnotationUtils.listToMap(node.values);
                        this.mapAnnotation(holder, Class.forName(type.getClassName()), nodeMap, transformerManager, target, transformer);
                        node.values = AnnotationUtils.mapToList(nodeMap);
                     } else if (value instanceof AnnotationNode[] nodes) {
                        for (AnnotationNode node : nodes) {
                           Type type = Type.getType(node.desc);
                           Map<String, Object> nodeMap = AnnotationUtils.listToMap(node.values);
                           this.mapAnnotation(holder, Class.forName(type.getClassName()), nodeMap, transformerManager, target, transformer);
                           node.values = AnnotationUtils.mapToList(nodeMap);
                        }
                     } else {
                        if (!(value instanceof List)) {
                           throw new IllegalStateException(
                              "Unexpected value type '"
                                 + value.getClass().getName()
                                 + "' for annotation '"
                                 + annotation.getName()
                                 + "' value '"
                                 + annotation.getName()
                                 + "'"
                           );
                        }

                        for (AnnotationNode node : (List)value) {
                           Type type = Type.getType(node.desc);
                           Map<String, Object> nodeMap = AnnotationUtils.listToMap(node.values);
                           this.mapAnnotation(holder, Class.forName(type.getClassName()), nodeMap, transformerManager, target, transformer);
                           node.values = AnnotationUtils.mapToList(nodeMap);
                        }
                     }
                  } else if (value instanceof String s) {
                     values.put(method.getName(), this.remap(remapType, s, transformerManager));
                  } else if (value instanceof String[] strings) {
                     for (int i = 0; i < strings.length; i++) {
                        strings[i] = this.remap(remapType, strings[i], transformerManager);
                     }
                  } else {
                     if (!(value instanceof List<String> list)) {
                        throw new IllegalStateException(
                           "Unexpected value type '"
                              + value.getClass().getName()
                              + "' for annotation '"
                              + annotation.getName()
                              + "' value '"
                              + annotation.getName()
                              + "'"
                        );
                     }

                     list.replaceAll(s -> this.remap(remapType, s, transformerManager));
                  }
               }
            }
         }
      }
   }

   private String remap(RemapType type, String s, TransformerManager transformerManager) {
      switch (type) {
         case SHORT_MEMBER:
            return s;
         case MEMBER:
            MemberDeclaration member = ASMUtils.splitMemberDeclaration(s);
            if (member == null) {
               throw new IllegalStateException("Invalid member declaration '" + s + "'");
            }

            this.fillSuperMembers(member.getOwner(), transformerManager);
            String owner = this.remapper.mapType(member.getOwner());
            String name;
            String desc;
            if (member.isFieldMapping()) {
               name = this.remapper.mapFieldName(member.getOwner(), member.getName(), member.getDesc());
               desc = this.remapper.mapDesc(member.getDesc());
            } else {
               name = this.remapper.mapMethodName(member.getOwner(), member.getName(), member.getDesc());
               desc = this.remapper.mapMethodDesc(member.getDesc());
            }

            return Type.getObjectType(owner).getDescriptor() + name + (member.isFieldMapping() ? ":" : "") + desc;
         case DESCRIPTOR:
            if (s.startsWith("(")) {
               return this.remapper.mapMethodDesc(s);
            }

            return this.remapper.mapDesc(s);
         case CLASS:
            return ASMUtils.dot(this.remapper.mapType(ASMUtils.slash(s)));
         default:
            throw new IllegalStateException("Unexpected value: " + type);
      }
   }

   private void checkAnnotations(Object holder, List<AnnotationNode> annotations, List<AMapper.AnnotationHolder> out) {
      if (annotations != null) {
         for (AnnotationNode annotation : annotations) {
            out.add(new AMapper.AnnotationHolder(holder, annotation));
         }
      }
   }

   private static class AnnotationHolder {
      private final Object holder;
      private final AnnotationNode annotation;

      private AnnotationHolder(Object holder, AnnotationNode annotation) {
         this.holder = holder;
         this.annotation = annotation;
      }
   }
}
