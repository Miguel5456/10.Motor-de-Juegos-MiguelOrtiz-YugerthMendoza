package com.motorjuegos.partida;

public abstract class EstadoPartidaBase
        implements EstadoPartidaState {

    @Override
    public boolean permiteGestionarSala() {
        return false;
    }

    @Override
    public boolean permitePausar() {
        return false;
    }

    @Override
    public boolean permiteReanudar() {
        return false;
    }

    @Override
    public boolean permiteFinalizar() {
        return false;
    }
}
