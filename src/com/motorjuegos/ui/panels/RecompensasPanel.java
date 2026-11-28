
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.persistencia.RecompensaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RecompensasPanel extends JPanel {

    private static final Color FONDO = new Color(18, 20, 30);
    private static final Color TARJETA = new Color(29, 33, 48);
    private static final Color ACENTO = new Color(139, 92, 246);
    private static final Color TEXTO_SECUNDARIO =
            new Color(155, 163, 184);

    private final MotorJuego motor;

    private DefaultTableModel modelo;
    private JTable tabla;

    private JLabel totalRecompensas;
    private JLabel totalMonedas;
    private JLabel totalExperiencia;

    private final List<RecompensaDAO.RecompensaGuardada> recompensas =
            new ArrayList<>();

    public RecompensasPanel(MotorJuego motor) {

        this.motor = motor;

        setLayout(new BorderLayout(15, 15));
        setBackground(FONDO);

        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        construirInterfaz();
        cargarRecompensasGuardadas();
    }

    // =========================================
    // INTERFAZ PRINCIPAL
    // =========================================

    private void construirInterfaz() {

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Mis recompensas");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitulo = new JLabel(
                "Consulta los beneficios que has obtenido durante tus partidas."
        );
        subtitulo.setForeground(TEXTO_SECUNDARIO);

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 5));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);

        encabezado.add(textos, BorderLayout.WEST);

        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(
                e -> cargarRecompensasGuardadas()
        );

        encabezado.add(actualizar, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);

        // ESTADÍSTICAS
        JPanel estadisticas = new JPanel(
                new GridLayout(1, 3, 15, 0)
        );
        estadisticas.setOpaque(false);

        totalRecompensas = crearEstadistica(
                estadisticas,
                "Recompensas recibidas"
        );

        totalMonedas = crearEstadistica(
                estadisticas,
                "Monedas obtenidas históricamente"
        );

        totalExperiencia = crearEstadistica(
                estadisticas,
                "Experiencia obtenida históricamente"
        );

        // TABLA
        String[] columnas = {
                "Recompensa",
                "Tipo",
                "Cantidad",
                "Beneficio",
                "Fecha de entrega"
        };

        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(
                    int fila,
                    int columna
            ) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(40);
        tabla.setBackground(TARJETA);
        tabla.setForeground(Color.WHITE);
        tabla.setGridColor(new Color(65, 65, 80));
        tabla.setSelectionBackground(ACENTO);
        tabla.setSelectionForeground(Color.WHITE);

        tabla.getTableHeader().setBackground(ACENTO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(TARJETA);
        scroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(65, 65, 80)
                )
        );

        JLabel tituloTabla = new JLabel(
                "Historial de recompensas"
        );
        tituloTabla.setForeground(Color.WHITE);
        tituloTabla.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        JButton detalles = new JButton("Ver detalles");
        detalles.addActionListener(e -> verDetalles());

        JPanel acciones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        acciones.setOpaque(false);
        acciones.add(detalles);

        JPanel zonaTabla = new JPanel(new BorderLayout(0, 10));
        zonaTabla.setOpaque(false);

        zonaTabla.add(tituloTabla, BorderLayout.NORTH);
        zonaTabla.add(scroll, BorderLayout.CENTER);
        zonaTabla.add(acciones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setOpaque(false);

        contenido.add(estadisticas, BorderLayout.NORTH);
        contenido.add(zonaTabla, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);
    }

    // =========================================
    // TARJETAS DE ESTADÍSTICAS
    // =========================================

    private JLabel crearEstadistica(
            JPanel contenedor,
            String titulo
    ) {

        JPanel tarjeta = new JPanel(new BorderLayout(5, 10));
        tarjeta.setBackground(TARJETA);

        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 18, 18, 18
                )
        );

        JLabel nombre = new JLabel(titulo);
        nombre.setForeground(TEXTO_SECUNDARIO);

        JLabel valor = new JLabel("0");
        valor.setForeground(Color.WHITE);
        valor.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        tarjeta.add(nombre, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);

        contenedor.add(tarjeta);

        return valor;
    }

    // =========================================
    // CARGAR HISTORIAL PERSONAL
    // =========================================

    public void cargarRecompensasGuardadas() {

        try {

            recompensas.clear();
            modelo.setRowCount(0);

            recompensas.addAll(
                    motor.obtenerRecompensasDelJugador()
            );

            int monedas = 0;
            int experiencia = 0;

            for (var recompensa : recompensas) {

                String tipo = normalizarTipo(
                        recompensa.tipo()
                );

                String beneficio = recompensa.beneficio();

                if (beneficio == null
                        || beneficio.isBlank()) {
                    beneficio = "Sin beneficio adicional";
                }

                String fecha = recompensa.fechaEntrega();

                if (fecha == null || fecha.isBlank()) {
                    fecha = "No disponible";
                }

                modelo.addRow(new Object[]{
                        recompensa.nombre(),
                        tipo,
                        recompensa.cantidad(),
                        beneficio,
                        fecha
                });

                if ("MONEDAS".equals(tipo)) {
                    monedas += recompensa.cantidad();

                } else if ("EXPERIENCIA".equals(tipo)) {
                    experiencia += recompensa.cantidad();
                }
            }

            totalRecompensas.setText(
                    String.valueOf(recompensas.size())
            );

            totalMonedas.setText(
                    String.valueOf(monedas)
            );

            totalExperiencia.setText(
                    String.valueOf(experiencia)
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar tu historial de recompensas:\n"
                            + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // =========================================
    // NORMALIZAR TIPOS
    // =========================================

    private String normalizarTipo(String tipo) {

        if (tipo == null) {
            return "OTRO";
        }

        return tipo.trim().toUpperCase();
    }

    // =========================================
    // VER DETALLES
    // =========================================

    private void verDetalles() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una recompensa para consultar sus detalles."
            );
            return;
        }

        int indice = tabla.convertRowIndexToModel(fila);

        var recompensa = recompensas.get(indice);

        String detalles =
                "Recompensa: " + recompensa.nombre()
                        + "\nTipo: " + normalizarTipo(recompensa.tipo())
                        + "\nCantidad: " + recompensa.cantidad()
                        + "\nDescripción: " + recompensa.descripcion()
                        + "\nBeneficio: " + recompensa.beneficio()
                        + "\nFecha de entrega: " + recompensa.fechaEntrega();

        JOptionPane.showMessageDialog(
                this,
                detalles,
                "Detalles de recompensa",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}

