
package com.motorjuegos.economia;

import com.motorjuegos.persistencia.ArticuloDAO;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import java.util.List;

public class ServicioTienda {

    private final ArticuloDAO articuloDAO;
    private final InventarioDAO inventarioDAO;

    public ServicioTienda() {
        this.articuloDAO = new ArticuloDAO();
        this.inventarioDAO = new InventarioDAO();

        inicializarCatalogoBase();
    }

    // =========================================
    // CONSULTAR CATALOGO
    // =========================================

    public List<Articulo> consultarCatalogo() {

        try (Connection conexion = ConexionBD.conectar()) {

            return articuloDAO.obtenerDisponibles(conexion);

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el catálogo de la tienda.",
                    e
            );
        }
    }

    // =========================================
    // CONSULTAR DETALLE DE ARTICULO
    // =========================================

    public Articulo consultarArticulo(long articuloId) {

        if (articuloId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del artículo no es válido."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            return articuloDAO.obtenerPorId(
                    conexion,
                    articuloId
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el artículo.",
                    e
            );
        }
    }

    // =========================================
    // COMPRAR ARTICULO
    // =========================================

    public void comprarArticulo(
            long jugadorId,
            long articuloId) {

        if (jugadorId <= 0 || articuloId <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Consultar artículo.
                Articulo articulo = articuloDAO.obtenerPorId(
                        conexion,
                        articuloId
                );

                if (articulo == null) {
                    throw new IllegalArgumentException(
                            "El artículo no existe."
                    );
                }

                if (!articulo.isDisponible()) {
                    throw new IllegalStateException(
                            "El artículo no está disponible."
                    );
                }

                int precio = articulo.getPrecio();

                // Consultar saldo actual.
                long saldoAnterior = obtenerSaldo(
                        conexion,
                        jugadorId
                );

                if (saldoAnterior < precio) {
                    throw new IllegalStateException(
                            "No tienes suficientes monedas para comprar este artículo."
                    );
                }

                // Descontar monedas de manera segura.
                if (precio > 0) {

                    String actualizarSaldo = """
                            UPDATE billeteras
                            SET saldo = saldo - ?,
                                fecha_actualizacion = CURRENT_TIMESTAMP
                            WHERE jugador_id = ?
                              AND saldo >= ?
                            """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(
                                         actualizarSaldo
                                 )) {

                        sentencia.setInt(1, precio);
                        sentencia.setLong(2, jugadorId);
                        sentencia.setInt(3, precio);

                        if (sentencia.executeUpdate() != 1) {
                            throw new IllegalStateException(
                                    "No fue posible completar el pago."
                            );
                        }
                    }

                    long saldoPosterior = saldoAnterior - precio;

                    // Registrar movimiento económico.
                    String insertarMovimiento = """
                            INSERT INTO movimientos_economicos (
                                jugador_id,
                                tipo,
                                concepto,
                                cantidad,
                                saldo_anterior,
                                saldo_posterior,
                                referencia
                            )
                            VALUES (?, 'DEBITO', ?, ?, ?, ?, ?)
                            """;

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(
                                         insertarMovimiento
                                 )) {

                        sentencia.setLong(1, jugadorId);
                        sentencia.setString(
                                2,
                                "Compra en tienda: " + articulo.getNombre()
                        );
                        sentencia.setInt(3, precio);
                        sentencia.setLong(4, saldoAnterior);
                        sentencia.setLong(5, saldoPosterior);
                        sentencia.setString(
                                6,
                                "COMPRA-" + java.util.UUID.randomUUID()
                        );

                        sentencia.executeUpdate();
                    }
                }

                // Incorporar artículo al inventario.
                inventarioDAO.agregar(
                        conexion,
                        jugadorId,
                        articuloId,
                        1
                );

                // Confirmar compra completa.
                conexion.commit();

            } catch (Exception e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo completar la compra.",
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

    private void inicializarCatalogoBase() {

        List<Articulo> catalogo = List.of(

                // AVATARES
                new Articulo(
                        "Avatar Neon",
                        "Avatar con estilo futurista y detalles luminosos.",
                        "AVATAR",
                        150,
                        "COMUN",
                        "avatar_neon"
                ),

                new Articulo(
                        "Avatar Cyber",
                        "Avatar de estética tecnológica.",
                        "AVATAR",
                        250,
                        "RARO",
                        "avatar_cyber"
                ),

                new Articulo(
                        "Avatar Minimalista",
                        "Diseño sencillo y moderno para tu perfil.",
                        "AVATAR",
                        100,
                        "COMUN",
                        "avatar_minimalista"
                ),

                // MARCOS DE PERFIL
                new Articulo(
                        "Marco Violeta",
                        "Un marco violeta para destacar tu perfil.",
                        "MARCO",
                        120,
                        "COMUN",
                        "marco_violeta"
                ),

                new Articulo(
                        "Marco Dorado",
                        "Un elegante marco de color dorado.",
                        "MARCO",
                        300,
                        "RARO",
                        "marco_dorado"
                ),

                new Articulo(
                        "Marco Neon",
                        "Un marco con apariencia luminosa.",
                        "MARCO",
                        220,
                        "RARO",
                        "marco_neon"
                ),

                // FONDOS DE PERFIL
                new Articulo(
                        "Fondo Galaxia",
                        "Un fondo inspirado en el espacio.",
                        "FONDO",
                        180,
                        "COMUN",
                        "fondo_galaxia"
                ),

                new Articulo(
                        "Fondo Cyberpunk",
                        "Un fondo de ciudad futurista.",
                        "FONDO",
                        280,
                        "RARO",
                        "fondo_cyberpunk"
                ),

                new Articulo(
                        "Fondo Abstracto",
                        "Un fondo geométrico moderno.",
                        "FONDO",
                        150,
                        "COMUN",
                        "fondo_abstracto"
                ),

                // TABLEROS DE TRES EN RAYA
                new Articulo(
                        "Tablero Oscuro",
                        "Tema oscuro para tus partidas de tres en raya.",
                        "TABLERO_TRES_EN_RAYA",
                        150,
                        "COMUN",
                        "tablero_oscuro"
                ),

                new Articulo(
                        "Tablero Neon",
                        "Tablero con estética de luces neon.",
                        "TABLERO_TRES_EN_RAYA",
                        250,
                        "RARO",
                        "tablero_neon"
                ),

                // FICHAS DE TRES EN RAYA
                new Articulo(
                        "Fichas Clasicas",
                        "Estilo clásico para las fichas X y O.",
                        "FICHA_TRES_EN_RAYA",
                        100,
                        "COMUN",
                        "fichas_clasicas"
                ),

                new Articulo(
                        "Fichas Neon",
                        "Estilo luminoso para las fichas X y O.",
                        "FICHA_TRES_EN_RAYA",
                        200,
                        "RARO",
                        "fichas_neon"
                )
        );

        try (Connection conexion = ConexionBD.conectar()) {

            // No duplicar el catálogo si ya existen artículos.
            if (!articuloDAO.obtenerTodos(conexion).isEmpty()) {
                return;
            }

            for (Articulo articulo : catalogo) {
                articuloDAO.guardar(conexion, articulo);
            }

            System.out.println(
                    "Catálogo inicial de cosméticos creado correctamente."
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "No se pudo inicializar el catálogo de la tienda.",
                    e
            );
        }
    }
}
