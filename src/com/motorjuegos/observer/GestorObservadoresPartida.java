package com.motorjuegos.observer;

import java.util.ArrayList;
import java.util.List;

public class GestorObservadoresPartida {

    private final List<ObservadorPartida> observadores =
            new ArrayList<>();

    public void agregarObservador(ObservadorPartida observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(ObservadorPartida observador) {
        observadores.remove(observador);
    }

    public void notificar(EventoPartida evento) {
        for (ObservadorPartida observador :
                new ArrayList<>(observadores)) {
            observador.actualizar(evento);
        }
    }
}
