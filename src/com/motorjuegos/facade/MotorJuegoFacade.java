
package com.motorjuegos.facade;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.partida.Partida;
import com.motorjuegos.partida.ReglaJuego;
import com.motorjuegos.fabrica.FabricaJuego;
import com.motorjuegos.economia.ProcesadorPago;
import com.motorjuegos.chat.Mensaje;
import com.motorjuegos.comunidad.GrupoComunidad;

public class MotorJuegoFacade {

    private final MotorJuego motor;

    public MotorJuegoFacade(MotorJuego motor) {
        this.motor = motor;
    }

    // Registrar un jugador en el motor
    public void registrarJugador(Jugador jugador) {
        motor.registrarJugador(jugador);
    }

    // Crear y ejecutar una partida
    public void iniciarPartida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        Partida partida = motor.crearPartida(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego
        );

        for (Jugador jugador : motor.getJugadores()) {
            partida.agregarJugador(jugador);
        }

        motor.ejecutarPartida(partida);
    }

    // Crear y ejecutar una partida mediante Abstract Factory
    public void iniciarPartida(
            Long id,
            String nombre,
            int capacidadMaxima,
            FabricaJuego fabrica) {

        Partida partida = motor.crearPartida(
                id,
                nombre,
                capacidadMaxima,
                fabrica
        );

        for (Jugador jugador : motor.getJugadores()) {
            partida.agregarJugador(jugador);
        }

        motor.ejecutarPartida(partida, fabrica);
    }

    // Consultar el ranking
    public void mostrarRanking() {
        motor.actualizarRanking();
        motor.mostrarRanking();
    }

    // Procesar una compra de monedas
    public void comprarMonedas(
            Jugador jugador,
            int monedas,
            double monto,
            ProcesadorPago procesadorPago) {

        motor.realizarCompra(
                jugador,
                monedas,
                monto,
                procesadorPago
        );
    }

    // Enviar una notificación
    public void notificar(
            Mensaje mensaje,
            String contenido) {

        motor.enviarMensaje(mensaje, contenido);
    }

    // Mostrar una comunidad
    public void mostrarComunidad(
            GrupoComunidad comunidad) {

        motor.mostrarComunidad(comunidad);
    }

    // Consultar el jugador que inició sesión.
    public Jugador obtenerJugadorAutenticado() {
        return motor.getJugadorAutenticado();
    }

    // Crear una sala mediante el flujo actual.
    public Partida crearSalaJugador(
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        return motor.crearSalaJugador(
                nombre,
                capacidadMaxima,
                reglaJuego
        );
    }

    // Unirse a una sala.
    public void unirseASala(Long partidaId) {
        motor.unirseASala(partidaId);
    }

    // Iniciar una sala.
    public void iniciarSalaJugador(Long partidaId) {
        motor.iniciarSalaJugador(partidaId);
    }

    // Finalizar una sala con el ganador seleccionado.
    public void finalizarSalaJugador(
            Long partidaId,
            Jugador ganador) {

        motor.finalizarSalaJugador(partidaId, ganador);
    }

    // Consultar las recompensas del jugador autenticado.
    public java.util.List<com.motorjuegos.persistencia.RecompensaDAO.RecompensaGuardada>
    obtenerRecompensasDelJugador() throws java.sql.SQLException {

        return motor.obtenerRecompensasDelJugador();
    }


    // =========================================
    // ECONOMIA: SERVICIOS
    // =========================================

    private final com.motorjuegos.economia.ServicioEconomia
            servicioEconomia = new com.motorjuegos.economia.ServicioEconomia();

    private final com.motorjuegos.economia.ServicioInventario
            servicioInventario = new com.motorjuegos.economia.ServicioInventario();

    private final com.motorjuegos.economia.ServicioTienda
            servicioTienda = new com.motorjuegos.economia.ServicioTienda();

    private final com.motorjuegos.economia.ServicioTransferencias
            servicioTransferencias = new com.motorjuegos.economia.ServicioTransferencias();

    private final com.motorjuegos.economia.ServicioRegalos
            servicioRegalos = new com.motorjuegos.economia.ServicioRegalos();

    private final com.motorjuegos.economia.ServicioMercado
            servicioMercado = new com.motorjuegos.economia.ServicioMercado();

    private final com.motorjuegos.economia.ServicioHistorialEconomico
            servicioHistorialEconomico =
            new com.motorjuegos.economia.ServicioHistorialEconomico();


    // =========================================
    // BILLETERA
    // =========================================


    public long consultarSaldoEconomico(long jugadorId) {

        try {
            return servicioEconomia.consultarSaldo(jugadorId);

        } catch (java.sql.SQLException e) {

            throw new IllegalStateException(
                    "No se pudo consultar el saldo del jugador.",
                    e
            );
        }
    }



    // =========================================
    // INVENTARIO
    // =========================================

    public java.util.List<com.motorjuegos.persistencia.InventarioDAO.EntradaInventario>
    consultarInventario(long jugadorId) {

        return servicioInventario.consultarInventario(jugadorId);
    }

    public int consultarCantidadArticulo(
            long jugadorId,
            long articuloId) {

        return servicioInventario.consultarCantidad(
                jugadorId,
                articuloId
        );
    }


    // =========================================
    // TIENDA
    // =========================================

    public java.util.List<com.motorjuegos.economia.Articulo>
    consultarCatalogoTienda() {

        return servicioTienda.consultarCatalogo();
    }

    public com.motorjuegos.economia.Articulo consultarArticuloTienda(
            long articuloId) {

        return servicioTienda.consultarArticulo(articuloId);
    }

    public void comprarArticuloTienda(
            long jugadorId,
            long articuloId) {

        servicioTienda.comprarArticulo(jugadorId, articuloId);
    }


    // =========================================
    // TRANSFERENCIAS
    // =========================================

    public void transferirMonedas(
            long emisorId,
            long receptorId,
            long cantidad) {

        servicioTransferencias.transferir(
                emisorId,
                receptorId,
                cantidad
        );
    }


    // =========================================
    // REGALOS
    // =========================================

    public void enviarRegalo(
            long emisorId,
            long receptorId,
            long articuloId,
            int cantidad) {

        servicioRegalos.enviarRegalo(
                emisorId,
                receptorId,
                articuloId,
                cantidad
        );
    }


    // =========================================
    // MERCADO
    // =========================================

    public long publicarArticuloMercado(
            long vendedorId,
            long articuloId,
            int cantidad,
            long precioUnitario) {

        return servicioMercado.publicarArticulo(
                vendedorId,
                articuloId,
                cantidad,
                precioUnitario
        );
    }

    public java.util.List<com.motorjuegos.economia.ServicioMercado.PublicacionMercado>
    consultarMercado() {

        return servicioMercado.consultarPublicaciones();
    }

    public void comprarArticuloMercado(
            long compradorId,
            long publicacionId) {

        servicioMercado.comprarPublicacion(
                compradorId,
                publicacionId
        );
    }

    public void cancelarPublicacionMercado(
            long vendedorId,
            long publicacionId) {

        servicioMercado.cancelarPublicacion(
                vendedorId,
                publicacionId
        );
    }


    // =========================================
    // HISTORIAL ECONOMICO
    // =========================================

    public java.util.List<com.motorjuegos.economia.ServicioHistorialEconomico.MovimientoHistorial>
    consultarHistorialEconomico(long jugadorId) {

        return servicioHistorialEconomico.consultarHistorial(jugadorId);
    }

    public java.util.List<com.motorjuegos.economia.ServicioHistorialEconomico.MovimientoHistorial>
    consultarHistorialEconomicoPorTipo(
            long jugadorId,
            String tipo) {

        return servicioHistorialEconomico.consultarPorTipo(
                jugadorId,
                tipo
        );
    }

    public java.util.List<com.motorjuegos.economia.ServicioHistorialEconomico.MovimientoHistorial>
    consultarPaginaHistorialEconomico(
            long jugadorId,
            int pagina,
            int cantidadPorPagina) {

        return servicioHistorialEconomico.consultarPagina(
                jugadorId,
                pagina,
                cantidadPorPagina
        );
    }

    public com.motorjuegos.economia.ServicioHistorialEconomico.ResumenEconomico
    consultarResumenEconomico(long jugadorId) {

        return servicioHistorialEconomico.consultarResumen(jugadorId);
    }

    public long contarMovimientosEconomicos(long jugadorId) {

        return servicioHistorialEconomico.contarMovimientos(jugadorId);
    }


}
