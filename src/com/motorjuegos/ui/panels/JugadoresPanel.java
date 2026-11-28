
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.jugador.Jugador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;



public class JugadoresPanel extends JPanel {

    private final MotorJuego motor;
    private final Runnable alCambiarDatos;
    private DefaultTableModel modelo;
    private JTable tabla;

    private final Color FONDO = new Color(18, 20, 30);
    private final Color PANEL = new Color(29, 33, 48);
    private final Color TEXTO = new Color(240, 242, 250);
    private final Color SECUNDARIO = new Color(155, 163, 184);
    private final Color ACENTO = new Color(139, 92, 246);

    public JugadoresPanel(MotorJuego motor, Runnable alCambiarDatos) {

        this.motor = motor;
        this.alCambiarDatos = alCambiarDatos;

        setLayout(new BorderLayout(0, 20));
        setBackground(FONDO);
        setBorder(new EmptyBorder(30, 35, 30, 35));

        construirInterfaz();
        actualizarTabla();
    }

    private void construirInterfaz() {

        // ==========================================
        // ENCABEZADO
        // ==========================================

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Gestión de jugadores");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitulo = new JLabel(
                "Registra y consulta los jugadores del sistema."
        );
        subtitulo.setForeground(SECUNDARIO);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(8));
        titulos.add(subtitulo);

        JButton agregar = new JButton("+ Registrar jugador");
        agregar.setBackground(ACENTO);
        agregar.setForeground(Color.WHITE);
        agregar.setFocusPainted(false);
        agregar.setFont(new Font("SansSerif", Font.BOLD, 13));
        agregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        agregar.setBorder(new EmptyBorder(12, 18, 12, 18));

        agregar.addActionListener(e -> registrarJugador());

        encabezado.add(titulos, BorderLayout.WEST);
        encabezado.add(agregar, BorderLayout.EAST);


        // ==========================================
        // TABLA DE JUGADORES
        // ==========================================

        String[] columnas = {
                "ID",
                "Nombre de usuario",
                "Correo",
                "Partidas",
                "Victorias",
                "Derrotas",
                "Puntos",
                "Acciones"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };

        tabla = new JTable(modelo);

        tabla.setBackground(PANEL);
        tabla.setForeground(TEXTO);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setRowHeight(38);
        tabla.setGridColor(new Color(45, 50, 68));
        tabla.setSelectionBackground(ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFillsViewportHeight(true);


        // ==========================================
        // ESTILO DEL ENCABEZADO DE LA TABLA
        // ==========================================

        tabla.getTableHeader().setBackground(
                new Color(38, 43, 60)
        );

        tabla.getTableHeader().setForeground(TEXTO);

        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tabla.getTableHeader().setPreferredSize(
                new Dimension(0, 40)
        );


        // ==========================================
        // BOTÓN ELIMINAR - APARIENCIA
        // ==========================================

        tabla.getColumn("Acciones").setCellRenderer(
                new javax.swing.table.TableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {

                        JButton boton = new JButton("Eliminar");

                        boton.setBackground(new Color(220, 65, 85));
                        boton.setForeground(Color.WHITE);
                        boton.setFocusPainted(false);
                        boton.setFont(
                                new Font("SansSerif", Font.BOLD, 11)
                        );
                        boton.setCursor(
                                new Cursor(Cursor.HAND_CURSOR)
                        );

                        return boton;
                    }
                }
        );


        // ==========================================
        // BOTÓN ELIMINAR - FUNCIONALIDAD
        // ==========================================

        tabla.getColumn("Acciones").setCellEditor(
                new javax.swing.DefaultCellEditor(new JCheckBox()) {

                    private final JButton boton = new JButton("Eliminar");
                    private Long jugadorId;

                    {
                        boton.setBackground(new Color(220, 65, 85));
                        boton.setForeground(Color.WHITE);
                        boton.setFocusPainted(false);
                        boton.setFont(
                                new Font("SansSerif", Font.BOLD, 11)
                        );
                        boton.setCursor(
                                new Cursor(Cursor.HAND_CURSOR)
                        );

                        boton.addActionListener(e -> {

                            if (jugadorId != null) {

                                boolean eliminado =
                                        motor.eliminarJugador(jugadorId);

                                fireEditingStopped();

                                if (eliminado) {

                                    actualizarTabla();
                                    alCambiarDatos.run();

                                } else {

                                    JOptionPane.showMessageDialog(
                                            JugadoresPanel.this,
                                            "No se pudo eliminar el jugador.",
                                            "Error",
                                            JOptionPane.ERROR_MESSAGE
                                    );
                                }
                            }
                        });
                    }

                    @Override
                    public Component getTableCellEditorComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            int row,
                            int column) {

                        jugadorId = ((Number) table.getValueAt(row, 0))
                                .longValue();

                        return boton;
                    }
                }
        );


        // ==========================================
        // PANEL DE LA TABLA
        // ==========================================

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(PANEL);

        JPanel tablaPanel = new JPanel(new BorderLayout());
        tablaPanel.setBackground(PANEL);
        tablaPanel.add(scroll, BorderLayout.CENTER);


        // ==========================================
        // BOTÓN ACTUALIZAR
        // ==========================================

        JButton actualizar = new JButton("Actualizar lista");

        actualizar.setBackground(new Color(38, 43, 60));
        actualizar.setForeground(TEXTO);
        actualizar.setFocusPainted(false);
        actualizar.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        actualizar.addActionListener(e -> actualizarTabla());

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(actualizar);


        // ==========================================
        // AGREGAR COMPONENTES
        // ==========================================

        add(encabezado, BorderLayout.NORTH);
        add(tablaPanel, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    // ==========================================
    // REGISTRAR JUGADOR
    // ==========================================

    private void registrarJugador() {

        JTextField nombreCampo = new JTextField(20);
        JTextField correoCampo = new JTextField(20);

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 8));

        formulario.add(new JLabel("Nombre de usuario:"));
        formulario.add(nombreCampo);

        formulario.add(new JLabel("Correo electrónico:"));
        formulario.add(correoCampo);

        int resultado = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Registrar nuevo jugador",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = nombreCampo.getText().trim();
        String correo = correoCampo.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debes completar el nombre y el correo.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduce un correo electrónico válido.",
                    "Correo inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean correoExiste = motor.getJugadores().stream()
                .anyMatch(j -> j.getCorreo().equalsIgnoreCase(correo));

        if (correoExiste) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ya existe un jugador registrado con ese correo.",
                    "Jugador duplicado",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        long siguienteId = motor.getJugadores().stream()
                .mapToLong(Jugador::getId)
                .max()
                .orElse(0L) + 1;

        Jugador jugador = new Jugador(
                siguienteId,
                nombre,
                correo
        );

        motor.registrarJugador(jugador);

        actualizarTabla();
        alCambiarDatos.run();

        JOptionPane.showMessageDialog(
                this,
                "El jugador se registró correctamente.",
                "Registro exitoso",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // ACTUALIZAR TABLA
    // ==========================================

    public void actualizarTabla() {

        modelo.setRowCount(0);

        for (Jugador jugador : motor.getJugadores()) {

            modelo.addRow(new Object[]{
                    jugador.getId(),
                    jugador.getNombreUsuario(),
                    jugador.getCorreo(),
                    jugador.getEstadisticas().getPartidasJugadas(),
                    jugador.getEstadisticas().getVictorias(),
                    jugador.getEstadisticas().getDerrotas(),
                    jugador.getEstadisticas().getPuntos(),
                    "Eliminar"
            });
        }
    }
}
