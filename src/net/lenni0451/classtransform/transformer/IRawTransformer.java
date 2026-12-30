package net.lenni0451.classtransform.transformer;

import net.lenni0451.classtransform.TransformerManager;
import org.objectweb.asm.tree.ClassNode;

@FunctionalInterface
public interface IRawTransformer {
   ClassNode transform(TransformerManager var1, ClassNode var2);
}
