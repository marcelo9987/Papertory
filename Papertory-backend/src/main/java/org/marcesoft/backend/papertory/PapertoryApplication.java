package org.marcesoft.backend.papertory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.util.TimeZone;

/**
 * Punto de entrada de la aplicación Papertory.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PapertoryApplication {

    /**
     * Zona horaria de los usuarios. Las fechas ({@code LocalDate.now()}, {@code @PastOrPresent}...) se calculan
     * con la zona por defecto de la JVM, y en Render el servidor está en UTC: entre las 00:00 y la 01:00
     * (02:00 en verano) de España, "hoy" en el navegador sería "mañana" para el backend.
     */
    static final String ZONA_HORARIA = "Europe/Madrid";

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(ZONA_HORARIA));
        SpringApplication.run(PapertoryApplication.class, args);
    }
}
