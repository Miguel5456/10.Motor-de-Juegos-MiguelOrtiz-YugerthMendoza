
package com.motorjuegos.minijuegos.tresenraya;

import com.motorjuegos.minijuegos.tresenraya.observer.GestorEventosTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.state.EstadoEnCurso;
import com.motorjuegos.minijuegos.tresenraya.state.EstadoEsperando;
import com.motorjuegos.minijuegos.tresenraya.state.EstadoFinalizado;
import com.motorjuegos.minijuegos.tresenraya.state.EstadoTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.strategy.EstrategiaPuntuacionTresEnRaya;

public class MotorTresEnRaya {

    private final long jugadorXId;
    private final long jugadorOId;

    private final TableroTresEnRaya tablero;
    private final GestorEventosTresEnRaya gestorEventos;
    private final EstrategiaPuntuacionTresEnRaya estrategiaPuntuacion;

    private EstadoTresEnRaya estado;

    private SimboloTresEnRaya turnoActual;
    private ResultadoTresEnRaya resultado;
    private int movimientos;

    public MotorTresEnRaya(
            long jugadorXId,
            long jugadorOId,
            EstrategiaPuntuacionTresEnRaya estrategiaPuntuacion
    ) {
        if (jugadorXId <= 0 || jugadorOId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores de los jugadores deben ser válidos."
            );
        }

        if (jugadorXId == jugadorOId) {
            throw new IllegalArgumentException(
                    "Una partida necesita dos jugadores diferentes."
            );
        }

        if (estrategiaPuntuacion == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionarse una estrategia de puntuación."
            );
        }

        this.jugadorXId = jugadorXId;
        this.jugadorOId = jugadorOId;
        this.estrategiaPuntuacion = estrategiaPuntuacion;

        this.tablero = new TableroTresEnRaya();
        this.gestorEventos = new GestorEventosTresEnRaya();

        this.estado = new EstadoEsperando();
        this.turnoActual = SimboloTresEnRaya.X;
        this.movimientos = 0;
    }

    public void iniciarPartida() {
        if (!estado.obtenerNombre().equals("ESPERANDO")) {
            throw new IllegalStateException(
                    "La partida no se encuentra esperando jugadores."
            );
        }

        estado.iniciar();
        estado = new EstadoEnCurso();

        gestorEventos.notificar(
                "PARTIDA_INICIADA",
                "La partida ha comenzado. El jugador X inicia."
        );
    }

    public boolean realizarMovimiento(
            long jugadorId,
            int fila,
            int columna
    ) {
        if (!estaEnCurso()) {
            return false;
        }

        long jugadorEsperado = turnoActual == SimboloTresEnRaya.X
                ? jugadorXId
                : jugadorOId;

        if (jugadorId != jugadorEsperado) {
            gestorEventos.notificar(
                    "MOVIMIENTO_RECHAZADO",
                    "No es el turno de este jugador."
            );
            return false;
        }

        boolean movimientoValido;

        try {
            movimientoValido = tablero.colocarSimbolo(
                    fila,
                    columna,
                    turnoActual
            );
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (!movimientoValido) {
            gestorEventos.notificar(
                    "MOVIMIENTO_RECHAZADO",
                    "La casilla seleccionada no está disponible."
            );
            return false;
        }

        movimientos++;

        gestorEventos.notificar(
                "MOVIMIENTO_REALIZADO",
                "El jugador " + turnoActual
                        + " realizó un movimiento en ("
                        + fila + ", " + columna + ")."
        );

        if (tablero.hayGanador(turnoActual)) {
            finalizarPartida(turnoActual, false);
            return true;
        }

        if (tablero.estaLleno()) {
            finalizarPartida(SimboloTresEnRaya.VACIO, true);
            return true;
        }

        turnoActual = turnoActual.contrario();

        gestorEventos.notificar(
                "CAMBIO_TURNO",
                "Ahora es el turno del jugador " + turnoActual + "."
        );

        return true;
    }

    private void finalizarPartida(
            SimboloTresEnRaya ganador,
            boolean empate
    ) {
        if (!estaEnCurso()) {
            return;
        }

        estado.finalizar();
        estado = new EstadoFinalizado();

        resultado = new ResultadoTresEnRaya(
                ganador,
                empate,
                movimientos,
                jugadorXId,
                jugadorOId
        );

        if (empate) {
            gestorEventos.notificar(
                    "EMPATE",
                    "La partida terminó en empate."
            );
        } else {
            gestorEventos.notificar(
                    "VICTORIA",
                    "El jugador " + ganador + " ha ganado la partida."
            );
        }

        gestorEventos.notificar(
                "PARTIDA_FINALIZADA",
                "La partida ha terminado después de "
                        + movimientos + " movimientos."
        );
    }

    public int calcularPuntos(long jugadorId) {
        if (resultado == null) {
            return 0;
        }

        if (resultado.isEmpate()) {
            return estrategiaPuntuacion.calcularPuntosEmpate();
        }

        if (resultado.getJugadorGanadorId() == jugadorId) {
            return estrategiaPuntuacion.calcularPuntosVictoria(movimientos);
        }

        if (resultado.getJugadorPerdedorId() == jugadorId) {
            return estrategiaPuntuacion.calcularPuntosDerrota();
        }

        return 0;
    }

    public boolean estaEnCurso() {
        return estado.obtenerNombre().equals("EN_CURSO");
    }

    public boolean estaFinalizada() {
        return estado.obtenerNombre().equals("FINALIZADO");
    }

    public String obtenerEstado() {
        return estado.obtenerNombre();
    }

    public SimboloTresEnRaya obtenerTurnoActual() {
        return turnoActual;
    }

    public SimboloTresEnRaya[][] obtenerTablero() {
        return tablero.obtenerCopia();
    }

    public ResultadoTresEnRaya obtenerResultado() {
        return resultado;
    }

    public int obtenerCantidadMovimientos() {
        return movimientos;
    }

    public GestorEventosTresEnRaya getGestorEventos() {
        return gestorEventos;
    }

    public long getJugadorXId() {
        return jugadorXId;
    }

    public long getJugadorOId() {
        return jugadorOId;
    }
}
