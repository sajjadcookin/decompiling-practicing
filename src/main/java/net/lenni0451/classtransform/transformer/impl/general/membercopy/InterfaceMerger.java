package net.lenni0451.classtransform.transformer.impl.general.membercopy;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.tree.ClassNode;

public class InterfaceMerger {
   public static void mergeInterfaces(ClassNode transformedClass, ClassNode transformer) {
      if (transformer.interfaces != null) {
         List<String> interfaces = transformedClass.interfaces;
         if (interfaces == null) {
            interfaces = transformedClass.interfaces = new ArrayList();
         }

         for (String anInterface : transformer.interfaces) {
            if (!interfaces.contains(anInterface)) {
               interfaces.add(anInterface);
            }
         }
      }
   }
}
