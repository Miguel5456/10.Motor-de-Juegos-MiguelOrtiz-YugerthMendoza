
package com.motorjuegos.persistencia;

import com.motorjuegos.economia.Articulo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class ArticuloDAO {

    // =========================================
    // REGISTRAR ARTICULO
    // =========================================

    public long guardar(
            Connection conexion,
            Articulo articulo) throws SQLException {

        validarArticulo(articulo);

        String sql = """
                INSERT INTO articulos (
                    nombre,
                    descripcion,
                    categoria,
                    precio,
                    rareza,
                    imagen,
                    disponible
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             sql,
                             PreparedStatement.RETURN_GENERATED_KEYS
                     )) {

            sentencia.setString(1, articulo.getNombre());
            sentencia.setString(2, articulo.getDescripcion());
            sentencia.setString(3, articulo.getCategoria());
            sentencia.setInt(4, articulo.getPrecio());
            sentencia.setString(5, articulo.getRareza());
            sentencia.setString(6, articulo.getImagen());
            sentencia.setInt(7, articulo.isDisponible() ? 1 : 0);

            sentencia.executeUpdate();

            try (ResultSet resultado =
                         sentencia.getGeneratedKeys()) {

                if (resultado.next()) {
                    long id = resultado.getLong(1);
                    articulo.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException(
                "No se pudo obtener el identificador del artículo."
        );
    }

    // =========================================
    // ACTUALIZAR ARTICULO
    // =========================================

    public boolean actualizar(
            Connection conexion,
            Articulo articulo) throws SQLException {

        if (articulo == null || articulo.getId() == null) {
            throw new IllegalArgumentException(
                    "El artículo debe tener un identificador."
            );
        }

        validarArticulo(articulo);

        String sql = """
                UPDATE articulos
                SET nombre = ?,
                    descripcion = ?,
                    categoria = ?,
                    precio = ?,
                    rareza = ?,
                    imagen = ?,
                    disponible = ?
                WHERE id = ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, articulo.getNombre());
            sentencia.setString(2, articulo.getDescripcion());
            sentencia.setString(3, articulo.getCategoria());
            sentencia.setInt(4, articulo.getPrecio());
            sentencia.setString(5, articulo.getRareza());
            sentencia.setString(6, articulo.getImagen());
            sentencia.setInt(7, articulo.isDisponible() ? 1 : 0);
            sentencia.setLong(8, articulo.getId());

            return sentencia.executeUpdate() > 0;
        }
    }

    // =========================================
    // BUSCAR ARTICULO POR ID
    // =========================================

    public Articulo obtenerPorId(
            Connection conexion,
            long id) throws SQLException {

        String sql = """
                SELECT *
                FROM articulos
                WHERE id = ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return mapearArticulo(resultado);
                }
            }
        }

        return null;
    }

    // =========================================
    // LISTAR TODO EL CATALOGO
    // =========================================

    public List<Articulo> obtenerTodos(
            Connection conexion) throws SQLException {

        List<Articulo> articulos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM articulos
                ORDER BY nombre ASC
                """;

        try (
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {

            while (resultado.next()) {
                articulos.add(mapearArticulo(resultado));
            }
        }

        return articulos;
    }

    // =========================================
    // LISTAR ARTICULOS DISPONIBLES
    // =========================================

    public List<Articulo> obtenerDisponibles(
            Connection conexion) throws SQLException {

        List<Articulo> articulos = new ArrayList<>();

        String sql = """
                SELECT *
                FROM articulos
                WHERE disponible = 1
                ORDER BY categoria ASC, nombre ASC
                """;

        try (
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {

            while (resultado.next()) {
                articulos.add(mapearArticulo(resultado));
            }
        }

        return articulos;
    }

    // =========================================
    // CAMBIAR DISPONIBILIDAD
    // =========================================

    public boolean cambiarDisponibilidad(
            Connection conexion,
            long articuloId,
            boolean disponible) throws SQLException {

        String sql = """
                UPDATE articulos
                SET disponible = ?
                WHERE id = ?
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, disponible ? 1 : 0);
            sentencia.setLong(2, articuloId);

            return sentencia.executeUpdate() > 0;
        }
    }

    // =========================================
    // MAPEAR RESULTADO
    // =========================================

    private Articulo mapearArticulo(
            ResultSet resultado) throws SQLException {

        return new Articulo(
                resultado.getLong("id"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getString("categoria"),
                resultado.getInt("precio"),
                resultado.getString("rareza"),
                resultado.getString("imagen"),
                resultado.getInt("disponible") == 1
        );
    }

    // =========================================
    // VALIDACIONES
    // =========================================

    private void validarArticulo(Articulo articulo) {

        if (articulo == null) {
            throw new IllegalArgumentException(
                    "El artículo no puede ser nulo."
            );
        }

        if (articulo.getNombre() == null
                || articulo.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del artículo es obligatorio."
            );
        }

        if (articulo.getPrecio() < 0) {
            throw new IllegalArgumentException(
                    "El precio no puede ser negativo."
            );
        }
    }
}

