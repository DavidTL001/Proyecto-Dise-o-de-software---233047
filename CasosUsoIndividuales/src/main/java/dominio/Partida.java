package dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;


public class Partida {
    public static final int MAX_JUGADORES = 4;

    private final String id = UUID.randomUUID().toString();
    private final ConfiguracionPartida configuracion;
    private final Tablero tablero;
    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<EventoDominio> eventos = new ArrayList<>();
    private EstadoPartida estado = EstadoPartida.EN_ESPERA;

    private Partida(ConfiguracionPartida configuracion) {
        this.configuracion = configuracion;
        this.tablero = new Tablero(configuracion);
    }

    public static Partida crear(ConfiguracionPartida config, NombreUsuario anfitrion) {
        Partida p = new Partida(config);
        p.eventos.add(new PartidaConfigurada(p.id, config.fichas().valor(),
                config.seguras().valor(), config.numeroSalida().valor()));
        p.agregar(anfitrion, true);
        return p;
    }


    public Jugador unirse(NombreUsuario nombre) {
        if (estado != EstadoPartida.EN_ESPERA) throw new PartidaIniciadaException();
        if (jugadores.size() >= MAX_JUGADORES) throw new PartidaLlenaException();
        boolean repetido = jugadores.stream()
                .anyMatch(j -> j.nombre().valor().equalsIgnoreCase(nombre.valor()));
        if (repetido) throw new NombreDuplicadoException(nombre.valor());
        return agregar(nombre, false);
    }

    private Jugador agregar(NombreUsuario nombre, boolean anfitrion) {
        Jugador j = new Jugador(nombre, anfitrion);
        jugadores.add(j);
        eventos.add(new JugadorSeUnio(id, j.id(), nombre.valor(), anfitrion, jugadores.size()));
        return j;
    }


    public List<EventoDominio> extraerEventos() {
        List<EventoDominio> copia = new ArrayList<>(eventos);
        eventos.clear();
        return copia;
    }

    public String id() { return id; }
    public ConfiguracionPartida configuracion() { return configuracion; }
    public Tablero tablero() { return tablero; }
    public EstadoPartida estado() { return estado; }
    public List<Jugador> jugadores() { return Collections.unmodifiableList(jugadores); }
}
