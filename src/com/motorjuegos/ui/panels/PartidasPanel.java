
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.observer.EventoPartida;
import com.motorjuegos.observer.ObservadorPartida;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.partida.EstadoPartida;
import com.motorjuegos.partida.Partida;
import com.motorjuegos.partida.ReglaJuego;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;



public class PartidasPanel extends JPanel implements ObservadorPartida {

    private static final Color FONDO = new Color(24, 26, 36);
    private static final Color TARJETA = new Color(35, 38, 51);
    private static final Color ACENTO = new Color(139, 92, 246);
    private static final Color TEXTO = Color.WHITE;
    private static final Color TEXTO_SECUNDARIO = new Color(175, 178, 195);

    private final MotorJuego motor;
    private final Runnable actualizarDashboard;

    private DefaultTableModel modelo;
    private JTable tabla;

    private JLabel totalPartidas;
    private JLabel partidasEspera;
    private JLabel partidasIniciadas;
    private JLabel partidasFinalizadas;

    public PartidasPanel(MotorJuego motor, Runnable actualizarDashboard) {

        this.motor = motor;
        this.actualizarDashboard = actualizarDashboard;

        setLayout(new BorderLayout(20, 20));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        construirInterfaz();
        actualizarDatos();
        motor.agregarObservadorPartida(this);
    }

    private void construirInterfaz() {

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);

        JLabel titulo = new JLabel("GestiÃ³n de partidas");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel descripcion = new JLabel(
                "Administra las partidas y sus participantes."
        );
        descripcion.setForeground(TEXTO_SECUNDARIO);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(7));
        encabezado.add(descripcion);

        JButton crear = crearBoton("+ Crear partida", ACENTO);
        crear.addActionListener(e -> crearPartida());

        superior.add(encabezado, BorderLayout.WEST);
        superior.add(crear, BorderLayout.EAST);

        add(superior, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(15, 15));
        centro.setOpaque(false);

        centro.add(crearContadores(), BorderLayout.NORTH);
        centro.add(crearTabla(), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        add(crearAcciones(), BorderLayout.SOUTH);
    }

    private JPanel crearContadores() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setOpaque(false);

        totalPartidas = new JLabel("0");
        partidasEspera = new JLabel("0");
        partidasIniciadas = new JLabel("0");
        partidasFinalizadas = new JLabel("0");

        panel.add(crearTarjeta("Total de partidas", totalPartidas));
        panel.add(crearTarjeta("En espera", partidasEspera));
        panel.add(crearTarjeta("Iniciadas", partidasIniciadas));
        panel.add(crearTarjeta("Finalizadas", partidasFinalizadas));

        return panel;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {

        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(TARJETA);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 12));

        valor.setForeground(TEXTO);
        valor.setFont(new Font("SansSerif", Font.BOLD, 25));

        tarjeta.add(etiqueta);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(valor);

        return tarjeta;
    }


    private JScrollPane crearTabla() {

        String[] columnas = {
                "ID",
                "Sala",
                "AnfitriÃ³n",
                "Participantes",
                "Espacios disponibles",
                "Estado",
                "Regla de juego"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        tabla.setBackground(TARJETA);
        tabla.setForeground(TEXTO);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setRowHeight(42);
        tabla.setSelectionBackground(ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(new Color(55, 58, 72));
        tabla.setShowVerticalLines(false);
        tabla.setAutoCreateRowSorter(true);

        tabla.getTableHeader().setBackground(new Color(45, 48, 63));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TARJETA);

        return scroll;
    }



    private JPanel crearAcciones() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        panel.setOpaque(false);

        JButton unirse = crearBoton(
                "Unirse a sala",
                new Color(59, 130, 246)
        );

        JButton iniciar = crearBoton(
                "Iniciar partida",
                new Color(139, 92, 246)
        );

        JButton finalizar = crearBoton(
                "Finalizar partida",
                new Color(220, 70, 85)
        );

        JButton detalles = crearBoton(
                "Ver detalles",
                new Color(75, 80, 100)
        );

        JButton actualizar = crearBoton(
                "Actualizar salas",
                new Color(34, 160, 107)
        );

        unirse.addActionListener(e -> unirseASala());
        iniciar.addActionListener(e -> iniciarPartida());
        finalizar.addActionListener(e -> finalizarPartida());
        detalles.addActionListener(e -> verDetalles());
        actualizar.addActionListener(e -> actualizarDatos());

        panel.add(unirse);
        panel.add(iniciar);
        panel.add(finalizar);
        panel.add(detalles);
        panel.add(actualizar);

        return panel;
    }


    private void unirseASala() {

        Partida sala = obtenerPartidaSeleccionada();

        if (sala == null) {
            return;
        }

        try {

            motor.unirseASala(sala.getId());

            actualizarDatos();
            actualizarDashboard.run();

            mostrarMensaje(
                    "Te has unido correctamente a la sala: "
                            + sala.getNombre()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarMensaje(e.getMessage());
        }
    }


    private JButton crearBoton(String texto, Color color) {

        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(
                BorderFactory.createEmptyBorder(11, 16, 11, 16)
        );

        return boton;
    }



    private void crearPartida() {

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Game Core | Crear partida",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setSize(760, 700);
        dialogo.setMinimumSize(new Dimension(680, 620));
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());
        dialogo.getContentPane().setBackground(FONDO);

        // ==========================================
        // BARRA DE NAVEGACIÃ“N
        // ==========================================

        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(23, 26, 39));
        navbar.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("GAME CORE");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel subtituloLogo = new JLabel("MULTIPLAYER ENGINE");
        subtituloLogo.setForeground(TEXTO_SECUNDARIO);
        subtituloLogo.setFont(new Font("SansSerif", Font.PLAIN, 9));

        marca.add(logo);
        marca.add(Box.createVerticalStrut(3));
        marca.add(subtituloLogo);

        JPanel navegacion = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
        navegacion.setOpaque(false);

        JLabel seccion = new JLabel("PARTIDAS  /  CREAR SALA");
        seccion.setForeground(TEXTO_SECUNDARIO);
        seccion.setFont(new Font("SansSerif", Font.BOLD, 11));

        JButton volver = crearBoton(
                "Volver a partidas",
                new Color(55, 58, 75)
        );

        volver.addActionListener(e -> dialogo.dispose());

        navegacion.add(seccion);
        navegacion.add(volver);

        navbar.add(marca, BorderLayout.WEST);
        navbar.add(navegacion, BorderLayout.EAST);

        dialogo.add(navbar, BorderLayout.NORTH);

        // ==========================================
        // FORMULARIO
        // ==========================================

        JPanel contenidoFormulario = new JPanel(new BorderLayout());
        contenidoFormulario.setBackground(FONDO);
        contenidoFormulario.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 20, 35)
        );

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(
                encabezado,
                BoxLayout.Y_AXIS
        ));

        JLabel titulo = new JLabel("Crear nueva partida");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel descripcion = new JLabel(
                "Configura tu sala e invita a otros jugadores a participar."
        );
        descripcion.setForeground(TEXTO_SECUNDARIO);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(7));
        encabezado.add(descripcion);
        encabezado.add(Box.createVerticalStrut(22));

        // TARJETA DEL FORMULARIO

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 58, 75)
                        ),
                        BorderFactory.createEmptyBorder(22, 25, 22, 25)
                )
        );

        JTextField nombre = new JTextField();
        JTextField capacidad = new JTextField("4");
        JTextField nombreRegla = new JTextField();

        JTextArea descripcionRegla = new JTextArea(4, 20);
        descripcionRegla.setLineWrap(true);
        descripcionRegla.setWrapStyleWord(true);
        descripcionRegla.setBackground(FONDO);
        descripcionRegla.setForeground(TEXTO);
        descripcionRegla.setCaretColor(TEXTO);
        descripcionRegla.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        descripcionRegla.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JComboBox<String> minijuego = new JComboBox<>(
                new String[]{
                        "Sin minijuego",
                        "Tres en raya"
                }
        );

        JComboBox<String> modalidad = new JComboBox<>(
                new String[]{
                        "CASUAL",
                        "COMPETITIVA"
                }
        );

        configurarCampo(nombre);
        configurarCampo(capacidad);
        configurarCampo(nombreRegla);
        configurarCampo(minijuego);
        configurarCampo(modalidad);

        minijuego.addActionListener(e -> {

            boolean tresEnRaya = minijuego.getSelectedIndex() == 1;

            if (tresEnRaya) {
                capacidad.setText("2");
                capacidad.setEnabled(false);
                modalidad.setEnabled(true);
            } else {
                capacidad.setText("4");
                capacidad.setEnabled(true);
                modalidad.setEnabled(false);
                modalidad.setSelectedIndex(0);
            }
        });

        modalidad.setEnabled(false);

        JScrollPane scrollDescripcion = new JScrollPane(descripcionRegla);
        scrollDescripcion.setPreferredSize(new Dimension(350, 95));
        scrollDescripcion.setBorder(
                BorderFactory.createLineBorder(new Color(65, 68, 85))
        );

        agregarCampoFormulario(tarjeta, "Nombre de la sala", nombre, 0);
        agregarCampoFormulario(tarjeta, "Minijuego", minijuego, 1);
        agregarCampoFormulario(tarjeta, "Modalidad", modalidad, 2);
        agregarCampoFormulario(tarjeta, "Capacidad mÃ¡xima", capacidad, 3);
        agregarCampoFormulario(tarjeta, "Nombre de la regla", nombreRegla, 4);
        agregarCampoFormulario(
                tarjeta,
                "DescripciÃ³n de la regla",
                scrollDescripcion,
                5
        );

        contenidoFormulario.add(encabezado, BorderLayout.NORTH);
        contenidoFormulario.add(tarjeta, BorderLayout.CENTER);

        dialogo.add(contenidoFormulario, BorderLayout.CENTER);

        // ==========================================
        // BOTONES INFERIORES
        // ==========================================

        JPanel inferior = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 15)
        );
        inferior.setBackground(new Color(23, 26, 39));
        inferior.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 25)
        );

        JButton cancelar = crearBoton(
                "Cancelar",
                new Color(65, 68, 85)
        );

        JButton crear = crearBoton(
                "Crear sala",
                ACENTO
        );

        cancelar.addActionListener(e -> dialogo.dispose());

        crear.addActionListener(e -> {

            String nombreSala = nombre.getText().trim();
            String regla = nombreRegla.getText().trim();

            if (nombreSala.isEmpty() || regla.isEmpty()) {
                mostrarMensaje(
                        "Completa el nombre de la sala y el nombre de la regla."
                );
                return;
            }

            int capacidadMaxima;

            try {

                capacidadMaxima = Integer.parseInt(
                        capacidad.getText().trim()
                );

                if (capacidadMaxima < 2) {
                    mostrarMensaje(
                            "La capacidad mÃ­nima debe ser de 2 jugadores."
                    );
                    return;
                }

            } catch (NumberFormatException ex) {

                mostrarMensaje(
                        "La capacidad debe ser un nÃºmero vÃ¡lido."
                );
                return;
            }

            String tipoMinijuego =
                    minijuego.getSelectedIndex() == 1
                            ? "TRES_EN_RAYA"
                            : "SIN_MINIJUEGO";

            String modalidadSeleccionada =
                    modalidad.getSelectedItem().toString();

            ReglaJuego reglaJuego = new ReglaJuego(
                    regla,
                    descripcionRegla.getText().trim()
            );

            try {

                Partida nuevaSala = motor.crearSalaJugador(
                        nombreSala,
                        capacidadMaxima,
                        reglaJuego,
                        tipoMinijuego,
                        modalidadSeleccionada
                );

                actualizarDatos();
                actualizarDashboard.run();

                dialogo.dispose();

                mostrarMensaje(
                        "Â¡Sala creada correctamente!\n"
                                + "Nombre: " + nuevaSala.getNombre()
                                + "\nMinijuego: " + tipoMinijuego
                                + "\nModalidad: " + modalidadSeleccionada
                                + "\nAnfitriÃ³n: "
                                + nuevaSala.getAnfitrion().getNombreUsuario()
                );

            } catch (IllegalArgumentException | IllegalStateException ex) {

                mostrarMensaje(ex.getMessage());
            }
        });

        inferior.add(cancelar);
        inferior.add(crear);

        dialogo.add(inferior, BorderLayout.SOUTH);

        dialogo.setVisible(true);
    }


    private void configurarCampo(JComponent campo) {

        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setBackground(FONDO);

        campo.setPreferredSize(new Dimension(350, 40));

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(65, 68, 85)
                        ),
                        BorderFactory.createEmptyBorder(7, 10, 7, 10)
                )
        );
    }

    private void agregarCampoFormulario(
            JPanel panel,
            String texto,
            JComponent componente,
            int fila
    ) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(8, 5, 8, 18);

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));

        panel.add(etiqueta, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(8, 5, 8, 5);

        panel.add(componente, gbc);
    }


    private void abrirTresEnRaya(Partida sala) {

        if (sala.getJugadores().size() != 2) {
            mostrarMensaje(
                    "Tres en raya necesita exactamente dos jugadores."
            );
            return;
        }

        Jugador jugadorX = sala.getJugadores().get(0);
        Jugador jugadorO = sala.getJugadores().get(1);

        boolean competitiva =
                "COMPETITIVA".equalsIgnoreCase(
                        sala.getModalidadMinijuego()
                );

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Tres en raya - " + sala.getNombre(),
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialogo.setDefaultCloseOperation(
                JDialog.DO_NOTHING_ON_CLOSE
        );

        PanelTresEnRaya tablero = new PanelTresEnRaya(
                jugadorX.getId(),
                jugadorO.getId(),
                competitiva,
                resultado -> {

                    try {

                        if (resultado.isEmpate()) {

                            motor.finalizarSalaEmpatada(
                                    sala.getId()
                            );

                            mostrarMensaje(
                                    "Â¡La partida terminÃ³ en empate!\n"
                                            + "Ambos jugadores recibieron "
                                            + "sus puntos de empate."
                            );

                        } else {

                            Jugador ganador = sala.getJugadores()
                                    .stream()
                                    .filter(j -> j.getId().equals(
                                            resultado.getJugadorGanadorId()
                                    ))
                                    .findFirst()
                                    .orElseThrow(() ->
                                            new IllegalStateException(
                                                    "No se encontrÃ³ al ganador."
                                            )
                                    );

                            motor.finalizarSalaJugador(
                                    sala.getId(),
                                    ganador
                            );

                            mostrarMensaje(
                                    "Â¡Partida finalizada!\n"
                                            + "Ganador: "
                                            + ganador.getNombreUsuario()
                                            + "\nRecompensas: "
                                            + "50 monedas y 20 experiencia."
                            );
                        }

                        actualizarDatos();
                        actualizarDashboard.run();

                    } catch (IllegalArgumentException
                             | IllegalStateException e) {

                        mostrarMensaje(e.getMessage());

                    } finally {
                        dialogo.dispose();
                    }
                }
        );

        dialogo.setContentPane(tablero);
        dialogo.setSize(650, 600);
        dialogo.setMinimumSize(new Dimension(550, 500));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }



    private Partida obtenerPartidaSeleccionada() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            mostrarMensaje("Selecciona una sala de la tabla.");
            return null;
        }

        // Convertir la fila visual a la posiciÃ³n real del modelo.
        int filaModelo = tabla.convertRowIndexToModel(fila);

        Long id = Long.parseLong(
                modelo.getValueAt(filaModelo, 0).toString()
        );

        return motor.getPartidas().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void agregarJugadores() {

        Partida partida = obtenerPartidaSeleccionada();

        if (partida == null) {
            return;
        }

        if (partida.getEstado() != EstadoPartida.ESPERANDO) {
            mostrarMensaje("Solo puedes agregar jugadores a partidas en espera.");
            return;
        }

        List<Jugador> disponibles = motor.getJugadores().stream()
                .filter(j -> !partida.getJugadores().contains(j))
                .toList();

        if (disponibles.isEmpty()) {
            mostrarMensaje("No hay jugadores disponibles para agregar.");
            return;
        }

        JList<Jugador> lista = new JList<>(
                disponibles.toArray(new Jugador[0])
        );

        lista.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        lista.setCellRenderer((list, jugador, index, seleccionado, foco) -> {

            JLabel etiqueta = new JLabel(jugador.getNombreUsuario());
            etiqueta.setOpaque(true);
            etiqueta.setBorder(
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            );

            etiqueta.setBackground(
                    seleccionado ? ACENTO : TARJETA
            );

            etiqueta.setForeground(Color.WHITE);

            return etiqueta;
        });

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(300, 200));

        int opcion = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Seleccionar participantes",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        List<Jugador> seleccionados = lista.getSelectedValuesList();

        if (seleccionados.isEmpty()) {
            mostrarMensaje("Selecciona al menos un jugador.");
            return;
        }

        for (Jugador jugador : seleccionados) {

            if (partida.getJugadores().size() >= partida.getCapacidadMaxima()) {
                mostrarMensaje("Se alcanzÃ³ la capacidad mÃ¡xima de la partida.");
                break;
            }

            partida.agregarJugador(jugador);
        }

// Guardar los participantes en SQLite
        motor.guardarPartida(partida);

        actualizarDatos();
    }




    private void iniciarPartida() {

        Partida sala = obtenerPartidaSeleccionada();

        if (sala == null) {
            return;
        }

        try {

            motor.iniciarSalaJugador(sala.getId());

            actualizarDatos();
            actualizarDashboard.run();

            // Abrir el minijuego correspondiente.
            if ("TRES_EN_RAYA".equalsIgnoreCase(
                    sala.getTipoMinijuego()
            )) {

                abrirTresEnRaya(sala);
                return;
            }

            mostrarMensaje(
                    "Â¡La partida ha comenzado!\n"
                            + "Sala: " + sala.getNombre()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarMensaje(e.getMessage());
        }
    }




    private void cambiarEstadoPartida() {

        Partida partida = obtenerPartidaSeleccionada();

        if (partida == null) {
            return;
        }

        if (partida.getEstado() == EstadoPartida.INICIADA) {

            partida.pausar();

        } else if (partida.getEstado() == EstadoPartida.PAUSADA) {

            partida.reanudar();

        } else {

            mostrarMensaje("Esta partida no se puede pausar ni reanudar.");
            return;
        }

        // Guardar el nuevo estado en SQLite
        motor.guardarPartida(partida);

        actualizarDatos();
    }


    private void finalizarPartida() {

        Partida sala = obtenerPartidaSeleccionada();

        if (sala == null) {
            return;
        }

        if (sala.getEstado() != EstadoPartida.INICIADA) {
            mostrarMensaje(
                    "Solo puedes finalizar partidas que estÃ©n iniciadas."
            );
            return;
        }

        if (sala.tieneMinijuego()) {
            mostrarMensaje(
                    "Esta partida debe finalizar desde el minijuego. "
                            + "El ganador se determinarÃ¡ automÃ¡ticamente."
            );
            return;
        }

        if (sala.getJugadores().isEmpty()) {
            mostrarMensaje("La sala no tiene participantes.");
            return;
        }

        JList<Jugador> lista = new JList<>(
                sala.getJugadores().toArray(new Jugador[0])
        );

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        lista.setCellRenderer((list, jugador, index, seleccionado, foco) -> {

            JLabel etiqueta = new JLabel(jugador.getNombreUsuario());

            etiqueta.setOpaque(true);
            etiqueta.setBorder(
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            );

            etiqueta.setBackground(
                    seleccionado ? ACENTO : TARJETA
            );

            etiqueta.setForeground(Color.WHITE);

            return etiqueta;
        });

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(300, 180));

        int opcion = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Seleccionar ganador",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        Jugador ganador = lista.getSelectedValue();

        if (ganador == null) {
            mostrarMensaje("Debes seleccionar un ganador.");
            return;
        }

        try {

            motor.finalizarSalaJugador(sala.getId(), ganador);

            actualizarDatos();
            actualizarDashboard.run();

            mostrarMensaje(
                    "Partida finalizada correctamente.\n"
                            + "Ganador: " + ganador.getNombreUsuario()
                            + "\nPuntos obtenidos: 100"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarMensaje(e.getMessage());
        }
    }

    private void verDetalles() {

        Partida partida = obtenerPartidaSeleccionada();

        if (partida == null) {
            return;
        }

        StringBuilder detalles = new StringBuilder();

        detalles.append("Partida: ").append(partida.getNombre()).append("\n");
        detalles.append("ID: ").append(partida.getId()).append("\n");
        detalles.append("Estado: ").append(partida.getEstado()).append("\n");
        detalles.append("AnfitriÃ³n: ")
                .append(partida.getAnfitrion() != null
                        ? partida.getAnfitrion().getNombreUsuario()
                        : "Sin anfitriÃ³n")
                .append("\n");

        detalles.append("Capacidad: ")
                .append(partida.getJugadores().size())
                .append("/")
                .append(partida.getCapacidadMaxima())
                .append("\n");
        detalles.append("Regla: ").append(partida.getReglaJuego().getNombre()).append("\n");
        detalles.append("DescripciÃ³n: ")
                .append(partida.getReglaJuego().getDescripcion()).append("\n\n");

        detalles.append("Participantes:\n");

        for (Jugador jugador : partida.getJugadores()) {
            detalles.append("- ")
                    .append(jugador.getNombreUsuario())
                    .append("\n");
        }

        JOptionPane.showMessageDialog(
                this,
                detalles.toString(),
                "Detalles de la partida",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void actualizarDatos() {

        modelo.setRowCount(0);

        int esperando = 0;
        int iniciadas = 0;
        int finalizadas = 0;

        for (Partida partida : motor.getPartidas()) {


            String anfitrion = partida.getAnfitrion() != null
                    ? partida.getAnfitrion().getNombreUsuario()
                    : "Sin anfitriÃ³n";

            int espaciosDisponibles = Math.max(
                    0,
                    partida.getCapacidadMaxima() - partida.getJugadores().size()
            );

            modelo.addRow(new Object[]{
                    partida.getId(),
                    partida.getNombre(),
                    anfitrion,
                    partida.getJugadores().size(),
                    espaciosDisponibles,
                    partida.getEstado(),
                    partida.getReglaJuego().getNombre()
            });


            if (partida.getEstado() == EstadoPartida.ESPERANDO) {
                esperando++;
            } else if (
                    partida.getEstado() == EstadoPartida.INICIADA
                            || partida.getEstado() == EstadoPartida.PAUSADA
            ) {
                iniciadas++;
            } else if (partida.getEstado() == EstadoPartida.FINALIZADA) {
                finalizadas++;
            }
        }

        totalPartidas.setText(String.valueOf(motor.getPartidas().size()));
        partidasEspera.setText(String.valueOf(esperando));
        partidasIniciadas.setText(String.valueOf(iniciadas));
        partidasFinalizadas.setText(String.valueOf(finalizadas));
    }

    private void eliminarPartida(Long partidaId) {

        boolean eliminada = motor.eliminarPartida(partidaId);

        if (eliminada) {

            actualizarDatos();
            actualizarDashboard.run();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo eliminar la partida.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void mostrarMensaje(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "GestiÃ³n de partidas",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ========================================
    // OBSERVER - RECEPCION DE EVENTOS
    // ========================================

    @Override
    public void actualizar(EventoPartida evento) {

        SwingUtilities.invokeLater(() -> {
            actualizarDatos();
            actualizarDashboard.run();
        });
    }
}


