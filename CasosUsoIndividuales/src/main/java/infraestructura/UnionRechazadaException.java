package infraestructura;



import dominio.MotivoRechazo;

public class UnionRechazadaException extends Exception {
    private final MotivoRechazo motivo;

    public UnionRechazadaException(MotivoRechazo motivo, String detalle) {
        super(detalle);
        this.motivo = motivo;
    }

    public MotivoRechazo motivo() { return motivo; }
}
