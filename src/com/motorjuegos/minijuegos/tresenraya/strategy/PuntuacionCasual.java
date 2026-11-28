
package com.motorjuegos.minijuegos.tresenraya.strategy;

public class PuntuacionCasual
        implements EstrategiaPuntuacionTresEnRaya {

    @Override
    public int calcularPuntosVictoria(int movimientos) {
        return 50;
    }

    @Override
    public int calcularPuntosEmpate() {
        return 15;
    }

    @Override
    public int calcularPuntosDerrota() {
        return 5;
    }
}

