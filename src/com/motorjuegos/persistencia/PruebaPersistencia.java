
package com.motorjuegos.persistencia;

import com.motorjuegos.jugador.Jugador;

import java.sql.SQLException;
import java.util.List;

public class PruebaPersistencia {

    public static void main(String[] args) {

        JugadorDAO jugadorDAO = new JugadorDAO();

        try {

            // Crear un jugador de prueba
            Jugador jugador = new Jugador(
                    999L,
                    "JugadorSQLite",
                    "jugadorsqlite@prueba.com"
            );

            // Guardarlo en SQLite
            jugadorDAO.guardar(jugador);

            System.out.println("Jugador guardado correctamente.");

            // Consultar todos los jugadores
            List<Jugador> jugadores = jugadorDAO.obtenerTodos();

            System.out.println("\n=== JUGADORES RECUPERADOS ===");

            for (Jugador j : jugadores) {

                System.out.println(
                        "ID: " + j.getId()
                                + " | Usuario: " + j.getNombreUsuario()
                                + " | Correo: " + j.getCorreo()
                                + " | Puntos: " + j.getEstadisticas().getPuntos()
                );
            }

        } catch (SQLException e) {

            System.err.println("Error en la prueba de persistencia:");
            e.printStackTrace();
        }
    }
}
