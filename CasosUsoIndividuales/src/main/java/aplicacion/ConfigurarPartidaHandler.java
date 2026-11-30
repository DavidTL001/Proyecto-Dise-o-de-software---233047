/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplicacion;

import dominio.*;
import infraestructura.EventBus;

/**
 *
 * @author 52644
 */
public class ConfigurarPartidaHandler {
        private final PartidaRepository repositorio;
    private final EventBus bus;

    public ConfigurarPartidaHandler(PartidaRepository repositorio, EventBus bus) {
        this.repositorio = repositorio;
        this.bus = bus;
    }

    public Partida ejecutar(ConfigurarPartidaCmd cmd) {
  
        ConfiguracionPartida config = ConfiguracionPartida.de(cmd.fichas(), cmd.seguras(), cmd.numeroSalida());
        Partida partida = Partida.crear(config, new NombreUsuario(cmd.nombreAnfitrion()));
        repositorio.guardar(partida);
        partida.extraerEventos().forEach(bus::publicar);
        return partida;
    }
    
    
}
