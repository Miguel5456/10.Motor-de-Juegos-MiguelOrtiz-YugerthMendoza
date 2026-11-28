package com.motorjuegos;

import com.motorjuegos.observer.EventoPartida;
import com.motorjuegos.observer.ObservadorPartida;
import com.motorjuegos.observer.GestorObservadoresPartida;

import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.partida.Partida;
import com.motorjuegos.partida.ReglaJuego;
import com.motorjuegos.ranking.Ranking;
import com.motorjuegos.fabrica.FabricaJuego;
import com.motorjuegos.recompensa.CreadorRecompensa;
import com.motorjuegos.recompensa.CreadorRecompensaMonedas;
import com.motorjuegos.recompensa.Recompensa;
import com.motorjuegos.recompensa.CreadorRecompensaExperiencia;
import com.motorjuegos.persistencia.ComunidadDAO;
import com.motorjuegos.comunidad.Comunidad;
import com.motorjuegos.partida.PartidaBuilder;
import com.motorjuegos.economia.ProcesadorPago;
import com.motorjuegos.chat.Mensaje;
import com.motorjuegos.comunidad.GrupoComunidad;
import com.motorjuegos.partida.EstadoPartida;
import com.motorjuegos.jugador.Estadisticas;
import java.util.LinkedHashMap;
import java.util.Map;
import com.motorjuegos.partida.Resultado;
import com.motorjuegos.chat.Mensaje;
import com.motorjuegos.chat.MensajeChat;
import com.motorjuegos.chat.CanalChat;
import com.motorjuegos.persistencia.MensajeDAO;


import com.motorjuegos.persistencia.AutenticacionDAO;
import java.security.GeneralSecurityException;
import java.sql.Connection;

import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.JugadorDAO;
import com.motorjuegos.persistencia.PartidaDAO;
import com.motorjuegos.persistencia.RecompensaDAO;
import com.motorjuegos.persistencia.MensajeDAO;
import com.motorjuegos.persistencia.BilleteraDAO;
import com.motorjuegos.economia.ServicioEconomia;

import java.sql.SQLException;


import java.util.ArrayList;
import java.util.List;
import com.motorjuegos.persistencia.MensajeComunidadDAO;

public class MotorJuego {

    private List<Jugador> jugadores;
    private List<Partida> partidas;
    private List<Comunidad> comunidades;
    private Ranking ranking;
    private GestorObservadoresPartida gestorObservadores;

    private JugadorDAO jugadorDAO;
    private PartidaDAO partidaDAO;
    private ComunidadDAO comunidadDAO;
    private RecompensaDAO recompensaDAO;
    private AutenticacionDAO autenticacionDAO;
    private Jugador jugadorAutenticado;
    private MensajeDAO mensajeDAO;
    private BilleteraDAO billeteraDAO;
    private ServicioEconomia servicioEconomia;
    private MensajeComunidadDAO mensajeComunidadDAO;

    public MotorJuego() {

        this.jugadores = new ArrayList<>();
        this.partidas = new ArrayList<>();
        this.comunidades = new ArrayList<>();
        this.ranking = Ranking.getInstancia();
        this.gestorObservadores = new GestorObservadoresPartida();

        this.jugadorDAO = new JugadorDAO();
        this.partidaDAO = new PartidaDAO();
        this.comunidadDAO = new ComunidadDAO();
        this.recompensaDAO = new RecompensaDAO();
        this.autenticacionDAO = new AutenticacionDAO();
        this.mensajeDAO = new MensajeDAO();
        this.mensajeComunidadDAO = new MensajeComunidadDAO();
        this.billeteraDAO = new BilleteraDAO();
        this.servicioEconomia = new ServicioEconomia();

// Inicializar la base de datos
        ConexionBD.inicializarBD();

// Crear billeteras para jugadores antiguos que aÃºn no tengan
        try {
            billeteraDAO.inicializarBilleterasExistentes();

            System.out.println(
                    "Billeteras inicializadas correctamente."
            );

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al inicializar las billeteras.",
                    e
            );
        }

// Recuperar los jugadores guardados
        cargarJugadores();

        // Recuperar las partidas guardadas
        cargarPartidas();

        cargarComunidades();
    }


    // ========================================
    // OBSERVER - GESTION DE EVENTOS DE PARTIDA
    // ========================================

    public void agregarObservadorPartida(ObservadorPartida observador) {
        gestorObservadores.agregarObservador(observador);
    }

    public void eliminarObservadorPartida(ObservadorPartida observador) {
        gestorObservadores.eliminarObservador(observador);
    }

    private void notificarEventoPartida(
            EventoPartida.Tipo tipo,
            Partida partida,
            String mensaje) {

        gestorObservadores.notificar(
                new EventoPartida(tipo, partida, mensaje)
        );
    }

    private void cargarJugadores() {

        try {

            jugadores.addAll(jugadorDAO.obtenerTodos());

            actualizarRanking();

            System.out.println(
                    "Jugadores recuperados desde SQLite: "
                            + jugadores.size()
            );

        } catch (SQLException e) {

            System.err.println(
                    "Error al recuperar los jugadores desde SQLite:"
            );

            e.printStackTrace();
        }

    }

    private void cargarPartidas() {

        try {

            partidas.addAll(partidaDAO.obtenerTodas());

            System.out.println(
                    "Partidas recuperadas desde SQLite: "
                            + partidas.size()
            );

        } catch (SQLException e) {

            System.err.println(
                    "Error al recuperar las partidas desde SQLite:"
            );

            e.printStackTrace();
        }
    }

    public void guardarPartida(Partida partida) {

        try {

            partidaDAO.guardar(partida);

            System.out.println(
                    "Partida guardada en SQLite: "
                            + partida.getNombre()
            );

        } catch (SQLException e) {

            System.err.println(
                    "No se pudo guardar la partida en SQLite:"
            );

            e.printStackTrace();
        }
    }


    public boolean eliminarPartida(Long partidaId) {

        try {

            // Eliminar primero de SQLite
            partidaDAO.eliminar(partidaId);

            // Eliminar de la lista en memoria
            partidas.removeIf(
                    partida -> partida.getId().equals(partidaId)
            );

            System.out.println(
                    "Partida eliminada correctamente. ID: " + partidaId
            );

            return true;

        } catch (SQLException e) {

            System.err.println(
                    "No se pudo eliminar la partida:"
            );

            e.printStackTrace();

            return false;
        }
    }


    public Jugador registrarCuenta(
            String nombreUsuario,
            String correo,
            char[] contrasena
    ) throws SQLException, GeneralSecurityException {

        if (nombreUsuario == null || nombreUsuario.isBlank()
                || correo == null || correo.isBlank()
                || contrasena == null || contrasena.length < 8) {

            throw new IllegalArgumentException(
                    "Completa los datos y utiliza una contraseÃ±a de al menos 8 caracteres."
            );
        }

        nombreUsuario = nombreUsuario.trim();
        correo = correo.trim();

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                if (jugadorDAO.existeCorreo(conexion, correo)) {
                    throw new IllegalArgumentException(
                            "Este correo electrÃ³nico ya estÃ¡ registrado."
                    );
                }

                long siguienteId = jugadores.stream()
                        .mapToLong(jugador -> jugador.getId())
                        .max()
                        .orElse(0) + 1;

                Jugador nuevoJugador = new Jugador(
                        siguienteId,
                        nombreUsuario,
                        correo
                );

                // Guardar jugador
                jugadorDAO.guardar(conexion, nuevoJugador);

// Guardar credenciales
                autenticacionDAO.registrarCuenta(
                        conexion,
                        nuevoJugador,
                        contrasena
                );

// Crear billetera con saldo inicial de 0 monedas
                billeteraDAO.crear(
                        conexion,
                        nuevoJugador.getId()
                );

// Confirmar todas las operaciones
                conexion.commit();

                // Actualizar memoria despuÃ©s de confirmar SQLite
                jugadores.add(nuevoJugador);
                actualizarRanking();

                System.out.println(
                        "Cuenta creada correctamente: "
                                + nuevoJugador.getNombreUsuario()
                );

                return nuevoJugador;

            } catch (SQLException | GeneralSecurityException
                     | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }


    public Jugador iniciarSesion(String correo, char[] contrasena)
            throws SQLException, GeneralSecurityException {

        if (correo == null || correo.isBlank()
                || contrasena == null || contrasena.length == 0) {
            throw new IllegalArgumentException(
                    "Debes introducir el correo y la contraseÃ±a."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            boolean credencialesValidas =
                    autenticacionDAO.verificarCredenciales(
                            correo.trim(),
                            contrasena
                    );

            if (!credencialesValidas) {
                jugadorAutenticado = null;
                return null;
            }

            Jugador jugador = jugadorDAO.obtenerPorCorreo(
                    conexion,
                    correo.trim()
            );

            if (jugador == null) {
                jugadorAutenticado = null;
                return null;
            }

            jugadorAutenticado = jugador;

            System.out.println(
                    "Inicio de sesiÃ³n correcto: "
                            + jugador.getNombreUsuario()
            );

            return jugador;

        }
    }
    public Jugador getJugadorAutenticado() {
        return jugadorAutenticado;
    }

    public void cerrarSesion() {
        jugadorAutenticado = null;
        System.out.println("SesiÃ³n cerrada correctamente.");
    }


    public void registrarJugador(Jugador jugador) {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                // Guardar el jugador
                jugadorDAO.guardar(conexion, jugador);

                // Crear su billetera con saldo inicial de 0
                billeteraDAO.crear(conexion, jugador.getId());

                // Confirmar ambas operaciones
                conexion.commit();

                // Actualizar memoria despuÃ©s de confirmar SQLite
                jugadores.add(jugador);
                actualizarRanking();

                System.out.println(
                        "Jugador registrado con billetera: "
                                + jugador.getNombreUsuario()
                );

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.err.println(
                    "Error al registrar jugador: " + e.getMessage()
            );
        }
    }



    public void actualizarJugador(Jugador jugador) {

        try {

            // Guardar los cambios en SQLite
            jugadorDAO.guardar(jugador);

            // Actualizar el jugador en la lista general
            for (int i = 0; i < jugadores.size(); i++) {

                if (jugadores.get(i).getId().equals(jugador.getId())) {
                    jugadores.set(i, jugador);
                    break;
                }
            }

            // Actualizar tambiÃ©n al jugador autenticado
            if (jugadorAutenticado != null
                    && jugadorAutenticado.getId().equals(jugador.getId())) {

                jugadorAutenticado = jugador;
            }

            actualizarRanking();

            System.out.println(
                    "Jugador actualizado en SQLite: "
                            + jugador.getNombreUsuario()
            );

        } catch (SQLException e) {

            System.err.println(
                    "No se pudo actualizar el jugador en SQLite:"
            );

            e.printStackTrace();
        }
    }



    public boolean eliminarJugador(Long jugadorId) {

        try {

            // Eliminar de SQLite
            jugadorDAO.eliminar(jugadorId);

            // Eliminar de la lista de jugadores
            jugadores.removeIf(
                    jugador -> jugador.getId().equals(jugadorId)
            );

            // Retirar tambiÃ©n al jugador de las partidas en memoria
            for (Partida partida : partidas) {
                partida.getJugadores().removeIf(
                        jugador -> jugador.getId().equals(jugadorId)
                );
            }

            // Actualizar ranking
            actualizarRanking();

            System.out.println(
                    "Jugador eliminado correctamente. ID: " + jugadorId
            );

            return true;

        } catch (SQLException e) {

            System.err.println("No se pudo eliminar el jugador:");
            e.printStackTrace();

            return false;
        }
    }


    public Partida crearPartida(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        Partida partida = new Partida(
                id,
                nombre,
                capacidadMaxima,
                reglaJuego
        );

        partidas.add(partida);

        guardarPartida(partida);

        System.out.println(
                "Partida creada: " + nombre
        );

        return partida;
    }

    public Partida crearPartida(
            Long id,
            String nombre,
            int capacidadMaxima,
            FabricaJuego fabrica) {

        ReglaJuego regla = fabrica.crearRegla();

        Partida partida = new Partida(
                id,
                nombre,
                capacidadMaxima,
                regla
        );

        partidas.add(partida);

        // Guardar la partida en SQLite
        guardarPartida(partida);

        System.out.println(
                "Partida creada: " + nombre
        );

        return partida;
    }


// ========================================
// CREAR SALA COMO JUGADOR AUTENTICADO
// ========================================


    // ========================================
    // CREAR SALA COMO JUGADOR AUTENTICADO
    // ========================================

    // MÃ©todo original: conserva compatibilidad
    public Partida crearSalaJugador(
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        return crearSalaJugador(
                nombre,
                capacidadMaxima,
                reglaJuego,
                "SIN_MINIJUEGO",
                "CASUAL"
        );
    }


    // Nuevo mÃ©todo: crear sala con minijuego y modalidad
    public Partida crearSalaJugador(
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego,
            String tipoMinijuego,
            String modalidadMinijuego) {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesiÃ³n para crear una sala."
            );
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de la sala es obligatorio."
            );
        }

        if (reglaJuego == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una regla de juego."
            );
        }

        if (tipoMinijuego == null || tipoMinijuego.isBlank()) {
            tipoMinijuego = "SIN_MINIJUEGO";
        }

        tipoMinijuego = tipoMinijuego.trim()
                .toUpperCase()
                .replace(' ', '_');

        if (modalidadMinijuego == null
                || modalidadMinijuego.isBlank()) {

            modalidadMinijuego = "CASUAL";
        }

        modalidadMinijuego = modalidadMinijuego.trim()
                .toUpperCase();

        if (!modalidadMinijuego.equals("CASUAL")
                && !modalidadMinijuego.equals("COMPETITIVA")) {

            throw new IllegalArgumentException(
                    "La modalidad seleccionada no es vÃ¡lida."
            );
        }

        // Validar capacidad segÃºn el minijuego
        switch (tipoMinijuego) {

            case "SIN_MINIJUEGO" -> {
                if (capacidadMaxima < 2) {
                    throw new IllegalArgumentException(
                            "La sala debe permitir al menos 2 jugadores."
                    );
                }
            }

            case "TRES_EN_RAYA", "MEMORIA" -> {
                if (capacidadMaxima != 2) {
                    throw new IllegalArgumentException(
                            "Este minijuego requiere exactamente 2 jugadores."
                    );
                }
            }

            case "SNAKE" -> {
                if (capacidadMaxima != 1) {
                    throw new IllegalArgumentException(
                            "Snake es un minijuego individual."
                    );
                }
            }

            case "TRIVIA" -> {
                if (capacidadMaxima < 2 || capacidadMaxima > 4) {
                    throw new IllegalArgumentException(
                            "Trivia permite entre 2 y 4 jugadores."
                    );
                }
            }

            default -> throw new IllegalArgumentException(
                    "El minijuego seleccionado no existe: "
                            + tipoMinijuego
            );
        }

        // Generar identificador
        long siguienteId = 1;

        for (Partida existente : partidas) {

            if (existente.getId() != null
                    && existente.getId() >= siguienteId) {

                siguienteId = existente.getId() + 1;
            }
        }

        // Crear sala con anfitriÃ³n y configuraciÃ³n
        Partida nuevaSala = new Partida(
                siguienteId,
                nombre.trim(),
                capacidadMaxima,
                reglaJuego,
                jugadorAutenticado,
                tipoMinijuego,
                modalidadMinijuego
        );

        try {

            partidaDAO.guardar(nuevaSala);

            partidas.add(nuevaSala);

            notificarEventoPartida(
                    EventoPartida.Tipo.SALA_CREADA,
                    nuevaSala,
                    "Se creó la sala: " + nuevaSala.getNombre()
            );

            System.out.println(
                    "Sala creada correctamente: "
                            + nuevaSala.getNombre()
            );

            System.out.println(
                    "AnfitriÃ³n: "
                            + jugadorAutenticado.getNombreUsuario()
            );

            System.out.println(
                    "Minijuego: "
                            + nuevaSala.getTipoMinijuego()
            );

            System.out.println(
                    "Modalidad: "
                            + nuevaSala.getModalidadMinijuego()
            );

            return nuevaSala;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo guardar la sala en SQLite.",
                    e
            );
        }
    }

    public void unirseASala(Long partidaId) {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesiÃ³n para unirte a una sala."
            );
        }

        Partida sala = partidas.stream()
                .filter(p -> p.getId().equals(partidaId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sala seleccionada no existe."
                ));

        if (sala.getEstado() != EstadoPartida.ESPERANDO) {
            throw new IllegalStateException(
                    "Esta sala ya no estÃ¡ disponible."
            );
        }

        if (sala.getJugadores().contains(jugadorAutenticado)) {
            throw new IllegalStateException(
                    "Ya formas parte de esta sala."
            );
        }

        if (sala.getJugadores().size() >= sala.getCapacidadMaxima()) {
            throw new IllegalStateException(
                    "La sala alcanzÃ³ su capacidad mÃ¡xima."
            );
        }

        sala.agregarJugador(jugadorAutenticado);

        try {

            partidaDAO.guardar(sala);

            notificarEventoPartida(
                    EventoPartida.Tipo.JUGADOR_UNIDO,
                    sala,
                    jugadorAutenticado.getNombreUsuario() + " se unió a la sala."
            );

        } catch (SQLException e) {

            sala.eliminarJugador(jugadorAutenticado);

            throw new IllegalStateException(
                    "No se pudo guardar tu ingreso a la sala.",
                    e
            );
        }
    }


    public void iniciarSalaJugador(Long partidaId) {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesiÃ³n."
            );
        }

        Partida sala = partidas.stream()
                .filter(p -> p.getId().equals(partidaId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sala no existe."
                ));

        if (sala.getAnfitrion() == null
                || !sala.getAnfitrion().getId().equals(
                jugadorAutenticado.getId())) {

            throw new IllegalStateException(
                    "Solo el anfitriÃ³n puede iniciar esta partida."
            );
        }

        if (sala.getEstado() != EstadoPartida.ESPERANDO) {
            throw new IllegalStateException(
                    "Esta sala no se encuentra disponible para iniciar."
            );
        }

        if (sala.getJugadores().size() < 2) {
            throw new IllegalStateException(
                    "Se necesitan al menos 2 jugadores para iniciar."
            );
        }

        sala.iniciar();

        try {

            partidaDAO.guardar(sala);

        notificarEventoPartida(
                EventoPartida.Tipo.PARTIDA_INICIADA,
                sala,
                "La partida comenzó: " + sala.getNombre()
        );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "No se pudo guardar el inicio de la partida.",
                    e
            );
        }
    }



    public void finalizarSalaJugador(Long partidaId, Jugador ganador) {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException("Debes iniciar sesiÃ³n.");
        }

        Partida sala = partidas.stream()
                .filter(p -> p.getId().equals(partidaId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("La sala no existe."));

        if (sala.getAnfitrion() == null
                || !sala.getAnfitrion().getId()
                .equals(jugadorAutenticado.getId())) {

            throw new IllegalStateException(
                    "Solo el anfitriÃ³n puede finalizar la partida.");
        }

        if (sala.getEstado() != EstadoPartida.INICIADA) {
            throw new IllegalStateException(
                    "La partida no estÃ¡ iniciada.");
        }

        if (ganador == null || !sala.getJugadores().contains(ganador)) {
            throw new IllegalArgumentException(
                    "El ganador debe ser uno de los participantes.");
        }

        EstadoPartida estadoAnterior = sala.getEstado();
        Resultado resultadoAnterior = sala.getResultado();

        Map<Jugador, Estadisticas> estadisticasAnteriores =
                new LinkedHashMap<>();

        for (Jugador jugador : sala.getJugadores()) {

            Estadisticas actuales = jugador.getEstadisticas();

            estadisticasAnteriores.put(
                    jugador,
                    new Estadisticas(
                            actuales.getPartidasJugadas(),
                            actuales.getVictorias(),
                            actuales.getDerrotas(),
                            actuales.getEmpates(),
                            actuales.getPuntos()
                    )
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                sala.finalizar(ganador);

                if (sala.getEstado() != EstadoPartida.FINALIZADA) {
                    throw new IllegalStateException(
                            "No fue posible finalizar la partida.");
                }

                partidaDAO.guardar(conexion, sala);

                for (Jugador jugador : sala.getJugadores()) {
                    jugadorDAO.guardar(conexion, jugador);
                }

                CreadorRecompensa creadorMonedas =
                        new CreadorRecompensaMonedas();

                Recompensa monedas =
                        creadorMonedas.crearRecompensa(50);

                CreadorRecompensa creadorExperiencia =
                        new CreadorRecompensaExperiencia();

                Recompensa experiencia =
                        creadorExperiencia.crearRecompensa(20);

                recompensaDAO.guardarEntrega(
                        conexion,
                        ganador.getId(),
                        monedas.getNombre(),
                        monedas.getDescripcion(),
                        "MONEDAS",
                        monedas.getCantidad(),
                        null,
                        null,
                        "PARTIDA-" + sala.getId() + "-MONEDAS"
                );

                recompensaDAO.guardarEntrega(
                        conexion,
                        ganador.getId(),
                        experiencia.getNombre(),
                        experiencia.getDescripcion(),
                        "EXPERIENCIA",
                        experiencia.getCantidad(),
                        null,
                        null,
                        "PARTIDA-" + sala.getId() + "-EXPERIENCIA"
                );

                servicioEconomia.acreditarEnTransaccion(
                        conexion,
                        ganador.getId(),
                        monedas.getCantidad(),
                        "Recompensa por victoria en partida",
                        "PARTIDA-" + sala.getId() + "-MONEDAS"
                );

                conexion.commit();

                ganador.recibirRecompensa(monedas);
                ganador.recibirRecompensa(experiencia);

                monedas.entregar();
                experiencia.entregar();

            } catch (Exception e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                sala.restaurarEstado(
                        estadoAnterior,
                        resultadoAnterior
                );

                for (Map.Entry<Jugador, Estadisticas> entrada
                        : estadisticasAnteriores.entrySet()) {

                    Estadisticas originales = entrada.getValue();

                    entrada.getKey().getEstadisticas().restaurar(
                            originales.getPartidasJugadas(),
                            originales.getVictorias(),
                            originales.getDerrotas(),
                            originales.getEmpates(),
                            originales.getPuntos()
                    );
                }

                throw new IllegalStateException(
                        "No se pudo finalizar la partida. "
                                + "Los cambios fueron revertidos.",
                        e
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error de conexiÃ³n con la base de datos.",
                    e
            );
        }

        actualizarRanking();

        notificarEventoPartida(
                EventoPartida.Tipo.PARTIDA_FINALIZADA,
                sala,
                "Partida finalizada. Ganador: " + ganador.getNombreUsuario()
        );
    }

    public void finalizarSalaEmpatada(Long partidaId) {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException("Debes iniciar sesiÃ³n.");
        }

        Partida sala = partidas.stream()
                .filter(p -> p.getId().equals(partidaId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("La sala no existe."));

        if (sala.getAnfitrion() == null
                || !sala.getAnfitrion().getId()
                .equals(jugadorAutenticado.getId())) {

            throw new IllegalStateException(
                    "Solo el anfitriÃ³n puede finalizar la partida.");
        }

        if (sala.getEstado() != EstadoPartida.INICIADA) {
            throw new IllegalStateException(
                    "La partida no estÃ¡ iniciada.");
        }

        if (sala.getJugadores().isEmpty()) {
            throw new IllegalStateException(
                    "No hay participantes en la partida.");
        }

        EstadoPartida estadoAnterior = sala.getEstado();
        Resultado resultadoAnterior = sala.getResultado();

        Map<Jugador, Estadisticas> estadisticasAnteriores =
                new LinkedHashMap<>();

        for (Jugador jugador : sala.getJugadores()) {

            Estadisticas actuales = jugador.getEstadisticas();

            estadisticasAnteriores.put(
                    jugador,
                    new Estadisticas(
                            actuales.getPartidasJugadas(),
                            actuales.getVictorias(),
                            actuales.getDerrotas(),
                            actuales.getEmpates(),
                            actuales.getPuntos()
                    )
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                sala.finalizarEmpate();

                if (sala.getEstado() != EstadoPartida.FINALIZADA
                        || sala.getResultado() == null
                        || !sala.getResultado().isEmpate()) {

                    throw new IllegalStateException(
                            "No fue posible registrar el empate.");
                }

                partidaDAO.guardar(conexion, sala);

                for (Jugador jugador : sala.getJugadores()) {
                    jugadorDAO.guardar(conexion, jugador);
                }

                // No se entregan recompensas de victoria en un empate.

                conexion.commit();

            } catch (Exception e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                sala.restaurarEstado(
                        estadoAnterior,
                        resultadoAnterior
                );

                for (Map.Entry<Jugador, Estadisticas> entrada
                        : estadisticasAnteriores.entrySet()) {

                    Estadisticas originales = entrada.getValue();

                    entrada.getKey().getEstadisticas().restaurar(
                            originales.getPartidasJugadas(),
                            originales.getVictorias(),
                            originales.getDerrotas(),
                            originales.getEmpates(),
                            originales.getPuntos()
                    );
                }

                throw new IllegalStateException(
                        "No se pudo registrar el empate. "
                                + "Los cambios fueron revertidos.",
                        e
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Error de conexiÃ³n con la base de datos.",
                    e
            );
        }

        actualizarRanking();

        notificarEventoPartida(
                EventoPartida.Tipo.PARTIDA_EMPATE,
                sala,
                "La partida terminó en empate."
        );

        System.out.println(
                "Empate registrado correctamente en la partida "
                        + partidaId
        );
    }


    public Partida crearPartidaConBuilder(
            Long id,
            String nombre,
            int capacidadMaxima,
            ReglaJuego reglaJuego) {

        Partida partida =
                new PartidaBuilder()
                        .setId(id)
                        .setNombre(nombre)
                        .setCapacidadMaxima(capacidadMaxima)
                        .setReglaJuego(reglaJuego)
                        .build();

        partidas.add(partida);

        // Guardar la partida en SQLite
        guardarPartida(partida);

        System.out.println(
                "Partida creada con Builder: "
                        + nombre
        );

        return partida;
    }

    // ================================
// PROTOTYPE - CREAR COMUNIDAD
// ================================

    public Comunidad crearComunidadConPrototype(
            Comunidad prototipo) {

        Comunidad nuevaComunidad =
                (Comunidad) prototipo.clonar();

        System.out.println(
                "Comunidad creada mediante Prototype: "
                        + nuevaComunidad.getNombre()
        );

        return nuevaComunidad;
    }


    // =================================
    // REGISTRAR COMUNIDAD
    // =================================

    public boolean registrarComunidad(Comunidad comunidad) {

        if (comunidad == null || comunidad.getId() == null) {
            return false;
        }

        // Evitar comunidades duplicadas por ID
        for (Comunidad existente : comunidades) {

            if (existente.getId().equals(comunidad.getId())) {

                System.out.println(
                        "Ya existe una comunidad con ese ID."
                );

                return false;
            }
        }

        try {

            // Primero persistir en SQLite
            comunidadDAO.guardar(comunidad);

            // Incorporar a memoria Ãºnicamente si se guardÃ³
            comunidades.add(comunidad);

            System.out.println(
                    "Comunidad registrada: " + comunidad.getNombre()
            );

            return true;

        } catch (SQLException e) {

            System.err.println("Error al registrar la comunidad:");
            e.printStackTrace();

            return false;
        }
    }

    // =================================
    // ACTUALIZAR COMUNIDAD
    // =================================

    public boolean guardarComunidad(Comunidad comunidad) {

        if (comunidad == null || comunidad.getId() == null) {
            return false;
        }

        try {

            comunidadDAO.guardar(comunidad);

            // Sincronizar la referencia en memoria
            for (int i = 0; i < comunidades.size(); i++) {

                if (comunidades.get(i).getId().equals(comunidad.getId())) {

                    comunidades.set(i, comunidad);
                    break;
                }
            }

            System.out.println(
                    "Comunidad actualizada: " + comunidad.getNombre()
            );

            return true;

        } catch (SQLException e) {

            System.err.println("Error al actualizar la comunidad:");
            e.printStackTrace();

            return false;
        }
    }

    // =================================
    // UNIRSE A UNA COMUNIDAD
    // =================================

    public boolean unirseAComunidad(Long comunidadId) {

        if (jugadorAutenticado == null || comunidadId == null) {
            return false;
        }

        Comunidad comunidad = comunidades.stream()
                .filter(c -> c.getId().equals(comunidadId))
                .findFirst()
                .orElse(null);

        if (comunidad == null) {
            return false;
        }

        Long jugadorId = jugadorAutenticado.getId();

        if (comunidad.contieneJugador(jugadorId)) {
            System.out.println("Ya perteneces a esta comunidad.");
            return false;
        }

        if (!comunidad.tieneEspacio()) {
            System.out.println("La comunidad estÃ¡ llena.");
            return false;
        }

        comunidad.agregarJugador(jugadorAutenticado);

        if (!comunidad.contieneJugador(jugadorId)) {
            return false;
        }

        if (!guardarComunidad(comunidad)) {

            comunidad.quitarJugador(jugadorId);
            return false;
        }

        System.out.println(
                jugadorAutenticado.getNombreUsuario()
                        + " se uniÃ³ a "
                        + comunidad.getNombre()
        );

        return true;
    }

    // =================================
    // ABANDONAR UNA COMUNIDAD
    // =================================

    public boolean abandonarComunidad(Long comunidadId) {

        if (jugadorAutenticado == null || comunidadId == null) {
            return false;
        }

        Comunidad comunidad = comunidades.stream()
                .filter(c -> c.getId().equals(comunidadId))
                .findFirst()
                .orElse(null);

        if (comunidad == null) {
            return false;
        }

        Long jugadorId = jugadorAutenticado.getId();

        if (!comunidad.contieneJugador(jugadorId)) {
            return false;
        }

        // El creador debe gestionar la comunidad
        // antes de poder dejarla.
        if (jugadorId.equals(comunidad.getCreadorId())) {
            System.out.println(
                    "El creador no puede abandonar su comunidad."
            );
            return false;
        }

        comunidad.quitarJugador(jugadorId);

        if (!guardarComunidad(comunidad)) {

            comunidad.agregarJugador(jugadorAutenticado);
            return false;
        }

        System.out.println(
                jugadorAutenticado.getNombreUsuario()
                        + " abandonÃ³ "
                        + comunidad.getNombre()
        );

        return true;
    }



    // =================================
// ELIMINAR COMUNIDAD
// =================================
    public boolean eliminarComunidad(Long comunidadId) {

        // Verificar que exista una sesiÃ³n iniciada.
        if (jugadorAutenticado == null) {
            System.out.println(
                    "Debes iniciar sesiÃ³n para eliminar una comunidad."
            );
            return false;
        }

        if (comunidadId == null) {
            return false;
        }

        // Buscar la comunidad.
        Comunidad comunidad = comunidades.stream()
                .filter(c -> c.getId().equals(comunidadId))
                .findFirst()
                .orElse(null);

        if (comunidad == null) {
            System.out.println("La comunidad no existe.");
            return false;
        }

        // Verificar que el jugador autenticado sea su creador.
        Long creadorId = comunidad.getCreadorId();

        if (creadorId == null
                || !creadorId.equals(jugadorAutenticado.getId())) {

            System.out.println(
                    "No tienes permisos para eliminar esta comunidad."
            );
            return false;
        }

        try {

            comunidadDAO.eliminar(comunidadId);

            comunidades.remove(comunidad);

            System.out.println(
                    "Comunidad eliminada: " + comunidadId
            );

            return true;

        } catch (SQLException e) {

            System.err.println("Error al eliminar la comunidad:");
            e.printStackTrace();

            return false;
        }
    }


    public List<Comunidad> getComunidades() {
        return comunidades;
    }

    public void ejecutarPartida(
            Partida partida,
            FabricaJuego fabrica) {

        partida.iniciar();

        // Guardar el estado iniciado
        guardarPartida(partida);

        Jugador ganador = partida.simularGanador();

        if (ganador != null) {
            partida.finalizar(ganador);

            entregarRecompensaGanador(ganador, fabrica);

            actualizarRanking();

            // Guardar el estado final y el resultado
            guardarPartida(partida);
        }
    }

    public void mostrarComunidad(
            GrupoComunidad comunidad) {

        comunidad.mostrar();
    }

    public void ejecutarPartida(Partida partida) {

        partida.iniciar();

        // Guardar el estado iniciado
        guardarPartida(partida);

        Jugador ganador = partida.simularGanador();

        if (ganador != null) {
            partida.finalizar(ganador);

            entregarRecompensaGanador(ganador);

            actualizarRanking();

            // Guardar el estado final y el resultado
            guardarPartida(partida);
        }
    }

    public void simularPartidas(int cantidad, ReglaJuego reglaJuego) {

        for (int i = 1; i <= cantidad; i++) {

            Partida partida = crearPartida(
                    (long) i,
                    "Partida #" + i,
                    4,
                    reglaJuego
            );

            for (Jugador jugador : jugadores) {
                partida.agregarJugador(jugador);
            }

            ejecutarPartida(partida);
        }
    }

    public void entregarRecompensaGanador(Jugador ganador) {

        CreadorRecompensa creadorMonedas =
                new CreadorRecompensaMonedas();

        Recompensa monedas =
                creadorMonedas.crearRecompensa(50);

        ganador.recibirRecompensa(monedas);
        monedas.entregar();

        CreadorRecompensa creadorExperiencia =
                new CreadorRecompensaExperiencia();

        Recompensa experiencia =
                creadorExperiencia.crearRecompensa(20);

        ganador.recibirRecompensa(experiencia);
        experiencia.entregar();
    }

    public void entregarRecompensaGanador(
            Jugador ganador,
            FabricaJuego fabrica) {

        Recompensa recompensa =
                fabrica.crearRecompensa(50);

        ganador.recibirRecompensa(recompensa);

        recompensa.entregar();
    }

    public void realizarCompra(
            Jugador jugador,
            int monedas,
            double monto,
            ProcesadorPago procesadorPago) {

        System.out.println(
                "\nProcesando compra de "
                        + monedas
                        + " monedas para "
                        + jugador.getNombreUsuario()
        );

        procesadorPago.procesarPago(
                jugador.getNombreUsuario(),
                monto
        );

        System.out.println(
                "Compra completada correctamente."
        );
    }

    // =================================
// CARGAR COMUNIDADES DESDE SQLITE
// =================================
    private void cargarComunidades() {

        try {
            comunidades = comunidadDAO.obtenerTodas();

            System.out.println(
                    "Comunidades cargadas desde SQLite: "
                            + comunidades.size()
            );

        } catch (SQLException e) {

            System.err.println(
                    "Error al cargar las comunidades:"
            );

            e.printStackTrace();
        }
    }

    // ================================
// ADAPTER - MICROTRANSACCIONES
// ================================

    public void procesarMicrotransaccion(
            ProcesadorPago procesadorPago,
            Jugador jugador,
            double monto) {

        procesadorPago.procesarPago(
                jugador.getNombreUsuario(),
                monto
        );
    }

    public void enviarMensaje(
            Mensaje mensaje,
            String contenido) {

        mensaje.enviar(contenido);
    }


    // =========================================
    // SISTEMA DE MENSAJES PRIVADOS
    // =========================================

    /**
     * Verifica que exista un jugador autenticado.
     */
    private void verificarSesionMensajes() {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesiÃ³n para utilizar los mensajes."
            );
        }
    }

    /**
     * Busca un jugador registrado por su identificador.
     */
    private Jugador buscarDestinatarioMensaje(long jugadorId) {

        return jugadores.stream()
                .filter(jugador ->
                        jugador.getId() != null
                                && jugador.getId() == jugadorId
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El jugador destinatario no existe."
                        )
                );
    }

    /**
     * EnvÃ­a un mensaje privado y lo guarda en SQLite.
     */
    public void enviarMensajePrivado(
            long destinatarioId,
            String contenido) throws SQLException {

        verificarSesionMensajes();

        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje no puede estar vacÃ­o."
            );
        }

        contenido = contenido.trim();

        if (contenido.length() > 2000) {
            throw new IllegalArgumentException(
                    "El mensaje no puede superar los 2000 caracteres."
            );
        }

        Jugador remitente = jugadorAutenticado;

        Jugador destinatario =
                buscarDestinatarioMensaje(destinatarioId);

        if (remitente.getId().equals(destinatario.getId())) {
            throw new IllegalArgumentException(
                    "No puedes enviarte mensajes a ti mismo."
            );
        }

        // Guardar el mensaje en SQLite.
        mensajeDAO.guardar(
                remitente.getId(),
                destinatario.getId(),
                contenido
        );

        // Utilizar el patrÃ³n Bridge para comunicar el envÃ­o.
        MensajeChat mensajeChat =
                new MensajeChat(new CanalChat());

        enviarMensaje(
                mensajeChat,
                "De " + remitente.getNombreUsuario()
                        + " para " + destinatario.getNombreUsuario()
                        + ": " + contenido
        );

        System.out.println(
                "Mensaje privado guardado correctamente."
        );
    }

    /**
     * Obtiene la conversaciÃ³n entre el jugador autenticado
     * y otro jugador.
     */
    public List<MensajeDAO.MensajeGuardado>
    obtenerConversacionPrivada(
            long otroJugadorId) throws SQLException {

        verificarSesionMensajes();

        Jugador otroJugador =
                buscarDestinatarioMensaje(otroJugadorId);

        if (jugadorAutenticado.getId().equals(otroJugador.getId())) {
            throw new IllegalArgumentException(
                    "No puedes abrir una conversaciÃ³n contigo mismo."
            );
        }

        return mensajeDAO.obtenerConversacion(
                jugadorAutenticado.getId(),
                otroJugador.getId()
        );
    }

    /**
     * Marca como leÃ­dos los mensajes recibidos
     * de un jugador determinado.
     */
    public void marcarConversacionComoLeida(
            long otroJugadorId) throws SQLException {

        verificarSesionMensajes();

        Jugador otroJugador =
                buscarDestinatarioMensaje(otroJugadorId);

        if (jugadorAutenticado.getId().equals(otroJugador.getId())) {
            throw new IllegalArgumentException(
                    "El jugador indicado no es un contacto vÃ¡lido."
            );
        }

        // Los mensajes recibidos van del otro jugador
        // hacia el jugador autenticado.
        mensajeDAO.marcarComoLeidos(
                otroJugador.getId(),
                jugadorAutenticado.getId()
        );
    }

    /**
     * Cuenta todos los mensajes pendientes de lectura
     * del jugador autenticado.
     */
    public int contarMensajesNoLeidos() throws SQLException {

        verificarSesionMensajes();

        return mensajeDAO.contarNoLeidos(
                jugadorAutenticado.getId()
        );
    }


    // =================================
    // MENSAJERÃA GRUPAL DE COMUNIDADES
    // =================================

    /**
     * Comprueba que el jugador autenticado pertenezca
     * a la comunidad indicada.
     */
    private Comunidad verificarAccesoChatComunidad(
            long comunidadId) {

        verificarSesionMensajes();

        Comunidad comunidad = comunidades.stream()
                .filter(c -> c.getId() != null
                        && c.getId() == comunidadId)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La comunidad no existe."
                        )
                );

        if (!comunidad.contieneJugador(
                jugadorAutenticado.getId())) {

            throw new IllegalStateException(
                    "Debes pertenecer a esta comunidad para acceder a su chat."
            );
        }

        return comunidad;
    }

    /**
     * EnvÃ­a un mensaje al chat grupal de una comunidad.
     */
    public void enviarMensajeComunidad(
            long comunidadId,
            String contenido) throws SQLException {

        Comunidad comunidad =
                verificarAccesoChatComunidad(comunidadId);

        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException(
                    "El mensaje no puede estar vacÃ­o."
            );
        }

        contenido = contenido.trim();

        if (contenido.length() > 2000) {
            throw new IllegalArgumentException(
                    "El mensaje no puede superar los 2000 caracteres."
            );
        }

        mensajeComunidadDAO.guardar(
                comunidad.getId(),
                jugadorAutenticado.getId(),
                contenido
        );
    }

    /**
     * Recupera el historial del chat grupal.
     */
    public List<MensajeComunidadDAO.MensajeGrupal>
    obtenerMensajesComunidad(
            long comunidadId) throws SQLException {

        Comunidad comunidad =
                verificarAccesoChatComunidad(comunidadId);

        return mensajeComunidadDAO.obtenerPorComunidad(
                comunidad.getId()
        );
    }

    /**
     * Devuelve las comunidades a las que pertenece
     * el jugador autenticado.
     */
    public List<Comunidad> obtenerComunidadesDelJugador() {

        verificarSesionMensajes();

        Long jugadorId = jugadorAutenticado.getId();

        List<Comunidad> resultado = new ArrayList<>();

        for (Comunidad comunidad : comunidades) {

            if (comunidad.contieneJugador(jugadorId)) {
                resultado.add(comunidad);
            }
        }

        return resultado;
    }

    // =================================
// PERSISTENCIA DE RECOMPENSAS
// =================================

    public long guardarRecompensa(
            String nombre,
            String descripcion,
            String tipo,
            int cantidad,
            String tipoBono,
            String beneficio
    ) throws SQLException {

        return recompensaDAO.guardar(
                nombre,
                descripcion,
                tipo,
                cantidad,
                tipoBono,
                beneficio
        );
    }

    public boolean registrarEntregaRecompensa(
            long recompensaId,
            long jugadorId
    ) throws SQLException {

        return recompensaDAO.registrarEntrega(
                recompensaId,
                jugadorId
        );
    }

    // =================================
// CONSULTAR RECOMPENSAS GUARDADAS
// =================================

    public List<RecompensaDAO.RecompensaGuardada> obtenerRecompensasGuardadas()
            throws SQLException {

        return recompensaDAO.obtenerTodas();
    }

    public List<RecompensaDAO.RecompensaGuardada> obtenerRecompensasDelJugador()
            throws SQLException {

        if (jugadorAutenticado == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesiÃ³n para consultar tus recompensas."
            );
        }

        return recompensaDAO.obtenerPorJugador(
                jugadorAutenticado.getId()
        );
    }



    public void actualizarRanking() {
        ranking.actualizar(jugadores);
    }

    public void mostrarRanking() {
        ranking.mostrar();
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public List<Partida> getPartidas() {
        return partidas;
    }

    public Ranking getRanking() {
        return ranking;
    }
}


