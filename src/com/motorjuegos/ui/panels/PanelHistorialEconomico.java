
package com.motorjuegos.ui.panels;

import com.motorjuegos.facade.MotorJuegoFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PanelHistorialEconomico extends JPanel {

    private final MotorJuegoFacade facade;
    private final long jugadorId;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JLabel saldoLabel;
    private JLabel creditosLabel;
    private JLabel debitosLabel;
    private JLabel movimientosLabel;

    private JComboBox<String> filtroTipo;

    private final Color fondo = new Color(24, 20, 38);
    private final Color panelColor = new Color(37, 30, 56);
    private final Color morado = new Color(130, 91, 220);
    private final Color texto = new Color(240, 235, 250);
    private final Color textoSecundario = new Color(180, 170, 200);
    private final Color verde = new Color(105, 210, 155);
    private final Color rojo = new Color(240, 115, 125);

    public PanelHistorialEconomico(
            MotorJuegoFacade facade,
            long jugadorId
    ) {
        this.facade = facade;
        this.jugadorId = jugadorId;

        construirInterfaz();
        actualizarHistorial();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(construirEncabezado(), BorderLayout.NORTH);
        add(construirContenido(), BorderLayout.CENTER);
        add(construirPie(), BorderLayout.SOUTH);
    }

    private JPanel construirEncabezado() {
        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setBackground(fondo);

        JLabel titulo = new JLabel("Historial económico");
        titulo.setForeground(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel descripcion = new JLabel(
                "Consulta todos los movimientos de monedas de tu cuenta."
        );
        descripcion.setForeground(textoSecundario);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(6));
        encabezado.add(descripcion);

        return encabezado;
    }

    private JPanel construirContenido() {
        JPanel contenido = new JPanel(new BorderLayout(12, 15));
        contenido.setBackground(fondo);

        contenido.add(construirResumen(), BorderLayout.NORTH);
        contenido.add(construirTabla(), BorderLayout.CENTER);

        return contenido;
    }

    private JPanel construirResumen() {
        JPanel resumen = new JPanel(new GridLayout(1, 4, 12, 0));
        resumen.setBackground(fondo);

        saldoLabel = new JLabel("0");
        creditosLabel = new JLabel("0");
        debitosLabel = new JLabel("0");
        movimientosLabel = new JLabel("0");

        resumen.add(crearTarjeta(
                "Saldo actual",
                saldoLabel,
                morado
        ));

        resumen.add(crearTarjeta(
                "Total de créditos",
                creditosLabel,
                verde
        ));

        resumen.add(crearTarjeta(
                "Total de débitos",
                debitosLabel,
                rojo
        ));

        resumen.add(crearTarjeta(
                "Movimientos",
                movimientosLabel,
                texto
        ));

        return resumen;
    }

    private JPanel crearTarjeta(
            String titulo,
            JLabel valor,
            Color colorValor
    ) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(panelColor);
        tarjeta.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(textoSecundario);
        etiqueta.setFont(new Font("SansSerif", Font.PLAIN, 12));

        valor.setForeground(colorValor);
        valor.setFont(new Font("SansSerif", Font.BOLD, 21));

        tarjeta.add(etiqueta);
        tarjeta.add(Box.createVerticalStrut(9));
        tarjeta.add(valor);

        return tarjeta;
    }

    private JPanel construirTabla() {
        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(panelColor);
        contenedor.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barra.setBackground(panelColor);

        JLabel filtroLabel = new JLabel("Filtrar movimientos:");
        filtroLabel.setForeground(texto);

        filtroTipo = new JComboBox<>(new String[]{
                "Todos",
                "Créditos",
                "Débitos"
        });

        filtroTipo.setBackground(new Color(29, 24, 43));
        filtroTipo.setForeground(texto);
        filtroTipo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        filtroTipo.addActionListener(e -> cargarMovimientos());

        JButton actualizar = crearBoton("Actualizar");
        actualizar.addActionListener(e -> actualizarHistorial());

        barra.add(filtroLabel);
        barra.add(filtroTipo);
        barra.add(actualizar);

        String[] columnas = {
                "Fecha",
                "Tipo",
                "Concepto",
                "Cantidad",
                "Saldo anterior",
                "Saldo posterior",
                "Referencia"
        };

        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setBackground(panelColor);
        tabla.setForeground(texto);
        tabla.setGridColor(new Color(65, 55, 85));
        tabla.setRowHeight(31);
        tabla.setSelectionBackground(morado);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        tabla.getTableHeader().setBackground(new Color(55, 43, 80));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(panelColor);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 55, 85)
        ));

        contenedor.add(barra, BorderLayout.NORTH);
        contenedor.add(scroll, BorderLayout.CENTER);

        return contenedor;
    }

    private JPanel construirPie() {
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pie.setBackground(fondo);

        JLabel informacion = new JLabel(
                "Los movimientos económicos se conservan como registro de actividad."
        );

        informacion.setForeground(textoSecundario);
        informacion.setFont(new Font("SansSerif", Font.ITALIC, 11));

        pie.add(informacion);

        return pie;
    }

    private JButton crearBoton(String textoBoton) {
        JButton boton = new JButton(textoBoton);

        boton.setBackground(morado);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(8, 14, 8, 14));
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    private void actualizarHistorial() {
        try {
            actualizarSaldo();
            cargarMovimientos();

        } catch (Exception e) {
            mostrarError(
                    "No se pudo actualizar el historial económico.",
                    e
            );
        }
    }

    private void actualizarSaldo() {
        long saldo = facade.consultarSaldoEconomico(jugadorId);

        saldoLabel.setText(formatearMonedas(saldo));
    }

    private void cargarMovimientos() {
        try {
            modelo.setRowCount(0);

            String seleccion = (String) filtroTipo.getSelectedItem();

            List<?> movimientos;

            if ("Créditos".equals(seleccion)) {
                movimientos = facade.consultarHistorialEconomicoPorTipo(
                        jugadorId,
                        "CREDITO"
                );

            } else if ("Débitos".equals(seleccion)) {
                movimientos = facade.consultarHistorialEconomicoPorTipo(
                        jugadorId,
                        "DEBITO"
                );

            } else {
                movimientos = facade.consultarHistorialEconomico(
                        jugadorId
                );
            }

            long totalCreditos = 0;
            long totalDebitos = 0;

            for (Object movimiento : movimientos) {
                String tipo = obtenerTexto(
                        movimiento,
                        "tipo",
                        "getTipo"
                );

                long cantidad = obtenerNumero(
                        movimiento,
                        "cantidad",
                        "getCantidad"
                );

                if ("CREDITO".equalsIgnoreCase(tipo)) {
                    totalCreditos += cantidad;
                } else if ("DEBITO".equalsIgnoreCase(tipo)) {
                    totalDebitos += cantidad;
                }

                modelo.addRow(new Object[]{
                        obtenerTexto(
                                movimiento,
                                "fecha",
                                "fechaMovimiento",
                                "fechaCreacion",
                                "getFecha"
                        ),
                        traducirTipo(tipo),
                        obtenerTexto(
                                movimiento,
                                "concepto",
                                "descripcion",
                                "getConcepto"
                        ),
                        formatearMonedas(cantidad),
                        formatearMonedas(obtenerNumero(
                                movimiento,
                                "saldoAnterior",
                                "getSaldoAnterior"
                        )),
                        formatearMonedas(obtenerNumero(
                                movimiento,
                                "saldoPosterior",
                                "getSaldoPosterior"
                        )),
                        obtenerTexto(
                                movimiento,
                                "referencia",
                                "getReferencia"
                        )
                });
            }

            creditosLabel.setText(formatearMonedas(totalCreditos));
            debitosLabel.setText(formatearMonedas(totalDebitos));
            movimientosLabel.setText(
                    String.valueOf(movimientos.size())
            );

        } catch (Exception e) {
            mostrarError(
                    "No se pudieron cargar los movimientos económicos.",
                    e
            );
        }
    }

    private String traducirTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return "Sin tipo";
        }

        if ("CREDITO".equalsIgnoreCase(tipo)) {
            return "Crédito";
        }

        if ("DEBITO".equalsIgnoreCase(tipo)) {
            return "Débito";
        }

        return tipo;
    }

    private String obtenerTexto(
            Object objeto,
            String... nombres
    ) {
        Object valor = obtenerPropiedad(objeto, nombres);

        if (valor == null) {
            return "—";
        }

        return valor.toString();
    }

    private long obtenerNumero(
            Object objeto,
            String... nombres
    ) {
        Object valor = obtenerPropiedad(objeto, nombres);

        if (valor instanceof Number numero) {
            return numero.longValue();
        }

        if (valor != null) {
            try {
                return Long.parseLong(valor.toString());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }

        return 0;
    }

    private Object obtenerPropiedad(
            Object objeto,
            String... nombres
    ) {
        if (objeto == null) {
            return null;
        }

        for (String nombre : nombres) {
            try {
                Method metodo = objeto.getClass().getMethod(nombre);
                return metodo.invoke(objeto);

            } catch (ReflectiveOperationException ignored) {
                // Se intenta con el siguiente nombre posible.
            }
        }

        return null;
    }

    private String formatearMonedas(long cantidad) {
        NumberFormat formato = NumberFormat.getIntegerInstance(
                Locale.forLanguageTag("es-CO")
        );

        return formato.format(cantidad) + " monedas";
    }

    private void mostrarError(String mensaje, Exception e) {
        String detalle = e.getMessage() == null
                ? "Error desconocido."
                : e.getMessage();

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\n" + detalle,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

