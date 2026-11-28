
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class ServicioHistorialEconomico {

    // =========================================
    // CONSULTAR HISTORIAL COMPLETO
    // =========================================

    public List<MovimientoHistorial> consultarHistorial(
            long jugadorId) {

        validarJugador(jugadorId);

        String sql = """
                SELECT
                    id,
                    jugador_id,
                    tipo,
                    concepto,
                    cantidad,
                    saldo_anterior,
                    saldo_posterior,
                    referencia,
                    fecha
                FROM movimientos_economicos
                WHERE jugador_id = ?
                ORDER BY fecha DESC, id DESC
                """;

        List<MovimientoHistorial> historial = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    historial.add(mapearMovimiento(resultado));
                }
            }

            return historial;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el historial económico.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR MOVIMIENTOS POR TIPO
    // =========================================

    public List<MovimientoHistorial> consultarPorTipo(
            long jugadorId,
            String tipo) {

        validarJugador(jugadorId);

        if (tipo == null ||
                (!tipo.equalsIgnoreCase("CREDITO")
                        && !tipo.equalsIgnoreCase("DEBITO"))) {

            throw new IllegalArgumentException(
                    "El tipo debe ser CREDITO o DEBITO."
            );
        }

        String sql = """
                SELECT
                    id,
                    jugador_id,
                    tipo,
                    concepto,
                    cantidad,
                    saldo_anterior,
                    saldo_posterior,
                    referencia,
                    fecha
                FROM movimientos_economicos
                WHERE jugador_id = ?
                  AND tipo = ?
                ORDER BY fecha DESC, id DESC
                """;

        List<MovimientoHistorial> historial = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setString(2, tipo.toUpperCase());

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    historial.add(mapearMovimiento(resultado));
                }
            }

            return historial;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudieron consultar los movimientos.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR HISTORIAL PAGINADO
    // =========================================

    public List<MovimientoHistorial> consultarPagina(
            long jugadorId,
            int pagina,
            int cantidadPorPagina) {

        validarJugador(jugadorId);

        if (pagina < 0 || cantidadPorPagina <= 0) {
            throw new IllegalArgumentException(
                    "Los parámetros de paginación no son válidos."
            );
        }

        int desplazamiento;

        try {
            desplazamiento = Math.multiplyExact(
                    pagina,
                    cantidadPorPagina
            );
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "La página solicitada es demasiado grande.",
                    e
            );
        }

        String sql = """
                SELECT
                    id,
                    jugador_id,
                    tipo,
                    concepto,
                    cantidad,
                    saldo_anterior,
                    saldo_posterior,
                    referencia,
                    fecha
                FROM movimientos_economicos
                WHERE jugador_id = ?
                ORDER BY fecha DESC, id DESC
                LIMIT ? OFFSET ?
                """;

        List<MovimientoHistorial> historial = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setInt(2, cantidadPorPagina);
            sentencia.setInt(3, desplazamiento);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    historial.add(mapearMovimiento(resultado));
                }
            }

            return historial;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar la página del historial.",
                    e
            );
        }
    }

    // =========================================
    // CONTAR MOVIMIENTOS
    // =========================================

    public long contarMovimientos(long jugadorId) {

        validarJugador(jugadorId);

        String sql = """
                SELECT COUNT(*)
                FROM movimientos_economicos
                WHERE jugador_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getLong(1);
                }
            }

            return 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo contar el historial.",
                    e
            );
        }
    }

    // =========================================
    // RESUMEN ECONOMICO
    // =========================================

    public ResumenEconomico consultarResumen(
            long jugadorId) {

        validarJugador(jugadorId);

        String sql = """
                SELECT
                    COALESCE(SUM(
                        CASE WHEN tipo = 'CREDITO'
                        THEN cantidad ELSE 0 END
                    ), 0) AS total_creditos,

                    COALESCE(SUM(
                        CASE WHEN tipo = 'DEBITO'
                        THEN cantidad ELSE 0 END
                    ), 0) AS total_debitos,

                    COUNT(*) AS total_movimientos

                FROM movimientos_economicos
                WHERE jugador_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    long creditos = resultado.getLong("total_creditos");
                    long debitos = resultado.getLong("total_debitos");
                    long movimientos = resultado.getLong("total_movimientos");

                    return new ResumenEconomico(
                            creditos,
                            debitos,
                            creditos - debitos,
                            movimientos
                    );
                }
            }

            return new ResumenEconomico(0, 0, 0, 0);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo generar el resumen económico.",
                    e
            );
        }
    }

    // =========================================
    // MAPEAR RESULTADO
    // =========================================

    private MovimientoHistorial mapearMovimiento(
            ResultSet resultado) throws SQLException {

        return new MovimientoHistorial(
                resultado.getLong("id"),
                resultado.getLong("jugador_id"),
                resultado.getString("tipo"),
                resultado.getString("concepto"),
                resultado.getLong("cantidad"),
                resultado.getLong("saldo_anterior"),
                resultado.getLong("saldo_posterior"),
                resultado.getString("referencia"),
                resultado.getString("fecha")
        );
    }

    // =========================================
    // VALIDACIONES
    // =========================================

    private void validarJugador(long jugadorId) {

        if (jugadorId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del jugador no es válido."
            );
        }
    }

    // =========================================
    // MODELO DE MOVIMIENTO
    // =========================================

    public record MovimientoHistorial(
            long id,
            long jugadorId,
            String tipo,
            String concepto,
            long cantidad,
            long saldoAnterior,
            long saldoPosterior,
            String referencia,
            String fecha
    ) {

        public boolean esCredito() {
            return "CREDITO".equalsIgnoreCase(tipo);
        }

        public boolean esDebito() {
            return "DEBITO".equalsIgnoreCase(tipo);
        }

        public String obtenerSigno() {
            return esCredito() ? "+" : "-";
        }
    }

    // =========================================
    // MODELO DE RESUMEN
    // =========================================

    public record ResumenEconomico(
            long totalCreditos,
            long totalDebitos,
            long balanceNeto,
            long totalMovimientos
    ) {
    }
}

