package com.motorjuegos.partida;

public class EstadoFinalizada extends EstadoPartidaBase {

    @Override
    public EstadoPartida obtenerEstado() {
        return EstadoPartida.FINALIZADA;
    }
}
