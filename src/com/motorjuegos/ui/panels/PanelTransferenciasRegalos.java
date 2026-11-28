
package com.motorjuegos.ui.panels;

import com.motorjuegos.facade.MotorJuegoFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PanelTransferenciasRegalos extends JPanel {

    private final MotorJuegoFacade facade;
    private final long jugadorId;

    private final Color FONDO = new Color(18, 20, 30);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color ACENTO = new Color(139, 92, 246);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color SECUNDARIO = new Color(155, 163, 184);

    private JTextField receptorMonedas;
    private JTextField cantidadMonedas;

    private JTextField receptorRegalo;
    private JTextField articuloRegalo;
    private JTextField cantidadRegalo;

    public PanelTransferenciasRegalos(
            MotorJuegoFacade facade,
            long jugadorId
    ) {
        this.facade = facade;
        this.jugadorId = jugadorId;

        setLayout(new GridBagLayout());
        setBackground(FONDO);
        setBorder(new EmptyBorder(30, 35, 30, 35));

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel contenedor = new JPanel();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.setBackground(FONDO);

        JLabel titulo = new JLabel("Transferencias y regalos");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel subtitulo = new JLabel(
                "Comparte tus monedas y artículos con otros jugadores."
        );
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        contenedor.add(titulo);
        contenedor.add(Box.createVerticalStrut(8));
        contenedor.add(subtitulo);
        contenedor.add(Box.createVerticalStrut(30));

        contenedor.add(crearPanelMonedas());
        contenedor.add(Box.createVerticalStrut(22));
        contenedor.add(crearPanelRegalos());

        add(contenedor);
    }

    private JPanel crearPanelMonedas() {

        JPanel panel = crearTarjeta();

        JLabel titulo = crearTitulo("Transferir monedas");

        receptorMonedas = crearCampo("ID del jugador receptor");
        cantidadMonedas = crearCampo("Cantidad de monedas");

        JButton transferir = crearBoton("Enviar monedas");

        transferir.addActionListener(e -> transferirMonedas());

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(18));
        panel.add(crearEtiqueta("Jugador receptor"));
        panel.add(receptorMonedas);
        panel.add(Box.createVerticalStrut(12));
        panel.add(crearEtiqueta("Cantidad"));
        panel.add(cantidadMonedas);
        panel.add(Box.createVerticalStrut(18));
        panel.add(transferir);

        return panel;
    }

    private JPanel crearPanelRegalos() {

        JPanel panel = crearTarjeta();

        JLabel titulo = crearTitulo("Enviar un artículo");

        receptorRegalo = crearCampo("ID del jugador receptor");
        articuloRegalo = crearCampo("ID del artículo");
        cantidadRegalo = crearCampo("Cantidad");

        JButton enviar = crearBoton("Enviar regalo");

        enviar.addActionListener(e -> enviarRegalo());

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(18));

        panel.add(crearEtiqueta("Jugador receptor"));
        panel.add(receptorRegalo);
        panel.add(Box.createVerticalStrut(12));

        panel.add(crearEtiqueta("Artículo"));
        panel.add(articuloRegalo);
        panel.add(Box.createVerticalStrut(12));

        panel.add(crearEtiqueta("Cantidad"));
        panel.add(cantidadRegalo);
        panel.add(Box.createVerticalStrut(18));

        panel.add(enviar);

        return panel;
    }

    private JPanel crearTarjeta() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private JLabel crearTitulo(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 19));
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        return etiqueta;
    }

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(SECUNDARIO);
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        return etiqueta;
    }

    private JTextField crearCampo(String placeholder) {

        JTextField campo = new JTextField();
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campo.setPreferredSize(new Dimension(300, 40));
        campo.setBackground(new Color(38, 43, 60));
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 70, 90)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        campo.setToolTipText(placeholder);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);

        return campo;
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setBackground(ACENTO);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(12, 22, 12, 22));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);

        return boton;
    }

    private void transferirMonedas() {

        try {
            long receptor = Long.parseLong(
                    receptorMonedas.getText().trim()
            );

            long cantidad = Long.parseLong(
                    cantidadMonedas.getText().trim()
            );

            facade.transferirMonedas(
                    jugadorId,
                    receptor,
                    cantidad
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Transferencia realizada correctamente.",
                    "Transferencia exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            receptorMonedas.setText("");
            cantidadMonedas.setText("");

        } catch (NumberFormatException e) {

            mostrarError("Introduce un ID y una cantidad válidos.");

        } catch (Exception e) {

            mostrarError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "No se pudo realizar la transferencia."
            );
        }
    }

    private void enviarRegalo() {

        try {
            long receptor = Long.parseLong(
                    receptorRegalo.getText().trim()
            );

            long articulo = Long.parseLong(
                    articuloRegalo.getText().trim()
            );

            int cantidad = Integer.parseInt(
                    cantidadRegalo.getText().trim()
            );

            facade.enviarRegalo(
                    jugadorId,
                    receptor,
                    articulo,
                    cantidad
            );

            JOptionPane.showMessageDialog(
                    this,
                    "El artículo se ha enviado correctamente.",
                    "Regalo enviado",
                    JOptionPane.INFORMATION_MESSAGE
            );

            receptorRegalo.setText("");
            articuloRegalo.setText("");
            cantidadRegalo.setText("");

        } catch (NumberFormatException e) {

            mostrarError("Introduce IDs y cantidades válidos.");

        } catch (Exception e) {

            mostrarError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "No se pudo enviar el regalo."
            );
        }
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Operación no realizada",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
