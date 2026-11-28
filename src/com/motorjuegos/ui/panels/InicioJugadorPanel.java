
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.jugador.Estadisticas;
import com.motorjuegos.jugador.Perfil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class InicioJugadorPanel extends JPanel {

    private final MotorJuego motor;

    private final Color FONDO = new Color(18, 20, 30);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color ACENTO = new Color(139, 92, 246);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color SECUNDARIO = new Color(155, 163, 184);

    private JLabel nombreJugador;
    private JLabel vistaAvatar;
    private JPanel tarjetaPerfil;
    private JLabel nombrePerfil;

    private JLabel partidas;
    private JLabel victorias;
    private JLabel derrotas;
    private JLabel puntos;
    private JLabel ratio;


    public InicioJugadorPanel(MotorJuego motor) {

        this.motor = motor;

        setLayout(new BorderLayout(0, 25));
        setBackground(FONDO);
        setBorder(new EmptyBorder(35, 40, 35, 40));

        construirInterfaz();
        actualizarDatos();
    }

    private void construirInterfaz() {

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel etiqueta = new JLabel("TU ESPACIO DE JUEGO");
        etiqueta.setForeground(ACENTO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));

        nombreJugador = new JLabel("Bienvenido");
        nombreJugador.setForeground(TEXTO);
        nombreJugador.setFont(new Font("SansSerif", Font.BOLD, 30));

        JLabel descripcion = new JLabel(
                "Aquí encontrarás tu progreso y actividad como jugador."
        );
        descripcion.setForeground(SECUNDARIO);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));

        encabezado.add(etiqueta);
        encabezado.add(Box.createVerticalStrut(12));
        encabezado.add(nombreJugador);
        encabezado.add(Box.createVerticalStrut(8));
        encabezado.add(descripcion);

        // Tarjeta visual del jugador.
        tarjetaPerfil = new JPanel(new BorderLayout(20, 0));
        tarjetaPerfil.setBackground(PANEL);
        tarjetaPerfil.setBorder(new EmptyBorder(20, 25, 20, 25));
        tarjetaPerfil.setPreferredSize(new Dimension(0, 190));

        vistaAvatar = new JLabel();
        vistaAvatar.setPreferredSize(new Dimension(150, 150));
        vistaAvatar.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel informacionPerfil = new JPanel();
        informacionPerfil.setOpaque(false);
        informacionPerfil.setLayout(
                new BoxLayout(informacionPerfil, BoxLayout.Y_AXIS)
        );

        JLabel tituloPerfil = new JLabel("TU PERFIL");
        tituloPerfil.setForeground(ACENTO);
        tituloPerfil.setFont(new Font("SansSerif", Font.BOLD, 12));

        informacionPerfil.add(Box.createVerticalGlue());
        informacionPerfil.add(tituloPerfil);
        informacionPerfil.add(Box.createVerticalStrut(12));
        nombrePerfil = new JLabel("Jugador");
        nombrePerfil.setForeground(TEXTO);
        nombrePerfil.setFont(new Font("SansSerif", Font.BOLD, 22));

        informacionPerfil.add(nombrePerfil);
        informacionPerfil.add(Box.createVerticalGlue());

        tarjetaPerfil.add(vistaAvatar, BorderLayout.WEST);
        tarjetaPerfil.add(informacionPerfil, BorderLayout.CENTER);

        JPanel estadisticas = new JPanel(new GridLayout(2, 2, 18, 18));
        estadisticas.setOpaque(false);

        partidas = new JLabel("0");
        victorias = new JLabel("0");
        derrotas = new JLabel("0");
        puntos = new JLabel("0");

        estadisticas.add(crearTarjeta("PARTIDAS JUGADAS", partidas));
        estadisticas.add(crearTarjeta("VICTORIAS", victorias));
        estadisticas.add(crearTarjeta("DERROTAS", derrotas));
        estadisticas.add(crearTarjeta("PUNTOS", puntos));

        JPanel resumen = new JPanel();
        resumen.setBackground(PANEL);
        resumen.setLayout(new BoxLayout(resumen, BoxLayout.Y_AXIS));
        resumen.setBorder(new EmptyBorder(25, 28, 25, 28));

        JLabel tituloResumen = new JLabel("Tu rendimiento");
        tituloResumen.setForeground(TEXTO);
        tituloResumen.setFont(new Font("SansSerif", Font.BOLD, 19));

        ratio = new JLabel("Porcentaje de victorias: 0%");
        ratio.setForeground(ACENTO);
        ratio.setFont(new Font("SansSerif", Font.BOLD, 15));

        resumen.add(tituloResumen);
        resumen.add(Box.createVerticalStrut(18));
        resumen.add(ratio);

        JPanel centro = new JPanel(new BorderLayout(0, 20));
        centro.setOpaque(false);

        JPanel contenidoSuperior = new JPanel();
        contenidoSuperior.setOpaque(false);
        contenidoSuperior.setLayout(
                new BoxLayout(contenidoSuperior, BoxLayout.Y_AXIS)
        );

        contenidoSuperior.add(tarjetaPerfil);
        contenidoSuperior.add(Box.createVerticalStrut(20));
        contenidoSuperior.add(estadisticas);

        centro.add(contenidoSuperior, BorderLayout.NORTH);
        centro.add(resumen, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {

        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(PANEL);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(SECUNDARIO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 11));

        valor.setForeground(ACENTO);
        valor.setFont(new Font("SansSerif", Font.BOLD, 32));

        tarjeta.add(etiqueta);
        tarjeta.add(Box.createVerticalStrut(15));
        tarjeta.add(valor);

        return tarjeta;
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

        if (valor == null || valor.isBlank()
                || valor.equals("marco_default")
                || valor.equals("fondo_default")) {
            return null;
        }

        String ruta = valor.startsWith("/imagenes/")
                ? valor
                : "/imagenes/" + carpeta + "/" + valor;

        return cargarImagen(ruta, ancho, alto);
    }

    private void actualizarVistaPerfil(Jugador jugador) {

        Perfil perfil = jugador.getPerfil();

        int tamaño = 150;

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
        ImageIcon fondo = cargarCosmetico(
                perfil.getFondo(),
                "fondos",
                tamaño,
                tamaño
        );

        if (fondo != null) {
            g.drawImage(fondo.getImage(), 0, 0, null);
        }

        // Avatar.
        ImageIcon avatar = cargarCosmetico(
                perfil.getAvatar(),
                "avatares",
                100,
                100
        );

        if (avatar != null) {
            g.drawImage(avatar.getImage(), 25, 25, null);
        }

        // Marco.
        ImageIcon marco = cargarCosmetico(
                perfil.getMarco(),
                "marcos",
                tamaño,
                tamaño
        );

        if (marco != null) {
            g.drawImage(marco.getImage(), 0, 0, null);
        }

        g.dispose();

        vistaAvatar.setIcon(new ImageIcon(composicion));
        nombrePerfil.setText(jugador.getPerfil().getNombre());
    }


    public void actualizarDatos() {

        Jugador jugador = motor.getJugadorAutenticado();

        if (jugador == null) {
            nombreJugador.setText("Sin sesión activa");
            return;
        }

        Estadisticas datos = jugador.getEstadisticas();

        actualizarVistaPerfil(jugador);

        nombreJugador.setText(
                "¡Bienvenido, " + jugador.getNombreUsuario() + "!"
        );

        partidas.setText(
                String.valueOf(datos.getPartidasJugadas())
        );

        victorias.setText(
                String.valueOf(datos.getVictorias())
        );

        derrotas.setText(
                String.valueOf(datos.getDerrotas())
        );

        puntos.setText(
                String.valueOf(datos.getPuntos())
        );

        ratio.setText(
                String.format(
                        "Porcentaje de victorias: %.1f%%",
                        datos.calcularRatioVictoria()
                )
        );
    }
}