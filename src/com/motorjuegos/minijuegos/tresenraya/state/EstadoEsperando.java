
package com.motorjuegos.minijuegos.tresenraya.state;

public class EstadoEsperando implements EstadoTresEnRaya {

    @Override
    public void iniciar() {
        // La transición se realizará desde el motor.
    }

    @Override
    public void finalizar() {
        // No se puede finalizar una partida que no ha comenzado.
    }

    @Override
    public String obtenerNombre() {
        return "ESPERANDO";
    }
}

