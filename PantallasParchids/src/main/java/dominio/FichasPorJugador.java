package dominio;

import java.io.Serializable;


public record FichasPorJugador(int valor) implements Serializable {
    public static final int MIN = 3, MAX = 6;

    public FichasPorJugador {
        if (valor < MIN || valor > MAX)
            throw new DatosInvalidosException("Las fichas por jugador deben estar entre " + MIN + " y " + MAX + ".");
    }
}
