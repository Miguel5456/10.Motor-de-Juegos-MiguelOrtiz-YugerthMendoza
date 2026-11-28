package com.motorjuegos.partida;

public class FabricaEstadosPartida {

    private FabricaEstadosPartida() {
    }

    public static EstadoPartidaState crear(EstadoPartida estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado de la partida no puede ser nulo."
            );
        }

        return switch (estado) {
            case ESPERANDO -> new EstadoEsperando();
            case INICIADA -> new EstadoIniciada();
            case PAUSADA -> new EstadoPausada();
            case FINALIZADA -> new EstadoFinalizada();
            case CANCELADA -> new EstadoCancelada();
        };
    }
}
