package utilitario;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Fechas {

    public static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Convierte "dd/MM/yyyy" a LocalDate; devuelve null si el texto no es una fecha válida
    public static LocalDate convertir(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatear(LocalDate fecha) {
        return fecha == null ? "-" : fecha.format(FORMATO);
    }
}
