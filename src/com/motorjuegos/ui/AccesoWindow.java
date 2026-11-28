
package com.motorjuegos.ui;

import com.motorjuegos.MotorJuego;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.motorjuegos.jugador.Jugador;

public class AccesoWindow extends JFrame {

    private final MotorJuego motor;

    private final Color FONDO = new Color(20, 20, 30);
    private final Color PANEL = new Color(30, 30, 45);
    private final Color ACENTO = new Color(145, 95, 255);
    private final Color TEXTO = new Color(240, 240, 250);
    private final Color SECUNDARIO = new Color(165, 165, 185);

    private JTextField campoCorreo;
    private JPasswordField campoContrasena;

    private JTextField campoUsuarioRegistro;
    private JTextField campoCorreoRegistro;
    private JPasswordField campoContrasenaRegistro;
    private JPasswordField campoConfirmarRegistro;

    private CardLayout cardLayout;
    private JPanel panelCentral;

    public AccesoWindow(MotorJuego motor) {
        this.motor = motor;

        setTitle("Motor de Juegos | Acceso");
        setSize(950, 650);
        setMinimumSize(new Dimension(750, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(FONDO);
        principal.setBorder(new EmptyBorder(25, 45, 25, 45));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("GAME HUB");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Tu espacio para jugar, competir y conectar"
        );
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(8));
        encabezado.add(subtitulo);

        cardLayout = new CardLayout();
        panelCentral = new JPanel(cardLayout);
        panelCentral.setOpaque(false);

        panelCentral.add(crearPanelLogin(), "LOGIN");
        panelCentral.add(crearPanelRegistro(), "REGISTRO");

        principal.add(encabezado, BorderLayout.NORTH);
        principal.add(panelCentral, BorderLayout.CENTER);

        add(principal);
    }

    private JPanel crearPanelLogin() {

        JPanel panel = crearTarjeta();

        JLabel titulo = crearTitulo("Bienvenido de nuevo");
        JLabel descripcion = crearDescripcion(
                "Inicia sesión para continuar jugando."
        );

        campoCorreo = crearCampoTexto("Correo electrónico");
        campoContrasena = crearCampoContrasena("Contraseña");

        JButton botonLogin = crearBoton("Iniciar sesión");
        botonLogin.addActionListener(e -> iniciarSesion());
        JButton botonIrRegistro = crearBotonSecundario(
                "¿No tienes cuenta? Crear una"
        );

        botonIrRegistro.addActionListener(e ->
                cardLayout.show(panelCentral, "REGISTRO")
        );


        panel.add(titulo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(descripcion);
        panel.add(Box.createVerticalStrut(25));

        panel.add(crearEtiqueta("Correo electrónico"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(campoCorreo);
        panel.add(Box.createVerticalStrut(16));

        panel.add(crearEtiqueta("Contraseña"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(campoContrasena);
        panel.add(Box.createVerticalStrut(25));

        panel.add(botonLogin);
        panel.add(Box.createVerticalStrut(12));
        panel.add(botonIrRegistro);

        return panel;
    }

    private JPanel crearPanelRegistro() {

        JPanel panel = crearTarjeta();

        JLabel titulo = crearTitulo("Crea tu cuenta");
        JLabel descripcion = crearDescripcion(
                "Únete a la comunidad y comienza a jugar."
        );

        campoUsuarioRegistro = crearCampoTexto("Nombre de usuario");
        campoCorreoRegistro = crearCampoTexto("Correo electrónico");
        campoContrasenaRegistro = crearCampoContrasena("Contraseña");
        campoConfirmarRegistro = crearCampoContrasena(
                "Confirmar contraseña"
        );

        JButton botonRegistro = crearBoton("Crear cuenta");
        botonRegistro.addActionListener(e -> registrarCuenta());

        JButton botonVolver = crearBotonSecundario(
                "Ya tengo una cuenta"
        );

        botonVolver.addActionListener(e ->
                cardLayout.show(panelCentral, "LOGIN")
        );


        panel.add(titulo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(descripcion);
        panel.add(Box.createVerticalStrut(18));

        panel.add(crearEtiqueta("Nombre de usuario"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(campoUsuarioRegistro);
        panel.add(Box.createVerticalStrut(10));

        panel.add(crearEtiqueta("Correo electrónico"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(campoCorreoRegistro);
        panel.add(Box.createVerticalStrut(10));

        panel.add(crearEtiqueta("Contraseña"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(campoContrasenaRegistro);
        panel.add(Box.createVerticalStrut(10));

        panel.add(crearEtiqueta("Confirmar contraseña"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(campoConfirmarRegistro);
        panel.add(Box.createVerticalStrut(18));

        panel.add(botonRegistro);
        panel.add(Box.createVerticalStrut(10));
        panel.add(botonVolver);

        return panel;
    }



    private JPanel crearTarjeta() {

        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(PANEL);
        tarjeta.setBorder(new EmptyBorder(30, 40, 30, 40));
        tarjeta.setPreferredSize(new Dimension(430, 500));
        tarjeta.setMaximumSize(new Dimension(430, 500));

        JPanel contenedor = new JPanel(new GridBagLayout());
        contenedor.setOpaque(false);
        contenedor.add(tarjeta);

        // La tarjeta será el panel donde agregaremos los componentes.
        return tarjeta;
    }


    private JLabel crearTitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 23));
        label.setForeground(TEXTO);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JLabel crearDescripcion(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(SECUNDARIO);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JTextField crearCampoTexto(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBackground(FONDO);
        campo.setCaretColor(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 65, 85)),
                new EmptyBorder(11, 12, 11, 12)
        ));
        campo.setMaximumSize(new Dimension(350, 43));
        campo.setPreferredSize(new Dimension(350, 43));
        campo.setToolTipText(placeholder);
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        return campo;
    }

    private JPasswordField crearCampoContrasena(String placeholder) {
        JPasswordField campo = new JPasswordField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBackground(FONDO);
        campo.setCaretColor(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 65, 85)),
                new EmptyBorder(11, 12, 11, 12)
        ));
        campo.setMaximumSize(new Dimension(350, 43));
        campo.setPreferredSize(new Dimension(350, 43));
        campo.setToolTipText(placeholder);
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);
        return campo;
    }


    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setBackground(ACENTO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setMaximumSize(new Dimension(350, 45));
        boton.setPreferredSize(new Dimension(350, 45));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        return boton;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        boton.setForeground(SECUNDARIO);
        boton.setBackground(PANEL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        return boton;
    }


    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiqueta.setForeground(TEXTO);
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiqueta.setMaximumSize(new Dimension(350, 22));
        return etiqueta;
    }


    private void iniciarSesion() {

        String correo = campoCorreo.getText().trim();
        char[] contrasena = campoContrasena.getPassword();

        try {
            Jugador jugador = motor.iniciarSesion(correo, contrasena);

            if (jugador == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "El correo o la contraseña son incorrectos.",
                        "Error de acceso",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "¡Bienvenido, " + jugador.getNombreUsuario() + "!",
                    "Inicio de sesión exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            MainWindow ventana = new MainWindow(motor);
            ventana.setVisible(true);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible iniciar sesión: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();

        } finally {
            java.util.Arrays.fill(contrasena, '\0');
            campoContrasena.setText("");
        }
    }

    private void registrarCuenta() {

        String usuario = campoUsuarioRegistro.getText().trim();
        String correo = campoCorreoRegistro.getText().trim();

        char[] contrasena = campoContrasenaRegistro.getPassword();
        char[] confirmar = campoConfirmarRegistro.getPassword();

        try {

            if (usuario.isBlank() || correo.isBlank()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Completa el nombre de usuario y el correo."
                );
                return;
            }

            if (!correo.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                JOptionPane.showMessageDialog(
                        this,
                        "Introduce un correo electrónico válido."
                );
                return;
            }

            if (!java.util.Arrays.equals(contrasena, confirmar)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Las contraseñas no coinciden."
                );
                return;
            }

            Jugador jugador = motor.registrarCuenta(
                    usuario,
                    correo,
                    contrasena
            );

            JOptionPane.showMessageDialog(
                    this,
                    "¡Cuenta creada correctamente!\nYa puedes iniciar sesión.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            campoCorreo.setText(correo);
            campoContrasena.setText("");
            cardLayout.show(panelCentral, "LOGIN");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Datos incorrectos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible crear la cuenta: " + e.getMessage(),
                    "Error de registro",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();

        } finally {
            java.util.Arrays.fill(contrasena, '\0');
            java.util.Arrays.fill(confirmar, '\0');

            campoContrasenaRegistro.setText("");
            campoConfirmarRegistro.setText("");
        }
    }


}

