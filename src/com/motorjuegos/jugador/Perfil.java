
package com.motorjuegos.jugador;

public class Perfil {

    private String nombre;
    private String avatar;
    private String descripcion;
    private String marco;
    private String fondo;

    public Perfil() {
        this.nombre = "Sin configurar";
        this.avatar = "default.png";
        this.descripcion = "";
        this.marco = "marco_default";
        this.fondo = "fondo_default";
    }

    public void actualizar(
            String nombre,
            String avatar,
            String descripcion
    ) {
        this.nombre = nombre;
        this.avatar = avatar;
        this.descripcion = descripcion;
    }

    public void actualizarCosmeticos(
            String avatar,
            String marco,
            String fondo
    ) {
        this.avatar = avatar;
        this.marco = marco;
        this.fondo = fondo;
    }

    public void mostrar() {
        System.out.println("Nombre: " + nombre);
        System.out.println("Avatar: " + avatar);
        System.out.println("Descripción: " + descripcion);
        System.out.println("Marco: " + marco);
        System.out.println("Fondo: " + fondo);
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getMarco() {
        return marco;
    }

    public String getFondo() {
        return fondo;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setMarco(String marco) {
        this.marco = marco;
    }

    public void setFondo(String fondo) {
        this.fondo = fondo;
    }
}
