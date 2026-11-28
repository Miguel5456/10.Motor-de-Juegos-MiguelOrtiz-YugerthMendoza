
package com.motorjuegos.economia;

public class Articulo {

    private Long id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private int precio;
    private String rareza;
    private String imagen;
    private boolean disponible;

    public Articulo(
            Long id,
            String nombre,
            String descripcion,
            String categoria,
            int precio,
            String rareza,
            String imagen,
            boolean disponible) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del artículo es obligatorio."
            );
        }

        if (precio < 0) {
            throw new IllegalArgumentException(
                    "El precio no puede ser negativo."
            );
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.precio = precio;
        this.rareza = rareza;
        this.imagen = imagen;
        this.disponible = disponible;
    }

    public Articulo(
            String nombre,
            String descripcion,
            String categoria,
            int precio,
            String rareza,
            String imagen) {

        this(
                null,
                nombre,
                descripcion,
                categoria,
                precio,
                rareza,
                imagen,
                true
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getPrecio() {
        return precio;
    }

    public String getRareza() {
        return rareza;
    }

    public String getImagen() {
        return imagen;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}

