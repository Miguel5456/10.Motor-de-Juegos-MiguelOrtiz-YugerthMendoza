
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.UUID;

public class ServicioTransferencias {

    // =========================================
    // TRANSFERIR MONEDAS
    // =========================================

    public void transferir(
            long emisorId,
            long receptorId,
            long cantidad) {

        validarTransferencia(emisorId, receptorId, cantidad);

        String referencia = "TRANSFERENCIA-" + UUID.randomUUID();

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                long saldoEmisorAnterior = obtenerSaldo(
                        conexion,
                        emisorId
                );

                long saldoReceptorAnterior = obtenerSaldo(
                        conexion,
                        receptorId
                );

                // Verificar fondos suficientes.
                if (saldoEmisorAnterior < cantidad) {
                    throw new IllegalStateException(
                            "No tienes suficientes monedas para realizar la transferencia."
                    );
                }

                // Descontar saldo al emisor.
                String debitar = """
                        UPDATE billeteras
                        SET saldo = saldo - ?,
                            fecha_actualizacion = CURRENT_TIMESTAMP
                        WHERE jugador_id = ?
                          AND saldo >= ?
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(debitar)) {

                    sentencia.setLong(1, cantidad);
                    sentencia.setLong(2, emisorId);
                    sentencia.setLong(3, cantidad);

                    if (sentencia.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "No se pudo descontar el saldo del emisor."
                        );
                    }
                }

                // Acreditar saldo al receptor sin desbordamiento.
                String acreditar = """
                        UPDATE billeteras
                        SET saldo = saldo + ?,
                            fecha_actualizacion = CURRENT_TIMESTAMP
                        WHERE jugador_id = ?
                          AND saldo <= ?
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(acreditar)) {

                    sentencia.setLong(1, cantidad);
                    sentencia.setLong(2, receptorId);
                    sentencia.setLong(
                            3,
                            Long.MAX_VALUE - cantidad
                    );

                    if (sentencia.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "No se pudo acreditar el saldo del receptor."
                        );
                    }
                }

                long saldoEmisorPosterior =
                        saldoEmisorAnterior - cantidad;

                long saldoReceptorPosterior =
                        saldoReceptorAnterior + cantidad;

                // Registrar débito del emisor.
                registrarMovimiento(
                        conexion,
                        emisorId,
                        "DEBITO",
                        "Transferencia enviada al jugador " + receptorId,
                        cantidad,
                        saldoEmisorAnterior,
                        saldoEmisorPosterior,
                        referencia
                );

                // Registrar crédito del receptor.
                registrarMovimiento(
                        conexion,
                        receptorId,
                        "CREDITO",
                        "Transferencia recibida del jugador " + emisorId,
                        cantidad,
                        saldoReceptorAnterior,
                        saldoReceptorPosterior,
                        referencia
                );

                conexion.commit();

            } catch (Exception e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo completar la transferencia.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR SALDO
    // =========================================

    private long obtenerSaldo(
            Connection conexion,
            long jugadorId) throws SQLException {

        String sql = """
                SELECT saldo
                FROM billeteras
                WHERE jugador_id = ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getLong("saldo");
                }
            }
        }

        throw new IllegalArgumentException(
                "No existe una billetera para el jugador " + jugadorId
        );
    }

    // =========================================
    // REGISTRAR MOVIMIENTO ECONOMICO
    // =========================================

    private void registrarMovimiento(
            Connection conexion,
            long jugadorId,
            String tipo,
            String concepto,
            long cantidad,
            long saldoAnterior,
            long saldoPosterior,
            String referencia) throws SQLException {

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
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setString(2, tipo);
            sentencia.setString(3, concepto);
            sentencia.setLong(4, cantidad);
            sentencia.setLong(5, saldoAnterior);
            sentencia.setLong(6, saldoPosterior);
            sentencia.setString(7, referencia);

            sentencia.executeUpdate();
        }
    }

    // =========================================
    // VALIDACIONES
    // =========================================

    private void validarTransferencia(
            long emisorId,
            long receptorId,
            long cantidad) {

        if (emisorId <= 0 || receptorId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores de los jugadores no son válidos."
            );
        }

        if (emisorId == receptorId) {
            throw new IllegalArgumentException(
                    "No puedes transferirte monedas a ti mismo."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }
    }
}
