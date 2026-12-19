package org.marcesoft.backend.papertory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Idioma de los mensajes de error de la API: el de la cabecera {@code Accept-Language} (el front envía el
 * de su interfaz). Admite castellano, gallego e inglés, también con región ({@code gl-ES}, {@code en-GB});
 * cualquier otro, o ninguno, se responde en castellano.
 */
@Configuration
public class IdiomaConfig {

    public static final Locale POR_DEFECTO = Locale.of("es");

    // El nombre "localeResolver" es el que busca el DispatcherServlet de Spring MVC
    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolutor = new AcceptHeaderLocaleResolver();
        resolutor.setSupportedLocales(List.of(POR_DEFECTO, Locale.of("gl"), Locale.ENGLISH));
        resolutor.setDefaultLocale(POR_DEFECTO);
        return resolutor;
    }
}
