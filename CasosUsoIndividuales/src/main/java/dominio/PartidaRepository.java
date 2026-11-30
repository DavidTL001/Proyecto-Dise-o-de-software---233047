package dominio;

import java.util.Optional;


public interface PartidaRepository {
    void guardar(Partida partida);
    Optional<Partida> obtener();
}
