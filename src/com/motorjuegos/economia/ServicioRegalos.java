
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;
import com.motorjuegos.persistencia.ArticuloDAO;
import com.motorjuegos.economia.Articulo;
import java.sql.Connection;
import java.sql.SQLException;

public class ServicioRegalos {

    private final InventarioDAO inventarioDAO;

    public ServicioRegalos() {
        this.inventarioDAO = new InventarioDAO();
    }

    // =========================================
    // ENVIAR REGALO
    // =========================================

    public void enviarRegalo(
            long emisorId,
            long receptorId,
            long articuloId,
            int cantidad) {

        validarDatos(
                emisorId,
                receptorId,
                articuloId,
                cantidad
        );

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Comprobar que el artículo existe.
                Articulo articulo = new ArticuloDAO()
                        .obtenerPorId(conexion, articuloId);

                if (articulo == null) {
                    throw new IllegalArgumentException(
                            "El artículo que deseas regalar no existe."
                    );
                }

                // Comprobar que el emisor posee suficientes unidades.
                int cantidadDisponible =
                        inventarioDAO.obtenerCantidad(
                                conexion,
                                emisorId,
                                articuloId
                        );

                if (cantidadDisponible < cantidad) {
                    throw new IllegalStateException(
                            "No tienes suficientes unidades de este artículo."
                    );
                }

                // Retirar los artículos del emisor.
                inventarioDAO.retirar(
                        conexion,
                        emisorId,
                        articuloId,
                        cantidad
                );

                // Entregar los artículos al receptor.
                inventarioDAO.agregar(
                        conexion,
                        receptorId,
                        articuloId,
                        cantidad
                );

                // Confirmar el regalo.
                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo completar el envío del regalo.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR CANTIDAD DISPONIBLE
    // =========================================

    public int consultarCantidadDisponible(
            long jugadorId,
            long articuloId) {

        if (jugadorId <= 0 || articuloId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            return inventarioDAO.obtenerCantidad(
                    conexion,
                    jugadorId,
                    articuloId
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el inventario.",
                    e
            );
        }
    }

    // =========================================
    // VALIDACIONES
    // =========================================

    private void validarDatos(
            long emisorId,
            long receptorId,
            long articuloId,
            int cantidad) {

        if (emisorId <= 0 || receptorId <= 0 || articuloId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores proporcionados no son válidos."
            );
        }

        if (emisorId == receptorId) {
            throw new IllegalArgumentException(
                    "No puedes enviarte regalos a ti mismo."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad del regalo debe ser mayor que cero."
            );
        }
    }
}
