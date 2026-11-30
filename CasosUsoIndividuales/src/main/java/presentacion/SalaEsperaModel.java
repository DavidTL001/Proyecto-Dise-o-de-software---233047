/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion;

import aplicacion.ConfigurarPartidaCmd;
import aplicacion.UnirsePartidaCmd;
import dominio.ConfiguracionPartida;
import dominio.DatosInvalidosException;
import dominio.JugadorSeUnio;
import dominio.NombreUsuario;
import dominio.PartidaConfigurada;
import infraestructura.EventBus;
import infraestructura.Mensajes.JugadorDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 *
 * @author 52644
 */
public class SalaEsperaModel {

    private final boolean anfitrion;
    private final List<ObservadorSala> observadores = new CopyOnWriteArrayList<>();
    private final List<JugadorDTO> jugadores = new ArrayList<>();
    private int fichas, seguras, numeroSalida;
    private boolean configurada;


    private String nombreLocal;
    private String ip;
    private int puerto;

    public SalaEsperaModel(boolean anfitrion) {
        this.anfitrion = anfitrion;
    }

    public synchronized ConfigurarPartidaCmd prepararConfiguracion(String nombre, int fichas, int seguras,
            int numeroSalida, int puerto) {
        NombreUsuario nombreValido = new NombreUsuario(nombre);         
        ConfiguracionPartida.de(fichas, seguras, numeroSalida);          
        validarPuerto(puerto);

        this.nombreLocal = nombreValido.valor();
        this.puerto = puerto;
        return new ConfigurarPartidaCmd(fichas, seguras, numeroSalida, this.nombreLocal);
    }

    public synchronized UnirsePartidaCmd prepararUnion(String ip, int puerto, String nombre) {
        NombreUsuario nombreValido = new NombreUsuario(nombre);
        if (ip == null || ip.trim().isEmpty()) {
            throw new DatosInvalidosException("Debes indicar la IP del anfitrión.");
        }
        validarPuerto(puerto);

        this.nombreLocal = nombreValido.valor();
        this.ip = ip.trim();
        this.puerto = puerto;
        return new UnirsePartidaCmd(this.nombreLocal);
    }

    private static void validarPuerto(int puerto) {
        if (puerto < 1024 || puerto > 65535) {
            throw new DatosInvalidosException("El puerto debe estar entre 1024 y 65535.");
        }
    }

    public void suscribirseA(EventBus bus) {
        bus.suscribir(PartidaConfigurada.class, this::alConfigurar);
        bus.suscribir(JugadorSeUnio.class, this::alUnirseJugador);
    }

    private synchronized void alConfigurar(PartidaConfigurada e) {
        fichas = e.fichas();
        seguras = e.seguras();
        numeroSalida = e.numeroSalida();
        configurada = true;
        notificar();
    }

    private synchronized void alUnirseJugador(JugadorSeUnio e) {
        boolean yaEsta = jugadores.stream().anyMatch(j -> j.id().equals(e.jugadorId()));
        if (!yaEsta) {
            jugadores.add(new JugadorDTO(e.jugadorId(), e.nombre(), e.anfitrion()));
            notificar();
        }
    }

    public void agregarObservador(ObservadorSala o) {
        observadores.add(o);
    }

    private void notificar() {
        observadores.forEach(o -> o.actualizar(this));
    }

    public synchronized List<JugadorDTO> getJugadores() {
        return List.copyOf(jugadores);
    }

    public synchronized int getFichas() {
        return fichas;
    }

    public synchronized int getSeguras() {
        return seguras;
    }

    public synchronized int getNumeroSalida() {
        return numeroSalida;
    }

    public synchronized boolean isConfigurada() {
        return configurada;
    }

    public boolean isAnfitrion() {
        return anfitrion;
    }

    public synchronized String getNombreLocal() {
        return nombreLocal;
    }

    public synchronized String getIp() {
        return ip;
    }

    public synchronized int getPuerto() {
        return puerto;
    }
}
