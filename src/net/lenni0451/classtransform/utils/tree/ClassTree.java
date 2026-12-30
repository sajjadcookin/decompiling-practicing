package net.lenni0451.classtransform.utils.tree;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.ASMUtils;
import org.objectweb.asm.tree.ClassNode;

public class ClassTree {
   private final Map<String, ClassTree.TreePart> tree = new HashMap<>();
   private final TransformerManager transformerManager;

   public ClassTree() {
      this(null);
   }

   public ClassTree(TransformerManager transformerManager) {
      this.transformerManager = transformerManager;
   }

   public boolean canTransform() {
      return this.transformerManager != null;
   }

   public synchronized ClassTree.TreePart getTreePart(IClassProvider classProvider, String className) throws ClassNotFoundException {
      className = ASMUtils.dot(className);
      if (this.tree.containsKey(className)) {
         return this.tree.get(className);
      } else {
         byte[] bytecode = classProvider.getClass(className);
         if (this.transformerManager != null) {
            byte[] transformed = this.transformerManager.transform(className, bytecode, false);
            if (transformed != null) {
               bytecode = transformed;
            }
         }

         ClassNode node = ASMUtils.fromBytes(bytecode);
         ClassTree.TreePart part = new ClassTree.TreePart(node);
         this.tree.put(className, part);

         int oldSize;
         do {
            oldSize = part.superClasses.size();

            for (String superClass : part.superClasses.toArray(new String[0])) {
               ClassTree.TreePart superTree = this.getTreePart(classProvider, superClass);
               part.superClasses.addAll(superTree.superClasses);
            }
         } while (oldSize != part.superClasses.size());

         return part;
      }
   }

   public class TreePart {
      private final ClassNode node;
      private final String name;
      private final String superClass;
      private final Set<String> superClasses;
      private final int modifiers;

      private TreePart(final ClassNode node) {
         this.node = node;
         this.name = ASMUtils.dot(node.name);
         this.superClass = node.superName;
         this.superClasses = new LinkedHashSet<>();
         if (this.superClass != null) {
            this.superClasses.add(ASMUtils.dot(this.superClass));
         }

         if (node.interfaces != null) {
            for (String inter : node.interfaces) {
               this.superClasses.add(ASMUtils.dot(inter));
            }
         }

         this.modifiers = node.access;
      }

      public ClassNode getNode() {
         return this.node;
      }

      public String getName() {
         return this.name;
      }

      public ClassTree.TreePart parseSuperClass(IClassProvider classProvider) throws ClassNotFoundException {
         return this.superClass == null ? null : ClassTree.this.getTreePart(classProvider, this.superClass);
      }

      public Set<String> getSuperClasses() {
         return Collections.unmodifiableSet(this.superClasses);
      }

      public Set<ClassTree.TreePart> getParsedSuperClasses(IClassProvider classProvider, boolean includeSelf) throws ClassNotFoundException {
         Set<ClassTree.TreePart> out = new LinkedHashSet<>();
         if (includeSelf) {
            out.add(this);
         }

         for (String superClass : this.superClasses) {
            out.add(ClassTree.this.getTreePart(classProvider, superClass));
         }

         return out;
      }

      public int getModifiers() {
         return this.modifiers;
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else if (o != null && this.getClass() == o.getClass()) {
            ClassTree.TreePart treePart = (ClassTree.TreePart)o;
            return Objects.equals(this.name, treePart.name);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.name);
      }
   }
}
