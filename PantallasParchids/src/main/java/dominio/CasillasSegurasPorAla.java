package dominio;

import java.io.Serializable;


public record CasillasSegurasPorAla(int valor) implements Serializable {
    public static final int MIN = 1, MAX = 5;

    public CasillasSegurasPorAla {
        if (valor < MIN || valor > MAX)
            throw new DatosInvalidosException("Las casillas seguras por ala deben estar entre " + MIN + " y " + MAX + ".");
    }
}
