package net.lenni0451.classtransform.utils.attributes;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ByteVector;

public class AttributeAccessor {
   public static byte[] getContent(Attribute attribute) {
      try {
         Field content = Attribute.class.getDeclaredField("content");
         content.setAccessible(true);
         return (byte[])content.get(attribute);
      } catch (Throwable var2) {
         throw var2;
      }
   }

   public static ByteVector newByteVector(byte[] data) {
      try {
         Constructor<ByteVector> constructor = ByteVector.class.getDeclaredConstructor(byte[].class);
         constructor.setAccessible(true);
         return constructor.newInstance(data);
      } catch (Throwable var2) {
         throw var2;
      }
   }
}
