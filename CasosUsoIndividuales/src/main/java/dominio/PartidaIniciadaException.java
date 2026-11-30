package dominio;

public class PartidaIniciadaException extends DominioException {
    public PartidaIniciadaException() {
        super(MotivoRechazo.PARTIDA_INICIADA, "La partida ya inició; no admite más jugadores.");
    }
}
