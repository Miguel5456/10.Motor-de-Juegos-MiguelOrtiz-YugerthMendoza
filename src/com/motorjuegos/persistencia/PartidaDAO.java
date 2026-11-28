
package com.motorjuegos.persistencia;

import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.partida.EstadoPartida;
import com.motorjuegos.partida.Partida;
import com.motorjuegos.partida.ReglaJuego;
import com.motorjuegos.partida.Resultado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartidaDAO {

    // =========================================
    // GUARDAR PARTIDA
    // =========================================

    public void guardar(Partida partida) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                guardar(conexion, partida);
                conexion.commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // =========================================
    // GUARDAR CON CONEXIÓN EXISTENTE
    // =========================================

    public void guardar(Connection conexion, Partida partida)
            throws SQLException {

        String sql = """
            INSERT INTO partidas (
                id,
                nombre,
                capacidad_maxima,
                regla_nombre,
                regla_descripcion,
                estado,
                ganador_id,
                puntuacion,
                anfitrion_id,
                tipo_minijuego,
                modalidad_minijuego,
                empate
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)

            ON CONFLICT(id) DO UPDATE SET
                nombre = excluded.nombre,
                capacidad_maxima = excluded.capacidad_maxima,
                regla_nombre = excluded.regla_nombre,
                regla_descripcion = excluded.regla_descripcion,
                estado = excluded.estado,
                ganador_id = excluded.ganador_id,
                puntuacion = excluded.puntuacion,
                anfitrion_id = excluded.anfitrion_id,
                tipo_minijuego = excluded.tipo_minijuego,
                modalidad_minijuego = excluded.modalidad_minijuego,
                empate = excluded.empate;
            """;

        String sqlEliminarJugadores = """
            DELETE FROM partida_jugadores
            WHERE partida_id = ?;
            """;

        String sqlAgregarJugador = """
            INSERT INTO partida_jugadores (
                partida_id,
                jugador_id
            )
            VALUES (?, ?);
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, partida.getId());
            sentencia.setString(2, partida.getNombre());
            sentencia.setInt(3, partida.getCapacidadMaxima());
            sentencia.setString(4, partida.getReglaJuego().getNombre());
            sentencia.setString(5, partida.getReglaJuego().getDescripcion());
            sentencia.setString(6, partida.getEstado().name());

            Resultado resultado = partida.getResultado();

            if (resultado != null && resultado.getGanador() != null) {
                sentencia.setLong(7, resultado.getGanador().getId());
            } else {
                sentencia.setNull(7, Types.INTEGER);
            }

            if (resultado != null) {
                sentencia.setInt(8, resultado.getPuntuacion());
            } else {
                sentencia.setNull(8, Types.INTEGER);
            }

            Jugador anfitrion = partida.getAnfitrion();

            if (anfitrion != null) {
                sentencia.setLong(9, anfitrion.getId());
            } else {
                sentencia.setNull(9, Types.INTEGER);
            }

            sentencia.setString(10, partida.getTipoMinijuego());
            sentencia.setString(11, partida.getModalidadMinijuego());

            sentencia.setInt(
                    12,
                    resultado != null && resultado.isEmpate() ? 1 : 0
            );

            sentencia.executeUpdate();
        }

        // Eliminar relaciones anteriores

        try (PreparedStatement eliminar =
                     conexion.prepareStatement(sqlEliminarJugadores)) {

            eliminar.setLong(1, partida.getId());
            eliminar.executeUpdate();
        }

        // Guardar participantes actuales

        try (PreparedStatement agregar =
                     conexion.prepareStatement(sqlAgregarJugador)) {

            for (Jugador jugador : partida.getJugadores()) {
                agregar.setLong(1, partida.getId());
                agregar.setLong(2, jugador.getId());
                agregar.addBatch();
            }

            agregar.executeBatch();
        }
    }

    // =========================================
    // RECUPERAR TODAS LAS PARTIDAS
    // =========================================

    public List<Partida> obtenerTodas() throws SQLException {

        List<Partida> partidas = new ArrayList<>();

        JugadorDAO jugadorDAO = new JugadorDAO();

        Map<Long, Jugador> jugadoresPorId = new HashMap<>();

        for (Jugador jugador : jugadorDAO.obtenerTodos()) {
            jugadoresPorId.put(jugador.getId(), jugador);
        }

        String sqlPartidas = """
            SELECT *
            FROM partidas
            ORDER BY id ASC;
            """;

        String sqlJugadores = """
            SELECT jugador_id
            FROM partida_jugadores
            WHERE partida_id = ?;
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consultaPartidas =
                     conexion.prepareStatement(sqlPartidas);
             ResultSet resultadoPartidas =
                     consultaPartidas.executeQuery()) {

            while (resultadoPartidas.next()) {

                Long id = resultadoPartidas.getLong("id");

                String nombre =
                        resultadoPartidas.getString("nombre");

                int capacidad =
                        resultadoPartidas.getInt("capacidad_maxima");

                String nombreRegla =
                        resultadoPartidas.getString("regla_nombre");

                String descripcionRegla =
                        resultadoPartidas.getString("regla_descripcion");

                EstadoPartida estado = EstadoPartida.valueOf(
                        resultadoPartidas.getString("estado")
                );

                // Configuración del minijuego

                String tipoMinijuego =
                        resultadoPartidas.getString("tipo_minijuego");

                String modalidadMinijuego =
                        resultadoPartidas.getString("modalidad_minijuego");

                if (tipoMinijuego == null || tipoMinijuego.isBlank()) {
                    tipoMinijuego = "SIN_MINIJUEGO";
                }

                if (modalidadMinijuego == null
                        || modalidadMinijuego.isBlank()) {
                    modalidadMinijuego = "CASUAL";
                }

                ReglaJuego regla = new ReglaJuego(
                        nombreRegla,
                        descripcionRegla
                );

                // Recuperar participantes

                List<Jugador> participantes = new ArrayList<>();

                try (PreparedStatement consultaJugadores =
                             conexion.prepareStatement(sqlJugadores)) {

                    consultaJugadores.setLong(1, id);

                    try (ResultSet resultadoJugadores =
                                 consultaJugadores.executeQuery()) {

                        while (resultadoJugadores.next()) {

                            Long jugadorId =
                                    resultadoJugadores.getLong("jugador_id");

                            Jugador jugador =
                                    jugadoresPorId.get(jugadorId);

                            if (jugador == null) {
                                throw new SQLException(
                                        "No se encontró el jugador con ID: "
                                                + jugadorId
                                );
                            }

                            participantes.add(jugador);
                        }
                    }
                }

                // Recuperar resultado

                Resultado resultado = null;

                boolean empate =
                        resultadoPartidas.getInt("empate") == 1;

                int puntuacion =
                        resultadoPartidas.getInt("puntuacion");

                if (empate) {

                    resultado = new Resultado(puntuacion);

                } else {

                    long ganadorId =
                            resultadoPartidas.getLong("ganador_id");

                    boolean ganadorNulo =
                            resultadoPartidas.wasNull();

                    if (!ganadorNulo) {

                        Jugador ganador =
                                jugadoresPorId.get(ganadorId);

                        if (ganador == null) {
                            throw new SQLException(
                                    "No se encontró el ganador con ID: "
                                            + ganadorId
                            );
                        }

                        resultado = new Resultado(
                                ganador,
                                puntuacion
                        );
                    }
                }

                // Recuperar anfitrión

                long anfitrionId =
                        resultadoPartidas.getLong("anfitrion_id");

                boolean anfitrionNulo =
                        resultadoPartidas.wasNull();

                Jugador anfitrion = null;

                if (!anfitrionNulo) {

                    anfitrion = jugadoresPorId.get(anfitrionId);

                    if (anfitrion == null) {
                        throw new SQLException(
                                "No se encontró el anfitrión con ID: "
                                        + anfitrionId
                        );
                    }
                }

                // Reconstruir partida

                Partida partida = new Partida(
                        id,
                        nombre,
                        capacidad,
                        regla,
                        estado,
                        participantes,
                        resultado,
                        anfitrion,
                        tipoMinijuego,
                        modalidadMinijuego
                );

                partidas.add(partida);
            }
        }

        return partidas;
    }

    // =========================================
    // ELIMINAR PARTIDA
    // =========================================

    public void eliminar(Long partidaId) throws SQLException {

        String sqlEliminarParticipantes = """
            DELETE FROM partida_jugadores
            WHERE partida_id = ?;
            """;

        String sqlEliminarPartida = """
            DELETE FROM partidas
            WHERE id = ?;
            """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     sqlEliminarParticipantes
                             )) {

                    sentencia.setLong(1, partidaId);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     sqlEliminarPartida
                             )) {

                    sentencia.setLong(1, partidaId);
                    sentencia.executeUpdate();
                }

                conexion.commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
}
