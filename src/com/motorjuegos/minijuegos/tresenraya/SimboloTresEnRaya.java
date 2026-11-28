
package com.motorjuegos.minijuegos.tresenraya;

public enum SimboloTresEnRaya {

    X,
    O,
    VACIO;

    public SimboloTresEnRaya contrario() {
        return switch (this) {
            case X -> O;
            case O -> X;
            case VACIO -> VACIO;
        };
    }

    public boolean estaOcupado() {
        return this != VACIO;
    }
}
