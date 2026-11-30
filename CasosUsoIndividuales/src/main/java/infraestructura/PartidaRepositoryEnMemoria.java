package infraestructura;



import dominio.Partida;
import dominio.PartidaRepository;

import java.util.Optional;

public class PartidaRepositoryEnMemoria implements PartidaRepository {
    private volatile Partida partida;

    @Override
    public void guardar(Partida partida) { this.partida = partida; }

    @Override
    public Optional<Partida> obtener() { return Optional.ofNullable(partida); }
}
