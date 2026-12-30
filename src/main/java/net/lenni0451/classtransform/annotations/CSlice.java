package net.lenni0451.classtransform.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.ANNOTATION_TYPE})
public @interface CSlice {
   @AnnotationRemap(RemapType.ANNOTATION)
   CTarget from() default @CTarget("");

   @AnnotationRemap(RemapType.ANNOTATION)
   CTarget to() default @CTarget("");
}
