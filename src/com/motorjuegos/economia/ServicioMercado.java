
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ServicioMercado {

    private final InventarioDAO inventarioDAO;

    public ServicioMercado() {
        this.inventarioDAO = new InventarioDAO();
    }

    // =========================================
    // PUBLICAR ARTICULO
    // =========================================

    public long publicarArticulo(
            long vendedorId,
            long articuloId,
            int cantidad,
            long precioUnitario) {

        validarIdentificadores(vendedorId, articuloId);

        if (cantidad <= 0 || precioUnitario <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad y el precio deben ser mayores que cero."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                int disponibles = inventarioDAO.obtenerCantidad(
                        conexion,
                        vendedorId,
                        articuloId
                );

                if (disponibles < cantidad) {
                    throw new IllegalStateException(
                            "No tienes suficientes unidades para publicar."
                    );
                }

                // Retirar del inventario para reservar el artículo.
                inventarioDAO.retirar(
                        conexion,
                        vendedorId,
                        articuloId,
                        cantidad
                );

                String sql = """
                        INSERT INTO publicaciones_mercado (
                            vendedor_id,
                            articulo_id,
                            cantidad,
                            precio_unitario,
                            estado
                        )
                        VALUES (?, ?, ?, ?, 'ACTIVA')
                        """;

                long publicacionId;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     sql,
                                     PreparedStatement.RETURN_GENERATED_KEYS
                             )) {

                    sentencia.setLong(1, vendedorId);
                    sentencia.setLong(2, articuloId);
                    sentencia.setInt(3, cantidad);
                    sentencia.setLong(4, precioUnitario);

                    sentencia.executeUpdate();

                    try (ResultSet resultado =
                                 sentencia.getGeneratedKeys()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el ID de la publicación."
                            );
                        }

                        publicacionId = resultado.getLong(1);
                    }
                }

                conexion.commit();
                return publicacionId;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo publicar el artículo.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR PUBLICACIONES ACTIVAS
    // =========================================

    public List<PublicacionMercado> consultarPublicaciones() {

        String sql = """
                SELECT
                    p.id,
                    p.vendedor_id,
                    p.articulo_id,
                    a.nombre AS nombre_articulo,
                    a.descripcion,
                    a.categoria,
                    a.rareza,
                    a.imagen,
                    p.cantidad,
                    p.precio_unitario,
                    p.fecha_publicacion
                FROM publicaciones_mercado p
                INNER JOIN articulos a
                    ON a.id = p.articulo_id
                WHERE p.estado = 'ACTIVA'
                ORDER BY p.fecha_publicacion DESC
                """;

        List<PublicacionMercado> publicaciones = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                publicaciones.add(new PublicacionMercado(
                        resultado.getLong("id"),
                        resultado.getLong("vendedor_id"),
                        resultado.getLong("articulo_id"),
                        resultado.getString("nombre_articulo"),
                        resultado.getString("descripcion"),
                        resultado.getString("categoria"),
                        resultado.getString("rareza"),
                        resultado.getString("imagen"),
                        resultado.getInt("cantidad"),
                        resultado.getLong("precio_unitario"),
                        resultado.getString("fecha_publicacion")
                ));
            }

            return publicaciones;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudieron consultar las publicaciones.",
                    e
            );
        }
    }

    // =========================================
    // COMPRAR PUBLICACION
    // =========================================

    public void comprarPublicacion(
            long compradorId,
            long publicacionId) {

        if (compradorId <= 0 || publicacionId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }

        String referencia = "MERCADO-" + UUID.randomUUID();

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Consultar y bloquear lógicamente la publicación.
                String consulta = """
                        SELECT vendedor_id, articulo_id,
                               cantidad, precio_unitario
                        FROM publicaciones_mercado
                        WHERE id = ? AND estado = 'ACTIVA'
                        """;

                long vendedorId;
                long articuloId;
                int cantidad;
                long precioUnitario;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(consulta)) {

                    sentencia.setLong(1, publicacionId);

                    try (ResultSet resultado =
                                 sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            throw new IllegalStateException(
                                    "La publicación ya no está disponible."
                            );
                        }

                        vendedorId = resultado.getLong("vendedor_id");
                        articuloId = resultado.getLong("articulo_id");
                        cantidad = resultado.getInt("cantidad");
                        precioUnitario = resultado.getLong("precio_unitario");
                    }
                }

                if (compradorId == vendedorId) {
                    throw new IllegalArgumentException(
                            "No puedes comprar tu propia publicación."
                    );
                }

                long total = Math.multiplyExact(
                        precioUnitario,
                        (long) cantidad
                );

                long saldoComprador = obtenerSaldo(
                        conexion,
                        compradorId
                );

                long saldoVendedor = obtenerSaldo(
                        conexion,
                        vendedorId
                );

                if (saldoComprador < total) {
                    throw new IllegalStateException(
                            "No tienes suficientes monedas."
                    );
                }

                if (saldoVendedor > Long.MAX_VALUE - total) {
                    throw new IllegalStateException(
                            "El vendedor no puede recibir más monedas."
                    );
                }

                // Descontar monedas al comprador.
                actualizarSaldo(
                        conexion,
                        compradorId,
                        total,
                        false
                );

                // Acreditar monedas al vendedor.
                actualizarSaldo(
                        conexion,
                        vendedorId,
                        total,
                        true
                );

                // Registrar ambos movimientos.
                registrarMovimiento(
                        conexion,
                        compradorId,
                        "DEBITO",
                        "Compra en mercado: publicación " + publicacionId,
                        total,
                        saldoComprador,
                        saldoComprador - total,
                        referencia
                );

                registrarMovimiento(
                        conexion,
                        vendedorId,
                        "CREDITO",
                        "Venta en mercado: publicación " + publicacionId,
                        total,
                        saldoVendedor,
                        saldoVendedor + total,
                        referencia
                );

                // Entregar el artículo al comprador.
                inventarioDAO.agregar(
                        conexion,
                        compradorId,
                        articuloId,
                        cantidad
                );

                // Marcar la publicación como vendida.
                String finalizar = """
                        UPDATE publicaciones_mercado
                        SET estado = 'VENDIDA'
                        WHERE id = ? AND estado = 'ACTIVA'
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(finalizar)) {

                    sentencia.setLong(1, publicacionId);

                    if (sentencia.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "La publicación ya fue comprada por otro jugador."
                        );
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo completar la compra del mercado.",
                    e
            );
        }
    }

    // =========================================
    // CANCELAR PUBLICACION
    // =========================================

    public void cancelarPublicacion(
            long vendedorId,
            long publicacionId) {

        if (vendedorId <= 0 || publicacionId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                String consulta = """
                        SELECT articulo_id, cantidad
                        FROM publicaciones_mercado
                        WHERE id = ?
                          AND vendedor_id = ?
                          AND estado = 'ACTIVA'
                        """;

                long articuloId;
                int cantidad;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(consulta)) {

                    sentencia.setLong(1, publicacionId);
                    sentencia.setLong(2, vendedorId);

                    try (ResultSet resultado =
                                 sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            throw new IllegalArgumentException(
                                    "No existe una publicación activa tuya con ese ID."
                            );
                        }

                        articuloId = resultado.getLong("articulo_id");
                        cantidad = resultado.getInt("cantidad");
                    }
                }

                String actualizar = """
                        UPDATE publicaciones_mercado
                        SET estado = 'CANCELADA'
                        WHERE id = ?
                          AND vendedor_id = ?
                          AND estado = 'ACTIVA'
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(actualizar)) {

                    sentencia.setLong(1, publicacionId);
                    sentencia.setLong(2, vendedorId);

                    if (sentencia.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "No se pudo cancelar la publicación."
                        );
                    }
                }

                // Devolver artículos al inventario.
                inventarioDAO.agregar(
                        conexion,
                        vendedorId,
                        articuloId,
                        cantidad
                );

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo cancelar la publicación.",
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

        throw new IllegalStateException(
                "El jugador no tiene una billetera registrada."
        );
    }

    // =========================================
    // ACTUALIZAR SALDO
    // =========================================

    private void actualizarSaldo(
            Connection conexion,
            long jugadorId,
            long cantidad,
            boolean acreditar) throws SQLException {

        String sql;

        if (acreditar) {
            sql = """
                    UPDATE billeteras
                    SET saldo = saldo + ?,
                        fecha_actualizacion = CURRENT_TIMESTAMP
                    WHERE jugador_id = ?
                    """;
        } else {
            sql = """
                    UPDATE billeteras
                    SET saldo = saldo - ?,
                        fecha_actualizacion = CURRENT_TIMESTAMP
                    WHERE jugador_id = ?
                      AND saldo >= ?
                    """;
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, cantidad);
            sentencia.setLong(2, jugadorId);

            if (!acreditar) {
                sentencia.setLong(3, cantidad);
            }

            if (sentencia.executeUpdate() != 1) {
                throw new IllegalStateException(
                        "No se pudo actualizar el saldo."
                );
            }
        }
    }

    // =========================================
    // REGISTRAR MOVIMIENTO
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

    private void validarIdentificadores(
            long vendedorId,
            long articuloId) {

        if (vendedorId <= 0 || articuloId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }
    }

    // =========================================
    // MODELO DE PUBLICACION
    // =========================================

    public record PublicacionMercado(
            long id,
            long vendedorId,
            long articuloId,
            String nombreArticulo,
            String descripcion,
            String categoria,
            String rareza,
            String imagen,
            int cantidad,
            long precioUnitario,
            String fechaPublicacion
    ) {
        public long getPrecioTotal() {
            return Math.multiplyExact(
                    precioUnitario,
                    (long) cantidad
            );
        }
    }
}

