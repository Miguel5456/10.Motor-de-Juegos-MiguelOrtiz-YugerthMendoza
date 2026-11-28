
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ArticuloDAO;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ServicioInventario {

    private final ArticuloDAO articuloDAO;
    private final InventarioDAO inventarioDAO;

    public ServicioInventario() {
        this.articuloDAO = new ArticuloDAO();
        this.inventarioDAO = new InventarioDAO();
    }

    // =========================================
    // CONSULTAR INVENTARIO
    // =========================================

    public List<InventarioDAO.EntradaInventario> consultarInventario(
            long jugadorId) {

        validarJugador(jugadorId);

        try (Connection conexion = ConexionBD.conectar()) {

            return inventarioDAO.obtenerPorJugador(
                    conexion,
                    jugadorId
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el inventario.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR CANTIDAD DE UN ARTICULO
    // =========================================

    public int consultarCantidad(
            long jugadorId,
            long articuloId) {

        validarJugador(jugadorId);

        if (articuloId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del artículo no es válido."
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
                    "No se pudo consultar la cantidad del artículo.",
                    e
            );
        }
    }

    // =========================================
    // AGREGAR ARTICULOS
    // =========================================

    public void agregarArticulo(
            long jugadorId,
            long articuloId,
            int cantidad) {

        validarJugador(jugadorId);
        validarCantidad(cantidad);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                if (articuloDAO.obtenerPorId(
                        conexion,
                        articuloId) == null) {

                    throw new IllegalArgumentException(
                            "El artículo no existe."
                    );
                }

                inventarioDAO.agregar(
                        conexion,
                        jugadorId,
                        articuloId,
                        cantidad
                );

                conexion.commit();

            } catch (Exception e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo agregar el artículo al inventario.",
                    e
            );
        }
    }

    // =========================================
    // RETIRAR ARTICULOS
    // =========================================

    public void retirarArticulo(
            long jugadorId,
            long articuloId,
            int cantidad) {

        validarJugador(jugadorId);
        validarCantidad(cantidad);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                inventarioDAO.retirar(
                        conexion,
                        jugadorId,
                        articuloId,
                        cantidad
                );

                conexion.commit();

            } catch (Exception e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo retirar el artículo del inventario.",
                    e
            );
        }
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

    private void validarCantidad(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }
    }
}
