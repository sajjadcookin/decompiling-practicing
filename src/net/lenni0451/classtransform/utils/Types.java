package net.lenni0451.classtransform.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class Types {
   public static final Type T_Object = Type.getType(Object.class);
   public static final String IN_Object = internalName(Object.class);
   public static final String IN_String = internalName(String.class);
   public static final String IN_Void = internalName(Void.class);
   public static final String IN_Boolean = internalName(Boolean.class);
   public static final String IN_Byte = internalName(Byte.class);
   public static final String IN_Short = internalName(Short.class);
   public static final String IN_Character = internalName(Character.class);
   public static final String IN_Integer = internalName(Integer.class);
   public static final String IN_Long = internalName(Long.class);
   public static final String IN_Float = internalName(Float.class);
   public static final String IN_Double = internalName(Double.class);
   public static final String MD_Void = methodDescriptor(void.class);
   public static final String MN_Init = "<init>";
   public static final String MN_Clinit = "<clinit>";

   public static boolean isPrimitive(Type type) {
      if (type.equals(Type.VOID_TYPE)) {
         return true;
      } else if (type.equals(Type.BOOLEAN_TYPE)) {
         return true;
      } else if (type.equals(Type.BYTE_TYPE)) {
         return true;
      } else if (type.equals(Type.SHORT_TYPE)) {
         return true;
      } else if (type.equals(Type.CHAR_TYPE)) {
         return true;
      } else if (type.equals(Type.INT_TYPE)) {
         return true;
      } else if (type.equals(Type.LONG_TYPE)) {
         return true;
      } else {
         return type.equals(Type.FLOAT_TYPE) ? true : type.equals(Type.DOUBLE_TYPE);
      }
   }

   public static Type type(Object ob) {
      if (ob instanceof String s) {
         try {
            return Type.getType(s);
         } catch (Throwable var3) {
            return Type.getObjectType(s);
         }
      } else if (ob instanceof Class) {
         return Type.getType((Class)ob);
      } else if (ob instanceof Field) {
         return Type.getType(((Field)ob).getType());
      } else if (ob instanceof Method) {
         return Type.getType((Method)ob);
      } else if (ob instanceof Constructor) {
         return Type.getType((Constructor)ob);
      } else if (ob instanceof Type) {
         return (Type)ob;
      } else {
         throw new IllegalArgumentException("Unable to convert " + asString(ob) + " into a type");
      }
   }

   public static Type returnType(Object ob) {
      if (ob instanceof String) {
         return Type.getReturnType((String)ob);
      } else if (ob instanceof Method) {
         return Type.getReturnType((Method)ob);
      } else if (ob instanceof MethodNode) {
         return Type.getReturnType(((MethodNode)ob).desc);
      } else if (ob instanceof MethodInsnNode) {
         return Type.getReturnType(((MethodInsnNode)ob).desc);
      } else if (ob instanceof Type) {
         return ((Type)ob).getReturnType();
      } else {
         throw new IllegalArgumentException("Unable to get return type of " + asString(ob));
      }
   }

   public static Type[] argumentTypes(Object ob) {
      if (ob instanceof String) {
         return Type.getArgumentTypes((String)ob);
      } else if (ob instanceof Method) {
         return Type.getArgumentTypes((Method)ob);
      } else if (ob instanceof MethodNode) {
         return Type.getArgumentTypes(((MethodNode)ob).desc);
      } else if (ob instanceof MethodInsnNode) {
         return Type.getArgumentTypes(((MethodInsnNode)ob).desc);
      } else {
         throw new IllegalArgumentException("Unable to get argument types of " + ob);
      }
   }

   public static String internalName(Object ob) {
      try {
         return type(ob).getInternalName();
      } catch (Throwable var2) {
         throw new IllegalArgumentException("Unable to get internal name of " + asString(ob), var2);
      }
   }

   public static String typeDescriptor(Object ob) {
      try {
         return type(ob).getDescriptor();
      } catch (Throwable var2) {
         throw new IllegalArgumentException("Unable to convert " + asString(ob) + " into a descriptor", var2);
      }
   }

   public static String methodDescriptor(Object returnType, Object... arguments) {
      if (returnType instanceof Method) {
         if (arguments.length != 0) {
            throw new IllegalArgumentException("Expected arguments to be empty");
         } else {
            return Type.getMethodDescriptor((Method)returnType);
         }
      } else if (returnType instanceof Constructor) {
         if (arguments.length != 0) {
            throw new IllegalArgumentException("Expected arguments to be empty");
         } else {
            return Type.getConstructorDescriptor((Constructor)returnType);
         }
      } else {
         StringBuilder out = new StringBuilder("(");

         for (Object argument : arguments) {
            out.append(typeDescriptor(argument));
         }

         out.append(")").append(typeDescriptor(returnType));
         return out.toString();
      }
   }

   private static String asString(Object ob) {
      return ob == null ? "null" : ob.toString();
   }
}
