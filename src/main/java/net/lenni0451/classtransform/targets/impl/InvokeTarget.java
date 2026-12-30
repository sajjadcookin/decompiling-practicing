package net.lenni0451.classtransform.targets.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.MemberDeclaration;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class InvokeTarget implements IInjectionTarget {
   @Override
   public List<AbstractInsnNode> getTargets(Map<String, IInjectionTarget> injectionTargets, MethodNode method, CTarget target, CSlice slice) {
      List<AbstractInsnNode> targets = new ArrayList<>();
      MemberDeclaration memberDeclaration = ASMUtils.splitMemberDeclaration(target.target());
      if (memberDeclaration == null) {
         return null;
      } else {
         int i = 0;

         for (AbstractInsnNode instruction : this.getSlice(injectionTargets, method, slice)) {
            if (instruction instanceof MethodInsnNode methodInsnNode
               && methodInsnNode.owner.equals(memberDeclaration.getOwner())
               && methodInsnNode.name.equals(memberDeclaration.getName())
               && methodInsnNode.desc.equals(memberDeclaration.getDesc())) {
               if (target.ordinal() == -1 || target.ordinal() == i) {
                  targets.add(instruction);
               }

               i++;
            }
         }

         return targets;
      }
   }
}
