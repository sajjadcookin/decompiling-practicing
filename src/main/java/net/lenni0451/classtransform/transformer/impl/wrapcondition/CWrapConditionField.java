package net.lenni0451.classtransform.transformer.impl.wrapcondition;

import java.lang.reflect.Modifier;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CWrapConditionField implements IWrapConditionTarget<FieldInsnNode> {
   public MethodInsnNode inject(ClassNode transformedClass, ClassNode transformer, MethodNode transformerMethod, MethodNode target, FieldInsnNode insnNode) {
      boolean hasArgs = Types.argumentTypes(transformerMethod).length > 0;
      Type fieldType = Types.type(insnNode.desc);
      boolean isStatic = insnNode.getOpcode() == 179;
      if (hasArgs) {
         Type[] expectedArgs;
         if (isStatic) {
            expectedArgs = new Type[]{fieldType};
         } else {
            expectedArgs = new Type[]{Types.type(insnNode.owner), fieldType};
         }

         if (!ASMUtils.compareTypes(expectedArgs, Types.argumentTypes(transformerMethod))) {
            String message = "must have ";
            if (expectedArgs.length == 1) {
               message = message + "the new value for the field";
            } else {
               message = message + "the instance of the field owner and the new value for the field";
            }

            throw new TransformerException(transformerMethod, transformer, message + " as arguments")
               .help(Codifier.of(transformerMethod).param(null).params(expectedArgs));
         }
      }

      int instanceIndex = ASMUtils.getFreeVarIndex(target);
      int valueIndex = instanceIndex + (isStatic ? 0 : 1);
      LabelNode end = new LabelNode();
      InsnList insns = new InsnList();
      insns.add(new VarInsnNode(fieldType.getOpcode(54), valueIndex));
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

         insns.add(new VarInsnNode(fieldType.getOpcode(21), valueIndex));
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

      insns.add(new VarInsnNode(fieldType.getOpcode(21), valueIndex));
      target.instructions.insertBefore(insnNode, insns);
      target.instructions.insert(insnNode, end);
      return transformerCall;
   }
}
