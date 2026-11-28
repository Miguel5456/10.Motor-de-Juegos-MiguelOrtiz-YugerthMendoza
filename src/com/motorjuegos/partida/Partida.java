
package com.motorjuegos.partida;

import com.motorjuegos.jugador.Jugador;

import java.util.ArrayList;
import java.util.List;

public class Partida {

    private Long id;
    private String nombre;
    private EstadoPartida estado;
    private EstadoPartidaState estadoActual;
    private int capacidadMaxima;
    private List<Jugador> jugadores;
    private ReglaJuego reglaJuego;
    private Resultado resultado;
    private Jugador anfitrion;

    private String tipoMinijuego;
    private String modalidadMinijuego;

    // =========================================
    // CONSTRUCTOR ORIGINAL
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        this(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego,
                "SIN_MINIJUEGO",
                "CASUAL"
        );
    }

    // =========================================
    // CONSTRUCTOR CON MINIJUEGO
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            String tipoMinijuego,
            String modalidadMinijuego) {

        this.id = id;
        this.nombre = nombre;
        this.capacidadMaxima = capacidadMaxima;
        this.reglaJuego = reglaJuego;
        cambiarEstado(EstadoPartida.ESPERANDO);
        this.jugadores = new ArrayList<>();

        establecerConfiguracionMinijuego(
                tipoMinijuego,
                modalidadMinijuego
        );
    }

    // =========================================
    // CONSTRUCTOR CON ANFITRIÓN
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            Jugador anfitrion) {

        this(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego
        );

        if (anfitrion == null) {
            throw new IllegalArgumentException(
                    "La partida debe tener un anfitrión."
            );
        }

        this.anfitrion = anfitrion;
        jugadores.add(anfitrion);
    }

    // =========================================
    // CONSTRUCTOR CON ANFITRIÓN Y MINIJUEGO
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            Jugador anfitrion,
            String tipoMinijuego,
            String modalidadMinijuego) {

        this(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego,
                tipoMinijuego,
                modalidadMinijuego
        );

        if (anfitrion == null) {
            throw new IllegalArgumentException(
                    "La partida debe tener un anfitrión."
            );
        }

        this.anfitrion = anfitrion;
        jugadores.add(anfitrion);
    }

    // =========================================
    // CONSTRUCTOR ORIGINAL PARA RECUPERAR
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            EstadoPartida estado,
            List<Jugador> jugadores,
            Resultado resultado) {

        this(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego,
                estado,
                jugadores,
                resultado,
                null
        );
    }

    // =========================================
    // CONSTRUCTOR COMPLETO PARA RECUPERAR
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            EstadoPartida estado,
            List<Jugador> jugadores,
            Resultado resultado,
            Jugador anfitrion) {

        this(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego,
                estado,
                jugadores,
                resultado,
                anfitrion,
                "SIN_MINIJUEGO",
                "CASUAL"
        );
    }

    // =========================================
    // CONSTRUCTOR COMPLETO CON MINIJUEGO
    // =========================================

    public Partida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            EstadoPartida estado,
            List<Jugador> jugadores,
            Resultado resultado,
            Jugador anfitrion,
            String tipoMinijuego,
            String modalidadMinijuego) {

        this.id = id;
        this.nombre = nombre;
        this.capacidadMaxima = capacidadMaxima;
        this.reglaJuego = reglaJuego;
        cambiarEstado(estado);

        this.jugadores = new ArrayList<>(jugadores);
        this.resultado = resultado;
        this.anfitrion = anfitrion;

        establecerConfiguracionMinijuego(
                tipoMinijuego,
                modalidadMinijuego
        );

        if (anfitrion != null
                && !this.jugadores.contains(anfitrion)
                && this.jugadores.size() < capacidadMaxima) {

            this.jugadores.add(anfitrion);
        }
    }

    // =========================================
    // CONFIGURACIÓN DEL MINIJUEGO
    // =========================================

    public void establecerConfiguracionMinijuego(
            String tipoMinijuego,
            String modalidadMinijuego) {

        this.tipoMinijuego = normalizarTipoMinijuego(
                tipoMinijuego
        );

        this.modalidadMinijuego = normalizarModalidad(
                modalidadMinijuego
        );
    }

    private String normalizarTipoMinijuego(String tipo) {

        if (tipo == null || tipo.isBlank()) {
            return "SIN_MINIJUEGO";
        }

        return tipo.trim()
                .toUpperCase()
                .replace(' ', '_');
    }

    private String normalizarModalidad(String modalidad) {

        if (modalidad == null || modalidad.isBlank()) {
            return "CASUAL";
        }

        String valor = modalidad.trim().toUpperCase();

        if (!valor.equals("CASUAL")
                && !valor.equals("COMPETITIVA")) {

            throw new IllegalArgumentException(
                    "Modalidad de minijuego no válida: " + modalidad
            );
        }

        return valor;
    }

    public void configurarMinijuego(
            String tipoMinijuego,
            String modalidadMinijuego) {

        if (!estadoActual.permiteGestionarSala()) {
            throw new IllegalStateException(
                    "No se puede cambiar el minijuego "
                            + "cuando la partida ya comenzó."
            );
        }

        establecerConfiguracionMinijuego(
                tipoMinijuego,
                modalidadMinijuego
        );
    }

    public boolean tieneMinijuego() {
        return !"SIN_MINIJUEGO".equals(tipoMinijuego);
    }

    // =========================================
    // GESTIÓN DE JUGADORES
    // =========================================

    public void agregarJugador(Jugador jugador) {

        if (jugador == null) {
            return;
        }

        if (!estadoActual.permiteGestionarSala()) {
            System.out.println(
                    "No se pueden agregar jugadores. "
                            + "La partida ya comenzó."
            );
            return;
        }

        if (jugadores.contains(jugador)) {
            System.out.println(
                    "El jugador ya pertenece a la partida."
            );
            return;
        }

        if (jugadores.size() >= capacidadMaxima) {
            System.out.println("La partida está llena.");
            return;
        }

        jugadores.add(jugador);

        System.out.println(
                jugador.getNombreUsuario()
                        + " se unió a la partida."
        );
    }

    public void eliminarJugador(Jugador jugador) {

        if (anfitrion != null && anfitrion.equals(jugador)) {
            System.out.println(
                    "El anfitrión no puede abandonar su propia sala."
            );
            return;
        }

        if (jugadores.remove(jugador)) {
            System.out.println(
                    jugador.getNombreUsuario()
                            + " salió de la partida."
            );
        } else {
            System.out.println(
                    "El jugador no pertenece a la partida."
            );
        }
    }

    // =========================================
    // CONTROL DE PARTIDA
    // =========================================

    public void iniciar() {

        if (!estadoActual.permiteGestionarSala()) {
            System.out.println(
                    "La partida no está esperando jugadores."
            );
            return;
        }

        int minimoJugadores =
                "SNAKE".equals(tipoMinijuego) ? 1 : 2;

        if (jugadores.size() < minimoJugadores) {
            System.out.println(
                    "Se necesitan al menos "
                            + minimoJugadores
                            + " jugador(es) para iniciar."
            );
            return;
        }

        cambiarEstado(EstadoPartida.INICIADA);

        System.out.println(
                "\nLa partida '" + nombre + "' ha comenzado."
        );
    }

    public Jugador simularGanador() {

        if (!estadoActual.permiteFinalizar()) {
            System.out.println("La partida no está activa.");
            return null;
        }

        if (jugadores.size() < 2) {
            System.out.println("No hay suficientes jugadores.");
            return null;
        }

        int indiceGanador =
                (int) (Math.random() * jugadores.size());

        return jugadores.get(indiceGanador);
    }

    public void pausar() {

        if (estadoActual.permitePausar()) {
            cambiarEstado(EstadoPartida.PAUSADA);
            System.out.println("La partida ha sido pausada.");
        }
    }

    public void reanudar() {

        if (estadoActual.permiteReanudar()) {
            cambiarEstado(EstadoPartida.INICIADA);
            System.out.println("La partida ha sido reanudada.");
        }
    }

    // =========================================
    // FINALIZAR CON GANADOR
    // =========================================

    public void finalizar(Jugador ganador) {

        if (!estadoActual.permiteFinalizar()) {
            System.out.println("La partida no está activa.");
            return;
        }

        if (ganador == null || !jugadores.contains(ganador)) {
            System.out.println(
                    "El ganador debe pertenecer a la partida."
            );
            return;
        }

        cambiarEstado(EstadoPartida.FINALIZADA);

        resultado = new Resultado(ganador, 100);

        ganador.getEstadisticas().registrarVictoria();

        for (Jugador jugador : jugadores) {
            if (jugador != ganador) {
                jugador.getEstadisticas().registrarDerrota();
            }
        }

        System.out.println("\nLa partida ha finalizado.");
        System.out.println(
                "Ganador: " + ganador.getNombreUsuario()
        );
    }

    // =========================================
    // FINALIZAR EN EMPATE
    // =========================================

    public void finalizarEmpate() {

        if (!estadoActual.permiteFinalizar()) {
            System.out.println("La partida no está activa.");
            return;
        }

        if (jugadores.isEmpty()) {
            System.out.println(
                    "No hay jugadores para registrar el empate."
            );
            return;
        }

        cambiarEstado(EstadoPartida.FINALIZADA);

        resultado = new Resultado(40);

        for (Jugador jugador : jugadores) {
            jugador.getEstadisticas().registrarEmpate();
        }

        System.out.println(
                "\nLa partida ha finalizado en empate."
        );
    }

    // =========================================
    // RESTAURAR ESTADO
    // =========================================

    public void restaurarEstado(
            EstadoPartida estadoAnterior,
            Resultado resultadoAnterior) {

        cambiarEstado(estadoAnterior);
        this.resultado = resultadoAnterior;
    }

    // =========================================
    // STATE - CAMBIO DE ESTADO
    // =========================================

    private void cambiarEstado(EstadoPartida nuevoEstado) {
        this.estado = nuevoEstado;
        this.estadoActual = FabricaEstadosPartida.crear(nuevoEstado);
    }
    // =========================================
    // GETTERS
    // =========================================

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public ReglaJuego getReglaJuego() {
        return reglaJuego;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public Jugador getAnfitrion() {
        return anfitrion;
    }

    public String getTipoMinijuego() {
        return tipoMinijuego;
    }

    public String getModalidadMinijuego() {
        return modalidadMinijuego;
    }
}
