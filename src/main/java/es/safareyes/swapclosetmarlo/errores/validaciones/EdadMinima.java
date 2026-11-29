
package es.safareyes.swapclosetmarlo.errores.validaciones;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Constraint(validatedBy = EdadMinimaValidador.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EdadMinima {

    String message() default "Debes tener al menos 16 años";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
