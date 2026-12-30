package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.injection.COverride;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.transformer.types.RemovingTargetAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class COverrideAnnotationHandler extends RemovingTargetAnnotationHandler<COverride> {
   public COverrideAnnotationHandler() {
      super(COverride.class, COverride::value);
   }

   public void transform(
      COverride annotation,
      TransformerManager transformerManager,
      ClassNode transformedClass,
      ClassNode transformer,
      MethodNode transformerMethod,
      MethodNode target
   ) {
      if (Modifier.isStatic(target.access) != Modifier.isStatic(transformerMethod.access)) {
         throw TransformerException.wrongStaticAccess(transformerMethod, transformer, Modifier.isStatic(target.access));
      } else if (!ASMUtils.compareTypes(Types.argumentTypes(target.desc), Types.argumentTypes(transformerMethod.desc))) {
         throw TransformerException.wrongArguments(transformerMethod, transformer, Types.argumentTypes(target.desc));
      } else if (ASMUtils.isAccessLower(transformerMethod.access, target.access)) {
         throw new TransformerException(transformerMethod, transformer, "must have higher/equal access than original method");
      } else {
         transformerMethod.name = target.name;
         transformerMethod.desc = target.desc;
         transformedClass.methods.remove(target);
         this.prepareForCopy(transformer, transformerMethod);
         Remapper.remapAndAdd(transformer, transformedClass, transformerMethod);
      }
   }
}
