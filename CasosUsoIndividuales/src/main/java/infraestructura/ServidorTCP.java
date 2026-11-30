package infraestructura;



import aplicacion.UnirsePartidaCmd;
import aplicacion.UnirsePartidaHandler;
import dominio.*;
import infraestructura.Mensajes.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;


public class ServidorTCP {
    private record Conexion(Socket socket, ObjectOutputStream out) {}

    private final UnirsePartidaHandler unirseHandler;
    private final PartidaRepository repositorio;
    private final List<Conexion> clientes = new ArrayList<>();
    private final Object lock = new Object();
    private ServerSocket serverSocket;
    private volatile boolean activo;

    public ServidorTCP(UnirsePartidaHandler unirseHandler, PartidaRepository repositorio) {
        this.unirseHandler = unirseHandler;
        this.repositorio = repositorio;
    }

 
    public void iniciar(int puerto) throws IOException {
        serverSocket = new ServerSocket(puerto);
        activo = true;
        Thread t = new Thread(this::aceptar, "servidor-aceptar");
        t.setDaemon(true);
        t.start();
    }

    public void detener() {
        activo = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignorado) {}
        synchronized (lock) {
            clientes.forEach(c -> cerrar(c.socket()));
            clientes.clear();
        }
    }

    private void aceptar() {
        while (activo) {
            try {
                Socket s = serverSocket.accept();
                Thread h = new Thread(() -> atender(s), "servidor-cliente");
                h.setDaemon(true);
                h.start();
            } catch (IOException e) {
                if (activo) e.printStackTrace();
            }
        }
    }

    private void atender(Socket socket) {
        try {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            if (!(in.readObject() instanceof SolicitudUnirse solicitud)) { cerrar(socket); return; }

            synchronized (lock) {
                try {
                    
                    Jugador nuevo = unirseHandler.ejecutar(new UnirsePartidaCmd(solicitud.nombre()));
                    enviar(out, new UnionAceptada(nuevo.id(), snapshot()));
                    clientes.add(new Conexion(socket, out));
                } catch (DominioException e) {
                    enviar(out, new UnionRechazada(e.motivo(), e.getMessage()));
                    cerrar(socket);
                    return;
                }
            }
            
            while (in.readObject() != null) { }
        } catch (EOFException | java.net.SocketException ignorado) {
           
        } catch (IOException | ClassNotFoundException e) {
            if (activo) e.printStackTrace();
        } finally {
            synchronized (lock) { clientes.removeIf(c -> c.socket() == socket); }
            cerrar(socket);
        }
    }


    public void difundir(EventoDominio evento) {
        synchronized (lock) {
            clientes.removeIf(c -> {
                try { enviar(c.out(), evento); return false; }
                catch (IOException e) { cerrar(c.socket()); return true; }
            });
        }
    }

    private SnapshotSala snapshot() {
        Partida p = repositorio.obtener().orElseThrow();
        List<JugadorDTO> js = p.jugadores().stream()
                .map(j -> new JugadorDTO(j.id(), j.nombre().valor(), j.esAnfitrion())).toList();
        ConfiguracionPartida c = p.configuracion();
        return new SnapshotSala(p.id(), c.fichas().valor(), c.seguras().valor(), c.numeroSalida().valor(), js);
    }

    private static void enviar(ObjectOutputStream out, Object mensaje) throws IOException {
        out.writeObject(mensaje);
        out.flush();
        out.reset();
    }

    private static void cerrar(Socket s) {
        try { s.close(); } catch (IOException ignorado) {}
    }
}
