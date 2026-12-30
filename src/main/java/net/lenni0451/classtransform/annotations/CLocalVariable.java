package net.lenni0451.classtransform.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.CLASS)
@Target({ElementType.PARAMETER})
public @interface CLocalVariable {
   String name() default "";

   int ordinal() default -1;

   int index() default -1;

   int loadOpcode() default -1;

   boolean modifiable() default false;
}
