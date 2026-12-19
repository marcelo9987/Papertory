package org.marcesoft.backend.papertory;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Los tres ficheros de mensajes tienen las mismas claves y los mismos huecos en cada mensaje,
 * para que ningún idioma se quede sin un texto ni pierda un dato.
 */
class MensajesTest {

    private static final Pattern HUECO = Pattern.compile("\\{\\w+}");

    @Test
    void losTresIdiomasTienenLasMismasClavesYHuecos() throws IOException {
        Properties es = cargar("messages.properties");
        for (String fichero : new String[]{"messages_gl.properties", "messages_en.properties"}) {
            Properties otro = cargar(fichero);
            assertThat(otro.stringPropertyNames()).as(fichero).isEqualTo(es.stringPropertyNames());
            for (String clave : es.stringPropertyNames()) {
                assertThat(huecos(otro.getProperty(clave))).as(fichero + ": " + clave)
                        .isEqualTo(huecos(es.getProperty(clave)));
            }
        }
    }

    @Test
    void losMensajesConArgumentosSonFormatosValidos() throws IOException {
        for (String fichero : new String[]{"messages.properties", "messages_gl.properties", "messages_en.properties"}) {
            Properties mensajes = cargar(fichero);
            for (String clave : mensajes.stringPropertyNames()) {
                String mensaje = mensajes.getProperty(clave);
                if (!mensaje.contains("{0}")) {
                    continue;
                }
                // MessageFormat se come los apóstrofos sueltos: en estos mensajes van dobles
                assertThat(mensaje.replace("''", "")).as(fichero + ": " + clave).doesNotContain("'");
                assertThatCode(() -> new MessageFormat(mensaje)).as(fichero + ": " + clave).doesNotThrowAnyException();
            }
        }
    }

    private static Set<String> huecos(String mensaje) {
        Set<String> encontrados = new TreeSet<>();
        Matcher m = HUECO.matcher(mensaje);
        while (m.find()) {
            encontrados.add(m.group());
        }
        return encontrados;
    }

    private static Properties cargar(String fichero) throws IOException {
        Properties propiedades = new Properties();
        try (Reader lector = new InputStreamReader(
                MensajesTest.class.getResourceAsStream("/" + fichero), StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        }
        return propiedades;
    }
}
