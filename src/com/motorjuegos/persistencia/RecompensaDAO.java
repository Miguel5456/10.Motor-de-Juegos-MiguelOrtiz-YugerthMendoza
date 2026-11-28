
package com.motorjuegos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class RecompensaDAO {

    // =================================
    // GUARDAR RECOMPENSA
    // =================================

    public long guardar(
            String nombre,
            String descripcion,
            String tipo,
            int cantidad,
            String tipoBono,
            String beneficio) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {
            return guardar(
                    conexion,
                    nombre,
                    descripcion,
                    tipo,
                    cantidad,
                    tipoBono,
                    beneficio
            );
        }
    }

    public long guardar(
            Connection conexion,
            String nombre,
            String descripcion,
            String tipo,
            int cantidad,
            String tipoBono,
            String beneficio) throws SQLException {

        String sql = """
            INSERT INTO recompensas (
                nombre,
                descripcion,
                tipo,
                cantidad,
                tipo_bono,
                beneficio,
                jugador_id,
                entregada
            )
            VALUES (?, ?, ?, ?, ?, ?, NULL, 0);
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombre);
            sentencia.setString(2, descripcion);
            sentencia.setString(3, tipo);
            sentencia.setInt(4, cantidad);
            sentencia.setString(5, tipoBono);
            sentencia.setString(6, beneficio);

            sentencia.executeUpdate();

            try (Statement consulta = conexion.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid();")) {

                if (resultado.next()) {
                    return resultado.getLong(1);
                }
            }
        }

        throw new SQLException(
                "No se pudo recuperar el ID de la recompensa."
        );
    }


    // =================================
    // REGISTRAR ENTREGA
    // =================================
    public boolean registrarEntrega(
            long recompensaId,
            long jugadorId
    ) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {
            return registrarEntrega(
                    conexion,
                    recompensaId,
                    jugadorId
            );
        }
    }

    public boolean registrarEntrega(
            Connection conexion,
            long recompensaId,
            long jugadorId
    ) throws SQLException {

        String sql = """
UPDATE recompensas
SET
    jugador_id = ?,
    entregada = 1,
    fecha_entrega = CURRENT_TIMESTAMP
WHERE id = ?
  AND entregada = 0
  AND jugador_id IS NULL;
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setLong(2, recompensaId);

            return sentencia.executeUpdate() == 1;
        }
    }
    public List<RecompensaGuardada> obtenerTodas() throws SQLException {

        List<RecompensaGuardada> recompensas = new ArrayList<>();

        String sql = """
        SELECT
            id,
            nombre,
            descripcion,
            tipo,
            cantidad,
            tipo_bono,
            beneficio,
            jugador_id,
            entregada,
            fecha_entrega
        FROM recompensas
        ORDER BY id DESC;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                long jugadorId = resultado.getLong("jugador_id");

                if (resultado.wasNull()) {
                    jugadorId = 0;
                }

                recompensas.add(new RecompensaGuardada(
                        resultado.getLong("id"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion"),
                        resultado.getString("tipo"),
                        resultado.getInt("cantidad"),
                        resultado.getString("tipo_bono"),
                        resultado.getString("beneficio"),
                        jugadorId,
                        resultado.getInt("entregada") == 1,
                        resultado.getString("fecha_entrega")
                ));
            }
        }

        return recompensas;
    }

    public List<RecompensaGuardada> obtenerPorJugador(
            long jugadorId
    ) throws SQLException {

        String sql = """
        SELECT
            id,
            nombre,
            descripcion,
            tipo,
            cantidad,
            tipo_bono,
            beneficio,
            jugador_id,
            entregada,
            fecha_entrega
        FROM recompensas
        WHERE jugador_id = ?
          AND entregada = 1
        ORDER BY id DESC;
        """;

        List<RecompensaGuardada> recompensas = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    recompensas.add(new RecompensaGuardada(
                            resultado.getLong("id"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getString("tipo"),
                            resultado.getInt("cantidad"),
                            resultado.getString("tipo_bono"),
                            resultado.getString("beneficio"),
                            resultado.getLong("jugador_id"),
                            resultado.getBoolean("entregada"),
                            resultado.getString("fecha_entrega")
                    ));
                }
            }
        }

        return recompensas;
    }

    // =================================
// DATOS DE RECOMPENSA GUARDADA
// =================================
    public record RecompensaGuardada(
            long id,
            String nombre,
            String descripcion,
            String tipo,
            int cantidad,
            String tipoBono,
            String beneficio,
            long jugadorId,
            boolean entregada,
            String fechaEntrega
    ) {}

    public long guardarEntrega(
            Connection conexion,
            long jugadorId,
            String nombre,
            String descripcion,
            String tipo,
            int cantidad,
            String tipoBono,
            String beneficio,
            String referencia
    ) throws SQLException {

        String sql = """
INSERT INTO recompensas (
    nombre,
    descripcion,
    tipo,
    cantidad,
    tipo_bono,
    beneficio,
    jugador_id,
    entregada,
    fecha_entrega,
    referencia
)
VALUES (?, ?, ?, ?, ?, ?, ?, 1, CURRENT_TIMESTAMP, ?);
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            sentencia.setString(1, nombre);
            sentencia.setString(2, descripcion);
            sentencia.setString(3, tipo);
            sentencia.setInt(4, cantidad);
            sentencia.setString(5, tipoBono);
            sentencia.setString(6, beneficio);
            sentencia.setLong(7, jugadorId);
            sentencia.setString(8, referencia);

            sentencia.executeUpdate();

            try (ResultSet resultado =
                         sentencia.getGeneratedKeys()) {

                if (resultado.next()) {
                    return resultado.getLong(1);
                }
            }
        }

        throw new SQLException(
                "No se pudo recuperar el ID de la recompensa entregada."
        );
    }

}

