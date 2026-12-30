package net.lenni0451.classtransform.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.lenni0451.classtransform.mappings.annotation.AnnotationRemap;
import net.lenni0451.classtransform.mappings.annotation.RemapType;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface CTransformer {
   Class<?>[] value() default {};

   @AnnotationRemap(RemapType.CLASS)
   String[] name() default {};
}
