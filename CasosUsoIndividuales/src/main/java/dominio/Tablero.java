package dominio;


public class Tablero {
    private final int valorSalidaConfigurado;
    private final int casillasSegurasPorAla;

    public Tablero(ConfiguracionPartida config) {
        this.valorSalidaConfigurado = config.numeroSalida().valor();
        this.casillasSegurasPorAla = config.seguras().valor();
    }

    public int getValorSalidaConfigurado() { return valorSalidaConfigurado; }
    public int getCasillasSegurasPorAla() { return casillasSegurasPorAla; }
}
