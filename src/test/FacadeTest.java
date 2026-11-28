package test;


import com.motorjuegos.MotorJuego;
import com.motorjuegos.facade.MotorJuegoFacade;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.partida.ReglaCasual;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterAll;

import static org.junit.jupiter.api.Assertions.*;

public class FacadeTest {

    private static Path baseDatosTemporal;

    @BeforeAll
    static void prepararBaseDatosTemporal() throws Exception {
        baseDatosTemporal = Files.createTempFile(
                "motorjuegos-test-",
                ".db"
        );

        System.setProperty(
                "motorjuegos.db",
                baseDatosTemporal.toString()
        );

        // Inicializa las tablas en la base de datos temporal.
        new MotorJuego();
    }

    @BeforeEach
    void limpiarBaseDatos() throws Exception {
        try (
                Connection conexion = DriverManager.getConnection(
                        "jdbc:sqlite:" + baseDatosTemporal
                );
                Statement sentencia = conexion.createStatement()
        ) {
            sentencia.executeUpdate("DELETE FROM partida_jugadores");
            sentencia.executeUpdate("DELETE FROM comunidad_jugadores");
            sentencia.executeUpdate("DELETE FROM mensajes");
            sentencia.executeUpdate("DELETE FROM recompensas");
            sentencia.executeUpdate("DELETE FROM partidas");
            sentencia.executeUpdate("DELETE FROM comunidades");
            sentencia.executeUpdate("DELETE FROM cuentas");
            sentencia.executeUpdate("DELETE FROM billeteras");
            sentencia.executeUpdate("DELETE FROM jugadores");
        }
    }

    @AfterAll
    static void eliminarBaseDatosTemporal() throws Exception {
        System.clearProperty("motorjuegos.db");

        Files.deleteIfExists(baseDatosTemporal);
        Files.deleteIfExists(
                Path.of(baseDatosTemporal + "-journal")
        );
        Files.deleteIfExists(
                Path.of(baseDatosTemporal + "-wal")
        );
        Files.deleteIfExists(
                Path.of(baseDatosTemporal + "-shm")
        );
    }

    @Test
    void debeRegistrarJugadorMedianteLaFachada() {
        MotorJuego motor = new MotorJuego();
        MotorJuegoFacade facade = new MotorJuegoFacade(motor);

        Jugador jugador = new Jugador(
                1L,
                "PlayerFacade",
                "player@test.com"
        );

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream salidaOriginal = System.out;

        try {
            System.setOut(new PrintStream(
                    salida, true, StandardCharsets.UTF_8
            ));

            facade.registrarJugador(jugador);

        } finally {
            System.setOut(salidaOriginal);
        }

        assertEquals(1, motor.getJugadores().size());
        assertSame(jugador, motor.getJugadores().get(0));
        assertTrue(salida.toString(StandardCharsets.UTF_8)
                .contains("PlayerFacade"));
    }

    @Test
    void debeCrearYEjecutarPartidaMedianteLaFachada() {
        MotorJuego motor = new MotorJuego();
        MotorJuegoFacade facade = new MotorJuegoFacade(motor);

        Jugador jugador1 = new Jugador(
                1L, "PlayerUno", "uno@test.com"
        );

        Jugador jugador2 = new Jugador(
                2L, "PlayerDos", "dos@test.com"
        );

        facade.registrarJugador(jugador1);
        facade.registrarJugador(jugador2);

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream salidaOriginal = System.out;

        try {
            System.setOut(new PrintStream(
                    salida, true, StandardCharsets.UTF_8
            ));

            facade.iniciarPartida(
                    100L,
                    "PartidaFacade",
                    4,
                    new ReglaCasual()
            );

        } finally {
            System.setOut(salidaOriginal);
        }

        assertEquals(1, motor.getPartidas().size());
        assertEquals("PartidaFacade",
                motor.getPartidas().get(0).getNombre());

        String resultado = salida.toString(StandardCharsets.UTF_8);
        assertTrue(resultado.contains("PartidaFacade"));
    }
}

