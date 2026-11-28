
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.jugador.Perfil;
import com.motorjuegos.economia.Articulo;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MiPerfilPanel extends JPanel {

    private final MotorJuego motor;
    private final InventarioDAO inventarioDAO;

    private final Color FONDO = new Color(18, 20, 30);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color ACENTO = new Color(139, 92, 246);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color SECUNDARIO = new Color(155, 163, 184);

    private JTextField campoNombre;
    private JTextField campoCorreo;
    private JTextArea campoDescripcion;

    private JComboBox<CosmeticoOpcion> selectorAvatar;
    private JComboBox<CosmeticoOpcion> selectorMarco;
    private JComboBox<CosmeticoOpcion> selectorFondo;

    private JLabel vistaAvatar;

    public MiPerfilPanel(MotorJuego motor) {

        this.motor = motor;
        this.inventarioDAO = new InventarioDAO();

        setLayout(new BorderLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(35, 40, 35, 40));

        construirInterfaz();
        cargarDatos();
    }


    private void construirInterfaz() {

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Mi perfil");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel subtitulo = new JLabel(
                "Personaliza la información que otros jugadores verán."
        );
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(8));
        encabezado.add(subtitulo);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(PANEL);
        formulario.setBorder(new EmptyBorder(30, 35, 30, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.anchor = GridBagConstraints.WEST;

        vistaAvatar = new JLabel("Personalización del perfil");
        vistaAvatar.setForeground(ACENTO);
        vistaAvatar.setFont(new Font("SansSerif", Font.BOLD, 18));

        agregarFila(formulario, gbc, "Nombre público:");

        campoNombre = new JTextField(25);
        estilizarCampo(campoNombre);
        formulario.add(campoNombre, gbc);
        gbc.gridy++;

        agregarFila(formulario, gbc, "Correo electrónico:");

        campoCorreo = new JTextField(25);
        estilizarCampo(campoCorreo);
        campoCorreo.setEditable(false);
        campoCorreo.setForeground(SECUNDARIO);
        formulario.add(campoCorreo, gbc);
        gbc.gridy++;

        agregarFila(formulario, gbc, "Avatar:");

        selectorAvatar = crearSelector();
        formulario.add(selectorAvatar, gbc);
        gbc.gridy++;

        agregarFila(formulario, gbc, "Marco del perfil:");

        selectorMarco = crearSelector();
        formulario.add(selectorMarco, gbc);
        gbc.gridy++;

        agregarFila(formulario, gbc, "Fondo del perfil:");

        selectorFondo = crearSelector();
        formulario.add(selectorFondo, gbc);
        gbc.gridy++;

        formulario.add(vistaAvatar, gbc);
        gbc.gridy++;

        agregarFila(formulario, gbc, "Descripción:");

        campoDescripcion = new JTextArea(5, 25);
        campoDescripcion.setLineWrap(true);
        campoDescripcion.setWrapStyleWord(true);
        campoDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campoDescripcion.setBackground(FONDO);
        campoDescripcion.setForeground(TEXTO);
        campoDescripcion.setCaretColor(TEXTO);
        campoDescripcion.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollDescripcion = new JScrollPane(campoDescripcion);
        scrollDescripcion.setPreferredSize(new Dimension(400, 110));
        scrollDescripcion.setBorder(
                BorderFactory.createLineBorder(new Color(55, 60, 78))
        );
        formulario.add(scrollDescripcion, gbc);
        gbc.gridy++;

        JButton guardar = new JButton("Guardar cambios");
        guardar.setFont(new Font("SansSerif", Font.BOLD, 14));
        guardar.setForeground(Color.WHITE);
        guardar.setBackground(ACENTO);
        guardar.setFocusPainted(false);
        guardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        guardar.setBorder(new EmptyBorder(12, 22, 12, 22));
        guardar.addActionListener(e -> guardarCambios());

        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formulario.add(guardar, gbc);

        selectorAvatar.addActionListener(e -> actualizarVista());
        selectorMarco.addActionListener(e -> actualizarVista());
        selectorFondo.addActionListener(e -> actualizarVista());

        JPanel contenido = new JPanel(new BorderLayout(0, 25));
        contenido.setBackground(FONDO);
        contenido.setBorder(new EmptyBorder(35, 40, 35, 40));

        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(formulario, BorderLayout.CENTER);

        // Barra de desplazamiento de todo el perfil.
        JScrollPane scrollPerfil = new JScrollPane(contenido);

        scrollPerfil.setBorder(null);
        scrollPerfil.setBackground(FONDO);
        scrollPerfil.getViewport().setBackground(FONDO);

        scrollPerfil.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPerfil.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPerfil.getVerticalScrollBar().setUnitIncrement(18);

        add(scrollPerfil, BorderLayout.CENTER);
    }


    private JComboBox<CosmeticoOpcion> crearSelector() {

        JComboBox<CosmeticoOpcion> selector = new JComboBox<>();

        selector.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selector.setBackground(FONDO);
        selector.setForeground(TEXTO);

        return selector;
    }

    private void agregarFila(
            JPanel panel,
            GridBagConstraints gbc,
            String texto
    ) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));

        panel.add(etiqueta, gbc);
        gbc.gridy++;
    }

    private void estilizarCampo(JTextField campo) {

        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBackground(FONDO);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );
    }

    private void cargarDatos() {

        Jugador jugador = motor.getJugadorAutenticado();

        if (jugador == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay un jugador autenticado."
            );
            return;
        }

        Perfil perfil = jugador.getPerfil();

        campoNombre.setText(perfil.getNombre());
        campoCorreo.setText(jugador.getCorreo());
        campoDescripcion.setText(perfil.getDescripcion());

        cargarCosmeticos(jugador);

        seleccionarValor(selectorAvatar, perfil.getAvatar());
        seleccionarValor(selectorMarco, perfil.getMarco());
        seleccionarValor(selectorFondo, perfil.getFondo());

        actualizarVista();
    }


    private void cargarCosmeticos(Jugador jugador) {

        selectorAvatar.removeAllItems();
        selectorMarco.removeAllItems();
        selectorFondo.removeAllItems();

        // Opciones predeterminadas.
        selectorAvatar.addItem(
                new CosmeticoOpcion("default.png", "Avatar predeterminado")
        );

        selectorMarco.addItem(
                new CosmeticoOpcion("marco_default", "Sin marco")
        );

        selectorFondo.addItem(
                new CosmeticoOpcion("fondo_default", "Fondo predeterminado")
        );

        // AVATARES GRATUITOS.
        agregarOpcion(selectorAvatar,
                "avatar_guerrero.png", "Guerrero");

        agregarOpcion(selectorAvatar,
                "avatar_ninja.png", "Ninja");

        agregarOpcion(selectorAvatar,
                "avatar_robot.png", "Robot");

        // MARCOS GRATUITOS.
        agregarOpcion(selectorMarco,
                "marco_bronce.png", "Marco de bronce");

        agregarOpcion(selectorMarco,
                "marco_plata.png", "Marco de plata");

        agregarOpcion(selectorMarco,
                "marco_oro.png", "Marco de oro");

        // FONDOS GRATUITOS.
        agregarOpcion(selectorFondo,
                "fondo_espacial.png", "Fondo espacial");

        agregarOpcion(selectorFondo,
                "fondo_neon.png", "Fondo neón");

        agregarOpcion(selectorFondo,
                "fondo_fuego.png", "Fondo de fuego");

        // Conservar los cosméticos comprados o recibidos.
        try (Connection conexion = ConexionBD.conectar()) {

            List<InventarioDAO.EntradaInventario> entradas =
                    inventarioDAO.obtenerPorJugador(
                            conexion,
                            jugador.getId()
                    );

            for (InventarioDAO.EntradaInventario entrada : entradas) {

                Articulo articulo = entrada.articulo();

                if (entrada.cantidad() <= 0) {
                    continue;
                }

                String categoria = articulo.getCategoria();
                String identificador = articulo.getImagen();

                if (identificador == null || identificador.isBlank()) {
                    continue;
                }

                if ("AVATAR".equalsIgnoreCase(categoria)) {
                    agregarOpcion(
                            selectorAvatar,
                            identificador,
                            articulo.getNombre()
                    );

                } else if ("MARCO".equalsIgnoreCase(categoria)) {
                    agregarOpcion(
                            selectorMarco,
                            identificador,
                            articulo.getNombre()
                    );

                } else if ("FONDO".equalsIgnoreCase(categoria)) {
                    agregarOpcion(
                            selectorFondo,
                            identificador,
                            articulo.getNombre()
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar el inventario de cosméticos:\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void agregarOpcion(
            JComboBox<CosmeticoOpcion> selector,
            String valor,
            String nombre
    ) {

        for (int i = 0; i < selector.getItemCount(); i++) {

            if (selector.getItemAt(i).getValor().equals(valor)) {
                return;
            }
        }

        selector.addItem(new CosmeticoOpcion(valor, nombre));
    }


    private void seleccionarValor(
            JComboBox<CosmeticoOpcion> selector,
            String valor
    ) {

        for (int i = 0; i < selector.getItemCount(); i++) {

            CosmeticoOpcion opcion = selector.getItemAt(i);

            if (opcion.getValor().equals(valor)) {
                selector.setSelectedIndex(i);
                return;
            }
        }

        selector.setSelectedIndex(0);
    }
    private ImageIcon cargarImagen(String ruta, int ancho, int alto) {

        java.net.URL recurso = getClass().getResource(ruta);

        if (recurso == null) {
            return null;
        }

        ImageIcon original = new ImageIcon(recurso);

        Image imagen = original.getImage().getScaledInstance(
                ancho,
                alto,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(imagen);
    }


    private ImageIcon cargarCosmetico(
            String valor,
            String carpeta,
            int ancho,
            int alto
    ) {

        if (valor == null
                || valor.isBlank()
                || valor.equals("marco_default")
                || valor.equals("fondo_default")) {
            return null;
        }

        String ruta = valor.startsWith("/imagenes/")
                ? valor
                : "/imagenes/" + carpeta + "/" + valor;

        return cargarImagen(ruta, ancho, alto);
    }


    private void actualizarVista() {

        CosmeticoOpcion avatar =
                (CosmeticoOpcion) selectorAvatar.getSelectedItem();

        CosmeticoOpcion marco =
                (CosmeticoOpcion) selectorMarco.getSelectedItem();

        CosmeticoOpcion fondo =
                (CosmeticoOpcion) selectorFondo.getSelectedItem();

        if (avatar == null || marco == null || fondo == null) {
            return;
        }

        int tamaño = 180;

        // Lienzo donde se combinarán las tres imágenes.
        java.awt.image.BufferedImage composicion =
                new java.awt.image.BufferedImage(
                        tamaño,
                        tamaño,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D g = composicion.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        // Fondo.
        ImageIcon imagenFondo = cargarCosmetico(
                fondo.getValor(),
                "fondos",
                tamaño,
                tamaño
        );

        if (imagenFondo != null) {
            g.drawImage(imagenFondo.getImage(), 0, 0, null);
        }

        // Avatar.
        ImageIcon imagenAvatar = cargarCosmetico(
                avatar.getValor(),
                "avatares",
                120,
                120
        );

        if (imagenAvatar != null) {
            g.drawImage(
                    imagenAvatar.getImage(),
                    30,
                    30,
                    null
            );
        }

        // Marco superpuesto.
        ImageIcon imagenMarco = cargarCosmetico(
                marco.getValor(),
                "marcos",
                tamaño,
                tamaño
        );

        if (imagenMarco != null) {
            g.drawImage(imagenMarco.getImage(), 0, 0, null);
        }

        g.dispose();

        vistaAvatar.setText(
                "Avatar: " + avatar.getNombre()
                        + " | Marco: " + marco.getNombre()
                        + " | Fondo: " + fondo.getNombre()
        );

        vistaAvatar.setIcon(new ImageIcon(composicion));
        vistaAvatar.setHorizontalTextPosition(SwingConstants.CENTER);
        vistaAvatar.setVerticalTextPosition(SwingConstants.BOTTOM);
        vistaAvatar.setIconTextGap(12);
    }


    private void guardarCambios() {

        Jugador jugador = motor.getJugadorAutenticado();

        if (jugador == null) {
            return;
        }

        String nombre = campoNombre.getText().trim();
        String descripcion = campoDescripcion.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El nombre público no puede estar vacío."
            );
            return;
        }

        if (nombre.length() > 40) {
            JOptionPane.showMessageDialog(
                    this,
                    "El nombre público no puede superar 40 caracteres."
            );
            return;
        }

        if (descripcion.length() > 250) {
            JOptionPane.showMessageDialog(
                    this,
                    "La descripción no puede superar 250 caracteres."
            );
            return;
        }

        CosmeticoOpcion avatar =
                (CosmeticoOpcion) selectorAvatar.getSelectedItem();

        CosmeticoOpcion marco =
                (CosmeticoOpcion) selectorMarco.getSelectedItem();

        CosmeticoOpcion fondo =
                (CosmeticoOpcion) selectorFondo.getSelectedItem();

        if (avatar == null || marco == null || fondo == null) {
            return;
        }

        Perfil perfil = jugador.getPerfil();

        perfil.actualizar(
                nombre,
                avatar.getValor(),
                descripcion
        );

        perfil.setMarco(marco.getValor());
        perfil.setFondo(fondo.getValor());

        motor.actualizarJugador(jugador);

        JOptionPane.showMessageDialog(
                this,
                "Tu perfil se ha actualizado correctamente."
        );
    }

    private static class CosmeticoOpcion {

        private final String valor;
        private final String nombre;

        public CosmeticoOpcion(String valor, String nombre) {
            this.valor = valor;
            this.nombre = nombre;
        }

        public String getValor() {
            return valor;
        }

        public String getNombre() {
            return nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }
}
