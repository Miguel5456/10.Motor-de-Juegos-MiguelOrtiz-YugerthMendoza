
package com.motorjuegos.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.jugador.Perfil;
import com.motorjuegos.ui.panels.MiPerfilPanel;
import com.motorjuegos.ui.panels.PartidasPanel;
import com.motorjuegos.ui.panels.RankingPanel;
import com.motorjuegos.ui.panels.ComunidadesPanel;
import com.motorjuegos.ui.panels.RecompensasPanel;
import com.motorjuegos.ui.panels.InicioJugadorPanel;
import com.motorjuegos.ui.panels.MensajesPanel;
import com.motorjuegos.facade.MotorJuegoFacade;
import com.motorjuegos.ui.panels.PanelMercado;
import com.motorjuegos.ui.panels.PanelHistorialEconomico;
import com.motorjuegos.ui.panels.PanelEconomia;

public class MainWindow extends JFrame {

    private final Color FONDO = new Color(18, 20, 30);
    private final Color SIDEBAR = new Color(23, 26, 39);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color ACENTO = new Color(139, 92, 246);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color TEXTO_SECUNDARIO = new Color(155, 163, 184);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenido = new JPanel(cardLayout);

    private final Map<String, JButton> botones = new LinkedHashMap<>();

    private final MotorJuego motor;
    private final MotorJuegoFacade facade;
    private long jugadorId;

    private RecompensasPanel recompensasPanel;
    private MensajesPanel mensajesPanel;
    private InicioJugadorPanel inicioJugadorPanel;

    private JLabel valorJugadores;
    private JLabel valorPartidas;
    private JLabel valorRanking;

    private AvatarCircular avatarJugador;
    private JLabel lblNombreJugador;
    private JLabel lblAvatarEquipado;
    private JLabel lblMarcoEquipado;

    public MainWindow(MotorJuego motor) {

        this.motor = motor;
        this.facade = new MotorJuegoFacade(motor);
        this.jugadorId = motor.getJugadorAutenticado().getId();

        setTitle("Motor de Juegos Multijugador");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());

        construirSidebar();
        construirContenido();

        actualizarTarjetaJugador();
        mostrarSeccion("Inicio");
    }

    // ==========================================
    // MENÚ LATERAL
    // ==========================================

    private void construirSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(20, 18, 20, 18));

        // MARCA

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  GAME CORE");
        logo.setFont(new Font("SansSerif", Font.BOLD, 23));
        logo.setForeground(TEXTO);

        JLabel descripcion = new JLabel("  MULTIPLAYER ENGINE");
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 10));
        descripcion.setForeground(TEXTO_SECUNDARIO);

        marca.add(logo);
        marca.add(Box.createVerticalStrut(5));
        marca.add(descripcion);
        marca.add(Box.createVerticalStrut(22));

        // TARJETA DEL JUGADOR

        JPanel tarjetaJugador = construirTarjetaJugador();

        marca.add(tarjetaJugador);
        marca.add(Box.createVerticalStrut(22));

        // OPCIONES DE NAVEGACIÓN

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        String[] secciones = {
                "Inicio",
                "Partidas",
                "Comunidades",
                "Mensajes",
                "Mis recompensas",
                "Economía",
                "Mercado",
                "Historial económico",
                "Ranking global",
                "Mi perfil"
        };

        for (String seccion : secciones) {

            JButton boton = new JButton(seccion);

            boton.setFont(new Font("SansSerif", Font.PLAIN, 14));
            boton.setForeground(TEXTO_SECUNDARIO);
            boton.setBackground(SIDEBAR);
            boton.setHorizontalAlignment(SwingConstants.LEFT);
            boton.setFocusPainted(false);
            boton.setBorder(new EmptyBorder(13, 15, 13, 10));
            boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            boton.addActionListener(e -> mostrarSeccion(seccion));

            botones.put(seccion, boton);

            menu.add(boton);
            menu.add(Box.createVerticalStrut(7));
        }

        // CONTENEDOR DESPLAZABLE

        JScrollPane scrollMenu = new JScrollPane(menu);

        scrollMenu.setBorder(null);
        scrollMenu.setOpaque(false);
        scrollMenu.getViewport().setOpaque(false);

        scrollMenu.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollMenu.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollMenu.getVerticalScrollBar().setUnitIncrement(18);

// PIE DEL MENÚ Y CIERRE DE SESIÓN

        JPanel pieSidebar = new JPanel();
        pieSidebar.setOpaque(false);
        pieSidebar.setLayout(new BoxLayout(
                pieSidebar,
                BoxLayout.Y_AXIS
        ));

        JButton botonCerrarSesion = new JButton("⏻  Cerrar sesión");

        botonCerrarSesion.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        botonCerrarSesion.setForeground(new Color(255, 125, 135));
        botonCerrarSesion.setBackground(new Color(48, 30, 42));
        botonCerrarSesion.setHorizontalAlignment(SwingConstants.LEFT);
        botonCerrarSesion.setFocusPainted(false);
        botonCerrarSesion.setBorder(
                new EmptyBorder(13, 15, 13, 10)
        );
        botonCerrarSesion.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
        );
        botonCerrarSesion.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        botonCerrarSesion.setAlignmentX(Component.LEFT_ALIGNMENT);

        botonCerrarSesion.addActionListener(e -> cerrarSesion());

        JLabel pie = new JLabel(
                "<html><center>Motor de Juegos<br>Multijugador · Java 21</center></html>",
                SwingConstants.CENTER
        );

        pie.setForeground(TEXTO_SECUNDARIO);
        pie.setFont(new Font("SansSerif", Font.PLAIN, 11));
        pie.setAlignmentX(Component.CENTER_ALIGNMENT);

        pieSidebar.add(botonCerrarSesion);
        pieSidebar.add(Box.createVerticalStrut(15));
        pieSidebar.add(pie);

        sidebar.add(marca, BorderLayout.NORTH);
        sidebar.add(scrollMenu, BorderLayout.CENTER);
        sidebar.add(pieSidebar, BorderLayout.SOUTH);


// Agregar el menú lateral a la ventana principal.
        add(sidebar, BorderLayout.WEST);
    }

    // ==========================================
    // TARJETA DEL JUGADOR
    // ==========================================

    private JPanel construirTarjetaJugador() {

        JPanel tarjeta = new JPanel(new BorderLayout(12, 5));
        tarjeta.setBackground(PANEL);
        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 48, 78)
                        ),
                        new EmptyBorder(12, 10, 12, 10)
                )
        );

        avatarJugador = new AvatarCircular();
        avatarJugador.setPreferredSize(new Dimension(48, 48));

        JPanel informacion = new JPanel();
        informacion.setOpaque(false);
        informacion.setLayout(new BoxLayout(
                informacion,
                BoxLayout.Y_AXIS
        ));

        lblNombreJugador = new JLabel("Jugador");
        lblNombreJugador.setForeground(TEXTO);
        lblNombreJugador.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        lblAvatarEquipado = new JLabel("Avatar predeterminado");
        lblAvatarEquipado.setForeground(TEXTO_SECUNDARIO);
        lblAvatarEquipado.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        lblMarcoEquipado = new JLabel("Sin marco");
        lblMarcoEquipado.setForeground(ACENTO);
        lblMarcoEquipado.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        informacion.add(lblNombreJugador);
        informacion.add(Box.createVerticalStrut(4));
        informacion.add(lblAvatarEquipado);
        informacion.add(Box.createVerticalStrut(3));
        informacion.add(lblMarcoEquipado);

        tarjeta.add(avatarJugador, BorderLayout.WEST);
        tarjeta.add(informacion, BorderLayout.CENTER);

        return tarjeta;
    }

    private void actualizarTarjetaJugador() {

        Jugador jugador = motor.getJugadorAutenticado();

        if (jugador == null) {
            return;
        }

        Perfil perfil = jugador.getPerfil();

        String nombre = jugador.getNombreUsuario();

        if (nombre == null || nombre.isBlank()) {
            nombre = "Jugador";
        }

        lblNombreJugador.setText(nombre);
        avatarJugador.setIniciales(obtenerIniciales(nombre));

        if (perfil != null) {

            String avatar = perfil.getAvatar();
            String marco = perfil.getMarco();

            lblAvatarEquipado.setText(
                    obtenerNombreCosmetico(avatar, "Avatar predeterminado")
            );

            lblMarcoEquipado.setText(
                    obtenerNombreCosmetico(marco, "Sin marco")
            );

            avatarJugador.setMarcoActivo(
                    marco != null && !"marco_default".equals(marco)
            );

        } else {

            lblAvatarEquipado.setText("Avatar predeterminado");
            lblMarcoEquipado.setText("Sin marco");
            avatarJugador.setMarcoActivo(false);
        }

        revalidate();
        repaint();
    }

    private String obtenerIniciales(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            return "J";
        }

        String[] partes = nombre.trim().split("\\s+");

        if (partes.length >= 2) {
            return (
                    partes[0].substring(0, 1)
                            + partes[1].substring(0, 1)
            ).toUpperCase();
        }

        return nombre.substring(0, 1).toUpperCase();
    }

    private String obtenerNombreCosmetico(
            String identificador,
            String predeterminado
    ) {

        if (identificador == null || identificador.isBlank()) {
            return predeterminado;
        }

        String nombre = identificador
                .replace(".png", "")
                .replace("_", " ");

        String[] palabras = nombre.split(" ");
        StringBuilder resultado = new StringBuilder();

        for (String palabra : palabras) {

            if (!resultado.isEmpty()) {
                resultado.append(" ");
            }

            resultado.append(
                    palabra.substring(0, 1).toUpperCase()
                            + palabra.substring(1)
            );
        }

        return resultado.toString();
    }

    // ==========================================
    // AVATAR CIRCULAR
    // ==========================================

    private class AvatarCircular extends JPanel {

        private String iniciales = "J";
        private boolean marcoActivo;

        public AvatarCircular() {
            setOpaque(false);
        }

        public void setIniciales(String iniciales) {
            this.iniciales = iniciales;
            repaint();
        }

        public void setMarcoActivo(boolean activo) {
            this.marcoActivo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int diametro = Math.min(getWidth(), getHeight()) - 5;
            int x = (getWidth() - diametro) / 2;
            int y = (getHeight() - diametro) / 2;

            g2.setColor(
                    marcoActivo ? ACENTO : new Color(75, 62, 112)
            );

            g2.fillOval(x, y, diametro, diametro);

            int margen = marcoActivo ? 5 : 2;

            g2.setColor(new Color(45, 35, 72));
            g2.fillOval(
                    x + margen,
                    y + margen,
                    diametro - margen * 2,
                    diametro - margen * 2
            );

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));

            FontMetrics fm = g2.getFontMetrics();

            int textoX = (getWidth() - fm.stringWidth(iniciales)) / 2;
            int textoY = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

            g2.drawString(iniciales, textoX, textoY);

            g2.dispose();
        }
    }

    // ==========================================
    // CONTENIDO PRINCIPAL
    // ==========================================

    private void construirContenido() {

        contenido.setBackground(FONDO);

        inicioJugadorPanel = new InicioJugadorPanel(motor);

        contenido.add(
                inicioJugadorPanel,
                "Inicio"
        );

        contenido.add(
                new PartidasPanel(
                        motor,
                        this::actualizarEstadisticasDashboard
                ),
                "Partidas"
        );

        contenido.add(
                new ComunidadesPanel(motor),
                "Comunidades"
        );

        mensajesPanel = new MensajesPanel(motor);

        contenido.add(
                mensajesPanel,
                "Mensajes"
        );

        recompensasPanel = new RecompensasPanel(motor);

        contenido.add(
                recompensasPanel,
                "Mis recompensas"
        );

        contenido.add(
                new PanelEconomia(facade, jugadorId),
                "Economía"
        );

        contenido.add(
                new PanelMercado(facade, jugadorId),
                "Mercado"
        );

        contenido.add(
                new PanelHistorialEconomico(facade, jugadorId),
                "Historial económico"
        );

        contenido.add(
                new RankingPanel(motor),
                "Ranking global"
        );

        contenido.add(
                new MiPerfilPanel(motor),
                "Mi perfil"
        );

        add(contenido, BorderLayout.CENTER);
    }

    // ==========================================
    // DASHBOARD
    // ==========================================

    private JPanel crearDashboard() {

        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(
                encabezado,
                BoxLayout.Y_AXIS
        ));

        JLabel etiqueta = new JLabel("PANEL DE CONTROL");
        etiqueta.setForeground(ACENTO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 11));

        JLabel titulo = new JLabel("Bienvenido a Game Core");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel subtitulo = new JLabel(
                "Disfruta de tus partidas y actividades multijugador."
        );
        subtitulo.setForeground(TEXTO_SECUNDARIO);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        encabezado.add(etiqueta);
        encabezado.add(Box.createVerticalStrut(12));
        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(8));
        encabezado.add(subtitulo);

        JPanel estadisticas = new JPanel(new GridLayout(1, 3, 18, 0));
        estadisticas.setOpaque(false);

        motor.actualizarRanking();

        int totalJugadores = motor.getJugadores().size();
        int totalPartidas = motor.getPartidas().size();
        int totalRanking = motor.getRanking().getEntradas().size();

        estadisticas.add(crearTarjeta(
                "JUGADORES",
                String.valueOf(totalJugadores),
                "Jugadores registrados"
        ));

        estadisticas.add(crearTarjeta(
                "PARTIDAS",
                String.valueOf(totalPartidas),
                "Partidas registradas"
        ));

        estadisticas.add(crearTarjeta(
                "RANKING",
                String.valueOf(totalRanking),
                "Jugadores clasificados"
        ));

        JPanel bienvenida = new JPanel();
        bienvenida.setBackground(PANEL);
        bienvenida.setLayout(new BoxLayout(
                bienvenida,
                BoxLayout.Y_AXIS
        ));
        bienvenida.setBorder(new EmptyBorder(25, 28, 25, 28));

        JLabel tituloBienvenida = new JLabel("Tu centro de operaciones");
        tituloBienvenida.setForeground(TEXTO);
        tituloBienvenida.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel textoBienvenida = new JLabel(
                "<html>Desde aquí podrás crear partidas, "
                        + "consultar rankings, participar en comunidades "
                        + "y administrar tus recompensas.<br><br>"
                        + "Selecciona un módulo en el menú lateral para comenzar.</html>"
        );

        textoBienvenida.setForeground(TEXTO_SECUNDARIO);
        textoBienvenida.setFont(new Font("SansSerif", Font.PLAIN, 14));

        bienvenida.add(tituloBienvenida);
        bienvenida.add(Box.createVerticalStrut(18));
        bienvenida.add(textoBienvenida);

        JPanel centro = new JPanel(new BorderLayout(0, 22));
        centro.setOpaque(false);
        centro.add(estadisticas, BorderLayout.NORTH);
        centro.add(bienvenida, BorderLayout.CENTER);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // TARJETAS DE ESTADÍSTICAS
    // ==========================================

    private JPanel crearTarjeta(
            String titulo,
            String valor,
            String descripcion
    ) {

        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(PANEL);
        tarjeta.setLayout(new BoxLayout(
                tarjeta,
                BoxLayout.Y_AXIS
        ));
        tarjeta.setBorder(new EmptyBorder(22, 20, 22, 20));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(TEXTO_SECUNDARIO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 11));

        JLabel numero = new JLabel(valor);
        numero.setForeground(ACENTO);
        numero.setFont(new Font("SansSerif", Font.BOLD, 32));

        switch (titulo) {
            case "JUGADORES" -> valorJugadores = numero;
            case "PARTIDAS" -> valorPartidas = numero;
            case "RANKING" -> valorRanking = numero;
        }

        JLabel detalle = new JLabel(descripcion);
        detalle.setForeground(TEXTO_SECUNDARIO);
        detalle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        tarjeta.add(etiqueta);
        tarjeta.add(Box.createVerticalStrut(15));
        tarjeta.add(numero);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(detalle);

        return tarjeta;
    }

    // ==========================================
    // NAVEGACIÓN
    // ==========================================

    private void mostrarSeccion(String seccion) {

        if (!botones.containsKey(seccion)) {
            return;
        }

        cardLayout.show(contenido, seccion);

        if ("Inicio".equals(seccion)
                && inicioJugadorPanel != null) {
            inicioJugadorPanel.actualizarDatos();
        }

        // Refrescar la información del jugador al navegar.
        actualizarTarjetaJugador();

        if ("Mensajes".equals(seccion)
                && mensajesPanel != null) {
            mensajesPanel.actualizarDatos();
        }

        for (Map.Entry<String, JButton> entrada : botones.entrySet()) {

            boolean seleccionado = entrada.getKey().equals(seccion);

            entrada.getValue().setBackground(
                    seleccionado ? ACENTO : SIDEBAR
            );

            entrada.getValue().setForeground(
                    seleccionado ? Color.WHITE : TEXTO_SECUNDARIO
            );

            entrada.getValue().setFont(
                    new Font(
                            "SansSerif",
                            seleccionado ? Font.BOLD : Font.PLAIN,
                            14
                    )
            );
        }
    }

    // ==========================================
    // ACTUALIZAR ESTADÍSTICAS
    // ==========================================

    private void actualizarEstadisticasDashboard() {

        motor.actualizarRanking();

        actualizarTarjetaJugador();

        for (Component componente : contenido.getComponents()) {

            if (componente instanceof InicioJugadorPanel) {
                ((InicioJugadorPanel) componente).actualizarDatos();
                break;
            }
        }
    }
    // ==========================================
// CERRAR SESIÓN
// ==========================================

    private void cerrarSesion() {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas cerrar tu sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        // Limpiar el jugador autenticado.
        motor.cerrarSesion();

        // Regresar a la ventana de acceso.
        AccesoWindow ventanaAcceso = new AccesoWindow(motor);
        ventanaAcceso.setVisible(true);

        // Cerrar la ventana principal sin terminar la aplicación.
        dispose();
    }
}


