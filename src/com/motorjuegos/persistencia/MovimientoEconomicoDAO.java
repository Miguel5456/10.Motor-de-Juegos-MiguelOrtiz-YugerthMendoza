
package com.motorjuegos.persistencia;

import com.motorjuegos.economia.MovimientoEconomico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MovimientoEconomicoDAO {

    /**
     * Guarda un movimiento dentro de una transacción existente.
     */
    public long guardar(
            Connection conexion,
            MovimientoEconomico movimiento
    ) throws SQLException {

        String sql = """
                INSERT INTO movimientos_economicos (
                    jugador_id,
                    tipo,
                    concepto,
                    cantidad,
                    saldo_anterior,
                    saldo_posterior,
                    referencia
                )
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
        )) {

            sentencia.setLong(1, movimiento.getJugadorId());
            sentencia.setString(2, movimiento.getTipo());
            sentencia.setString(3, movimiento.getConcepto());
            sentencia.setLong(4, movimiento.getCantidad());
            sentencia.setLong(5, movimiento.getSaldoAnterior());
            sentencia.setLong(6, movimiento.getSaldoPosterior());
            sentencia.setString(7, movimiento.getReferencia());

            sentencia.executeUpdate();

            try (ResultSet resultado = sentencia.getGeneratedKeys()) {
                if (resultado.next()) {
                    return resultado.getLong(1);
                }
            }

            throw new SQLException(
                    "No se pudo obtener el ID del movimiento económico."
            );
        }
    }

    /**
     * Consulta todos los movimientos de un jugador.
     */
    public List<MovimientoEconomico> obtenerPorJugador(
            long jugadorId
    ) throws SQLException {

        List<MovimientoEconomico> movimientos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM movimientos_economicos
                WHERE jugador_id = ?
                ORDER BY fecha DESC, id DESC;
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    movimientos.add(mapearMovimiento(resultado));
                }
            }
        }

        return movimientos;
    }

    /**
     * Consulta los movimientos utilizando una conexión existente.
     */
    public List<MovimientoEconomico> obtenerPorJugador(
            Connection conexion,
            long jugadorId
    ) throws SQLException {

        List<MovimientoEconomico> movimientos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM movimientos_economicos
                WHERE jugador_id = ?
                ORDER BY fecha DESC, id DESC;
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    movimientos.add(mapearMovimiento(resultado));
                }
            }
        }

        return movimientos;
    }

    private MovimientoEconomico mapearMovimiento(ResultSet resultado)
            throws SQLException {

        String fechaTexto = resultado.getString("fecha");

        LocalDateTime fecha = fechaTexto == null
                ? null
                : LocalDateTime.parse(
                fechaTexto.replace(" ", "T")
        );

        return new MovimientoEconomico(
                resultado.getLong("id"),
                resultado.getLong("jugador_id"),
                resultado.getString("tipo"),
                resultado.getString("concepto"),
                resultado.getLong("cantidad"),
                resultado.getLong("saldo_anterior"),
                resultado.getLong("saldo_posterior"),
                resultado.getString("referencia"),
                fecha
        );
    }
}
