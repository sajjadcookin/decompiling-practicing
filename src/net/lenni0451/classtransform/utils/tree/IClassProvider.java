package net.lenni0451.classtransform.utils.tree;

import java.util.Map;
import java.util.function.Supplier;

public interface IClassProvider {
   byte[] getClass(String var1) throws ClassNotFoundException;

   Map<String, Supplier<byte[]>> getAllClasses();
}
