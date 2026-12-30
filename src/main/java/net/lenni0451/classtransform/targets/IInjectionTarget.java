package net.lenni0451.classtransform.targets;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.exceptions.SliceException;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import net.lenni0451.classtransform.mappings.dynamic.IDynamicRemapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public interface IInjectionTarget extends IDynamicRemapper {
   List<AbstractInsnNode> getTargets(Map<String, IInjectionTarget> var1, MethodNode var2, CTarget var3, CSlice var4);

   default CTarget.Shift getShift(CTarget target) {
      return target.shift();
   }

   default List<AbstractInsnNode> getSlice(Map<String, IInjectionTarget> injectionTargets, MethodNode method, CSlice slice) {
      if (slice == null) {
         return Arrays.asList(method.instructions.toArray());
      } else {
         int from;
         if (slice.from() != null && !slice.from().value().isEmpty()) {
            IInjectionTarget target = injectionTargets.get(slice.from().value().toUpperCase(Locale.ROOT));
            if (target == null) {
               throw SliceException.unknown("from", slice.from().value());
            }

            List<AbstractInsnNode> targets = target.getTargets(injectionTargets, method, slice.from(), null);
            if (targets.size() != 1) {
               throw SliceException.count("From", slice.from().value(), targets.size());
            }

            from = method.instructions.indexOf(targets.get(0));
         } else {
            from = 0;
         }

         int to;
         if (slice.to() != null && !slice.to().value().isEmpty()) {
            IInjectionTarget targetx = injectionTargets.get(slice.to().value().toUpperCase(Locale.ROOT));
            if (targetx == null) {
               throw SliceException.unknown("to", slice.to().value());
            }

            List<AbstractInsnNode> targets = targetx.getTargets(injectionTargets, method, slice.to(), null);
            if (targets.size() != 1) {
               throw SliceException.count("To", slice.to().value(), targets.size());
            }

            to = method.instructions.indexOf(targets.get(0));
         } else {
            to = method.instructions.size();
         }

         List<AbstractInsnNode> instructions = new ArrayList<>();

         for (AbstractInsnNode instruction : method.instructions) {
            instructions.add(instruction);
         }

         Iterator<AbstractInsnNode> it = instructions.iterator();

         while (it.hasNext()) {
            AbstractInsnNode instruction = it.next();
            int index = method.instructions.indexOf(instruction);
            if (index < from || index > to) {
               it.remove();
            }
         }

         return instructions;
      }
   }

   @Override
   default RemapType dynamicRemap(
      AMapper mapper,
      Class<?> annotation,
      Map<String, Object> values,
      Method remappedMethod,
      TransformerManager transformerManager,
      ClassNode target,
      ClassNode transformer
   ) {
      return RemapType.MEMBER;
   }
}
