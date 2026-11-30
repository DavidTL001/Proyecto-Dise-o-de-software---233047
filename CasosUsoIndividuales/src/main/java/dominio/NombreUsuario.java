package dominio;

import java.io.Serializable;

public record NombreUsuario(String valor) implements Serializable {
    public static final int MAX_LONGITUD = 20;

    public NombreUsuario {
        if (valor == null || valor.trim().isEmpty())
            throw new DatosInvalidosException("El nombre de usuario no puede estar vacío.");
        valor = valor.trim();
        if (valor.length() > MAX_LONGITUD)
            throw new DatosInvalidosException("El nombre no puede superar " + MAX_LONGITUD + " caracteres.");
    }
}
