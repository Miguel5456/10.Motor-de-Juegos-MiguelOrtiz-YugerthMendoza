package com.motorjuegos.partida;

public class EstadoPausada extends EstadoPartidaBase {

    @Override
    public EstadoPartida obtenerEstado() {
        return EstadoPartida.PAUSADA;
    }

    @Override
    public boolean permiteReanudar() {
        return true;
    }
}
