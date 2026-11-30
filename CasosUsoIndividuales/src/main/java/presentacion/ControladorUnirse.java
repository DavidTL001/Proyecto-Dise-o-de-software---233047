/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentacion;
import infraestructura.EventBusEnMemoria;
import infraestructura.UnionRechazadaException;
import infraestructura.ClienteTCP;
import aplicacion.UnirsePartidaCmd;
import dominio.DominioException;
import infraestructura.EventBus;

import javax.swing.*;
import java.io.IOException;

/**
 *
 * @author 52644
 */
public class ControladorUnirse {

    private final VistaUnirse vista;

    public ControladorUnirse(VistaUnirse vista) {
        this.vista = vista;
    }

    public void onSolicitarUnirse(String ip, int puerto, String nombre) {
        EventBus bus = new EventBusEnMemoria();
        SalaEsperaModel modelo = new SalaEsperaModel(false);
        modelo.suscribirseA(bus);

        UnirsePartidaCmd cmd;
        try {
            cmd = modelo.prepararUnion(ip, puerto, nombre);
        } catch (DominioException e) {
            vista.mostrarError(e.getMessage());
            return;
        }

        vista.setOcupado(true);
        ClienteTCP cliente = new ClienteTCP();

        new Thread(() -> {
            try {
                cliente.conectar(modelo.getIp(), modelo.getPuerto(), cmd.nombre(), bus, ()
                        -> SwingUtilities.invokeLater(()
                                -> JOptionPane.showMessageDialog(null, "Se perdió la conexión con el anfitrión.")));
                SwingUtilities.invokeLater(() -> {
                    vista.dispose();
                    new VistaSalaEspera(modelo, "Sala de espera (invitado)").setVisible(true);
                });
            } catch (UnionRechazadaException e) {
                SwingUtilities.invokeLater(() -> {
                    vista.setOcupado(false);
                    vista.mostrarError(e.getMessage());
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    vista.setOcupado(false);
                    vista.mostrarError("No se encontró la partida en " + modelo.getIp() + ":" + modelo.getPuerto());
                });
            }
        }, "unirse").start();
    }
}