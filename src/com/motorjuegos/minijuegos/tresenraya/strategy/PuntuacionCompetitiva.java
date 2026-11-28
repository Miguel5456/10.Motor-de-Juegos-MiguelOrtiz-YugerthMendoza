
package com.motorjuegos.minijuegos.tresenraya.strategy;

public class PuntuacionCompetitiva
        implements EstrategiaPuntuacionTresEnRaya {

    @Override
    public int calcularPuntosVictoria(int movimientos) {
        if (movimientos <= 5) {
            return 150;
        }

        if (movimientos <= 7) {
            return 120;
        }

        return 100;
    }

    @Override
    public int calcularPuntosEmpate() {
        return 40;
    }

    @Override
    public int calcularPuntosDerrota() {
        return 10;
    }
}
