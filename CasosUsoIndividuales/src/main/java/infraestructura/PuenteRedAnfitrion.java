package infraestructura;



import dominio.EventoDominio;


public class PuenteRedAnfitrion implements Suscriptor<EventoDominio> {
    private final ServidorTCP servidor;

    public PuenteRedAnfitrion(ServidorTCP servidor) { this.servidor = servidor; }

    @Override
    public void manejar(EventoDominio evento) { servidor.difundir(evento); }
}
