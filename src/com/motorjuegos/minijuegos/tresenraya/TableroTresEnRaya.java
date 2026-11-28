
package com.motorjuegos.minijuegos.tresenraya;

import java.util.Arrays;

public class TableroTresEnRaya {

    private final SimboloTresEnRaya[][] casillas;

    public TableroTresEnRaya() {
        casillas = new SimboloTresEnRaya[3][3];
        reiniciar();
    }

    public boolean colocarSimbolo(
            int fila,
            int columna,
            SimboloTresEnRaya simbolo
    ) {
        validarCoordenadas(fila, columna);

        if (simbolo == null || simbolo == SimboloTresEnRaya.VACIO) {
            return false;
        }

        if (casillas[fila][columna] != SimboloTresEnRaya.VACIO) {
            return false;
        }

        casillas[fila][columna] = simbolo;
        return true;
    }

    public SimboloTresEnRaya obtenerCasilla(int fila, int columna) {
        validarCoordenadas(fila, columna);
        return casillas[fila][columna];
    }

    public boolean hayGanador(SimboloTresEnRaya simbolo) {

        // Comprobar filas.
        for (int fila = 0; fila < 3; fila++) {
            if (casillas[fila][0] == simbolo
                    && casillas[fila][1] == simbolo
                    && casillas[fila][2] == simbolo) {
                return true;
            }
        }

        // Comprobar columnas.
        for (int columna = 0; columna < 3; columna++) {
            if (casillas[0][columna] == simbolo
                    && casillas[1][columna] == simbolo
                    && casillas[2][columna] == simbolo) {
                return true;
            }
        }

        // Diagonal principal.
        if (casillas[0][0] == simbolo
                && casillas[1][1] == simbolo
                && casillas[2][2] == simbolo) {
            return true;
        }

        // Diagonal secundaria.
        return casillas[0][2] == simbolo
                && casillas[1][1] == simbolo
                && casillas[2][0] == simbolo;
    }

    public boolean estaLleno() {
        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                if (casillas[fila][columna] == SimboloTresEnRaya.VACIO) {
                    return false;
                }
            }
        }

        return true;
    }

    public void reiniciar() {
        for (SimboloTresEnRaya[] fila : casillas) {
            Arrays.fill(fila, SimboloTresEnRaya.VACIO);
        }
    }

    public SimboloTresEnRaya[][] obtenerCopia() {
        SimboloTresEnRaya[][] copia =
                new SimboloTresEnRaya[3][3];

        for (int fila = 0; fila < 3; fila++) {
            copia[fila] = Arrays.copyOf(casillas[fila], 3);
        }

        return copia;
    }

    private void validarCoordenadas(int fila, int columna) {
        if (fila < 0 || fila >= 3 || columna < 0 || columna >= 3) {
            throw new IllegalArgumentException(
                    "Las coordenadas deben estar entre 0 y 2."
            );
        }
    }
}
