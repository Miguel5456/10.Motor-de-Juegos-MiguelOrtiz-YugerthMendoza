
package com.motorjuegos.persistencia;

import com.motorjuegos.economia.Articulo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    public record EntradaInventario(
            Articulo articulo,
            int cantidad
    ) {}

    // =========================================
    // AGREGAR ARTICULOS AL INVENTARIO
    // =========================================

    public void agregar(
            Connection conexion,
            long jugadorId,
            long articuloId,
            int cantidad) throws SQLException {

        validarDatos(jugadorId, articuloId, cantidad);

        String sql = """
                INSERT INTO inventario (
                    jugador_id,
                    articulo_id,
                    cantidad
                )
                VALUES (?, ?, ?)
                ON CONFLICT(jugador_id, articulo_id)
                DO UPDATE SET
                    cantidad = inventario.cantidad + excluded.cantidad
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setLong(2, articuloId);
            sentencia.setInt(3, cantidad);

            sentencia.executeUpdate();
        }
    }

    // =========================================
    // CONSULTAR INVENTARIO DE UN JUGADOR
    // =========================================

    public List<EntradaInventario> obtenerPorJugador(
            Connection conexion,
            long jugadorId) throws SQLException {

        List<EntradaInventario> inventario = new ArrayList<>();

        String sql = """
                SELECT
                    a.id,
                    a.nombre,
                    a.descripcion,
                    a.categoria,
                    a.precio,
                    a.rareza,
                    a.imagen,
                    a.disponible,
                    i.cantidad
                FROM inventario i
                INNER JOIN articulos a
                    ON a.id = i.articulo_id
                WHERE i.jugador_id = ?
                ORDER BY a.nombre ASC
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    Articulo articulo = new Articulo(
                            resultado.getLong("id"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getString("categoria"),
                            resultado.getInt("precio"),
                            resultado.getString("rareza"),
                            resultado.getString("imagen"),
                            resultado.getInt("disponible") == 1
                    );

                    inventario.add(
                            new EntradaInventario(
                                    articulo,
                                    resultado.getInt("cantidad")
                            )
                    );
                }
            }
        }

        return inventario;
    }

    // =========================================
    // CONSULTAR CANTIDAD DE UN ARTICULO
    // =========================================

    public int obtenerCantidad(
            Connection conexion,
            long jugadorId,
            long articuloId) throws SQLException {

        String sql = """
                SELECT cantidad
                FROM inventario
                WHERE jugador_id = ?
                  AND articulo_id = ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setLong(2, articuloId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("cantidad");
                }
            }
        }

        return 0;
    }

    // =========================================
    // RETIRAR ARTICULOS DEL INVENTARIO
    // =========================================

    public void retirar(
            Connection conexion,
            long jugadorId,
            long articuloId,
            int cantidad) throws SQLException {

        validarDatos(jugadorId, articuloId, cantidad);

        String sql = """
                UPDATE inventario
                SET cantidad = cantidad - ?
                WHERE jugador_id = ?
                  AND articulo_id = ?
                  AND cantidad >= ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cantidad);
            sentencia.setLong(2, jugadorId);
            sentencia.setLong(3, articuloId);
            sentencia.setInt(4, cantidad);

            int filas = sentencia.executeUpdate();

            if (filas == 0) {
                throw new IllegalStateException(
                        "El jugador no posee suficientes unidades del artículo."
                );
            }
        }

        // Eliminar registros cuya cantidad llegó a cero.
        String eliminar = """
                DELETE FROM inventario
                WHERE jugador_id = ?
                  AND articulo_id = ?
                  AND cantidad = 0
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(eliminar)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setLong(2, articuloId);

            sentencia.executeUpdate();
        }
    }

    // =========================================
    // VALIDACIONES
    // =========================================

    private void validarDatos(
            long jugadorId,
            long articuloId,
            int cantidad) {

        if (jugadorId <= 0 || articuloId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores deben ser válidos."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }
    }
}

