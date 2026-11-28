
package com.motorjuegos.minijuegos.tresenraya.strategy;

public interface EstrategiaPuntuacionTresEnRaya {

    int calcularPuntosVictoria(int movimientos);

    int calcularPuntosEmpate();

    int calcularPuntosDerrota();
}
