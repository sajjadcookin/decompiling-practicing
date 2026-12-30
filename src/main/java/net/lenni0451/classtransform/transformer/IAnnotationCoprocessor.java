package net.lenni0451.classtransform.transformer;

import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public interface IAnnotationCoprocessor {
   MethodNode preprocess(TransformerManager var1, ClassNode var2, MethodNode var3, ClassNode var4, MethodNode var5);

   MethodNode transform(TransformerManager var1, ClassNode var2, MethodNode var3, ClassNode var4, MethodNode var5);

   void postprocess(TransformerManager var1, ClassNode var2, MethodNode var3, List<MethodInsnNode> var4, ClassNode var5, MethodNode var6);
}
