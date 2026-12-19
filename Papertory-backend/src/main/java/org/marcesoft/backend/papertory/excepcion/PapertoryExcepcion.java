package org.marcesoft.backend.papertory.excepcion;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Excepción base para errores de dominio y aplicación en Papertory.
 * <p>
 * No lleva el texto del error, sino su clave en {@code messages*.properties} y los argumentos que
 * rellenan sus huecos ({@code {0}}, {@code {1}}...). El texto se elige al responder, en el idioma de la
 * petición (ver {@code ManejadorGlobalExcepciones}).
 */
public abstract class PapertoryExcepcion extends RuntimeException {

    // Mismo formato de fecha que la interfaz
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String clave;
    private final transient Object[] argumentos;

    protected PapertoryExcepcion(String clave, Object... argumentos) {
        this(null, clave, argumentos);
    }

    protected PapertoryExcepcion(Throwable causa, String clave, Object... argumentos) {
        // En los registros se ve la clave con sus argumentos
        super(argumentos.length == 0 ? clave : clave + " " + Arrays.toString(argumentos), causa);
        this.clave = clave;
        this.argumentos = Arrays.stream(argumentos).map(PapertoryExcepcion::comoTexto).toArray();
    }

    public String getClave() {
        return clave;
    }

    public Object[] getArgumentos() {
        return argumentos.clone();
    }

    /**
     * MessageFormat formatearía los números con separador de miles según el idioma ("id: 1,234")
     * y las fechas a su manera: se pasan ya como texto.
     */
    private static Object comoTexto(Object argumento) {
        if (argumento instanceof LocalDate fecha) {
            return FORMATO_FECHA.format(fecha);
        }
        return argumento instanceof Number ? argumento.toString() : argumento;
    }
}
