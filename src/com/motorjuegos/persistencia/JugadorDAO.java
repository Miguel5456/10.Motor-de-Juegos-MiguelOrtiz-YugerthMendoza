
package com.motorjuegos.persistencia;

import com.motorjuegos.jugador.Estadisticas;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.jugador.Perfil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JugadorDAO {

    // =========================================
    // GUARDAR JUGADOR
    // =========================================

    public void guardar(Jugador jugador) throws SQLException {

String sql = """
        INSERT INTO jugadores (
                id,
                nombre_usuario,
                correo,
                perfil_nombre,
                avatar,
                descripcion,
                marco,
                fondo,
                partidas_jugadas,
                victorias,
                derrotas,
                empates,
                puntos
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
        nombre_usuario = excluded.nombre_usuario,
                correo = excluded.correo,
                perfil_nombre = excluded.perfil_nombre,
                avatar = excluded.avatar,
                descripcion = excluded.descripcion,
                marco = excluded.marco,
                fondo = excluded.fondo,
                partidas_jugadas = excluded.partidas_jugadas,
                victorias = excluded.victorias,
                derrotas = excluded.derrotas,
                empates = excluded.empates,
                puntos = excluded.puntos
        """;

            try (Connection conexion = ConexionBD.conectar();
                 PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                establecerParametros(sentencia, jugador);
                sentencia.executeUpdate();
            }
        }

        // =========================================
        // OBTENER TODOS LOS JUGADORES
        // =========================================

        public List<Jugador> obtenerTodos() throws SQLException {

            List<Jugador> jugadores = new ArrayList<>();

            String sql = """
                SELECT *
                FROM jugadores
                ORDER BY id ASC;
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                jugadores.add(mapearJugador(resultado));
            }
        }

        return jugadores;
    }

    // =========================================
    // ELIMINAR JUGADOR
    // =========================================

    public void eliminar(long jugadorId) throws SQLException {

        String sqlEliminarAsociaciones =
                "DELETE FROM partida_jugadores WHERE jugador_id = ?";

        String sqlLimpiarGanador =
                "UPDATE partidas SET ganador_id = NULL WHERE ganador_id = ?";

        String sqlEliminarJugador =
                "DELETE FROM jugadores WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlEliminarAsociaciones)) {

                    sentencia.setLong(1, jugadorId);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlLimpiarGanador)) {

                    sentencia.setLong(1, jugadorId);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlEliminarJugador)) {

                    sentencia.setLong(1, jugadorId);
                    sentencia.executeUpdate();
                }

                conexion.commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // =========================================
    // GUARDAR DENTRO DE UNA TRANSACCIÓN
    // =========================================

    public void guardar(Connection conexion, Jugador jugador)
            throws SQLException {

        String sql = """
            INSERT INTO jugadores (
                id,
                nombre_usuario,
                correo,
                perfil_nombre,
                avatar,
                descripcion,
                marco,
                fondo,
                partidas_jugadas,
                victorias,
                derrotas,
                empates,
                puntos
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                nombre_usuario = excluded.nombre_usuario,
                correo = excluded.correo,
                perfil_nombre = excluded.perfil_nombre,
                avatar = excluded.avatar,
                descripcion = excluded.descripcion,
                marco = excluded.marco,
                fondo = excluded.fondo,
                partidas_jugadas = excluded.partidas_jugadas,
                victorias = excluded.victorias,
                derrotas = excluded.derrotas,
                empates = excluded.empates,
                puntos = excluded.puntos;
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            establecerParametros(sentencia, jugador);
            sentencia.executeUpdate();
        }
    }

    // =========================================
    // ESTABLECER PARÁMETROS
    // =========================================

    private void establecerParametros(
            PreparedStatement sentencia,
            Jugador jugador
    ) throws SQLException {

        Estadisticas estadisticas = jugador.getEstadisticas();
        Perfil perfil = jugador.getPerfil();

        sentencia.setLong(1, jugador.getId());
        sentencia.setString(2, jugador.getNombreUsuario());
        sentencia.setString(3, jugador.getCorreo());

        sentencia.setString(4, perfil.getNombre());
        sentencia.setString(5, perfil.getAvatar());
        sentencia.setString(6, perfil.getDescripcion());
        sentencia.setString(7, perfil.getMarco());
        sentencia.setString(8, perfil.getFondo());

        sentencia.setInt(9, estadisticas.getPartidasJugadas());
        sentencia.setInt(10, estadisticas.getVictorias());
        sentencia.setInt(11, estadisticas.getDerrotas());
        sentencia.setInt(12, estadisticas.getEmpates());
        sentencia.setInt(13, estadisticas.getPuntos());
    }
    // =========================================
    // VERIFICAR CORREO
    // =========================================

    public boolean existeCorreo(
            Connection conexion,
            String correo
    ) throws SQLException {

        String sql = """
                SELECT 1
                FROM jugadores
                WHERE LOWER(correo) = LOWER(?)
                LIMIT 1;
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim());

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    // =========================================
    // OBTENER JUGADOR POR CORREO
    // =========================================

    public Jugador obtenerPorCorreo(
            Connection conexion,
            String correo
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM jugadores
                WHERE LOWER(correo) = LOWER(?)
                LIMIT 1;
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (!resultado.next()) {
                    return null;
                }

                return mapearJugador(resultado);
            }
        }
    }

    // =========================================
    // CONVERTIR REGISTRO EN JUGADOR
    // =========================================

    private Jugador mapearJugador(ResultSet resultado)
            throws SQLException {

        Perfil perfil = new Perfil();

        perfil.actualizar(
                resultado.getString("perfil_nombre"),
                resultado.getString("avatar"),
                resultado.getString("descripcion")
        );

        perfil.setMarco(resultado.getString("marco"));
        perfil.setFondo(resultado.getString("fondo"));

        Estadisticas estadisticas = new Estadisticas(
                resultado.getInt("partidas_jugadas"),
                resultado.getInt("victorias"),
                resultado.getInt("derrotas"),
                resultado.getInt("empates"),
                resultado.getInt("puntos")
        );

        return new Jugador(
                resultado.getLong("id"),
                resultado.getString("nombre_usuario"),
                resultado.getString("correo"),
                perfil,
                estadisticas
        );
    }
}

