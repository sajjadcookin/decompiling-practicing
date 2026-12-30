package dev.zprestige.prestige.inject;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.objectweb.asm.Type;

public final class Access {
   public static final int GET_FIELD = 0;
   public static final int PUT_FIELD = 1;
   public static final int GET_STATIC = 2;
   public static final int PUT_STATIC = 3;
   public static final int VIRTUAL = 4;
   public static final int STATIC = 5;

   private Access() {
   }

   public static MethodHandle resolve(String owner, String name, String desc, int kind) throws ReflectiveOperationException {
      Class<?> ref = Class.forName(owner, false, Access.class.getClassLoader());
      Class<?> decl = declaring(ref, name, desc, kind);
      Lookup lookup = MethodHandles.privateLookupIn(decl, MethodHandles.lookup());
      switch (kind) {
         case 0: {
            Class<?> t = fieldType(decl, name);
            return lookup.findGetter(decl, name, t).asType(MethodType.methodType(t, Object.class));
         }
         case 1: {
            Class<?> t = fieldType(decl, name);
            return lookup.findSetter(decl, name, t).asType(MethodType.methodType(void.class, Object.class, t));
         }
         case 2:
            return lookup.findStaticGetter(decl, name, fieldType(decl, name));
         case 3:
            return lookup.findStaticSetter(decl, name, fieldType(decl, name));
         case 4:
            MethodType type = MethodType.fromMethodDescriptorString(desc, Access.class.getClassLoader());
            return lookup.findVirtual(decl, name, type).asType(type.insertParameterTypes(0, Object.class));
         default:
            return lookup.findStatic(decl, name, MethodType.fromMethodDescriptorString(desc, Access.class.getClassLoader()));
      }
   }

   private static Class<?> fieldType(Class<?> decl, String name) throws NoSuchFieldException {
      return decl.getDeclaredField(name).getType();
   }

   private static Class<?> declaring(Class<?> ref, String name, String desc, int kind) throws ReflectiveOperationException {
      boolean field = kind <= 3;

      for (Class<?> c = ref; c != null; c = c.getSuperclass()) {
         if (field) {
            for (Field f : c.getDeclaredFields()) {
               if (f.getName().equals(name)) {
                  return c;
               }
            }
         } else {
            for (Method m : c.getDeclaredMethods()) {
               if (m.getName().equals(name) && Type.getMethodDescriptor(m).equals(desc)) {
                  return c;
               }
            }
         }
      }

      throw field ? new NoSuchFieldException(ref.getName() + "." + name) : new NoSuchMethodException(ref.getName() + "." + name + desc);
   }
}
