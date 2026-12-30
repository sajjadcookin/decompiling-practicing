package net.lenni0451.classtransform.utils.annotations;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.tree.ClassTree;
import net.lenni0451.classtransform.utils.tree.IClassProvider;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

public class AnnotationParser<T extends Annotation> {
   private final Class<T> type;
   private final ClassTree classTree;
   private final IClassProvider classProvider;
   private Map<String, Object> values;
   private List<String> initializedDefaultValues;
   private ClassNode node;

   public static <T extends Annotation> T parse(Class<T> type, TransformerManager transformerManager, Map<String, Object> values) {
      return new AnnotationParser<>(type, transformerManager.getClassTree(), transformerManager.getClassProvider()).parse(values);
   }

   public static <T extends Annotation> T parse(Class<T> type, ClassTree classTree, IClassProvider classProvider, Map<String, Object> values) {
      return new AnnotationParser<>(type, classTree, classProvider).parse(values);
   }

   @Deprecated
   public static Map<String, Object> listToMap(List<Object> list) {
      return AnnotationUtils.listToMap(list);
   }

   @Deprecated
   public static List<Object> mapToList(Map<String, Object> map) {
      return AnnotationUtils.mapToList(map);
   }

   public AnnotationParser(Class<T> type, ClassTree classTree, IClassProvider classProvider) {
      this.type = type;
      this.classTree = classTree;
      this.classProvider = classProvider;
   }

   public T parse(Map<String, Object> values) {
      this.initDefaults(values);
      this.defineBase();
      this.declareMethods();

      try {
         return ClassDefiner.<T>defineAnonymousClass(ASMUtils.toBytes(this.node, this.classTree, this.classProvider))
            .newInstance(new Class[]{ClassTree.class, IClassProvider.class, Map.class}, new Object[]{this.classTree, this.classProvider, this.values});
      } catch (Throwable var3) {
         throw new IllegalStateException("Failed to create instance of '" + this.type.getName() + "'", var3);
      }
   }

   private void initDefaults(Map<String, Object> values) {
      this.initializedDefaultValues = new ArrayList<>();

      for (Method method : this.type.getDeclaredMethods()) {
         if (!values.containsKey(method.getName())) {
            Object defaultValue = method.getDefaultValue();
            if (defaultValue == null) {
               if (!method.getName().equals("ordinal") || method.getReturnType() != int.class) {
                  continue;
               }

               defaultValue = -1;
            }

            values.put(method.getName(), defaultValue);
            this.initializedDefaultValues.add(method.getName());
         }
      }

      this.values = values;
   }

   private void defineBase() {
      this.node = new ClassNode();
      this.node
         .visit(
            52,
            1,
            ClassDefiner.generateClassName("AnnotationWrapper"),
            null,
            Types.IN_Object,
            new String[]{Types.internalName(this.type), Types.internalName(IParsedAnnotation.class)}
         );
      this.node.visitField(2, "classTree", Types.typeDescriptor(ClassTree.class), null, null).visitEnd();
      this.node.visitField(2, "classProvider", Types.typeDescriptor(IClassProvider.class), null, null).visitEnd();
      this.node.visitField(2, "values", Types.typeDescriptor(Map.class), null, null).visitEnd();
      MethodVisitor constructor = this.node
         .visitMethod(1, "<init>", Types.methodDescriptor(void.class, ClassTree.class, IClassProvider.class, Map.class), null, null);
      constructor.visitVarInsn(25, 0);
      constructor.visitMethodInsn(183, Types.IN_Object, "<init>", Types.MD_Void, false);
      constructor.visitVarInsn(25, 0);
      constructor.visitVarInsn(25, 1);
      constructor.visitFieldInsn(181, this.node.name, "classTree", Types.typeDescriptor(ClassTree.class));
      constructor.visitVarInsn(25, 0);
      constructor.visitVarInsn(25, 2);
      constructor.visitFieldInsn(181, this.node.name, "classProvider", Types.typeDescriptor(IClassProvider.class));
      constructor.visitVarInsn(25, 0);
      constructor.visitVarInsn(25, 3);
      constructor.visitFieldInsn(181, this.node.name, "values", Types.typeDescriptor(Map.class));
      constructor.visitInsn(177);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "equals", Types.methodDescriptor(boolean.class, Object.class), null, null);
      constructor.visitInsn(3);
      constructor.visitInsn(172);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "hashCode", Types.methodDescriptor(int.class), null, null);
      constructor.visitInsn(3);
      constructor.visitInsn(172);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "toString", Types.methodDescriptor(String.class), null, null);
      constructor.visitLdcInsn("AnnotationWrapper");
      constructor.visitInsn(176);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "annotationType", Types.methodDescriptor(Class.class), null, null);
      constructor.visitLdcInsn(Types.type(this.type));
      constructor.visitInsn(176);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "getValues", Types.methodDescriptor(Map.class), null, null);
      constructor.visitVarInsn(25, 0);
      constructor.visitFieldInsn(180, this.node.name, "values", Types.typeDescriptor(Map.class));
      constructor.visitInsn(176);
      constructor.visitEnd();
      constructor = this.node.visitMethod(1, "wasSet", Types.methodDescriptor(boolean.class, String.class), null, null);

      for (String value : this.values.keySet()) {
         if (!this.initializedDefaultValues.contains(value)) {
            Label jumpAfter = new Label();
            constructor.visitVarInsn(25, 1);
            constructor.visitLdcInsn(value);
            constructor.visitMethodInsn(182, Types.IN_String, "equals", Types.methodDescriptor(boolean.class, Object.class), false);
            constructor.visitJumpInsn(153, jumpAfter);
            constructor.visitInsn(4);
            constructor.visitInsn(172);
            constructor.visitLabel(jumpAfter);
         }
      }

      constructor.visitInsn(3);
      constructor.visitInsn(172);
      constructor.visitEnd();
   }

   private void declareMethods() {
      for (Method method : this.type.getDeclaredMethods()) {
         MethodVisitor methodVisitor = this.node.visitMethod(1, method.getName(), Types.methodDescriptor(method), null, null);
         Object value = this.values.get(method.getName());
         this.visit(methodVisitor, method.getReturnType(), value);
         methodVisitor.visitInsn(ASMUtils.getReturnOpcode(Types.returnType(method)));
         methodVisitor.visitEnd();
      }
   }

   private void visit(MethodVisitor methodVisitor, Class<?> type, Object value) {
      if (value == null) {
         if (type.equals(boolean.class) || type.equals(Boolean.class)) {
            methodVisitor.visitInsn(3);
         } else if (type.equals(byte.class) || type.equals(Byte.class)) {
            methodVisitor.visitIntInsn(16, 0);
         } else if (type.equals(short.class) || type.equals(Short.class)) {
            methodVisitor.visitIntInsn(17, 0);
         } else if (type.equals(char.class) || type.equals(Character.class)) {
            methodVisitor.visitIntInsn(17, 0);
         } else if (type.equals(int.class) || type.equals(Integer.class)) {
            methodVisitor.visitLdcInsn(0);
         } else if (type.equals(long.class) || type.equals(Long.class)) {
            methodVisitor.visitLdcInsn(0L);
         } else if (type.equals(float.class) || type.equals(Float.class)) {
            methodVisitor.visitLdcInsn(0.0F);
         } else if (!type.equals(double.class) && !type.equals(Double.class)) {
            methodVisitor.visitInsn(1);
         } else {
            methodVisitor.visitLdcInsn(0.0);
         }
      } else {
         if (type.equals(boolean.class) || type.equals(Boolean.class)) {
            this.visitBoolean(methodVisitor, value);
         } else if (type.equals(byte.class) || type.equals(Byte.class)) {
            this.visitByte(methodVisitor, value);
         } else if (type.equals(short.class) || type.equals(Short.class)) {
            this.visitShort(methodVisitor, value);
         } else if (type.equals(char.class) || type.equals(Character.class)) {
            this.visitChar(methodVisitor, value);
         } else if (type.equals(int.class) || type.equals(Integer.class)) {
            this.visitInt(methodVisitor, value);
         } else if (type.equals(long.class) || type.equals(Long.class)) {
            this.visitLong(methodVisitor, value);
         } else if (type.equals(float.class) || type.equals(Float.class)) {
            this.visitFloat(methodVisitor, value);
         } else if (type.equals(double.class) || type.equals(Double.class)) {
            this.visitDouble(methodVisitor, value);
         } else if (type.equals(String.class)) {
            this.visitString(methodVisitor, value);
         } else if (type.equals(Class.class) || type.equals(Type.class)) {
            this.visitClass(methodVisitor, value);
         } else if (type.isEnum()) {
            this.visitEnum(methodVisitor, value);
         } else if (!type.isAnnotation() && !type.equals(AnnotationNode.class)) {
            if (!type.isArray() && !List.class.isAssignableFrom(type)) {
               throw new IllegalArgumentException("Unsupported type: " + type);
            }

            this.visitArray(methodVisitor, type.getComponentType(), value);
         } else {
            this.visitAnnotation(methodVisitor, value);
         }
      }
   }

   private void visitBoolean(MethodVisitor methodVisitor, Object value) {
      boolean b = (Boolean)value;
      methodVisitor.visitInsn(b ? 4 : 3);
   }

   private void visitByte(MethodVisitor methodVisitor, Object value) {
      byte b = (Byte)value;
      methodVisitor.visitIntInsn(16, b);
   }

   private void visitShort(MethodVisitor methodVisitor, Object value) {
      short s = (Short)value;
      methodVisitor.visitIntInsn(17, s);
   }

   private void visitChar(MethodVisitor methodVisitor, Object value) {
      char c = (Character)value;
      methodVisitor.visitIntInsn(17, c);
   }

   private void visitInt(MethodVisitor methodVisitor, Object value) {
      int i = (Integer)value;
      methodVisitor.visitLdcInsn(i);
   }

   private void visitLong(MethodVisitor methodVisitor, Object value) {
      long l = (Long)value;
      methodVisitor.visitLdcInsn(l);
   }

   private void visitFloat(MethodVisitor methodVisitor, Object value) {
      float f = (Float)value;
      methodVisitor.visitLdcInsn(f);
   }

   private void visitDouble(MethodVisitor methodVisitor, Object value) {
      double d = (Double)value;
      methodVisitor.visitLdcInsn(d);
   }

   private void visitString(MethodVisitor methodVisitor, Object value) {
      String s = (String)value;
      methodVisitor.visitLdcInsn(s);
   }

   private void visitClass(MethodVisitor methodVisitor, Object value) {
      if (!(value instanceof Class) && !(value instanceof Type)) {
         throw new IllegalArgumentException("Unexpected value class for type 'Class': " + value.getClass());
      } else {
         this.visitType(methodVisitor, value);
      }
   }

   private void visitEnum(MethodVisitor methodVisitor, Object value) {
      if (value instanceof Enum<?> e) {
         methodVisitor.visitFieldInsn(178, Types.internalName(e.getDeclaringClass()), e.name(), Types.typeDescriptor(e.getDeclaringClass()));
      } else {
         if (!(value instanceof String[] enumValue)) {
            throw new IllegalArgumentException("Unexpected value class for type 'Enum': " + value.getClass());
         }

         methodVisitor.visitFieldInsn(178, Types.internalName(enumValue[0]), enumValue[1], enumValue[0]);
      }
   }

   private void visitAnnotation(MethodVisitor methodVisitor, Object value) {
      Type annotationType;
      if (value instanceof Annotation) {
         annotationType = Types.type(((Annotation)value).annotationType());
      } else {
         if (!(value instanceof AnnotationNode)) {
            throw new IllegalArgumentException("Unexpected value class for type 'Annotation': " + value.getClass());
         }

         annotationType = Types.type(((AnnotationNode)value).desc);
      }

      methodVisitor.visitLdcInsn(annotationType);
      methodVisitor.visitVarInsn(25, 0);
      methodVisitor.visitFieldInsn(180, this.node.name, "classTree", Types.typeDescriptor(ClassTree.class));
      methodVisitor.visitVarInsn(25, 0);
      methodVisitor.visitFieldInsn(180, this.node.name, "classProvider", Types.typeDescriptor(IClassProvider.class));
      methodVisitor.visitTypeInsn(187, Types.internalName(HashMap.class));
      methodVisitor.visitInsn(89);
      methodVisitor.visitMethodInsn(183, Types.internalName(HashMap.class), "<init>", Types.MD_Void, false);
      if (value instanceof Annotation a) {
         for (Method method : a.annotationType().getDeclaredMethods()) {
            if (Modifier.isAbstract(method.getModifiers())) {
               Object returnValue;
               try {
                  returnValue = method.invoke(value);
               } catch (Throwable var11) {
                  throw new IllegalStateException(
                     "Failed to invoke method '" + method.getName() + "' on annotation '" + a.annotationType().getName() + "'", var11
                  );
               }

               methodVisitor.visitInsn(89);
               methodVisitor.visitLdcInsn(method.getName());
               this.visit(methodVisitor, method.getReturnType(), returnValue);
               this.visitPrimitiveWrap(methodVisitor, method.getReturnType());
               methodVisitor.visitMethodInsn(185, Types.internalName(Map.class), "put", Types.methodDescriptor(Object.class, Object.class, Object.class), true);
               methodVisitor.visitInsn(87);
            }
         }
      } else {
         AnnotationNode a = (AnnotationNode)value;
         Map<String, Object> map = AnnotationUtils.listToMap(a.values);

         for (Entry<String, Object> entry : map.entrySet()) {
            methodVisitor.visitInsn(89);
            methodVisitor.visitLdcInsn(entry.getKey());
            this.visit(methodVisitor, entry.getValue().getClass(), entry.getValue());
            this.visitPrimitiveWrap(methodVisitor, entry.getValue().getClass());
            methodVisitor.visitMethodInsn(185, Types.internalName(Map.class), "put", Types.methodDescriptor(Object.class, Object.class, Object.class), true);
            methodVisitor.visitInsn(87);
         }
      }

      methodVisitor.visitMethodInsn(
         184,
         Types.internalName(AnnotationParser.class),
         "parse",
         Types.methodDescriptor(Annotation.class, Class.class, ClassTree.class, IClassProvider.class, Map.class),
         false
      );
      methodVisitor.visitTypeInsn(192, Types.internalName(annotationType));
   }

   private void visitArray(MethodVisitor methodVisitor, Class<?> arrayType, Object value) {
      if (value instanceof Object[] array) {
         methodVisitor.visitIntInsn(16, array.length);
         methodVisitor.visitTypeInsn(189, Types.internalName(arrayType));

         for (int i = 0; i < array.length; i++) {
            methodVisitor.visitInsn(89);
            methodVisitor.visitLdcInsn(i);
            this.visit(methodVisitor, arrayType, array[i]);
            methodVisitor.visitInsn(83);
         }
      } else {
         if (!(value instanceof List<?> array)) {
            throw new IllegalArgumentException("Unexpected value class for type 'Array': " + value.getClass());
         }

         methodVisitor.visitIntInsn(16, array.size());
         methodVisitor.visitTypeInsn(189, Types.internalName(arrayType));

         for (int i = 0; i < array.size(); i++) {
            methodVisitor.visitInsn(89);
            methodVisitor.visitLdcInsn(i);
            this.visit(methodVisitor, arrayType, array.get(i));
            methodVisitor.visitInsn(83);
         }
      }
   }

   private void visitPrimitiveWrap(MethodVisitor methodVisitor, Class<?> type) {
      if (type.equals(boolean.class) || type.equals(Boolean.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Boolean, "valueOf", Types.methodDescriptor(Boolean.class, boolean.class), false);
      } else if (type.equals(byte.class) || type.equals(Byte.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Byte, "valueOf", Types.methodDescriptor(Byte.class, byte.class), false);
      } else if (type.equals(short.class) || type.equals(Short.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Short, "valueOf", Types.methodDescriptor(Short.class, short.class), false);
      } else if (type.equals(char.class) || type.equals(Character.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Character, "valueOf", Types.methodDescriptor(Character.class, char.class), false);
      } else if (type.equals(int.class) || type.equals(Integer.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Integer, "valueOf", Types.methodDescriptor(Integer.class, int.class), false);
      } else if (type.equals(long.class) || type.equals(Long.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Long, "valueOf", Types.methodDescriptor(Long.class, long.class), false);
      } else if (type.equals(float.class) || type.equals(Float.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Float, "valueOf", Types.methodDescriptor(Float.class, float.class), false);
      } else if (type.equals(double.class) || type.equals(Double.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_Double, "valueOf", Types.methodDescriptor(Double.class, double.class), false);
      } else if (type.equals(String.class)) {
         methodVisitor.visitMethodInsn(184, Types.IN_String, "valueOf", Types.methodDescriptor(String.class, Object.class), false);
      }
   }

   private void visitType(MethodVisitor methodVisitor, Object typeOrClass) {
      if (Type.VOID_TYPE.equals(typeOrClass) || void.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Void, "TYPE", "Ljava/lang/Class;");
      } else if (Type.BOOLEAN_TYPE.equals(typeOrClass) || boolean.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Boolean, "TYPE", "Ljava/lang/Class;");
      } else if (Type.BYTE_TYPE.equals(typeOrClass) || byte.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Byte, "TYPE", "Ljava/lang/Class;");
      } else if (Type.SHORT_TYPE.equals(typeOrClass) || short.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Short, "TYPE", "Ljava/lang/Class;");
      } else if (Type.CHAR_TYPE.equals(typeOrClass) || char.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Character, "TYPE", "Ljava/lang/Class;");
      } else if (Type.INT_TYPE.equals(typeOrClass) || int.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Integer, "TYPE", "Ljava/lang/Class;");
      } else if (Type.LONG_TYPE.equals(typeOrClass) || long.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Long, "TYPE", "Ljava/lang/Class;");
      } else if (Type.FLOAT_TYPE.equals(typeOrClass) || float.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Float, "TYPE", "Ljava/lang/Class;");
      } else if (Type.DOUBLE_TYPE.equals(typeOrClass) || double.class.equals(typeOrClass)) {
         methodVisitor.visitFieldInsn(178, Types.IN_Double, "TYPE", "Ljava/lang/Class;");
      } else if (typeOrClass instanceof Class) {
         methodVisitor.visitLdcInsn(Types.type(typeOrClass));
      } else {
         if (!(typeOrClass instanceof Type)) {
            throw new IllegalArgumentException("Unexpected type or class: " + typeOrClass);
         }

         methodVisitor.visitLdcInsn(typeOrClass);
      }
   }
}
