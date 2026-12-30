package net.lenni0451.classtransform.transformer.impl.wrapcondition;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public interface IWrapConditionTarget<T extends AbstractInsnNode> {
   MethodInsnNode inject(ClassNode var1, ClassNode var2, MethodNode var3, MethodNode var4, T var5);
}
