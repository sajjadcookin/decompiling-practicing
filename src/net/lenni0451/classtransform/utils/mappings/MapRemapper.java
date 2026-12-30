package net.lenni0451.classtransform.utils.mappings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;

public class MapRemapper extends org.objectweb.asm.commons.Remapper {
   private final Map<String, String> mappings;
   private MapRemapper reverse;

   public MapRemapper() {
      this(new HashMap<>());
   }

   public MapRemapper(String oldName, String newName) {
      this();
      this.mappings.put(oldName, newName);
   }

   public MapRemapper(Map<String, String> mappings) {
      this.mappings = mappings;
   }

   public Map<String, String> getMappings() {
      return Collections.unmodifiableMap(this.mappings);
   }

   public void addClassMapping(String from, String to) {
      this.addClassMapping(from, to, false);
   }

   public void addClassMapping(String from, String to, boolean skipIfExists) {
      if (!skipIfExists || !this.mappings.containsKey(from)) {
         this.mappings.put(from, to);
         if (this.reverse != null) {
            this.reverse.reverse = null;
            this.reverse = null;
         }
      }
   }

   public void addMethodMapping(String owner, String name, String desc, String target) {
      this.addMethodMapping(owner, name, desc, target, false);
   }

   public void addMethodMapping(String owner, String name, String desc, String target, boolean skipIfExists) {
      String key = owner + "." + name + desc;
      if (!skipIfExists || !this.mappings.containsKey(key)) {
         this.mappings.put(key, target);
         if (this.reverse != null) {
            this.reverse.reverse = null;
            this.reverse = null;
         }
      }
   }

   public void addFieldMapping(String owner, String name, String target) {
      this.addFieldMapping(owner, name, target, false);
   }

   public void addFieldMapping(String owner, String name, String target, boolean skipIfExists) {
      this.addFieldMapping(owner, name, "", target, skipIfExists);
   }

   public void addFieldMapping(String owner, String name, String desc, String target) {
      this.addFieldMapping(owner, name, desc, target, false);
   }

   public void addFieldMapping(String owner, String name, String desc, String target, boolean skipIfExists) {
      String key = owner + "." + name + ":" + desc;
      if (!skipIfExists || !this.mappings.containsKey(key)) {
         this.mappings.put(key, target);
         if (this.reverse != null) {
            this.reverse.reverse = null;
            this.reverse = null;
         }
      }
   }

   public List<String> getStartingMappings(String... prefixes) {
      List<String> mappings = new ArrayList<>();

      for (String mapping : this.mappings.keySet()) {
         for (String start : prefixes) {
            if (mapping.startsWith(start)) {
               mappings.add(mapping);
            }
         }
      }

      return mappings;
   }

   public boolean isEmpty() {
      return this.mappings.isEmpty();
   }

   public void copy(MapRemapper remapper) {
      this.mappings.putAll(remapper.mappings);
   }

   public String mapMethodName(String owner, String name, String descriptor) {
      String remappedName = this.map(owner + "." + name + descriptor);
      return remappedName == null ? name : remappedName;
   }

   public String mapInvokeDynamicMethodName(String name, String descriptor) {
      String remappedName = this.map("." + name + descriptor);
      return remappedName == null ? name : remappedName;
   }

   public String mapAnnotationAttributeName(String descriptor, String name) {
      String remappedName = this.map(descriptor + "." + name);
      return remappedName == null ? name : remappedName;
   }

   public String mapFieldName(String owner, String name, String descriptor) {
      String remappedName = this.map(owner + "." + name + ":" + descriptor);
      if (remappedName == null) {
         remappedName = this.map(owner + "." + name + ":");
      }

      return remappedName == null ? name : remappedName;
   }

   public String map(String key) {
      return this.mappings.get(key);
   }

   public String mapSafe(String key) {
      return this.mappings.getOrDefault(key, key);
   }

   public Set<String> getMentionedClasses() {
      Set<String> classes = new HashSet<>();
      Set<Type> types = new HashSet<>();

      for (String mapping : this.mappings.keySet()) {
         if (mapping.contains(".")) {
            if (mapping.contains(":")) {
               String owner = mapping.substring(0, mapping.indexOf("."));
               String desc = mapping.substring(mapping.indexOf(":") + 1);
               classes.add(owner);
               types.add(Types.type(desc));
            } else {
               String owner = mapping.substring(0, mapping.indexOf("."));
               String desc = mapping.substring(mapping.indexOf("("));
               classes.add(owner);
               Type[] args = Types.argumentTypes(desc);
               types.addAll(Arrays.asList(args));
               types.add(Types.returnType(desc));
            }
         } else {
            classes.add(mapping);
         }
      }

      for (Type type : types) {
         if (type.getSort() == 9) {
            type = type.getElementType();
         }

         if (type.getSort() == 10) {
            classes.add(type.getInternalName());
         }
      }

      return classes;
   }

   public MapRemapper reverse() {
      if (this.reverse != null) {
         return this.reverse;
      } else {
         MapRemapper reverseRemapper = new MapRemapper();

         for (Entry<String, String> entry : this.mappings.entrySet()) {
            if (!entry.getKey().contains(".")) {
               reverseRemapper.addClassMapping(entry.getValue(), entry.getKey());
            }
         }

         for (Entry<String, String> entryx : this.mappings.entrySet()) {
            if (entryx.getKey().contains(".")) {
               if (entryx.getKey().contains(":")) {
                  String fieldMapping = entryx.getKey();
                  String owner = fieldMapping.substring(0, fieldMapping.indexOf("."));
                  String name = fieldMapping.substring(fieldMapping.indexOf(".") + 1, fieldMapping.indexOf(":"));
                  String desc = fieldMapping.substring(fieldMapping.indexOf(":") + 1);
                  String mappedName = entryx.getValue();
                  if (desc.isEmpty()) {
                     reverseRemapper.addFieldMapping(this.mapSafe(owner), mappedName, name);
                  } else {
                     reverseRemapper.addFieldMapping(this.mapSafe(owner), mappedName, this.mapDesc(desc), name);
                  }
               } else {
                  String methodMapping = entryx.getKey();
                  String owner = methodMapping.substring(0, methodMapping.indexOf("."));
                  String name = methodMapping.substring(methodMapping.indexOf(".") + 1, methodMapping.indexOf("("));
                  String desc = methodMapping.substring(methodMapping.indexOf("("));
                  String mappedName = entryx.getValue();
                  reverseRemapper.addMethodMapping(this.mapSafe(owner), mappedName, this.mapMethodDesc(desc), name);
               }
            }
         }

         reverseRemapper.reverse = this;
         return this.reverse = reverseRemapper;
      }
   }
}
