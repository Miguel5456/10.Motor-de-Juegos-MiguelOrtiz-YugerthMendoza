
package com.motorjuegos.partida;

import com.motorjuegos.jugador.Jugador;

public class Resultado {

    private Jugador ganador;
    private int puntuacion;
    private boolean empate;

    // Resultado con ganador
    public Resultado(Jugador ganador, int puntuacion) {
        this.ganador = ganador;
        this.puntuacion = puntuacion;
        this.empate = false;
    }

    // Resultado de empate
    public Resultado(int puntuacion) {
        this.ganador = null;
        this.puntuacion = puntuacion;
        this.empate = true;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public boolean isEmpate() {
        return empate;
    }

    public void mostrarResultado() {
        System.out.println("\n=== RESULTADO ===");

        if (empate) {
            System.out.println("Resultado: Empate");
        } else if (ganador != null) {
            System.out.println(
                    "Ganador: " + ganador.getNombreUsuario()
            );
        }

        System.out.println("Puntuación: " + puntuacion);
    }
}
