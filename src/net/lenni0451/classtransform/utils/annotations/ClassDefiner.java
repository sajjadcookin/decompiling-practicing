package net.lenni0451.classtransform.utils.annotations;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.lenni0451.classtransform.utils.ASMUtils;
import sun.misc.Unsafe;

public class ClassDefiner<T> {
   private static Unsafe UNSAFE;
   private final Class<T> clazz;

   private static Unsafe getUnsafe() {
      if (UNSAFE == null) {
         for (Field field : Unsafe.class.getDeclaredFields()) {
            if (field.getType() == Unsafe.class) {
               field.setAccessible(true);

               try {
                  UNSAFE = (Unsafe)field.get(null);
                  break;
               } catch (Throwable var5) {
                  throw new RuntimeException("Unable to get unsafe instance", var5);
               }
            }
         }
      }

      return UNSAFE;
   }

   public static String generateClassName(String name) {
      return ASMUtils.slash(ClassDefiner.class.getPackage().getName()) + "/" + name;
   }

   public static <T> ClassDefiner<T> defineAnonymousClass(byte[] bytecode) {
      try {
         Method defineAnonymousClass = Unsafe.class.getDeclaredMethod("defineAnonymousClass", Class.class, byte[].class, Object[].class);
         return new ClassDefiner<>((Class<?>)defineAnonymousClass.invoke(getUnsafe(), ClassDefiner.class, bytecode, new Object[0]));
      } catch (Throwable var7) {
         try {
            Class<?> classOptionClass = Class.forName("java.lang.invoke.MethodHandles$Lookup$ClassOption");
            Object emptyClassOptionArray = Array.newInstance(classOptionClass, 0);
            Method lookupDefineHiddenClass = Lookup.class.getDeclaredMethod("defineHiddenClass", byte[].class, boolean.class, emptyClassOptionArray.getClass());
            Lookup lookup = (Lookup)lookupDefineHiddenClass.invoke(MethodHandles.lookup(), bytecode, false, emptyClassOptionArray);
            return new ClassDefiner<>(lookup.lookupClass());
         } catch (Throwable var6) {
            var6.addSuppressed(var7);
            throw new RuntimeException("Unable to define anonymous class", var6);
         }
      }
   }

   private ClassDefiner(Class<?> clazz) {
      this.clazz = (Class<T>)clazz;
   }

   public Class<?> getClazz() {
      return this.clazz;
   }

   public T newInstance() throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
      return this.newInstance();
   }

   public T newInstance(Object... args) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
      Class<?>[] types = new Class[args.length];

      for (int i = 0; i < args.length; i++) {
         types[i] = args[i].getClass();
      }

      return this.newInstance(types, args);
   }

   public T newInstance(Class<?>[] types, Object[] values) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
      if (types.length != values.length) {
         throw new IllegalArgumentException("Types and values must be of the same length");
      } else {
         Constructor<T> constructor = this.clazz.getDeclaredConstructor(types);
         constructor.setAccessible(true);
         return constructor.newInstance(values);
      }
   }
}
