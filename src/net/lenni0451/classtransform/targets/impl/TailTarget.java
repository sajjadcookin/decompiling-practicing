package net.lenni0451.classtransform.targets.impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class TailTarget implements IInjectionTarget {
   @Override
   public List<AbstractInsnNode> getTargets(Map<String, IInjectionTarget> injectionTargets, MethodNode method, CTarget target, CSlice slice) {
      for (int i = method.instructions.size() - 1; i >= 0; i--) {
         AbstractInsnNode instruction = method.instructions.get(i);
         if (instruction.getOpcode() >= 172 && instruction.getOpcode() <= 177) {
            return Collections.singletonList(instruction);
         }
      }

      return Collections.emptyList();
   }

   @Override
   public CTarget.Shift getShift(CTarget target) {
      return CTarget.Shift.BEFORE;
   }
}
