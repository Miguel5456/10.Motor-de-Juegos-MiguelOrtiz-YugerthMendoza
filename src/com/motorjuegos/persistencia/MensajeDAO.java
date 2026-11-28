
package com.motorjuegos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MensajeDAO {

    public static class MensajeGuardado {

        private final long id;
        private final long remitenteId;
        private final long destinatarioId;
        private final String contenido;
        private final String fechaEnvio;
        private final boolean leido;

        public MensajeGuardado(
                long id,
                long remitenteId,
                long destinatarioId,
                String contenido,
                String fechaEnvio,
                boolean leido) {

            this.id = id;
            this.remitenteId = remitenteId;
            this.destinatarioId = destinatarioId;
            this.contenido = contenido;
            this.fechaEnvio = fechaEnvio;
            this.leido = leido;
        }

        public long getId() {
            return id;
        }

        public long getRemitenteId() {
            return remitenteId;
        }

        public long getDestinatarioId() {
            return destinatarioId;
        }

        public String getContenido() {
            return contenido;
        }

        public String getFechaEnvio() {
            return fechaEnvio;
        }

        public boolean isLeido() {
            return leido;
        }
    }

    public void guardar(
            long remitenteId,
            long destinatarioId,
            String contenido) throws SQLException {

        String sql = """
            INSERT INTO mensajes (
                remitente_id,
                destinatario_id,
                contenido
            ) VALUES (?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, remitenteId);
            sentencia.setLong(2, destinatarioId);
            sentencia.setString(3, contenido);

            sentencia.executeUpdate();
        }
    }

    public List<MensajeGuardado> obtenerConversacion(
            long jugador1,
            long jugador2) throws SQLException {

        List<MensajeGuardado> mensajes = new ArrayList<>();

        String sql = """
            SELECT *
            FROM mensajes
            WHERE (remitente_id = ? AND destinatario_id = ?)
               OR (remitente_id = ? AND destinatario_id = ?)
            ORDER BY fecha_envio ASC, id ASC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugador1);
            sentencia.setLong(2, jugador2);
            sentencia.setLong(3, jugador2);
            sentencia.setLong(4, jugador1);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    mensajes.add(new MensajeGuardado(
                            resultado.getLong("id"),
                            resultado.getLong("remitente_id"),
                            resultado.getLong("destinatario_id"),
                            resultado.getString("contenido"),
                            resultado.getString("fecha_envio"),
                            resultado.getInt("leido") == 1
                    ));
                }
            }
        }

        return mensajes;
    }

    public void marcarComoLeidos(
            long remitenteId,
            long destinatarioId) throws SQLException {

        String sql = """
            UPDATE mensajes
            SET leido = 1
            WHERE remitente_id = ?
              AND destinatario_id = ?
              AND leido = 0
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, remitenteId);
            sentencia.setLong(2, destinatarioId);

            sentencia.executeUpdate();
        }
    }

    public int contarNoLeidos(long jugadorId) throws SQLException {

        String sql = """
        SELECT COUNT(*)
        FROM mensajes
        WHERE destinatario_id = ?
          AND leido = 0
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }

                return 0;
            }
        }
    }
}
