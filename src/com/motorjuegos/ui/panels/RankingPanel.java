
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.ranking.EntradaRanking;
import com.motorjuegos.jugador.Jugador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RankingPanel extends JPanel {

    private final MotorJuego motor;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JLabel totalJugadores;
    private JLabel mejorPuntuacion;

    public RankingPanel(MotorJuego motor) {

        this.motor = motor;

        construirInterfaz();
        actualizarRanking();
    }

    private void construirInterfaz() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(24, 24, 32));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Encabezado
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Ranking Global");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        titulo.setForeground(Color.WHITE);

        JLabel descripcion = new JLabel(
                "Clasificación de jugadores según su puntuación"
        );
        descripcion.setForeground(new Color(170, 170, 185));
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(descripcion);

        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> actualizarRanking());

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(botonActualizar, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);

        // Estadísticas
        JPanel estadisticas = new JPanel(new GridLayout(1, 2, 15, 0));
        estadisticas.setOpaque(false);

        totalJugadores = new JLabel("0");
        mejorPuntuacion = new JLabel("0");

        estadisticas.add(
                crearTarjeta("Jugadores clasificados", totalJugadores)
        );

        estadisticas.add(
                crearTarjeta("Puntuación más alta", mejorPuntuacion)
        );

        // Tabla
        String[] columnas = {
                "Posición",
                "Jugador",
                "Puntos",
                "Partidas",
                "Victorias",
                "Derrotas"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(42);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabla);

        JPanel centro = new JPanel(new BorderLayout(0, 15));
        centro.setOpaque(false);

        centro.add(estadisticas, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {

        JPanel tarjeta = new JPanel(new BorderLayout(5, 10));
        tarjeta.setBackground(new Color(39, 39, 52));
        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(new Color(175, 175, 190));

        valor.setFont(new Font("SansSerif", Font.BOLD, 25));
        valor.setForeground(new Color(170, 130, 255));

        tarjeta.add(etiqueta, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);

        return tarjeta;
    }

    public void actualizarRanking() {

        motor.actualizarRanking();

        modelo.setRowCount(0);

        for (EntradaRanking entrada :
                motor.getRanking().getEntradas()) {

            Jugador jugador = entrada.getJugador();

            String posicion;

            switch (entrada.getPosicion()) {
                case 1:
                    posicion = "1°";
                    break;
                case 2:
                    posicion = "2°";
                    break;
                case 3:
                    posicion = "3°";
                    break;
                default:
                    posicion = entrada.getPosicion() + "°";
            }

            modelo.addRow(new Object[]{
                    posicion,
                    jugador.getNombreUsuario(),
                    entrada.getPuntuacion(),
                    jugador.getEstadisticas().getPartidasJugadas(),
                    jugador.getEstadisticas().getVictorias(),
                    jugador.getEstadisticas().getDerrotas()
            });
        }

        totalJugadores.setText(
                String.valueOf(modelo.getRowCount())
        );

        if (modelo.getRowCount() > 0) {

            mejorPuntuacion.setText(
                    String.valueOf(
                            modelo.getValueAt(0, 2)
                    )
            );

        } else {

            mejorPuntuacion.setText("0");
        }
    }
}
