package dominio;

import java.io.Serializable;


public record ConfiguracionPartida(FichasPorJugador fichas,
                                   CasillasSegurasPorAla seguras,
                                   NumeroSalida numeroSalida) implements Serializable {

    public static ConfiguracionPartida de(int fichas, int seguras, int numeroSalida) {
        return new ConfiguracionPartida(new FichasPorJugador(fichas),
                new CasillasSegurasPorAla(seguras),
                new NumeroSalida(numeroSalida));
    }
}
