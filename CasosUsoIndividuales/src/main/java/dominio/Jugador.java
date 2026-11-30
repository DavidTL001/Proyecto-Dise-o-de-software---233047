package dominio;

import java.util.UUID;


public class Jugador {
    private final String id;
    private final NombreUsuario nombre;
    private final boolean anfitrion;

    Jugador(NombreUsuario nombre, boolean anfitrion) {
        this.id = UUID.randomUUID().toString();
        this.nombre = nombre;
        this.anfitrion = anfitrion;
    }

    public String id() { return id; }
    public NombreUsuario nombre() { return nombre; }
    public boolean esAnfitrion() { return anfitrion; }
}
