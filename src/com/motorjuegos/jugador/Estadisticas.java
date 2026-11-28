
package com.motorjuegos.jugador;

public class Estadisticas {

    private int partidasJugadas;
    private int victorias;
    private int derrotas;
    private int empates;
    private int puntos;

    public Estadisticas() {
        this(0, 0, 0, 0, 0);
    }

    // Constructor compatible con el código anterior
    public Estadisticas(
            int partidasJugadas,
            int victorias,
            int derrotas,
            int puntos) {

        this(partidasJugadas, victorias, derrotas, 0, puntos);
    }

    public Estadisticas(
            int partidasJugadas,
            int victorias,
            int derrotas,
            int empates,
            int puntos) {

        this.partidasJugadas = partidasJugadas;
        this.victorias = victorias;
        this.derrotas = derrotas;
        this.empates = empates;
        this.puntos = puntos;
    }

    // =========================
    // REGISTRAR RESULTADOS
    // =========================

    public void registrarVictoria() {
        partidasJugadas++;
        victorias++;
        puntos += 100;
    }

    public void registrarDerrota() {
        partidasJugadas++;
        derrotas++;
        puntos += 20;
    }

    public void registrarEmpate() {
        partidasJugadas++;
        empates++;
        puntos += 40;
    }

    // =========================
    // CALCULAR RATIO
    // =========================

    public double calcularRatioVictoria() {
        if (partidasJugadas == 0) {
            return 0;
        }

        return ((double) victorias / partidasJugadas) * 100;
    }

    // =========================
    // MOSTRAR ESTADÍSTICAS
    // =========================

    public void mostrar() {
        System.out.println("\n=== ESTADÍSTICAS ===");
        System.out.println("Partidas jugadas: " + partidasJugadas);
        System.out.println("Victorias: " + victorias);
        System.out.println("Derrotas: " + derrotas);
        System.out.println("Empates: " + empates);
        System.out.println("Puntos: " + puntos);
        System.out.println(
                "Ratio de victoria: "
                        + calcularRatioVictoria()
                        + "%"
        );
    }

    // Compatible con las llamadas anteriores
    public void restaurar(
            int partidasJugadas,
            int victorias,
            int derrotas,
            int puntos) {

        restaurar(
                partidasJugadas,
                victorias,
                derrotas,
                empates,
                puntos
        );
    }

    public void restaurar(
            int partidasJugadas,
            int victorias,
            int derrotas,
            int empates,
            int puntos) {

        this.partidasJugadas = partidasJugadas;
        this.victorias = victorias;
        this.derrotas = derrotas;
        this.empates = empates;
        this.puntos = puntos;
    }

    // =========================
    // GETTERS
    // =========================

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public int getVictorias() {
        return victorias;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public int getEmpates() {
        return empates;
    }

    public int getPuntos() {
        return puntos;
    }
}
