package net.lenni0451.classtransform.mappings.dynamic;

import java.lang.reflect.Method;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import org.objectweb.asm.tree.ClassNode;

public interface IDynamicRemapper {
   RemapType dynamicRemap(AMapper var1, Class<?> var2, Map<String, Object> var3, Method var4, TransformerManager var5, ClassNode var6, ClassNode var7);
}
