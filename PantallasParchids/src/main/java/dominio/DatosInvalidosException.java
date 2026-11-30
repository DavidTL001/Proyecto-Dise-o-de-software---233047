package dominio;

public class DatosInvalidosException extends DominioException {
    public DatosInvalidosException(String mensaje) {
        super(MotivoRechazo.DATOS_INVALIDOS, mensaje);
    }
}
