package dominio;

public class NombreDuplicadoException extends DominioException {
    public NombreDuplicadoException(String nombre) {
        super(MotivoRechazo.NOMBRE_DUPLICADO, "Ya existe un jugador llamado '" + nombre + "'.");
    }
}
