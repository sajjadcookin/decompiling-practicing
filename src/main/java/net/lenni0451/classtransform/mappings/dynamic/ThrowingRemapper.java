package net.lenni0451.classtransform.mappings.dynamic;

import java.lang.reflect.Method;
import java.util.Map;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.annotation.RemapType;
import org.objectweb.asm.tree.ClassNode;

public class ThrowingRemapper implements IDynamicRemapper {
   @Override
   public RemapType dynamicRemap(
      AMapper mapper,
      Class<?> annotation,
      Map<String, Object> values,
      Method remappedMethod,
      TransformerManager transformerManager,
      ClassNode target,
      ClassNode transformer
   ) {
      throw new UnsupportedOperationException("Annotation '" + annotation.getName() + "' with dynamic remapping has no remapper set!");
   }
}
