package dominio;

public record PartidaConfigurada(String partidaId, int fichas, int seguras, int numeroSalida)
        implements EventoDominio {
}
