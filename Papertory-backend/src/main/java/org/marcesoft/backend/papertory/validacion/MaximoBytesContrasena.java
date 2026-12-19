package org.marcesoft.backend.papertory.validacion;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * La contraseña no puede ocupar más de {@link ReglasContrasena#MAXIMO_BYTES} bytes en UTF-8,
 * el máximo que admite BCrypt. Un valor nulo se considera válido.
 */
@Documented
@Constraint(validatedBy = MaximoBytesContrasenaValidador.class)
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaximoBytesContrasena {

    // Texto en messages*.properties; {max} se rellena con el atributo max
    String message() default "{validacion.contrasena.larga}";

    int max() default ReglasContrasena.MAXIMO_BYTES;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
