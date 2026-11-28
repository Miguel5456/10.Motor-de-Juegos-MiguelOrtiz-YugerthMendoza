
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.persistencia.MensajeDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import com.motorjuegos.comunidad.Comunidad;
import com.motorjuegos.persistencia.MensajeComunidadDAO;

public class MensajesPanel extends JPanel {

    private final MotorJuego motor;

    private final Color FONDO = new Color(18, 20, 30);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color ACENTO = new Color(139, 92, 246);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color SECUNDARIO = new Color(155, 163, 184);

    private DefaultListModel<Jugador> modeloContactos;
    private JList<Jugador> listaContactos;
    private DefaultListModel<Comunidad> modeloComunidades;
    private JList<Comunidad> listaComunidades;

    private Comunidad comunidadSeleccionada;
    private JTextArea areaConversacion;
    private JTextArea campoMensaje;

    private JLabel tituloConversacion;
    private JLabel etiquetaPendientes;

    private JButton botonEnviar;
    private JButton botonActualizar;

    private Jugador contactoSeleccionado;

    public MensajesPanel(MotorJuego motor) {

        this.motor = motor;

        setLayout(new BorderLayout(20, 20));
        setBackground(FONDO);
        setBorder(new EmptyBorder(30, 35, 30, 35));

        construirInterfaz();
        cargarContactos();
        actualizarContador();
    }

    private void construirInterfaz() {

        // =================================
        // ENCABEZADO
        // =================================

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Mensajes");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel subtitulo = new JLabel(
                "Conversa con otros jugadores de la plataforma."
        );
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(7));
        titulos.add(subtitulo);

        etiquetaPendientes = new JLabel("Mensajes sin leer: 0");
        etiquetaPendientes.setForeground(ACENTO);
        etiquetaPendientes.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        encabezado.add(titulos, BorderLayout.WEST);
        encabezado.add(etiquetaPendientes, BorderLayout.EAST);


        // =================================
        // PANEL DE CONTACTOS Y COMUNIDADES
        // =================================

        JPanel panelContactos = new JPanel(new BorderLayout(0, 12));
        panelContactos.setBackground(PANEL);
        panelContactos.setBorder(
                new EmptyBorder(20, 18, 20, 18)
        );
        panelContactos.setPreferredSize(new Dimension(250, 0));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBackground(PANEL);
        pestanas.setForeground(TEXTO);
        pestanas.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        // ---------------------------------
        // PESTAÑA DE JUGADORES
        // ---------------------------------

        modeloContactos = new DefaultListModel<>();

        listaContactos = new JList<>(modeloContactos);
        configurarLista(listaContactos);

        listaContactos.setCellRenderer((lista, jugador, indice,
                                        seleccionado, enfocado) -> {

            JLabel etiqueta = new JLabel(
                    "  " + jugador.getNombreUsuario()
            );

            etiqueta.setOpaque(true);
            etiqueta.setBorder(
                    new EmptyBorder(8, 8, 8, 8)
            );
            etiqueta.setBackground(
                    seleccionado ? ACENTO : PANEL
            );
            etiqueta.setForeground(TEXTO);
            etiqueta.setFont(
                    new Font("SansSerif", Font.BOLD, 13)
            );

            return etiqueta;
        });

        JScrollPane scrollJugadores =
                new JScrollPane(listaContactos);

        scrollJugadores.setBorder(null);
        scrollJugadores.getViewport().setBackground(PANEL);

        pestanas.addTab("Jugadores", scrollJugadores);

        // ---------------------------------
        // PESTAÑA DE COMUNIDADES
        // ---------------------------------

        modeloComunidades = new DefaultListModel<>();

        listaComunidades = new JList<>(modeloComunidades);
        configurarLista(listaComunidades);

        listaComunidades.setCellRenderer((lista, comunidad, indice,
                                          seleccionado, enfocado) -> {

            JLabel etiqueta = new JLabel(
                    "  " + comunidad.getNombre()
            );

            etiqueta.setOpaque(true);
            etiqueta.setBorder(
                    new EmptyBorder(8, 8, 8, 8)
            );
            etiqueta.setBackground(
                    seleccionado ? ACENTO : PANEL
            );
            etiqueta.setForeground(TEXTO);
            etiqueta.setFont(
                    new Font("SansSerif", Font.BOLD, 13)
            );

            return etiqueta;
        });

        JScrollPane scrollComunidades =
                new JScrollPane(listaComunidades);

        scrollComunidades.setBorder(null);
        scrollComunidades.getViewport().setBackground(PANEL);

        pestanas.addTab("Comunidades", scrollComunidades);

        // ---------------------------------
        // BOTÓN ACTUALIZAR
        // ---------------------------------

        botonActualizar = crearBoton("Actualizar contactos");
        botonActualizar.addActionListener(e -> {
            cargarContactos();
            cargarComunidades();
            actualizarContador();
        });

        panelContactos.add(
                pestanas,
                BorderLayout.CENTER
        );

        panelContactos.add(
                botonActualizar,
                BorderLayout.SOUTH
        );


        // =================================
        // PANEL DE CONVERSACIÓN
        // =================================

        JPanel panelChat = new JPanel(new BorderLayout(0, 15));
        panelChat.setBackground(PANEL);
        panelChat.setBorder(
                new EmptyBorder(20, 22, 20, 22)
        );

        JPanel encabezadoChat = new JPanel(new BorderLayout());
        encabezadoChat.setOpaque(false);

        tituloConversacion = new JLabel(
                "Selecciona un jugador"
        );

        tituloConversacion.setForeground(TEXTO);
        tituloConversacion.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        encabezadoChat.add(
                tituloConversacion,
                BorderLayout.WEST
        );

        areaConversacion = new JTextArea();

        areaConversacion.setEditable(false);
        areaConversacion.setLineWrap(true);
        areaConversacion.setWrapStyleWord(true);
        areaConversacion.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        areaConversacion.setBackground(FONDO);
        areaConversacion.setForeground(TEXTO);
        areaConversacion.setCaretColor(TEXTO);
        areaConversacion.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        JScrollPane scrollConversacion =
                new JScrollPane(areaConversacion);

        scrollConversacion.setBorder(null);
        scrollConversacion.getViewport().setBackground(FONDO);

        // =================================
        // CAMPO PARA ESCRIBIR
        // =================================

        JPanel panelEscritura = new JPanel(new BorderLayout(12, 0));
        panelEscritura.setOpaque(false);

        campoMensaje = new JTextArea(3, 20);
        campoMensaje.setLineWrap(true);
        campoMensaje.setWrapStyleWord(true);
        campoMensaje.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        campoMensaje.setBackground(FONDO);
        campoMensaje.setForeground(TEXTO);
        campoMensaje.setCaretColor(TEXTO);
        campoMensaje.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        JScrollPane scrollEscritura =
                new JScrollPane(campoMensaje);

        scrollEscritura.setBorder(
                BorderFactory.createLineBorder(
                        new Color(65, 70, 90)
                )
        );

        botonEnviar = crearBoton("Enviar");
        botonEnviar.setPreferredSize(
                new Dimension(105, 45)
        );
        botonEnviar.addActionListener(e -> enviarMensaje());

        panelEscritura.add(
                scrollEscritura,
                BorderLayout.CENTER
        );

        panelEscritura.add(
                botonEnviar,
                BorderLayout.EAST
        );

        panelChat.add(
                encabezadoChat,
                BorderLayout.NORTH
        );

        panelChat.add(
                scrollConversacion,
                BorderLayout.CENTER
        );

        panelChat.add(
                panelEscritura,
                BorderLayout.SOUTH
        );

        // =================================
        // DISTRIBUCIÓN GENERAL
        // =================================

        JPanel centro = new JPanel(new BorderLayout(18, 0));
        centro.setOpaque(false);

        centro.add(
                panelContactos,
                BorderLayout.WEST
        );

        centro.add(
                panelChat,
                BorderLayout.CENTER
        );

        add(encabezado, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        // =================================
        // EVENTOS
        // =================================
        listaContactos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Jugador seleccionado = listaContactos.getSelectedValue();

                if (seleccionado != null) {
                    listaComunidades.clearSelection();
                    seleccionarContacto(seleccionado);
                }
            }
        });

        listaComunidades.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Comunidad seleccionada = listaComunidades.getSelectedValue();

                if (seleccionada != null) {
                    listaContactos.clearSelection();
                    seleccionarComunidad(seleccionada);
                }
            }
        });

        botonEnviar.setEnabled(false);
    }
    private void seleccionarComunidad(Comunidad comunidad) {
        this.contactoSeleccionado = null;
        this.comunidadSeleccionada = comunidad;

        tituloConversacion.setText("Chat · " + comunidad.getNombre());
        botonEnviar.setEnabled(true);

        cargarConversacionComunidad();
    }
    private void cargarConversacionComunidad() {
        if (comunidadSeleccionada == null) {
            return;
        }

        Jugador autenticado = motor.getJugadorAutenticado();

        if (autenticado == null) {
            return;
        }

        try {
            List<MensajeComunidadDAO.MensajeGrupal> mensajes =
                    motor.obtenerMensajesComunidad(comunidadSeleccionada.getId());

            areaConversacion.setText("");

            for (MensajeComunidadDAO.MensajeGrupal mensaje : mensajes) {

                Jugador remitente = motor.getJugadores().stream()
                        .filter(j -> Objects.equals(
                                j.getId(),
                                mensaje.getRemitenteId()
                        ))
                        .findFirst()
                        .orElse(null);

                String nombre;

                if (Objects.equals(
                        mensaje.getRemitenteId(),
                        autenticado.getId()
                )) {
                    nombre = "TÚ";
                } else {
                    nombre = remitente != null
                            ? remitente.getNombreUsuario()
                            : "Jugador";
                }

                areaConversacion.append(
                        "[" + mensaje.getFechaEnvio() + "] "
                                + nombre + ":\n"
                                + mensaje.getContenido()
                                + "\n\n"
                );
            }

            if (mensajes.isEmpty()) {
                areaConversacion.setText(
                        "Todavía no hay mensajes. ¡Inicia la conversación!"
                );
            }

            areaConversacion.setCaretPosition(
                    areaConversacion.getDocument().getLength()
            );

        } catch (SQLException | RuntimeException e) {
            mostrarError("No se pudo cargar el chat de la comunidad.", e);
        }
    }

    private void cargarComunidades() {
        modeloComunidades.clear();

        if (motor.getJugadorAutenticado() == null) {
            return;
        }

        try {
            List<Comunidad> comunidades = motor.obtenerComunidadesDelJugador();

            for (Comunidad comunidad : comunidades) {
                modeloComunidades.addElement(comunidad);
            }

        } catch (RuntimeException e) {
            mostrarError("No se pudieron cargar tus comunidades.", e);
        }
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        boton.setForeground(Color.WHITE);
        boton.setBackground(ACENTO);
        boton.setFocusPainted(false);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        boton.setBorder(
                new EmptyBorder(11, 15, 11, 15)
        );

        return boton;
    }
    private void configurarLista(JList<?> lista) {

        lista.setBackground(PANEL);
        lista.setForeground(TEXTO);
        lista.setSelectionBackground(ACENTO);
        lista.setSelectionForeground(Color.WHITE);
        lista.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        lista.setFixedCellHeight(48);
        lista.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
    }
    // =================================
    // CARGAR CONTACTOS
    // =================================

    public void cargarContactos() {

        modeloContactos.clear();

        Jugador autenticado = motor.getJugadorAutenticado();

        if (autenticado == null) {
            return;
        }

        for (Jugador jugador : motor.getJugadores()) {

            if (jugador.getId() != null
                    && !Objects.equals(
                    jugador.getId(),
                    autenticado.getId()
            )) {

                modeloContactos.addElement(jugador);
            }
        }
    }

    // =================================
    // SELECCIONAR CONTACTO
    // =================================

    private void seleccionarContacto(Jugador jugador) {

        contactoSeleccionado = jugador;

        tituloConversacion.setText(
                jugador.getNombreUsuario()
        );

        botonEnviar.setEnabled(true);

        cargarConversacion();
    }

    // =================================
    // CARGAR CONVERSACIÓN
    // =================================

    private void cargarConversacion() {

        if (contactoSeleccionado == null) {
            return;
        }

        Jugador autenticado = motor.getJugadorAutenticado();

        if (autenticado == null) {
            return;
        }

        try {

            List<MensajeDAO.MensajeGuardado> mensajes =
                    motor.obtenerConversacionPrivada(
                            contactoSeleccionado.getId()
                    );

            areaConversacion.setText("");

            for (MensajeDAO.MensajeGuardado mensaje : mensajes) {

                boolean esMio =
                        mensaje.getRemitenteId()
                                == autenticado.getId();

                String remitente = esMio
                        ? "TÚ"
                        : contactoSeleccionado.getNombreUsuario();

                areaConversacion.append(
                        "[" + mensaje.getFechaEnvio() + "] "
                                + remitente + ":\n"
                                + mensaje.getContenido()
                                + "\n\n"
                );
            }

            if (mensajes.isEmpty()) {
                areaConversacion.setText(
                        "Todavía no hay mensajes.\n"
                                + "¡Inicia la conversación!"
                );
            }

            areaConversacion.setCaretPosition(
                    areaConversacion.getDocument().getLength()
            );

            motor.marcarConversacionComoLeida(
                    contactoSeleccionado.getId()
            );

            actualizarContador();

        } catch (SQLException | RuntimeException e) {

            mostrarError(
                    "No se pudo cargar la conversación.",
                    e
            );
        }
    }

    // =================================
    // ENVIAR MENSAJE
    // =================================

    private void enviarMensaje() {
        String contenido = campoMensaje.getText().trim();

        if (contenido.isEmpty()) {
            return;
        }

        try {
            // CHAT GRUPAL DE COMUNIDAD
            if (comunidadSeleccionada != null) {

                motor.enviarMensajeComunidad(
                        comunidadSeleccionada.getId(),
                        contenido
                );

                campoMensaje.setText("");
                cargarConversacionComunidad();
                return;
            }

            // CHAT PRIVADO
            if (contactoSeleccionado != null) {

                motor.enviarMensajePrivado(
                        contactoSeleccionado.getId(),
                        contenido
                );

                campoMensaje.setText("");
                cargarConversacion();
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un jugador o una comunidad.",
                    "Mensajes",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException | RuntimeException e) {
            mostrarError("No se pudo enviar el mensaje.", e);
        }
    }

    // =================================
    // CONTADOR DE MENSAJES
    // =================================

    private void actualizarContador() {

        try {

            int pendientes = motor.contarMensajesNoLeidos();

            etiquetaPendientes.setText(
                    "Mensajes sin leer: " + pendientes
            );

        } catch (SQLException | RuntimeException e) {

            etiquetaPendientes.setText(
                    "No se pudo consultar el contador"
            );
        }
    }

    // =================================
    // MOSTRAR ERRORES
    // =================================

    private void mostrarError(
            String mensaje,
            Exception e) {

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\n" + e.getMessage(),
                "Error de mensajería",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =================================
    // ACTUALIZAR PANEL
    // =================================

    public void actualizarDatos() {

        Long contactoId = contactoSeleccionado != null
                ? contactoSeleccionado.getId()
                : null;

        Long comunidadId = comunidadSeleccionada != null
                ? comunidadSeleccionada.getId()
                : null;

        // Recargar listas
        cargarContactos();
        cargarComunidades();
        actualizarContador();

        // Restaurar conversación privada
        if (contactoId != null) {

            for (int i = 0; i < modeloContactos.size(); i++) {

                Jugador jugador = modeloContactos.getElementAt(i);

                if (Objects.equals(jugador.getId(), contactoId)) {
                    listaContactos.setSelectedIndex(i);
                    return;
                }
            }
        }

        // Restaurar conversación grupal
        if (comunidadId != null) {

            for (int i = 0; i < modeloComunidades.size(); i++) {

                Comunidad comunidad = modeloComunidades.getElementAt(i);

                if (Objects.equals(comunidad.getId(), comunidadId)) {
                    listaComunidades.setSelectedIndex(i);
                    return;
                }
            }
        }

        // Si ya no tiene acceso a la conversación seleccionada
        contactoSeleccionado = null;
        comunidadSeleccionada = null;

        listaContactos.clearSelection();
        listaComunidades.clearSelection();

        tituloConversacion.setText("Selecciona una conversación");
        areaConversacion.setText("");
        botonEnviar.setEnabled(false);
    }
}

