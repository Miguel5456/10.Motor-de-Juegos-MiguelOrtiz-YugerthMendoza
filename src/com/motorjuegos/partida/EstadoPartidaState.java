package com.motorjuegos.partida;

public interface EstadoPartidaState {

    EstadoPartida obtenerEstado();

    boolean permiteGestionarSala();

    boolean permitePausar();

    boolean permiteReanudar();

    boolean permiteFinalizar();
}
