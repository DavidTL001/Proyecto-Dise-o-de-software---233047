package infraestructura;



import dominio.EventoDominio;

public interface EventBus {
    void publicar(EventoDominio evento);


    <T extends EventoDominio> void suscribir(Class<T> tipo, Suscriptor<T> suscriptor);
}
