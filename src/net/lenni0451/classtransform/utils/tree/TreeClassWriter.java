package net.lenni0451.classtransform.utils.tree;

import java.lang.reflect.Modifier;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.ClassWriter;

public class TreeClassWriter extends ClassWriter {
   private final ClassTree classTree;
   private final IClassProvider classProvider;

   public TreeClassWriter(ClassTree classTree, IClassProvider classProvider) {
      this(2, classTree, classProvider);
   }

   public TreeClassWriter(int flags, ClassTree classTree, IClassProvider classProvider) {
      super(flags);
      this.classTree = classTree;
      this.classProvider = classProvider;
   }

   protected String getCommonSuperClass(String type1, String type2) {
      try {
         if (!type1.equals(Types.IN_Object) && !type2.equals(Types.IN_Object)) {
            ClassTree.TreePart class1 = this.classTree.getTreePart(this.classProvider, type1);
            ClassTree.TreePart class2 = this.classTree.getTreePart(this.classProvider, type2);
            if (class2.getSuperClasses().contains(class1.getName())) {
               return type1;
            } else if (class1.getSuperClasses().contains(class2.getName())) {
               return type2;
            } else if (!Modifier.isInterface(class1.getModifiers()) && !Modifier.isInterface(class2.getModifiers())) {
               do {
                  class1 = class1.parseSuperClass(this.classProvider);
                  if (class1 == null) {
                     return Types.IN_Object;
                  }
               } while (!class2.getSuperClasses().contains(class1.getName()));

               return ASMUtils.slash(class1.getName());
            } else {
               return Types.IN_Object;
            }
         } else {
            return Types.IN_Object;
         }
      } catch (Throwable var5) {
         throw var5;
      }
   }
}
