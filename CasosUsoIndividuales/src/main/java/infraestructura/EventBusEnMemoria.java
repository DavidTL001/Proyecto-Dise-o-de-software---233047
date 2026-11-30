package infraestructura;



import dominio.EventoDominio;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBusEnMemoria implements EventBus {
    private final Map<Class<?>, List<Suscriptor<? extends EventoDominio>>> suscriptores = new ConcurrentHashMap<>();

    @Override
    public <T extends EventoDominio> void suscribir(Class<T> tipo, Suscriptor<T> suscriptor) {
        suscriptores.computeIfAbsent(tipo, k -> new CopyOnWriteArrayList<>()).add(suscriptor);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void publicar(EventoDominio evento) {
        for (Class<?> clave : List.of(evento.getClass(), EventoDominio.class)) {
            for (Suscriptor s : suscriptores.getOrDefault(clave, List.of())) {
                s.manejar(evento);
            }
        }
    }
}
