
package com.motorjuegos.minijuegos.tresenraya;

public class ResultadoTresEnRaya {

    private final SimboloTresEnRaya ganador;
    private final boolean empate;
    private final int movimientos;
    private final long jugadorXId;
    private final long jugadorOId;

    public ResultadoTresEnRaya(
            SimboloTresEnRaya ganador,
            boolean empate,
            int movimientos,
            long jugadorXId,
            long jugadorOId
    ) {
        this.ganador = ganador;
        this.empate = empate;
        this.movimientos = movimientos;
        this.jugadorXId = jugadorXId;
        this.jugadorOId = jugadorOId;
    }

    public SimboloTresEnRaya getGanador() {
        return ganador;
    }

    public boolean isEmpate() {
        return empate;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public long getJugadorXId() {
        return jugadorXId;
    }

    public long getJugadorOId() {
        return jugadorOId;
    }

    public long getJugadorGanadorId() {
        if (empate || ganador == SimboloTresEnRaya.VACIO) {
            return -1;
        }

        return ganador == SimboloTresEnRaya.X
                ? jugadorXId
                : jugadorOId;
    }

    public long getJugadorPerdedorId() {
        if (empate || ganador == SimboloTresEnRaya.VACIO) {
            return -1;
        }

        return ganador == SimboloTresEnRaya.X
                ? jugadorOId
                : jugadorXId;
    }
}
