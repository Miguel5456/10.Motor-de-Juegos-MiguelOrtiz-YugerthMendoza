
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.BilleteraDAO;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.MovimientoEconomicoDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ServicioEconomia {

    private final BilleteraDAO billeteraDAO;
    private final MovimientoEconomicoDAO movimientoDAO;

    public ServicioEconomia() {
        this.billeteraDAO = new BilleteraDAO();
        this.movimientoDAO = new MovimientoEconomicoDAO();
    }

    public long consultarSaldo(long jugadorId) throws SQLException {
        return billeteraDAO.obtenerSaldo(jugadorId);
    }

    public void acreditarEnTransaccion(
            Connection conexion,
            long jugadorId,
            long cantidad,
            String concepto,
            String referencia
    ) throws SQLException {

        validarOperacion(jugadorId, cantidad, concepto);

        String sql = """
            UPDATE billeteras
            SET saldo = saldo + ?,
                fecha_actualizacion = CURRENT_TIMESTAMP
            WHERE jugador_id = ?
              AND saldo <= ?;
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, cantidad);
            sentencia.setLong(2, jugadorId);
            sentencia.setLong(3, Long.MAX_VALUE - cantidad);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo acreditar la billetera del jugador."
                );
            }
        }

        long saldoNuevo = billeteraDAO.obtenerSaldo(conexion, jugadorId);
        long saldoAnterior = saldoNuevo - cantidad;

        MovimientoEconomico movimiento = new MovimientoEconomico(
                0,
                jugadorId,
                "CREDITO",
                concepto.trim(),
                cantidad,
                saldoAnterior,
                saldoNuevo,
                referencia,
                null
        );

        movimientoDAO.guardar(conexion, movimiento);
    }

    public void acreditar(
            long jugadorId,
            long cantidad,
            String concepto,
            String referencia
    ) throws SQLException {

        validarOperacion(jugadorId, cantidad, concepto);

        ejecutarMovimiento(
                jugadorId,
                cantidad,
                concepto,
                referencia,
                true
        );
    }

    public void debitar(
            long jugadorId,
            long cantidad,
            String concepto,
            String referencia
    ) throws SQLException {

        validarOperacion(jugadorId, cantidad, concepto);

        ejecutarMovimiento(
                jugadorId,
                cantidad,
                concepto,
                referencia,
                false
        );
    }


    private void ejecutarMovimiento(
            long jugadorId,
            long cantidad,
            String concepto,
            String referencia,
            boolean esCredito
    ) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);

            try {
                String sql;

                if (esCredito) {
                    sql = """
                        UPDATE billeteras
                        SET saldo = saldo + ?,
                            fecha_actualizacion = CURRENT_TIMESTAMP
                        WHERE jugador_id = ?
                          AND saldo <= ?;
                        """;
                } else {
                    sql = """
                        UPDATE billeteras
                        SET saldo = saldo - ?,
                            fecha_actualizacion = CURRENT_TIMESTAMP
                        WHERE jugador_id = ?
                          AND saldo >= ?;
                        """;
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sql)) {

                    sentencia.setLong(1, cantidad);
                    sentencia.setLong(2, jugadorId);

                    if (esCredito) {
                        sentencia.setLong(3, Long.MAX_VALUE - cantidad);
                    } else {
                        sentencia.setLong(3, cantidad);
                    }

                    if (sentencia.executeUpdate() != 1) {
                        long saldoActual =
                                billeteraDAO.obtenerSaldo(conexion, jugadorId);

                        if (!esCredito && saldoActual < cantidad) {
                            throw new IllegalArgumentException(
                                    "Saldo insuficiente para realizar la operación."
                            );
                        }

                        if (esCredito) {
                            throw new IllegalArgumentException(
                                    "La operación supera el saldo máximo permitido."
                            );
                        }

                        throw new SQLException(
                                "No se pudo actualizar la billetera."
                        );
                    }
                }

                long saldoNuevo =
                        billeteraDAO.obtenerSaldo(conexion, jugadorId);

                long saldoAnterior = esCredito
                        ? saldoNuevo - cantidad
                        : saldoNuevo + cantidad;

                MovimientoEconomico movimiento =
                        new MovimientoEconomico(
                                0,
                                jugadorId,
                                esCredito ? "CREDITO" : "DEBITO",
                                concepto.trim(),
                                cantidad,
                                saldoAnterior,
                                saldoNuevo,
                                referencia,
                                null
                        );

                movimientoDAO.guardar(conexion, movimiento);

                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }


    private void validarOperacion(
            long jugadorId,
            long cantidad,
            String concepto
    ) {

        if (jugadorId <= 0) {
            throw new IllegalArgumentException(
                    "El ID del jugador no es válido."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (concepto == null || concepto.isBlank()) {
            throw new IllegalArgumentException(
                    "El concepto del movimiento es obligatorio."
            );
        }
    }
}
