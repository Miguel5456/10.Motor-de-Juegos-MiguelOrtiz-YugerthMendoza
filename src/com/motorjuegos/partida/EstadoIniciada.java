package com.motorjuegos.partida;

public class EstadoIniciada extends EstadoPartidaBase {

    @Override
    public EstadoPartida obtenerEstado() {
        return EstadoPartida.INICIADA;
    }

    @Override
    public boolean permitePausar() {
        return true;
    }

    @Override
    public boolean permiteFinalizar() {
        return true;
    }
}
