package infraestructura;



import dominio.MotivoRechazo;

import java.io.Serializable;
import java.util.List;


public final class Mensajes {
    private Mensajes() {}

    public record SolicitudUnirse(String nombre) implements Serializable {}

    public record JugadorDTO(String id, String nombre, boolean anfitrion) implements Serializable {}

    public record SnapshotSala(String partidaId, int fichas, int seguras, int numeroSalida,
                               List<JugadorDTO> jugadores) implements Serializable {}

    public record UnionAceptada(String jugadorId, SnapshotSala sala) implements Serializable {}

    public record UnionRechazada(MotivoRechazo motivo, String detalle) implements Serializable {}
}
