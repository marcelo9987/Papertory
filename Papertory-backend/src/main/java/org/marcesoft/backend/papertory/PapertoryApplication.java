package org.marcesoft.backend.papertory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada de la aplicación Papertory.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class PapertoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(PapertoryApplication.class, args);
    }
}
