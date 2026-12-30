package net.lenni0451.classtransform.annotations.injection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface CInject {
   @AnnotationRemap(
      value = RemapType.SHORT_MEMBER,
      allowClassPrefix = true
   )
   String[] method();

   @AnnotationRemap(RemapType.ANNOTATION)
   CTarget[] target();

   @AnnotationRemap(RemapType.ANNOTATION)
   CSlice slice() default @CSlice;

   boolean cancellable() default false;
}
