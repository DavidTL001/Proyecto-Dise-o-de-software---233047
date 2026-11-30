package dominio;

public record JugadorSeUnio(String partidaId, String jugadorId, String nombre,
                            boolean anfitrion, int posicion) implements EventoDominio {
}
