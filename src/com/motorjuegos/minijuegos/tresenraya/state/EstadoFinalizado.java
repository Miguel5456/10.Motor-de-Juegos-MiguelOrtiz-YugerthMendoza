
package com.motorjuegos.minijuegos.tresenraya.state;

public class EstadoFinalizado implements EstadoTresEnRaya {

    @Override
    public void iniciar() {
        throw new IllegalStateException(
                "No se puede iniciar una partida finalizada."
        );
    }

    @Override
    public void finalizar() {
        // La partida ya está finalizada.
    }

    @Override
    public String obtenerNombre() {
        return "FINALIZADO";
    }
}

