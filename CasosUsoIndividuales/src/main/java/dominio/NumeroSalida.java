package dominio;

import java.io.Serializable;


public record NumeroSalida(int valor) implements Serializable {
    public static final int MIN = 1, MAX = 6, POR_DEFECTO = 5;

    public NumeroSalida {
        if (valor < MIN || valor > MAX)
            throw new DatosInvalidosException("El número de salida debe estar entre " + MIN + " y " + MAX + ".");
    }

    public static NumeroSalida porDefecto() {
        return new NumeroSalida(POR_DEFECTO);
    }
}
