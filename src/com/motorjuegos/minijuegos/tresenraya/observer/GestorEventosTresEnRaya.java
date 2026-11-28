
package com.motorjuegos.minijuegos.tresenraya.observer;

import java.util.ArrayList;
import java.util.List;


public class GestorEventosTresEnRaya {

    private final List<ObservadorTresEnRaya> observadores;

    public GestorEventosTresEnRaya() {
        this.observadores = new ArrayList<>();
    }

    public void agregarObservador(ObservadorTresEnRaya observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(ObservadorTresEnRaya observador) {
        observadores.remove(observador);
    }

    public void notificar(String evento, String mensaje) {
        for (ObservadorTresEnRaya observador :
                new ArrayList<>(observadores)) {

            observador.actualizar(evento, mensaje);
        }
    }

    public int cantidadObservadores() {
        return observadores.size();
    }
}