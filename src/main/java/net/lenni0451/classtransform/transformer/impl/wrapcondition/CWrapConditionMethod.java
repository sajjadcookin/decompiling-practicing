package net.lenni0451.classtransform.transformer.impl.wrapcondition;

import java.lang.reflect.Modifier;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CWrapConditionMethod implements IWrapConditionTarget<MethodInsnNode> {
   public MethodInsnNode inject(ClassNode transformedClass, ClassNode transformer, MethodNode transformerMethod, MethodNode target, MethodInsnNode insnNode) {
      boolean hasArgs = Types.argumentTypes(transformerMethod).length > 0;
      Type[] argumentTypes = Types.argumentTypes(insnNode.desc);
      boolean isStatic = insnNode.getOpcode() == 184;
      if (hasArgs) {
         Type[] expectedArgs;
         if (isStatic) {
            expectedArgs = argumentTypes;
         } else {
            expectedArgs = new Type[argumentTypes.length + 1];
            expectedArgs[0] = Types.type(insnNode.owner);
            System.arraycopy(argumentTypes, 0, expectedArgs, 1, argumentTypes.length);
         }

         if (!ASMUtils.compareTypes(expectedArgs, Types.argumentTypes(transformerMethod))) {
            String message = "must have ";
            if (expectedArgs.length == 1) {
               message = message + "the arguments of the target method";
            } else {
               message = message + "the instance of the method owner and the arguments of the target method";
            }

            throw new TransformerException(transformerMethod, transformer, message + " as arguments")
               .help(Codifier.of(transformerMethod).param(null).params(expectedArgs));
         }
      }

      int instanceIndex = ASMUtils.getFreeVarIndex(target);
      int[] argIndices = new int[argumentTypes.length];

      for (int i = 0; i < argumentTypes.length; i++) {
         int last = i == 0 ? instanceIndex : argIndices[i - 1];
         argIndices[i] = last + argumentTypes[i].getSize();
      }

      LabelNode end = new LabelNode();
      InsnList insns = new InsnList();

      for (int i = argumentTypes.length - 1; i >= 0; i--) {
         insns.add(new VarInsnNode(argumentTypes[i].getOpcode(54), argIndices[i]));
      }

      if (!isStatic) {
         insns.add(new VarInsnNode(58, instanceIndex));
      }

      if (!Modifier.isStatic(target.access)) {
         insns.add(new VarInsnNode(25, 0));
      }

      if (hasArgs) {
         if (!isStatic) {
            insns.add(new VarInsnNode(25, instanceIndex));
         }

         for (int i = 0; i < argumentTypes.length; i++) {
            insns.add(new VarInsnNode(argumentTypes[i].getOpcode(21), argIndices[i]));
         }
      }

      MethodInsnNode transformerCall;
      if (Modifier.isStatic(target.access)) {
         transformerCall = new MethodInsnNode(
            184, transformedClass.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(transformedClass.access)
         );
      } else {
         transformerCall = new MethodInsnNode(
            Modifier.isInterface(transformedClass.access) ? 185 : 182, transformedClass.name, transformerMethod.name, transformerMethod.desc
         );
      }

      insns.add(transformerCall);
      insns.add(new JumpInsnNode(153, end));
      if (!isStatic) {
         insns.add(new VarInsnNode(25, instanceIndex));
      }

      for (int i = 0; i < argumentTypes.length; i++) {
         insns.add(new VarInsnNode(argumentTypes[i].getOpcode(21), argIndices[i]));
      }

      target.instructions.insertBefore(insnNode, insns);
      target.instructions.insert(insnNode, end);
      return transformerCall;
   }
}
