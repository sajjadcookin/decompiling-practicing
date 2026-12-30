package net.lenni0451.classtransform.utils;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.tree.ClassTree;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import net.lenni0451.classtransform.utils.tree.TreeClassWriter;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class ASMUtils {
   public static final String METHOD_DECLARATION_PATTERN = "^(?>L([^;]+);|([^.]+)\\.)([^(]+)(\\([^)]*\\).+)$";
   public static final String FIELD_DECLARATION_PATTERN = "^(?>L([^;]+);|([^.]+)\\.)([^(]+):(.+)$";

   public static ClassNode fromBytes(byte[] bytecode) {
      return fromBytes(bytecode, 8);
   }

   public static ClassNode fromBytes(byte[] bytecode, int flags) {
      ClassNode node = new ClassNode();
      new ClassReader(bytecode).accept(node, flags);
      return node;
   }

   public static byte[] toBytes(ClassNode node, TransformerManager transformerManager) {
      return toBytes(node, transformerManager.getClassTree(), transformerManager.getClassProvider());
   }

   public static byte[] toBytes(ClassNode node, ClassTree classTree, IClassProvider classProvider) {
      TreeClassWriter writer = new TreeClassWriter(classTree, classProvider);
      node.accept(writer);
      return writer.toByteArray();
   }

   public static byte[] toBytes(ClassNode node, TransformerManager transformerManager, int flags) {
      return toBytes(node, transformerManager.getClassTree(), transformerManager.getClassProvider(), flags);
   }

   public static byte[] toBytes(ClassNode node, ClassTree classTree, IClassProvider classProvider, int flags) {
      TreeClassWriter writer = new TreeClassWriter(flags, classTree, classProvider);
      node.accept(writer);
      return writer.toByteArray();
   }

   public static byte[] toStacklessBytes(ClassNode node) {
      ClassWriter writer = new ClassWriter(1);
      node.accept(writer);
      return writer.toByteArray();
   }

   public static MethodNode getMethod(ClassNode classNode, String name, String desc) {
      for (MethodNode method : classNode.methods) {
         if (method.name.equals(name) && method.desc.equals(desc)) {
            return method;
         }
      }

      return null;
   }

   public static boolean hasMethod(ClassNode classNode, String name, String desc) {
      return getMethod(classNode, name, desc) != null;
   }

   public static FieldNode getField(ClassNode classNode, String name, String desc) {
      for (FieldNode field : classNode.fields) {
         if (field.name.equals(name)) {
            return field;
         }
      }

      return null;
   }

   public static boolean hasField(ClassNode classNode, String name, String desc) {
      return getField(classNode, name, desc) != null;
   }

   public static List<MethodNode> getMethodsFromCombi(ClassNode classNode, String combi) {
      if (combi.isEmpty()) {
         throw new IllegalArgumentException("Combi cannot be empty");
      } else {
         List<MethodNode> methods = new ArrayList<>();
         if (combi.contains("(")) {
            String name = combi.substring(0, combi.indexOf("("));
            String desc = combi.substring(combi.indexOf("("));
            MethodNode method = getMethod(classNode, name, desc);
            if (method != null) {
               methods.add(method);
            }
         } else {
            String regex = combiToRegex(combi);

            for (MethodNode method : classNode.methods) {
               if (method.name.matches(regex)) {
                  methods.add(method);
               }
            }

            if (methods.size() > 1 && methods.stream().anyMatch(methodx -> (methodx.access & 4096) == 0)) {
               methods.removeIf(methodx -> (methodx.access & 4096) != 0);
            }
         }

         return methods;
      }
   }

   public static List<FieldNode> getFieldsFromCombi(ClassNode classNode, String combi) {
      if (combi.isEmpty()) {
         throw new IllegalArgumentException("Combi cannot be empty");
      } else {
         List<FieldNode> fields = new ArrayList<>();
         if (combi.contains(":")) {
            String name = combi.substring(0, combi.indexOf(":"));
            String desc = combi.substring(combi.indexOf(":") + 1);
            FieldNode field = getField(classNode, name, desc);
            if (field != null) {
               fields.add(field);
            }
         } else {
            String regex = combiToRegex(combi);

            for (FieldNode field : classNode.fields) {
               if (field.name.matches(regex)) {
                  fields.add(field);
               }
            }
         }

         return fields;
      }
   }

   public static String combiToRegex(String combi) {
      if (combi.replace("*", "").isEmpty()) {
         return ".*";
      } else if (!combi.contains("*")) {
         return Pattern.quote(combi);
      } else {
         boolean startsWith = combi.startsWith("*");
         boolean endsWith = combi.endsWith("*");

         while (combi.startsWith("*")) {
            combi = combi.substring(1);
         }

         while (combi.endsWith("*")) {
            combi = combi.substring(0, combi.length() - 1);
         }

         while (combi.contains("**")) {
            combi = combi.replace("**", "*");
         }

         String[] parts = combi.split("\\*");
         combi = "^";
         if (startsWith) {
            combi = combi + ".*";
         }

         for (int i = 0; i < parts.length; i++) {
            combi = combi + Pattern.quote(parts[i]) + (i == parts.length - 1 ? "" : ".*");
         }

         if (endsWith) {
            combi = combi + ".*";
         }

         return combi + "$";
      }
   }

   public static boolean isAccessLower(int toCheck, int checkAgainst) {
      int rank1;
      if ((toCheck & 1) != 0) {
         rank1 = 4;
      } else if ((toCheck & 4) != 0) {
         rank1 = 3;
      } else if ((toCheck & 2) == 0) {
         rank1 = 2;
      } else {
         rank1 = 1;
      }

      int rank2;
      if ((checkAgainst & 1) != 0) {
         rank2 = 4;
      } else if ((checkAgainst & 4) != 0) {
         rank2 = 3;
      } else if ((checkAgainst & 2) == 0) {
         rank2 = 2;
      } else {
         rank2 = 1;
      }

      return rank1 < rank2;
   }

   public static int setAccess(int currentAccess, int newAccess) {
      int access = currentAccess & -3;
      access &= -5;
      access &= -2;
      return access | newAccess;
   }

   public static int setModifier(int currentAccess, int modifier, boolean value) {
      return value ? currentAccess | modifier : currentAccess & ~modifier;
   }

   public static int getReturnOpcode(Type returnType) {
      if (returnType.equals(Type.VOID_TYPE)) {
         return 177;
      } else if (returnType.equals(Type.BOOLEAN_TYPE)) {
         return 172;
      } else if (returnType.equals(Type.BYTE_TYPE)) {
         return 172;
      } else if (returnType.equals(Type.CHAR_TYPE)) {
         return 172;
      } else if (returnType.equals(Type.SHORT_TYPE)) {
         return 172;
      } else if (returnType.equals(Type.INT_TYPE)) {
         return 172;
      } else if (returnType.equals(Type.FLOAT_TYPE)) {
         return 174;
      } else if (returnType.equals(Type.LONG_TYPE)) {
         return 173;
      } else {
         return returnType.equals(Type.DOUBLE_TYPE) ? 175 : 176;
      }
   }

   public static int getLoadOpcode(Type type) {
      if (type.equals(Type.BOOLEAN_TYPE)) {
         return 21;
      } else if (type.equals(Type.BYTE_TYPE)) {
         return 21;
      } else if (type.equals(Type.CHAR_TYPE)) {
         return 21;
      } else if (type.equals(Type.SHORT_TYPE)) {
         return 21;
      } else if (type.equals(Type.INT_TYPE)) {
         return 21;
      } else if (type.equals(Type.FLOAT_TYPE)) {
         return 23;
      } else if (type.equals(Type.LONG_TYPE)) {
         return 22;
      } else {
         return type.equals(Type.DOUBLE_TYPE) ? 24 : 25;
      }
   }

   public static int getStoreOpcode(Type type) {
      if (type.equals(Type.BOOLEAN_TYPE)) {
         return 54;
      } else if (type.equals(Type.BYTE_TYPE)) {
         return 54;
      } else if (type.equals(Type.CHAR_TYPE)) {
         return 54;
      } else if (type.equals(Type.SHORT_TYPE)) {
         return 54;
      } else if (type.equals(Type.INT_TYPE)) {
         return 54;
      } else if (type.equals(Type.FLOAT_TYPE)) {
         return 56;
      } else if (type.equals(Type.LONG_TYPE)) {
         return 55;
      } else {
         return type.equals(Type.DOUBLE_TYPE) ? 57 : 58;
      }
   }

   public static int getFreeVarIndex(MethodNode methodNode) {
      int currentIndex = 0;
      if (!Modifier.isStatic(methodNode.access)) {
         currentIndex = 1;
      }

      for (Type arg : Type.getArgumentTypes(methodNode.desc)) {
         currentIndex += arg.getSize();
      }

      for (AbstractInsnNode instruction : methodNode.instructions) {
         if (instruction.getOpcode() >= 54 && instruction.getOpcode() <= 58 || instruction.getOpcode() >= 21 && instruction.getOpcode() <= 25) {
            VarInsnNode varInsnNode = (VarInsnNode)instruction;
            if (varInsnNode.var > currentIndex) {
               currentIndex = varInsnNode.var;
            }
         } else if (instruction.getOpcode() == 132) {
            IincInsnNode iincInsnNode = (IincInsnNode)instruction;
            if (iincInsnNode.var > currentIndex) {
               currentIndex = iincInsnNode.var;
            }
         }
      }

      return currentIndex + 2;
   }

   public static InsnList getCast(Type wantedType) {
      InsnList list = new InsnList();
      if (wantedType.equals(Type.BOOLEAN_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Boolean));
         list.add(new MethodInsnNode(182, Types.IN_Boolean, "booleanValue", Types.methodDescriptor(boolean.class), false));
      } else if (wantedType.equals(Type.BYTE_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Byte));
         list.add(new MethodInsnNode(182, Types.IN_Byte, "byteValue", Types.methodDescriptor(byte.class), false));
      } else if (wantedType.equals(Type.CHAR_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Character));
         list.add(new MethodInsnNode(182, Types.IN_Character, "charValue", Types.methodDescriptor(char.class), false));
      } else if (wantedType.equals(Type.SHORT_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Short));
         list.add(new MethodInsnNode(182, Types.IN_Short, "shortValue", Types.methodDescriptor(short.class), false));
      } else if (wantedType.equals(Type.INT_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Integer));
         list.add(new MethodInsnNode(182, Types.IN_Integer, "intValue", Types.methodDescriptor(int.class), false));
      } else if (wantedType.equals(Type.FLOAT_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Float));
         list.add(new MethodInsnNode(182, Types.IN_Float, "floatValue", Types.methodDescriptor(float.class), false));
      } else if (wantedType.equals(Type.LONG_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Long));
         list.add(new MethodInsnNode(182, Types.IN_Long, "longValue", Types.methodDescriptor(long.class), false));
      } else if (wantedType.equals(Type.DOUBLE_TYPE)) {
         list.add(new TypeInsnNode(192, Types.IN_Double));
         list.add(new MethodInsnNode(182, Types.IN_Double, "doubleValue", Types.methodDescriptor(double.class), false));
      } else {
         list.add(new TypeInsnNode(192, wantedType.getInternalName()));
      }

      return list;
   }

   public static AbstractInsnNode getPrimitiveToObject(Type primitive) {
      if (primitive.equals(Type.BOOLEAN_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Boolean, "valueOf", Types.methodDescriptor(Boolean.class, boolean.class), false);
      } else if (primitive.equals(Type.BYTE_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Byte, "valueOf", Types.methodDescriptor(Byte.class, byte.class), false);
      } else if (primitive.equals(Type.SHORT_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Short, "valueOf", Types.methodDescriptor(Short.class, short.class), false);
      } else if (primitive.equals(Type.CHAR_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Character, "valueOf", Types.methodDescriptor(Character.class, char.class), false);
      } else if (primitive.equals(Type.INT_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Integer, "valueOf", Types.methodDescriptor(Integer.class, int.class), false);
      } else if (primitive.equals(Type.LONG_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Long, "valueOf", Types.methodDescriptor(Long.class, long.class), false);
      } else if (primitive.equals(Type.FLOAT_TYPE)) {
         return new MethodInsnNode(184, Types.IN_Float, "valueOf", Types.methodDescriptor(Float.class, float.class), false);
      } else {
         return primitive.equals(Type.DOUBLE_TYPE)
            ? new MethodInsnNode(184, Types.IN_Double, "valueOf", Types.methodDescriptor(Double.class, double.class), false)
            : null;
      }
   }

   public static MemberDeclaration splitMemberDeclaration(String memberDeclaration) {
      if (memberDeclaration.matches("^(?>L([^;]+);|([^.]+)\\.)([^(]+)(\\([^)]*\\).+)$")) {
         Matcher matcher = Pattern.compile("^(?>L([^;]+);|([^.]+)\\.)([^(]+)(\\([^)]*\\).+)$").matcher(memberDeclaration);
         if (matcher.find()) {
            return new MemberDeclaration(matcher.group(1) == null ? matcher.group(2) : matcher.group(1), matcher.group(3), matcher.group(4));
         }
      } else if (memberDeclaration.matches("^(?>L([^;]+);|([^.]+)\\.)([^(]+):(.+)$")) {
         Matcher matcher = Pattern.compile("^(?>L([^;]+);|([^.]+)\\.)([^(]+):(.+)$").matcher(memberDeclaration);
         if (matcher.find()) {
            return new MemberDeclaration(matcher.group(1) == null ? matcher.group(2) : matcher.group(1), matcher.group(3), matcher.group(4));
         }
      }

      return null;
   }

   public static AbstractInsnNode getFirstConstructorInstruction(String superClass, MethodNode methodNode) {
      for (AbstractInsnNode first = methodNode.instructions.getFirst(); first != null; first = first.getNext()) {
         if (first.getOpcode() == 183 && ((MethodInsnNode)first).owner.equals(superClass)) {
            return first.getNext();
         }
      }

      return null;
   }

   public static Number getNumber(AbstractInsnNode instruction) {
      if (instruction == null) {
         return null;
      } else if (instruction.getOpcode() >= 2 && instruction.getOpcode() <= 8) {
         return instruction.getOpcode() - 3;
      } else if (instruction.getOpcode() >= 9 && instruction.getOpcode() <= 10) {
         return (long)(instruction.getOpcode() - 9);
      } else if (instruction.getOpcode() >= 11 && instruction.getOpcode() <= 13) {
         return (float)(instruction.getOpcode() - 11);
      } else if (instruction.getOpcode() >= 14 && instruction.getOpcode() <= 15) {
         return (double)(instruction.getOpcode() - 14);
      } else if (instruction.getOpcode() == 16) {
         return (byte)((IntInsnNode)instruction).operand;
      } else if (instruction.getOpcode() == 17) {
         return (short)((IntInsnNode)instruction).operand;
      } else {
         return instruction.getOpcode() == 18 && ((LdcInsnNode)instruction).cst instanceof Number ? (Number)((LdcInsnNode)instruction).cst : null;
      }
   }

   public static boolean compareTypes(Type[] types, Type[] targetTypes) {
      return compareTypes(types, targetTypes, false);
   }

   public static boolean compareTypes(Type[] types, Type[] targetTypes, boolean prepend, Type... additionalNeededTypes) {
      if (additionalNeededTypes.length > 0) {
         Type[] mergedTypes = new Type[types.length + additionalNeededTypes.length];
         if (prepend) {
            System.arraycopy(additionalNeededTypes, 0, mergedTypes, 0, additionalNeededTypes.length);
            System.arraycopy(types, 0, mergedTypes, additionalNeededTypes.length, types.length);
         } else {
            System.arraycopy(types, 0, mergedTypes, 0, types.length);
            System.arraycopy(additionalNeededTypes, 0, mergedTypes, types.length, additionalNeededTypes.length);
         }

         types = mergedTypes;
      }

      if (types.length != targetTypes.length) {
         return false;
      } else {
         for (int i = 0; i < types.length; i++) {
            Type type = types[i];
            Type targetType = targetTypes[i];
            boolean areEqual = type.equals(targetType);
            if (type.getSort() != 10 && !areEqual) {
               return false;
            }

            if (!areEqual && !targetType.equals(Type.getType(Object.class))) {
               return false;
            }
         }

         return true;
      }
   }

   public static boolean compareType(Type type, Type targetType) {
      return type.equals(targetType) ? true : type.getSort() == 10 && targetType.equals(Type.getType(Object.class));
   }

   public static ClassNode cloneClass(ClassNode classNode) {
      ClassNode clonedClass = new ClassNode();
      classNode.accept(clonedClass);
      return clonedClass;
   }

   public static MethodNode cloneMethod(MethodNode methodNode) {
      MethodNode clonedMethod = new MethodNode(
         methodNode.access,
         methodNode.name,
         methodNode.desc,
         methodNode.signature,
         methodNode.exceptions == null ? null : methodNode.exceptions.toArray(new String[0])
      );
      methodNode.accept(clonedMethod);
      return clonedMethod;
   }

   public static InsnList cloneInsnList(InsnList insnList) {
      InsnList clonedInsnList = new InsnList();
      Map<LabelNode, LabelNode> clonedLabels = cloneLabels(insnList);

      for (AbstractInsnNode instruction : insnList.toArray()) {
         clonedInsnList.add(instruction.clone(clonedLabels));
      }

      return clonedInsnList;
   }

   public static Map<LabelNode, LabelNode> cloneLabels(InsnList original) {
      Map<LabelNode, LabelNode> clonedLabels = new HashMap<>();

      for (AbstractInsnNode instruction : original) {
         if (instruction instanceof LabelNode) {
            clonedLabels.put((LabelNode)instruction, new LabelNode());
         }
      }

      return clonedLabels;
   }

   public static ClassNode createEmptyClass(String name) {
      ClassNode node = new ClassNode();
      node.visit(52, 1, slash(name), null, Types.IN_Object, null);
      MethodNode constructor = new MethodNode(1, "<init>", Types.MD_Void, null, null);
      constructor.instructions.add(new VarInsnNode(25, 0));
      constructor.instructions.add(new MethodInsnNode(183, Types.IN_Object, "<init>", Types.MD_Void));
      constructor.instructions.add(new InsnNode(177));
      node.methods.add(constructor);
      return node;
   }

   public static AbstractInsnNode intPush(int i) {
      if (i >= -1 && i <= 5) {
         return new InsnNode(3 + i);
      } else if (i >= -128 && i <= 127) {
         return new IntInsnNode(16, i);
      } else {
         return (AbstractInsnNode)(i >= -32768 && i <= 32767 ? new IntInsnNode(17, i) : new LdcInsnNode(i));
      }
   }

   public static int[] getParameterIndices(MethodNode methodNode) {
      return getParameterIndices(Types.argumentTypes(methodNode), Modifier.isStatic(methodNode.access));
   }

   public static int[] getParameterIndices(Type[] types, boolean isStatic) {
      int[] indices = new int[types.length];
      int current = isStatic ? 0 : 1;

      for (int i = 0; i < types.length; i++) {
         Type type = types[i];
         indices[i] = current;
         current += type.getSize();
      }

      return indices;
   }

   public static void cutParameters(MethodNode methodNode, int count) {
      if (count != 0) {
         if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative");
         } else {
            Type[] parameters = Types.argumentTypes(methodNode);
            parameters = Arrays.copyOf(parameters, parameters.length - count);
            methodNode.desc = Types.methodDescriptor(Types.returnType(methodNode), parameters);
            if (methodNode.visibleParameterAnnotations != null) {
               methodNode.visibleParameterAnnotations = Arrays.copyOf(
                  methodNode.visibleParameterAnnotations, methodNode.visibleParameterAnnotations.length - count
               );
            }

            if (methodNode.invisibleParameterAnnotations != null) {
               methodNode.invisibleParameterAnnotations = Arrays.copyOf(
                  methodNode.invisibleParameterAnnotations, methodNode.invisibleParameterAnnotations.length - count
               );
            }

            if (methodNode.visibleAnnotableParameterCount > 0 && methodNode.visibleAnnotableParameterCount > parameters.length) {
               methodNode.visibleAnnotableParameterCount = parameters.length;
            }

            if (methodNode.invisibleAnnotableParameterCount > 0 && methodNode.invisibleAnnotableParameterCount > parameters.length) {
               methodNode.invisibleAnnotableParameterCount = parameters.length;
            }
         }
      }
   }

   public static void removeParameters(MethodNode methodNode, int... indices) {
      if (indices.length != 0) {
         Arrays.sort(indices);
         List<Type> parameterList = new ArrayList<>(Arrays.asList(Types.argumentTypes(methodNode)));
         Optional<List<List<AnnotationNode>>> visibleParameterAnnotations = Optional.ofNullable(methodNode.visibleParameterAnnotations)
            .map(Arrays::asList)
            .map(ArrayList::new);
         Optional<List<List<AnnotationNode>>> invisibleParameterAnnotations = Optional.ofNullable(methodNode.invisibleParameterAnnotations)
            .map(Arrays::asList)
            .map(ArrayList::new);

         for (int i = indices.length - 1; i >= 0; i--) {
            int index = indices[i];
            parameterList.remove(index);
            visibleParameterAnnotations.ifPresent(annotations -> annotations.remove(index));
            invisibleParameterAnnotations.ifPresent(annotations -> annotations.remove(index));
            if (methodNode.visibleAnnotableParameterCount > 0 && index < methodNode.visibleAnnotableParameterCount) {
               methodNode.visibleAnnotableParameterCount--;
            }

            if (methodNode.invisibleAnnotableParameterCount > 0 && index < methodNode.invisibleAnnotableParameterCount) {
               methodNode.invisibleAnnotableParameterCount--;
            }
         }

         methodNode.desc = Types.methodDescriptor(Types.returnType(methodNode), parameterList.toArray(new Type[0]));
         methodNode.visibleParameterAnnotations = visibleParameterAnnotations.<List[]>map(l -> l.toArray(new List[0])).orElse(null);
         methodNode.invisibleParameterAnnotations = invisibleParameterAnnotations.<List[]>map(l -> l.toArray(new List[0])).orElse(null);
      }
   }

   public static void addParameters(MethodNode methodNode, Type... parameters) {
      if (parameters.length != 0) {
         Type[] oldParameters = Types.argumentTypes(methodNode);
         Type[] newParameters = new Type[oldParameters.length + parameters.length];
         System.arraycopy(oldParameters, 0, newParameters, 0, oldParameters.length);
         System.arraycopy(parameters, 0, newParameters, oldParameters.length, parameters.length);
         methodNode.desc = Types.methodDescriptor(Types.returnType(methodNode), newParameters);
         if (methodNode.visibleParameterAnnotations != null) {
            methodNode.visibleParameterAnnotations = Arrays.copyOf(methodNode.visibleParameterAnnotations, methodNode.visibleParameterAnnotations.length + 1);
         }

         if (methodNode.invisibleParameterAnnotations != null) {
            methodNode.invisibleParameterAnnotations = Arrays.copyOf(
               methodNode.invisibleParameterAnnotations, methodNode.invisibleParameterAnnotations.length + 1
            );
         }
      }
   }

   public static InsnList swap(Type top, Type bottom) {
      InsnList insns = new InsnList();
      if (top.getSize() == 1 && bottom.getSize() == 1) {
         insns.add(new InsnNode(95));
      } else if (top.getSize() == 2 && bottom.getSize() == 2) {
         insns.add(new InsnNode(94));
         insns.add(new InsnNode(88));
      } else if (top.getSize() == 2) {
         insns.add(new InsnNode(91));
         insns.add(new InsnNode(87));
      } else {
         insns.add(new InsnNode(93));
         insns.add(new InsnNode(88));
      }

      return insns;
   }

   public static String dot(String s) {
      return s.replace('/', '.');
   }

   public static String slash(String s) {
      return s.replace('.', '/');
   }

   public static String toDescriptor(Class<?> returnValue, Class<?>... classes) {
      StringBuilder sb = new StringBuilder("(");

      for (Class<?> clazz : classes) {
         sb.append(getDescriptor(clazz));
      }

      sb.append(")");
      sb.append(getDescriptor(returnValue));
      return sb.toString();
   }

   public static String toFieldDescriptor(Class<?> clazz) {
      return getDescriptor(clazz);
   }

   private static String getDescriptor(Class<?> clazz) {
      if (clazz == byte.class) {
         return "B";
      } else if (clazz == char.class) {
         return "C";
      } else if (clazz == double.class) {
         return "D";
      } else if (clazz == float.class) {
         return "F";
      } else if (clazz == int.class) {
         return "I";
      } else if (clazz == long.class) {
         return "J";
      } else if (clazz == short.class) {
         return "S";
      } else if (clazz == boolean.class) {
         return "Z";
      } else if (clazz == void.class) {
         return "V";
      } else {
         return clazz.isArray() ? "[" + getDescriptor(clazz.getComponentType()) : "L" + clazz.getName().replace('.', '/') + ";";
      }
   }
}
