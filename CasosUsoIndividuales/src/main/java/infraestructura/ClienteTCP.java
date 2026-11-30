package infraestructura;



import dominio.EventoDominio;
import dominio.JugadorSeUnio;
import dominio.PartidaConfigurada;
import infraestructura.Mensajes.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;


public class ClienteTCP {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String jugadorId;

    public String jugadorId() { return jugadorId; }

    public void conectar(String host, int puerto, String nombre, EventBus busLocal, Runnable alDesconectar)
            throws IOException, UnionRechazadaException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, puerto), 3000);
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            out.writeObject(new SolicitudUnirse(nombre));
            out.flush();

            Object respuesta = in.readObject();
            if (respuesta instanceof UnionRechazada r) {
                cerrar();
                throw new UnionRechazadaException(r.motivo(), r.detalle());
            }
            UnionAceptada ok = (UnionAceptada) respuesta;
            this.jugadorId = ok.jugadorId();

            // Estado inicial: se traduce a los mismos eventos que verá el resto de la partida
            SnapshotSala s = ok.sala();
            busLocal.publicar(new PartidaConfigurada(s.partidaId(), s.fichas(), s.seguras(), s.numeroSalida()));
            int pos = 1;
            for (JugadorDTO j : s.jugadores())
                busLocal.publicar(new JugadorSeUnio(s.partidaId(), j.id(), j.nombre(), j.anfitrion(), pos++));

            Thread lector = new Thread(() -> escuchar(busLocal, alDesconectar), "cliente-lector");
            lector.setDaemon(true);
            lector.start();
        } catch (ClassNotFoundException e) {
            cerrar();
            throw new IOException("Respuesta desconocida del servidor", e);
        }
    }

    private void escuchar(EventBus bus, Runnable alDesconectar) {
        try {
            Object msg;
            while ((msg = in.readObject()) != null) {
                if (msg instanceof EventoDominio e) bus.publicar(e);
            }
        } catch (IOException | ClassNotFoundException ignorado) {
            
        } finally {
            cerrar();
            if (alDesconectar != null) alDesconectar.run();
        }
    }

    public void cerrar() {
        try { if (socket != null) socket.close(); } catch (IOException ignorado) {}
    }
}
