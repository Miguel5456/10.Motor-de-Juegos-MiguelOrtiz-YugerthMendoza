
package com.motorjuegos.minijuegos.tresenraya;

import com.motorjuegos.minijuegos.tresenraya.strategy.EstrategiaPuntuacionTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.strategy.PuntuacionCasual;
import com.motorjuegos.minijuegos.tresenraya.strategy.PuntuacionCompetitiva;

public class FabricaMotorTresEnRaya {

    private FabricaMotorTresEnRaya() {
    }

    public static MotorTresEnRaya crearPartidaCasual(
            long jugadorXId,
            long jugadorOId
    ) {
        EstrategiaPuntuacionTresEnRaya estrategia =
                new PuntuacionCasual();

        return new MotorTresEnRaya(
                jugadorXId,
                jugadorOId,
                estrategia
        );
    }

    public static MotorTresEnRaya crearPartidaCompetitiva(
            long jugadorXId,
            long jugadorOId
    ) {
        EstrategiaPuntuacionTresEnRaya estrategia =
                new PuntuacionCompetitiva();

        return new MotorTresEnRaya(
                jugadorXId,
                jugadorOId,
                estrategia
        );
    }
}
