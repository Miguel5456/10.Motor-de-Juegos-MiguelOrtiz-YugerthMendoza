
package com.motorjuegos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BilleteraDAO {

    /**
     * Crea la billetera de un jugador dentro
     * de una transacción existente.
     */
    public void crear(Connection conexion, long jugadorId)
            throws SQLException {

        String sql = """
                INSERT INTO billeteras (
                    jugador_id,
                    saldo
                )
                VALUES (?, 0);
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.executeUpdate();
        }
    }

    /**
     * Consulta el saldo utilizando una conexión existente.
     */
    public long obtenerSaldo(Connection conexion, long jugadorId)
            throws SQLException {

        String sql = """
                SELECT saldo
                FROM billeteras
                WHERE jugador_id = ?;
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (!resultado.next()) {
                    throw new SQLException(
                            "El jugador no tiene una billetera registrada."
                    );
                }

                return resultado.getLong("saldo");
            }
        }
    }

    /**
     * Consulta el saldo mediante una conexión independiente.
     */
    public long obtenerSaldo(long jugadorId) throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {
            return obtenerSaldo(conexion, jugadorId);
        }
    }


    /**
     * Crea billeteras para los jugadores existentes
     * que todavía no tengan una.
     */
    public void inicializarBilleterasExistentes() throws SQLException {

        String sql = """
            INSERT INTO billeteras (jugador_id, saldo)
            SELECT id, 0
            FROM jugadores
            WHERE id NOT IN (
                SELECT jugador_id FROM billeteras
            );
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.executeUpdate();
        }
    }


}
