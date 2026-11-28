
package test;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.economia.MovimientoEconomico;
import com.motorjuegos.economia.ServicioEconomia;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.persistencia.MovimientoEconomicoDAO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterAll;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ServicioEconomiaTest {

    private static Path baseDatosTemporal;

    @BeforeAll
    static void prepararBaseDatosTemporal() throws Exception {
        baseDatosTemporal = Files.createTempFile(
                "motorjuegos-economia-test-",
                ".db"
        );

        System.setProperty(
                "motorjuegos.db",
                baseDatosTemporal.toString()
        );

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
            sentencia.executeUpdate("DELETE FROM movimientos_economicos");
            sentencia.executeUpdate("DELETE FROM billeteras");
            sentencia.executeUpdate("DELETE FROM partida_jugadores");
            sentencia.executeUpdate("DELETE FROM comunidad_jugadores");
            sentencia.executeUpdate("DELETE FROM mensajes");
            sentencia.executeUpdate("DELETE FROM recompensas");
            sentencia.executeUpdate("DELETE FROM partidas");
            sentencia.executeUpdate("DELETE FROM comunidades");
            sentencia.executeUpdate("DELETE FROM cuentas");
            sentencia.executeUpdate("DELETE FROM jugadores");
        }
    }

    @AfterAll
    static void eliminarBaseDatosTemporal() throws Exception {
        System.clearProperty("motorjuegos.db");

        Files.deleteIfExists(baseDatosTemporal);
        Files.deleteIfExists(Path.of(baseDatosTemporal + "-journal"));
        Files.deleteIfExists(Path.of(baseDatosTemporal + "-wal"));
        Files.deleteIfExists(Path.of(baseDatosTemporal + "-shm"));
    }

    private void registrarJugadorPrueba() {
        MotorJuego motor = new MotorJuego();

        Jugador jugador = new Jugador(
                1L,
                "PlayerEconomia",
                "economia@test.com"
        );

        motor.registrarJugador(jugador);
    }

    @Test
    void debeIniciarBilleteraConSaldoCero() throws Exception {
        registrarJugadorPrueba();

        ServicioEconomia servicio = new ServicioEconomia();

        assertEquals(0, servicio.consultarSaldo(1L));
    }

    @Test
    void debeAcreditarMonedasYRegistrarMovimiento() throws Exception {
        registrarJugadorPrueba();

        ServicioEconomia servicio = new ServicioEconomia();

        servicio.acreditar(
                1L,
                100,
                "Recompensa de prueba",
                "TEST-001"
        );

        assertEquals(100, servicio.consultarSaldo(1L));

        List<MovimientoEconomico> movimientos =
                new MovimientoEconomicoDAO().obtenerPorJugador(1L);

        assertEquals(1, movimientos.size());
        assertEquals("CREDITO", movimientos.get(0).getTipo());
        assertEquals(100, movimientos.get(0).getCantidad());
        assertEquals(0, movimientos.get(0).getSaldoAnterior());
        assertEquals(100, movimientos.get(0).getSaldoPosterior());
    }

    @Test
    void debeDebitarMonedasYRegistrarMovimiento() throws Exception {
        registrarJugadorPrueba();

        ServicioEconomia servicio = new ServicioEconomia();

        servicio.acreditar(1L, 100, "Carga inicial", "TEST-002");
        servicio.debitar(1L, 40, "Compra de prueba", "TEST-003");

        assertEquals(60, servicio.consultarSaldo(1L));

        List<MovimientoEconomico> movimientos =
                new MovimientoEconomicoDAO().obtenerPorJugador(1L);

        assertEquals(2, movimientos.size());
        assertEquals("DEBITO", movimientos.get(0).getTipo());
        assertEquals(40, movimientos.get(0).getCantidad());
        assertEquals(100, movimientos.get(0).getSaldoAnterior());
        assertEquals(60, movimientos.get(0).getSaldoPosterior());
    }

    @Test
    void noDebePermitirDebitarMasMonedasDeLasDisponibles() throws Exception {
        registrarJugadorPrueba();

        ServicioEconomia servicio = new ServicioEconomia();

        servicio.acreditar(1L, 50, "Carga inicial", "TEST-004");

        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.debitar(
                        1L,
                        80,
                        "Compra imposible",
                        "TEST-005"
                )
        );

        assertEquals(50, servicio.consultarSaldo(1L));
    }

    @Test
    void noDebePermitirAcreditarUnaCantidadNegativa() throws Exception {
        registrarJugadorPrueba();

        ServicioEconomia servicio = new ServicioEconomia();

        assertThrows(
                IllegalArgumentException.class,
                () -> servicio.acreditar(
                        1L,
                        -100,
                        "Acreditacion invalida",
                        "TEST-006"
                )
        );

        assertEquals(0, servicio.consultarSaldo(1L));
    }
}

