
package com.motorjuegos.ui.panels;

import com.motorjuegos.minijuegos.tresenraya.FabricaMotorTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.MotorTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.ResultadoTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.SimboloTresEnRaya;
import com.motorjuegos.minijuegos.tresenraya.observer.ObservadorTresEnRaya;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;
import com.motorjuegos.economia.Articulo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

public class PanelTresEnRaya extends JPanel {

    private static final Color FONDO = new Color(18, 20, 30);
    private static final Color PANEL = new Color(29, 33, 48);
    private static final Color ACENTO = new Color(139, 92, 246);
    private static final Color TEXTO = new Color(240, 242, 250);
    private static final Color SECUNDARIO = new Color(155, 163, 184);
    private static final Color COLOR_X = new Color(96, 165, 250);
    private static final Color COLOR_O = new Color(244, 114, 182);

    private final long jugadorXId;
    private final long jugadorOId;
    private final boolean competitiva;

    private final Consumer<ResultadoTresEnRaya> alFinalizar;

    private MotorTresEnRaya motor;

    private final JButton[][] botones = new JButton[3][3];

    private JLabel lblTurno;
    private JLabel lblEstado;
    private JLabel lblPuntuacion;
    private JLabel lblJugadorX;
    private JLabel lblJugadorO;

    private JPanel tableroPanel;

    private String temaTablero = "tablero_default";
    private String estiloFichas = "fichas_clasicas";

    private Color colorXActual = COLOR_X;
    private Color colorOActual = COLOR_O;

    public PanelTresEnRaya(
            long jugadorXId,
            long jugadorOId,
            boolean competitiva,
            Consumer<ResultadoTresEnRaya> alFinalizar
    ) {
        this.jugadorXId = jugadorXId;
        this.jugadorOId = jugadorOId;
        this.competitiva = competitiva;
        this.alFinalizar = alFinalizar;

        cargarCosmeticosJugadorX();

        configurarPanel();
        construirInterfaz();
        nuevaPartida();
    }

    private void cargarCosmeticosJugadorX() {

        InventarioDAO inventarioDAO = new InventarioDAO();

        try (Connection conexion = ConexionBD.conectar()) {

            List<InventarioDAO.EntradaInventario> entradas =
                    inventarioDAO.obtenerPorJugador(
                            conexion,
                            jugadorXId
                    );

            for (InventarioDAO.EntradaInventario entrada : entradas) {

                if (entrada.cantidad() <= 0) {
                    continue;
                }

                Articulo articulo = entrada.articulo();

                String categoria = articulo.getCategoria();
                String identificador = articulo.getImagen();

                if (identificador == null) {
                    continue;
                }

                if ("TABLERO_TRES_EN_RAYA".equalsIgnoreCase(categoria)) {
                    temaTablero = identificador;
                }

                if ("FICHA_TRES_EN_RAYA".equalsIgnoreCase(categoria)) {
                    estiloFichas = identificador;
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los cosméticos del tablero:\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        aplicarEstiloFichas();
    }

    private void aplicarEstiloFichas() {

        if ("fichas_neon".equalsIgnoreCase(estiloFichas)) {
            colorXActual = new Color(34, 211, 238);
            colorOActual = new Color(244, 114, 182);
        } else {
            colorXActual = COLOR_X;
            colorOActual = COLOR_O;
        }
    }

    private void configurarPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(FONDO);
        setBorder(new EmptyBorder(25, 30, 25, 30));
    }

    private void construirInterfaz() {

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("TRES EN RAYA");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(TEXTO);

        JLabel subtitulo = new JLabel(
                "Enfréntate a otro jugador y consigue tres símbolos en línea."
        );
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(SECUNDARIO);

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(5));
        encabezado.add(subtitulo);

        add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(PANEL);
        contenido.setBorder(new EmptyBorder(22, 25, 22, 25));

        construirMarcador(contenido);
        contenido.add(Box.createVerticalStrut(20));

        tableroPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        tableroPanel.setOpaque(true);
        tableroPanel.setPreferredSize(new Dimension(330, 330));
        tableroPanel.setMaximumSize(new Dimension(330, 330));

        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {

                JButton boton = new JButton("");
                boton.setFont(new Font("SansSerif", Font.BOLD, 55));
                boton.setForeground(TEXTO);
                boton.setBackground(FONDO);
                boton.setOpaque(true);
                boton.setContentAreaFilled(true);
                boton.setFocusPainted(false);
                boton.setBorderPainted(false);
                boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                final int f = fila;
                final int c = columna;

                boton.addActionListener(e -> jugar(f, c));

                botones[fila][columna] = boton;
                tableroPanel.add(boton);
            }
        }

        aplicarTemaTablero();

        contenido.add(tableroPanel);
        contenido.add(Box.createVerticalStrut(20));

        lblEstado = crearEtiqueta("Esperando partida...", TEXTO, 14);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(lblEstado);

        contenido.add(Box.createVerticalStrut(8));

        lblPuntuacion = crearEtiqueta("", SECUNDARIO, 13);
        lblPuntuacion.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(lblPuntuacion);

        contenido.add(Box.createVerticalStrut(20));

        JButton btnNuevaPartida = new JButton("Nueva partida");
        btnNuevaPartida.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnNuevaPartida.setForeground(Color.WHITE);
        btnNuevaPartida.setBackground(ACENTO);
        btnNuevaPartida.setFocusPainted(false);
        btnNuevaPartida.setBorderPainted(false);
        btnNuevaPartida.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevaPartida.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnNuevaPartida.addActionListener(e -> nuevaPartida());

        contenido.add(btnNuevaPartida);

        centro.add(contenido);
        add(centro, BorderLayout.CENTER);
    }

    private void aplicarTemaTablero() {

        if ("tablero_neon".equalsIgnoreCase(temaTablero)) {

            tableroPanel.setBackground(new Color(45, 20, 75));

            for (int fila = 0; fila < 3; fila++) {
                for (int columna = 0; columna < 3; columna++) {

                    JButton boton = botones[fila][columna];

                    boton.setBackground(new Color(25, 20, 45));
                    boton.setBorder(
                            BorderFactory.createLineBorder(
                                    new Color(139, 92, 246),
                                    2
                            )
                    );
                    boton.setBorderPainted(true);
                }
            }

        } else if ("tablero_oscuro".equalsIgnoreCase(temaTablero)) {

            tableroPanel.setBackground(new Color(10, 12, 20));

            for (int fila = 0; fila < 3; fila++) {
                for (int columna = 0; columna < 3; columna++) {

                    JButton boton = botones[fila][columna];

                    boton.setBackground(new Color(24, 27, 40));
                    boton.setBorder(
                            BorderFactory.createLineBorder(
                                    new Color(55, 65, 81),
                                    1
                            )
                    );
                    boton.setBorderPainted(true);
                }
            }

        } else {

            tableroPanel.setBackground(FONDO);

            for (int fila = 0; fila < 3; fila++) {
                for (int columna = 0; columna < 3; columna++) {

                    JButton boton = botones[fila][columna];

                    boton.setBackground(FONDO);
                    boton.setBorderPainted(false);
                }
            }
        }
    }

    private void construirMarcador(JPanel contenido) {

        JPanel marcador = new JPanel(new GridLayout(1, 2, 15, 0));
        marcador.setOpaque(false);

        lblJugadorX = crearEtiqueta(
                "JUGADOR X\nID: " + jugadorXId,
                COLOR_X,
                14
        );

        lblJugadorO = crearEtiqueta(
                "JUGADOR O\nID: " + jugadorOId,
                COLOR_O,
                14
        );

        marcador.add(lblJugadorX);
        marcador.add(lblJugadorO);

        contenido.add(marcador);
        contenido.add(Box.createVerticalStrut(12));

        lblTurno = crearEtiqueta("Turno: X", TEXTO, 17);
        lblTurno.setAlignmentX(Component.CENTER_ALIGNMENT);

        contenido.add(lblTurno);
    }

    private JLabel crearEtiqueta(String texto, Color color, int tamano) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    private void nuevaPartida() {

        if (competitiva) {
            motor = FabricaMotorTresEnRaya.crearPartidaCompetitiva(
                    jugadorXId,
                    jugadorOId
            );
        } else {
            motor = FabricaMotorTresEnRaya.crearPartidaCasual(
                    jugadorXId,
                    jugadorOId
            );
        }

        motor.getGestorEventos().agregarObservador(
                new ObservadorInterfaz()
        );

        limpiarTablero();

        lblTurno.setText("Turno: X");
        lblEstado.setText("La partida ha comenzado.");
        lblPuntuacion.setText("");

        motor.iniciarPartida();
    }

    private void jugar(int fila, int columna) {

        if (motor == null || !motor.estaEnCurso()) {
            return;
        }

        SimboloTresEnRaya simbolo = motor.obtenerTurnoActual();

        long jugadorId = simbolo == SimboloTresEnRaya.X
                ? jugadorXId
                : jugadorOId;

        boolean movimientoValido = motor.realizarMovimiento(
                jugadorId,
                fila,
                columna
        );

        if (!movimientoValido) {
            return;
        }

        JButton boton = botones[fila][columna];

        boton.setText(simbolo.name());
        boton.setEnabled(false);
        boton.setForeground(
                simbolo == SimboloTresEnRaya.X
                        ? colorXActual
                        : colorOActual
        );

        if (motor.estaEnCurso()) {
            lblTurno.setText(
                    "Turno: " + motor.obtenerTurnoActual()
            );
        }

        if (motor.estaFinalizada()) {
            mostrarResultado();
        }
    }

    private void mostrarResultado() {

        ResultadoTresEnRaya resultado = motor.obtenerResultado();

        for (JButton[] fila : botones) {
            for (JButton boton : fila) {
                boton.setEnabled(false);
            }
        }

        if (resultado.isEmpate()) {
            lblEstado.setText("¡La partida terminó en empate!");
        } else {
            lblEstado.setText(
                    "¡El jugador " + resultado.getGanador()
                            + " ha ganado!"
            );
        }

        int puntosX = motor.calcularPuntos(jugadorXId);
        int puntosO = motor.calcularPuntos(jugadorOId);

        lblPuntuacion.setText(
                "Puntos obtenidos: X = " + puntosX
                        + " | O = " + puntosO
        );
    }

    private void limpiarTablero() {

        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {

                botones[fila][columna].setText("");
                botones[fila][columna].setEnabled(true);

                botones[fila][columna].setForeground(TEXTO);
            }
        }
    }

    private class ObservadorInterfaz implements ObservadorTresEnRaya {

        @Override
        public void actualizar(String evento, String mensaje) {

            if ("CAMBIO_TURNO".equals(evento)) {
                lblEstado.setText(mensaje);
            }

            if ("VICTORIA".equals(evento) || "EMPATE".equals(evento)) {
                lblEstado.setText(mensaje);
            }

            if ("PARTIDA_FINALIZADA".equals(evento)) {
                if (alFinalizar != null) {
                    alFinalizar.accept(motor.obtenerResultado());
                }
            }
        }
    }

    public MotorTresEnRaya getMotor() {
        return motor;
    }
}