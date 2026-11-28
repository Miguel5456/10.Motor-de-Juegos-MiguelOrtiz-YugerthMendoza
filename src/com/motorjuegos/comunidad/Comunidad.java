
package com.motorjuegos.comunidad;

import com.motorjuegos.jugador.Jugador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Comunidad implements Prototype {

    private Long id;
    private String nombre;
    private String descripcion;
    private int capacidadMaxima;

    private String pais;
    private String departamento;
    private String ciudad;

    private Long creadorId;

    private List<Jugador> jugadores;

    // =================================
    // CONSTRUCTOR ORIGINAL
    // =================================

    public Comunidad(
            Long id,
            String nombre,
            String descripcion,
            int capacidadMaxima) {

        this(
                id,
                nombre,
                descripcion,
                capacidadMaxima,
                "",
                "",
                "",
                null
        );
    }

    // =================================
    // CONSTRUCTOR COMPLETO
    // =================================

    public Comunidad(
            Long id,
            String nombre,
            String descripcion,
            int capacidadMaxima,
            String pais,
            String departamento,
            String ciudad,
            Long creadorId) {

        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.capacidadMaxima = capacidadMaxima;

        this.pais = pais;
        this.departamento = departamento;
        this.ciudad = ciudad;

        this.creadorId = creadorId;

        this.jugadores = new ArrayList<>();
    }

    // =================================
    // PROTOTYPE
    // =================================

    @Override
    public Prototype clonar() {

        return new Comunidad(
                this.id,
                this.nombre,
                this.descripcion,
                this.capacidadMaxima,
                this.pais,
                this.departamento,
                this.ciudad,
                this.creadorId
        );
    }

    // =================================
    // GESTIÓN DE JUGADORES
    // =================================

    public void agregarJugador(Jugador jugador) {

        if (jugador == null) {
            return;
        }

        boolean yaExiste = jugadores.stream()
                .anyMatch(j ->
                        Objects.equals(j.getId(), jugador.getId())
                );

        if (yaExiste) {
            return;
        }

        if (jugadores.size() >= capacidadMaxima) {
            System.out.println("La comunidad está llena.");
            return;
        }

        jugadores.add(jugador);

        System.out.println(
                jugador.getNombreUsuario()
                        + " se unió a la comunidad."
        );
    }

    public boolean quitarJugador(Long jugadorId) {

        return jugadores.removeIf(j ->
                Objects.equals(j.getId(), jugadorId)
        );
    }

    public boolean contieneJugador(Long jugadorId) {

        return jugadores.stream()
                .anyMatch(j ->
                        Objects.equals(j.getId(), jugadorId)
                );
    }

    public boolean tieneEspacio() {
        return jugadores.size() < capacidadMaxima;
    }

    // =================================
    // GETTERS
    // =================================

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public String getPais() {
        return pais;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getCiudad() {
        return ciudad;
    }

    public Long getCreadorId() {
        return creadorId;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }
}
