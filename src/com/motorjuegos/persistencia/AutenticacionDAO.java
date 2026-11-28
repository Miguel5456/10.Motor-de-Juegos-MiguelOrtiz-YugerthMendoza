
package com.motorjuegos.persistencia;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import com.motorjuegos.jugador.Jugador;

public class AutenticacionDAO {

    private static final int ITERACIONES = 210_000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    private static final String ALGORITMO =
            "PBKDF2WithHmacSHA256";

    private final SecureRandom generadorAleatorio =
            new SecureRandom();

    public void registrarCuenta(
            long jugadorId,
            char[] contrasena
    ) throws SQLException, GeneralSecurityException {

        byte[] salt = new byte[LONGITUD_SALT];
        generadorAleatorio.nextBytes(salt);

        byte[] hash = generarHash(
                contrasena,
                salt,
                ITERACIONES
        );

        String sql = """
                INSERT INTO cuentas (
                    jugador_id,
                    password_hash,
                    salt,
                    iteraciones
                )
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);
            sentencia.setBytes(2, hash);
            sentencia.setBytes(3, salt);
            sentencia.setInt(4, ITERACIONES);

            sentencia.executeUpdate();

        } finally {
            Arrays.fill(hash, (byte) 0);
            Arrays.fill(salt, (byte) 0);
        }
    }

    public boolean verificarCredenciales(
            String correo,
            char[] contrasena
    ) throws SQLException, GeneralSecurityException {

        String sql = """
                SELECT c.password_hash,
                       c.salt,
                       c.iteraciones
                FROM cuentas c
                INNER JOIN jugadores j
                    ON j.id = c.jugador_id
                WHERE LOWER(j.correo) = LOWER(?);
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim());

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                if (!resultado.next()) {
                    return false;
                }

                byte[] hashGuardado =
                        resultado.getBytes("password_hash");

                byte[] salt =
                        resultado.getBytes("salt");

                int iteraciones =
                        resultado.getInt("iteraciones");

                byte[] hashIngresado = generarHash(
                        contrasena,
                        salt,
                        iteraciones
                );

                try {
                    return java.security.MessageDigest.isEqual(
                            hashGuardado,
                            hashIngresado
                    );
                } finally {
                    Arrays.fill(hashGuardado, (byte) 0);
                    Arrays.fill(hashIngresado, (byte) 0);
                    Arrays.fill(salt, (byte) 0);
                }
            }
        }
    }

    public boolean existeCuenta(String correo)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM jugadores j
                INNER JOIN cuentas c
                    ON c.jugador_id = j.id
                WHERE LOWER(j.correo) = LOWER(?)
                LIMIT 1;
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim());

            try (ResultSet resultado =
                         sentencia.executeQuery()) {

                return resultado.next();
            }
        }
    }

    private byte[] generarHash(
            char[] contrasena,
            byte[] salt,
            int iteraciones
    ) throws GeneralSecurityException {

        PBEKeySpec especificacion = new PBEKeySpec(
                contrasena,
                salt,
                iteraciones,
                LONGITUD_HASH
        );

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(especificacion)
                    .getEncoded();

        } finally {
            especificacion.clearPassword();
        }
    }


    public void registrarCuenta(
            Connection conexion,
            Jugador jugador,
            char[] contrasena
    ) throws SQLException, GeneralSecurityException {

        byte[] salt = new byte[LONGITUD_SALT];
        generadorAleatorio.nextBytes(salt);

        byte[] hash = generarHash(
                contrasena,
                salt,
                ITERACIONES
        );

        String sql = """
            INSERT INTO cuentas (
                jugador_id,
                password_hash,
                salt,
                iteraciones
            )
            VALUES (?, ?, ?, ?);
            """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugador.getId());
            sentencia.setBytes(2, hash);
            sentencia.setBytes(3, salt);
            sentencia.setInt(4, ITERACIONES);

            sentencia.executeUpdate();

        } finally {
            Arrays.fill(hash, (byte) 0);
            Arrays.fill(salt, (byte) 0);
        }
    }
}

