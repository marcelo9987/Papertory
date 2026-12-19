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

    String message() default "La contraseña es demasiado larga: como máximo " + ReglasContrasena.MAXIMO_BYTES
            + " caracteres, y menos si lleva tildes, ñ u otros símbolos especiales";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
