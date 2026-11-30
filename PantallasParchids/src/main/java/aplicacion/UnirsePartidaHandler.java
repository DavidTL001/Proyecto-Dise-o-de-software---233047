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
public class UnirsePartidaHandler {
    private final PartidaRepository repositorio;
    private final EventBus bus;

    public UnirsePartidaHandler(PartidaRepository repositorio, EventBus bus) {
        this.repositorio = repositorio;
        this.bus = bus;
    }


    public synchronized Jugador ejecutar(UnirsePartidaCmd cmd) {
        Partida partida = repositorio.obtener()
                .orElseThrow(() -> new DatosInvalidosException("No hay partida configurada."));
        Jugador jugador = partida.unirse(new NombreUsuario(cmd.nombre()));
        repositorio.guardar(partida);
        partida.extraerEventos().forEach(bus::publicar);
        return jugador;
    }    
}
