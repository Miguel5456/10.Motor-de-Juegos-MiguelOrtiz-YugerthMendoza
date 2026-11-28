
package com.motorjuegos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MensajeComunidadDAO {

    public static class MensajeGrupal {

        private final long id;
        private final long comunidadId;
        private final long remitenteId;
        private final String contenido;
        private final String fechaEnvio;

        public MensajeGrupal(
                long id,
                long comunidadId,
                long remitenteId,
                String contenido,
                String fechaEnvio) {

            this.id = id;
            this.comunidadId = comunidadId;
            this.remitenteId = remitenteId;
            this.contenido = contenido;
            this.fechaEnvio = fechaEnvio;
        }

        public long getId() {
            return id;
        }

        public long getComunidadId() {
            return comunidadId;
        }

        public long getRemitenteId() {
            return remitenteId;
        }

        public String getContenido() {
            return contenido;
        }

        public String getFechaEnvio() {
            return fechaEnvio;
        }
    }

    // =================================
    // GUARDAR MENSAJE
    // =================================

    public void guardar(
            long comunidadId,
            long remitenteId,
            String contenido) throws SQLException {

        String sql = """
            INSERT INTO mensajes_comunidad (
                comunidad_id,
                remitente_id,
                contenido
            ) VALUES (?, ?, ?);
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, comunidadId);
            sentencia.setLong(2, remitenteId);
            sentencia.setString(3, contenido);

            sentencia.executeUpdate();
        }
    }

    // =================================
    // OBTENER MENSAJES DE UNA COMUNIDAD
    // =================================

    public List<MensajeGrupal> obtenerPorComunidad(
            long comunidadId) throws SQLException {

        List<MensajeGrupal> mensajes = new ArrayList<>();

        String sql = """
            SELECT id, comunidad_id, remitente_id,
                   contenido, fecha_envio
            FROM mensajes_comunidad
            WHERE comunidad_id = ?
            ORDER BY fecha_envio ASC, id ASC;
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, comunidadId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    mensajes.add(new MensajeGrupal(
                            resultado.getLong("id"),
                            resultado.getLong("comunidad_id"),
                            resultado.getLong("remitente_id"),
                            resultado.getString("contenido"),
                            resultado.getString("fecha_envio")
                    ));
                }
            }
        }

        return mensajes;
    }
}

