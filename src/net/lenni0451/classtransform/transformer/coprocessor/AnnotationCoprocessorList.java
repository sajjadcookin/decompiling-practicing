package net.lenni0451.classtransform.transformer.coprocessor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.transformer.IAnnotationCoprocessor;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class AnnotationCoprocessorList {
   private final List<Supplier<? extends IAnnotationCoprocessor>> coprocessorSupplier;
   private final List<IAnnotationCoprocessor> coprocessors;
   private AnnotationCoprocessorList.State state;

   public AnnotationCoprocessorList() {
      this(new ArrayList<>(), null, AnnotationCoprocessorList.State.OPEN);
   }

   private AnnotationCoprocessorList(
      List<Supplier<? extends IAnnotationCoprocessor>> coprocessorSupplier, List<IAnnotationCoprocessor> coprocessors, AnnotationCoprocessorList.State state
   ) {
      this.coprocessorSupplier = coprocessorSupplier;
      this.coprocessors = coprocessors;
      this.state = state;
   }

   private void expect(AnnotationCoprocessorList.State expected) {
      this.expect(expected, expected);
   }

   private void expect(AnnotationCoprocessorList.State expected, AnnotationCoprocessorList.State newState) {
      if (!this.state.equals(expected)) {
         throw new IllegalStateException("Expected state " + expected.name() + " but got " + this.state.name());
      } else {
         this.state = newState;
      }
   }

   public void add(Supplier<? extends IAnnotationCoprocessor> coprocessorSupplier) {
      this.expect(AnnotationCoprocessorList.State.OPEN);
      this.coprocessorSupplier.add(coprocessorSupplier);
   }

   public AnnotationCoprocessorList build() {
      this.expect(AnnotationCoprocessorList.State.OPEN);
      AnnotationCoprocessorList list = new AnnotationCoprocessorList(null, new ArrayList<>(), AnnotationCoprocessorList.State.BUILT);

      for (Supplier<? extends IAnnotationCoprocessor> supplier : this.coprocessorSupplier) {
         list.coprocessors.add(supplier.get());
      }

      return list;
   }

   public MethodNode preprocess(
      TransformerManager transformerManager, ClassNode transformedClass, MethodNode transformedMethod, ClassNode transformer, MethodNode transformerMethod
   ) {
      this.expect(AnnotationCoprocessorList.State.BUILT, AnnotationCoprocessorList.State.USED);

      for (IAnnotationCoprocessor coprocessor : this.coprocessors) {
         transformerMethod = coprocessor.preprocess(transformerManager, transformedClass, transformedMethod, transformer, transformerMethod);
      }

      for (int i = this.coprocessors.size() - 1; i >= 0; i--) {
         IAnnotationCoprocessor coprocessor = this.coprocessors.get(i);
         transformerMethod = coprocessor.transform(transformerManager, transformedClass, transformedMethod, transformer, transformerMethod);
      }

      return transformerMethod;
   }

   public void postprocess(
      TransformerManager transformerManager,
      ClassNode transformedClass,
      MethodNode transformedMethod,
      List<MethodInsnNode> transformerMethodCalls,
      ClassNode transformer,
      MethodNode transformerMethod
   ) {
      this.expect(AnnotationCoprocessorList.State.USED, AnnotationCoprocessorList.State.CLOSED);

      for (IAnnotationCoprocessor coprocessor : this.coprocessors) {
         coprocessor.postprocess(transformerManager, transformedClass, transformedMethod, transformerMethodCalls, transformer, transformerMethod);
      }
   }

   private static enum State {
      OPEN,
      BUILT,
      USED,
      CLOSED;
   }
}
