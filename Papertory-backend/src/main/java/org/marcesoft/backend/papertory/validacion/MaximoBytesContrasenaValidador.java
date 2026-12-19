package org.marcesoft.backend.papertory.validacion;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validador de {@link MaximoBytesContrasena}.
 */
public class MaximoBytesContrasenaValidador implements ConstraintValidator<MaximoBytesContrasena, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        return valor == null || !ReglasContrasena.superaMaximoBytes(valor);
    }
}
