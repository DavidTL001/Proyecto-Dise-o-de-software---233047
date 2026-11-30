package dominio;

public class PartidaLlenaException extends DominioException {
    public PartidaLlenaException() {
        super(MotivoRechazo.PARTIDA_LLENA, "La partida ya tiene el máximo de 4 jugadores.");
    }
}
