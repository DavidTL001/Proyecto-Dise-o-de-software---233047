package infraestructura;



import dominio.EventoDominio;

@FunctionalInterface
public interface Suscriptor<T extends EventoDominio> {
    void manejar(T evento);
}
