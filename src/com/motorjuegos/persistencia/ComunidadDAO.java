
package com.motorjuegos.persistencia;

import com.motorjuegos.comunidad.Comunidad;
import com.motorjuegos.jugador.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComunidadDAO {

    private final JugadorDAO jugadorDAO;

    public ComunidadDAO() {
        this.jugadorDAO = new JugadorDAO();
    }

    // =================================
    // GUARDAR O ACTUALIZAR COMUNIDAD
    // =================================

    public void guardar(Comunidad comunidad) throws SQLException {

        String sqlComunidad = """
                INSERT INTO comunidades (
                    id, nombre, descripcion, capacidad_maxima,
                    pais, departamento, ciudad, creador_id
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    nombre = excluded.nombre,
                    descripcion = excluded.descripcion,
                    capacidad_maxima = excluded.capacidad_maxima,
                    pais = excluded.pais,
                    departamento = excluded.departamento,
                    ciudad = excluded.ciudad,
                    creador_id = excluded.creador_id;
                """;

        String sqlEliminarIntegrantes = """
                DELETE FROM comunidad_jugadores
                WHERE comunidad_id = ?;
                """;

        String sqlIntegrante = """
                INSERT INTO comunidad_jugadores (
                    comunidad_id, jugador_id
                )
                VALUES (?, ?);
                """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Guardar datos principales
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlComunidad)) {

                    sentencia.setLong(1, comunidad.getId());
                    sentencia.setString(2, comunidad.getNombre());
                    sentencia.setString(3, comunidad.getDescripcion());
                    sentencia.setInt(4, comunidad.getCapacidadMaxima());
                    sentencia.setString(5, comunidad.getPais());
                    sentencia.setString(6, comunidad.getDepartamento());
                    sentencia.setString(7, comunidad.getCiudad());

                    if (comunidad.getCreadorId() != null) {
                        sentencia.setLong(8, comunidad.getCreadorId());
                    } else {
                        sentencia.setNull(8, java.sql.Types.INTEGER);
                    }

                    sentencia.executeUpdate();
                }

                // Actualizar integrantes
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlEliminarIntegrantes)) {

                    sentencia.setLong(1, comunidad.getId());
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlIntegrante)) {

                    for (Jugador jugador : comunidad.getJugadores()) {

                        sentencia.setLong(1, comunidad.getId());
                        sentencia.setLong(2, jugador.getId());

                        sentencia.addBatch();
                    }

                    sentencia.executeBatch();
                }

                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;

            } finally {

                conexion.setAutoCommit(true);
            }
        }
    }

    // =================================
    // OBTENER TODAS LAS COMUNIDADES
    // =================================

    public List<Comunidad> obtenerTodas() throws SQLException {

        List<Comunidad> comunidades = new ArrayList<>();

        Map<Long, Jugador> jugadoresPorId = new HashMap<>();

        for (Jugador jugador : jugadorDAO.obtenerTodos()) {
            jugadoresPorId.put(jugador.getId(), jugador);
        }

        String sql = """
                SELECT id, nombre, descripcion, capacidad_maxima,
                       pais, departamento, ciudad, creador_id
                FROM comunidades
                ORDER BY id;
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                long creador = resultado.getLong("creador_id");
                Long creadorId = resultado.wasNull() ? null : creador;

                Comunidad comunidad = new Comunidad(
                        resultado.getLong("id"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion"),
                        resultado.getInt("capacidad_maxima"),
                        resultado.getString("pais"),
                        resultado.getString("departamento"),
                        resultado.getString("ciudad"),
                        creadorId
                );

                comunidades.add(comunidad);
            }
        }

        // Recuperar integrantes
        String sqlIntegrantes = """
                SELECT comunidad_id, jugador_id
                FROM comunidad_jugadores;
                """;

        Map<Long, Comunidad> comunidadesPorId = new HashMap<>();

        for (Comunidad comunidad : comunidades) {
            comunidadesPorId.put(comunidad.getId(), comunidad);
        }

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sqlIntegrantes);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Long comunidadId = resultado.getLong("comunidad_id");
                Long jugadorId = resultado.getLong("jugador_id");

                Comunidad comunidad = comunidadesPorId.get(comunidadId);
                Jugador jugador = jugadoresPorId.get(jugadorId);

                if (comunidad != null && jugador != null) {
                    comunidad.agregarJugador(jugador);
                }
            }
        }

        return comunidades;
    }

    // =================================
    // ELIMINAR COMUNIDAD
    // =================================

    public void eliminar(Long comunidadId) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement sentencia =
                             conexion.prepareStatement("""
                                     DELETE FROM comunidad_jugadores
                                     WHERE comunidad_id = ?;
                                     """)) {

                    sentencia.setLong(1, comunidadId);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement("""
                                     DELETE FROM comunidades
                                     WHERE id = ?;
                                     """)) {

                    sentencia.setLong(1, comunidadId);
                    sentencia.executeUpdate();
                }

                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;

            } finally {

                conexion.setAutoCommit(true);
            }
        }
    }
}
