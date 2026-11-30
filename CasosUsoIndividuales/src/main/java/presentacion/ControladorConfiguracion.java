/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion;

import infraestructura.EventBusEnMemoria;
import infraestructura.ServidorTCP;
import infraestructura.PartidaRepositoryEnMemoria;
import infraestructura.PuenteRedAnfitrion;
import aplicacion.ConfigurarPartidaCmd;
import aplicacion.ConfigurarPartidaHandler;
import aplicacion.UnirsePartidaHandler;
import dominio.DominioException;
import dominio.EventoDominio;
import dominio.PartidaRepository;
import infraestructura.EventBus;

import java.io.IOException;

/**
 *
 * @author 52644
 */
public class ControladorConfiguracion {

    private final VistaConfigurarPartida vista;
    

    public ControladorConfiguracion(VistaConfigurarPartida vista) {
        this.vista = vista;
    }

    public void onCrearPartida(String nombre, int fichas, int seguras, int numeroSalida, int puerto) {
        EventBus bus = new EventBusEnMemoria();
        SalaEsperaModel modelo = new SalaEsperaModel(true);
        modelo.suscribirseA(bus);

        ConfigurarPartidaCmd cmd;
        try {
            cmd = modelo.prepararConfiguracion(nombre, fichas, seguras, numeroSalida, puerto);
        } catch (DominioException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        PartidaRepository repo = new PartidaRepositoryEnMemoria();
        ConfigurarPartidaHandler configurar = new ConfigurarPartidaHandler(repo, bus);
        UnirsePartidaHandler unirse = new UnirsePartidaHandler(repo, bus);
        ServidorTCP servidor = new ServidorTCP(unirse, repo);

        try {
            servidor.iniciar(modelo.getPuerto());
        } catch (IOException e) {
            vista.mostrarError("El puerto " + modelo.getPuerto() + " está ocupado. Elige otro.");
            return;
        }
        bus.suscribir(EventoDominio.class, new PuenteRedAnfitrion(servidor));

  
        try {
            configurar.ejecutar(cmd);
        } catch (DominioException e) {
            servidor.detener();
            vista.mostrarError(e.getMessage());
            return;
        }
        vista.dispose();
        new VistaSalaEspera(modelo, "Sala de espera (anfitrión, puerto " + modelo.getPuerto() + ")").setVisible(true);
    }
}
