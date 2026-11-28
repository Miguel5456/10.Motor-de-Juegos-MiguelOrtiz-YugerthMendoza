
package com.motorjuegos.minijuegos.tresenraya.state;

public class EstadoEnCurso implements EstadoTresEnRaya {

    @Override
    public void iniciar() {
        // La partida ya está en curso.
    }

    @Override
    public void finalizar() {
        // La transición se realizará desde el motor.
    }

    @Override
    public String obtenerNombre() {
        return "EN_CURSO";
    }
}
