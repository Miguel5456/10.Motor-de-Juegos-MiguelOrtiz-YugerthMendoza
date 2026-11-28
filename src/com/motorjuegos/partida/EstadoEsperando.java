package com.motorjuegos.partida;

public class EstadoEsperando extends EstadoPartidaBase {

    @Override
    public EstadoPartida obtenerEstado() {
        return EstadoPartida.ESPERANDO;
    }

    @Override
    public boolean permiteGestionarSala() {
        return true;
    }
}
