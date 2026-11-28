
package com.motorjuegos.ui.panels;

import com.motorjuegos.facade.MotorJuegoFacade;
import com.motorjuegos.economia.ServicioMercado.PublicacionMercado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelMercado extends JPanel {

    private final MotorJuegoFacade facade;
    private final long jugadorId;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JTextField campoArticulo;
    private JTextField campoCantidad;
    private JTextField campoPrecio;

    private final Color fondo = new Color(24, 20, 38);
    private final Color panelColor = new Color(37, 30, 56);
    private final Color morado = new Color(130, 91, 220);
    private final Color texto = new Color(240, 235, 250);

    public PanelMercado(MotorJuegoFacade facade, long jugadorId) {
        this.facade = facade;
        this.jugadorId = jugadorId;

        construirInterfaz();
        cargarPublicaciones();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel titulo = new JLabel("Mercado de jugadores");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(texto);

        JLabel descripcion = new JLabel(
                "Compra artículos de otros jugadores o publica los tuyos."
        );
        descripcion.setForeground(new Color(180, 170, 200));
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setBackground(fondo);
        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(6));
        encabezado.add(descripcion);

        add(encabezado, BorderLayout.NORTH);

        construirTabla();
        construirFormulario();

        add(crearFormularioCompleto(), BorderLayout.SOUTH);
    }

    private void construirTabla() {
        String[] columnas = {
                "ID",
                "Vendedor",
                "Artículo",
                "Categoría",
                "Rareza",
                "Cantidad",
                "Precio unitario",
                "Precio total",
                "Fecha"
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
        tabla.setRowHeight(30);
        tabla.setSelectionBackground(morado);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));

        tabla.getTableHeader().setBackground(new Color(55, 43, 80));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(panelColor);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 55, 85)
        ));

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(fondo);
        contenedor.setBorder(new EmptyBorder(18, 0, 18, 0));
        contenedor.add(scroll, BorderLayout.CENTER);

        add(contenedor, BorderLayout.CENTER);
    }

    private void construirFormulario() {
        campoArticulo = crearCampo("ID del artículo");
        campoCantidad = crearCampo("Cantidad");
        campoPrecio = crearCampo("Precio por unidad");
    }

    private JPanel crearFormularioCompleto() {
        JPanel principal = new JPanel(new BorderLayout(10, 12));
        principal.setBackground(panelColor);
        principal.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel titulo = new JLabel("Publicar un artículo");
        titulo.setForeground(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));

        JPanel campos = new JPanel(new GridLayout(1, 3, 12, 0));
        campos.setBackground(panelColor);

        campos.add(crearCampoConEtiqueta("ID del artículo", campoArticulo));
        campos.add(crearCampoConEtiqueta("Cantidad", campoCantidad));
        campos.add(crearCampoConEtiqueta("Precio por unidad", campoPrecio));

        JButton publicar = crearBoton("Publicar artículo");
        JButton comprar = crearBoton("Comprar seleccionado");
        JButton cancelar = crearBoton("Cancelar mi publicación");
        JButton actualizar = crearBoton("Actualizar");

        publicar.addActionListener(e -> publicarArticulo());
        comprar.addActionListener(e -> comprarPublicacion());
        cancelar.addActionListener(e -> cancelarPublicacion());
        actualizar.addActionListener(e -> cargarPublicaciones());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        botones.setBackground(panelColor);
        botones.add(publicar);
        botones.add(comprar);
        botones.add(cancelar);
        botones.add(actualizar);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(panelColor);
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(campos);
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(botones);

        principal.add(contenido, BorderLayout.CENTER);

        return principal;
    }

    private JTextField crearCampo(String placeholder) {
        JTextField campo = new JTextField();
        campo.setBackground(new Color(29, 24, 43));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(Color.WHITE);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 70, 110)),
                new EmptyBorder(9, 10, 9, 10)
        ));
        campo.setToolTipText(placeholder);
        return campo;
    }

    private JPanel crearCampoConEtiqueta(
            String etiqueta,
            JTextField campo
    ) {
        JPanel panel = new JPanel(new BorderLayout(5, 6));
        panel.setBackground(panelColor);

        JLabel label = new JLabel(etiqueta);
        label.setForeground(new Color(205, 195, 220));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));

        panel.add(label, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);

        return panel;
    }

    private JButton crearBoton(String textoBoton) {
        JButton boton = new JButton(textoBoton);
        boton.setBackground(morado);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(9, 15, 9, 15));
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    private void cargarPublicaciones() {
        try {
            modelo.setRowCount(0);

            List<PublicacionMercado> publicaciones =
                    facade.consultarMercado();

            for (PublicacionMercado publicacion : publicaciones) {
                modelo.addRow(new Object[]{
                        publicacion.id(),
                        publicacion.vendedorId(),
                        publicacion.nombreArticulo(),
                        publicacion.categoria(),
                        publicacion.rareza(),
                        publicacion.cantidad(),
                        publicacion.precioUnitario(),
                        publicacion.getPrecioTotal(),
                        publicacion.fechaPublicacion()
                });
            }

        } catch (Exception e) {
            mostrarError("No se pudieron cargar las publicaciones.", e);
        }
    }

    private void publicarArticulo() {
        try {
            long articuloId = Long.parseLong(campoArticulo.getText().trim());
            int cantidad = Integer.parseInt(campoCantidad.getText().trim());
            int precio = Integer.parseInt(campoPrecio.getText().trim());

            if (articuloId <= 0 || cantidad <= 0 || precio <= 0) {
                throw new IllegalArgumentException(
                        "Todos los valores deben ser mayores que cero."
                );
            }

            facade.publicarArticuloMercado(
                    jugadorId,
                    articuloId,
                    cantidad,
                    precio
            );

            JOptionPane.showMessageDialog(
                    this,
                    "El artículo fue publicado correctamente.",
                    "Mercado",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limpiarFormulario();
            cargarPublicaciones();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa números válidos en los tres campos.",
                    "Datos incorrectos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {
            mostrarError("No se pudo publicar el artículo.", e);
        }
    }

    private void comprarPublicacion() {
        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una publicación de la tabla."
            );
            return;
        }

        long publicacionId = Long.parseLong(
                modelo.getValueAt(fila, 0).toString()
        );

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas comprar esta publicación?",
                "Confirmar compra",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            facade.comprarArticuloMercado(
                    jugadorId,
                    publicacionId
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Compra realizada correctamente."
            );

            cargarPublicaciones();

        } catch (Exception e) {
            mostrarError("No se pudo completar la compra.", e);
        }
    }

    private void cancelarPublicacion() {
        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una publicación para cancelar."
            );
            return;
        }

        long vendedorId = Long.parseLong(
                modelo.getValueAt(fila, 1).toString()
        );

        if (vendedorId != jugadorId) {
            JOptionPane.showMessageDialog(
                    this,
                    "Solo puedes cancelar tus propias publicaciones.",
                    "Acción no permitida",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        long publicacionId = Long.parseLong(
                modelo.getValueAt(fila, 0).toString()
        );

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cancelar esta publicación y recuperar el artículo?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            facade.cancelarPublicacionMercado(
                    jugadorId,
                    publicacionId
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Publicación cancelada. El artículo volvió a tu inventario."
            );

            cargarPublicaciones();

        } catch (Exception e) {
            mostrarError("No se pudo cancelar la publicación.", e);
        }
    }

    private void limpiarFormulario() {
        campoArticulo.setText("");
        campoCantidad.setText("");
        campoPrecio.setText("");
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
