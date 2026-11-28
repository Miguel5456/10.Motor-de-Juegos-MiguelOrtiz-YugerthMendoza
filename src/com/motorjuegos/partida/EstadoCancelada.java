package com.motorjuegos.partida;

public class EstadoCancelada extends EstadoPartidaBase {

    @Override
    public EstadoPartida obtenerEstado() {
        return EstadoPartida.CANCELADA;
    }
}
