package com.motorjuegos.observer;

import com.motorjuegos.partida.Partida;

public class EventoPartida {

    public enum Tipo {
        SALA_CREADA,
        JUGADOR_UNIDO,
        PARTIDA_INICIADA,
        PARTIDA_FINALIZADA,
        PARTIDA_EMPATE
    }

    private final Tipo tipo;
    private final Partida partida;
    private final String mensaje;

    public EventoPartida(Tipo tipo, Partida partida, String mensaje) {
        this.tipo = tipo;
        this.partida = partida;
        this.mensaje = mensaje;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Partida getPartida() {
        return partida;
    }

    public String getMensaje() {
        return mensaje;
    }
}
