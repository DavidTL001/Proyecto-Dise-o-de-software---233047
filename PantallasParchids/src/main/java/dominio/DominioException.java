package dominio;


public class DominioException extends RuntimeException {
    private final MotivoRechazo motivo;

    public DominioException(MotivoRechazo motivo, String mensaje) {
        super(mensaje);
        this.motivo = motivo;
    }

    public MotivoRechazo motivo() {
        return motivo;
    }
}
