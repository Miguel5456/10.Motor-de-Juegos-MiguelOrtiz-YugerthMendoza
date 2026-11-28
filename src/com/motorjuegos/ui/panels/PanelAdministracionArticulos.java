
package com.motorjuegos.ui.panels;

import com.motorjuegos.persistencia.ConexionBD;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PanelAdministracionArticulos extends JPanel {

    private JTable tabla;
    private DefaultTableModel modelo;

    private JTextField campoId;
    private JTextField campoNombre;
    private JTextField campoCategoria;
    private JTextField campoPrecio;
    private JTextField campoRareza;
    private JTextField campoImagen;

    private JTextArea campoDescripcion;

    private JCheckBox disponible;

    private final Color fondo = new Color(24, 20, 38);
    private final Color panelColor = new Color(37, 30, 56);
    private final Color morado = new Color(130, 91, 220);
    private final Color texto = new Color(240, 235, 250);
    private final Color secundario = new Color(180, 170, 200);

    public PanelAdministracionArticulos() {
        construirInterfaz();
        cargarArticulos();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        add(construirEncabezado(), BorderLayout.NORTH);
        add(construirTabla(), BorderLayout.CENTER);
        add(construirFormulario(), BorderLayout.SOUTH);
    }

    private JPanel construirEncabezado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(fondo);

        JLabel titulo = new JLabel("Administración de artículos");
        titulo.setForeground(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel descripcion = new JLabel(
                "Crea, modifica y administra los artículos disponibles en la tienda."
        );
        descripcion.setForeground(secundario);
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(6));
        panel.add(descripcion);

        return panel;
    }

    private JPanel construirTabla() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(panelColor);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] columnas = {
                "ID",
                "Nombre",
                "Categoría",
                "Precio",
                "Rareza",
                "Disponible"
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
        tabla.setRowHeight(29);
        tabla.setSelectionBackground(morado);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));

        tabla.getTableHeader().setBackground(new Color(55, 43, 80));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(panelColor);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 55, 85)
        ));

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel construirFormulario() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBackground(panelColor);
        principal.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Datos del artículo");
        titulo.setForeground(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));

        campoId = crearCampo();
        campoNombre = crearCampo();
        campoCategoria = crearCampo();
        campoPrecio = crearCampo();
        campoRareza = crearCampo();
        campoImagen = crearCampo();

        campoId.setEditable(false);
        campoId.setToolTipText("Se asigna automáticamente");

        campoDescripcion = new JTextArea(3, 20);
        campoDescripcion.setLineWrap(true);
        campoDescripcion.setWrapStyleWord(true);
        campoDescripcion.setBackground(new Color(29, 24, 43));
        campoDescripcion.setForeground(Color.WHITE);
        campoDescripcion.setCaretColor(Color.WHITE);
        campoDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        campoDescripcion.setBorder(new EmptyBorder(8, 8, 8, 8));

        disponible = new JCheckBox("Artículo disponible en la tienda");
        disponible.setBackground(panelColor);
        disponible.setForeground(texto);
        disponible.setSelected(true);

        JPanel campos = new JPanel(new GridLayout(3, 3, 10, 8));
        campos.setBackground(panelColor);

        campos.add(crearCampoEtiquetado("ID", campoId));
        campos.add(crearCampoEtiquetado("Nombre", campoNombre));
        campos.add(crearCampoEtiquetado("Categoría", campoCategoria));
        campos.add(crearCampoEtiquetado("Precio", campoPrecio));
        campos.add(crearCampoEtiquetado("Rareza", campoRareza));
        campos.add(crearCampoEtiquetado("Imagen (ruta)", campoImagen));
        campos.add(crearCampoEtiquetado(
                "Descripción",
                new JScrollPane(campoDescripcion)
        ));
        campos.add(disponible);

        JButton nuevo = crearBoton("Limpiar / Nuevo");
        JButton guardar = crearBoton("Crear artículo");
        JButton editar = crearBoton("Guardar cambios");
        JButton cambiarEstado = crearBoton("Cambiar disponibilidad");
        JButton eliminar = crearBoton("Eliminar artículo");
        JButton actualizar = crearBoton("Actualizar lista");

        nuevo.addActionListener(e -> limpiarFormulario());
        guardar.addActionListener(e -> crearArticulo());
        editar.addActionListener(e -> actualizarArticulo());
        cambiarEstado.addActionListener(e -> cambiarDisponibilidad());
        eliminar.addActionListener(e -> eliminarArticulo());
        actualizar.addActionListener(e -> cargarArticulos());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        botones.setBackground(panelColor);

        botones.add(nuevo);
        botones.add(guardar);
        botones.add(editar);
        botones.add(cambiarEstado);
        botones.add(eliminar);
        botones.add(actualizar);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(panelColor);
        centro.add(campos, BorderLayout.CENTER);
        centro.add(botones, BorderLayout.SOUTH);

        principal.add(titulo, BorderLayout.NORTH);
        principal.add(centro, BorderLayout.CENTER);

        return principal;
    }

    private JTextField crearCampo() {
        JTextField campo = new JTextField();
        campo.setBackground(new Color(29, 24, 43));
        campo.setForeground(Color.WHITE);
        campo.setCaretColor(Color.WHITE);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(85, 70, 110)),
                new EmptyBorder(7, 8, 7, 8)
        ));
        return campo;
    }

    private JPanel crearCampoEtiquetado(
            String etiqueta,
            JComponent componente
    ) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(panelColor);

        JLabel label = new JLabel(etiqueta);
        label.setForeground(secundario);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));

        panel.add(label, BorderLayout.NORTH);
        panel.add(componente, BorderLayout.CENTER);

        return panel;
    }

    private JButton crearBoton(String titulo) {
        JButton boton = new JButton(titulo);
        boton.setBackground(morado);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(8, 11, 8, 11));
        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private void cargarArticulos() {
        modelo.setRowCount(0);

        String sql = """
                SELECT id, nombre, categoria, precio,
                       rareza, disponible
                FROM articulos
                ORDER BY id DESC
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                modelo.addRow(new Object[]{
                        resultado.getLong("id"),
                        resultado.getString("nombre"),
                        resultado.getString("categoria"),
                        resultado.getLong("precio"),
                        resultado.getString("rareza"),
                        resultado.getInt("disponible") == 1
                                ? "Sí"
                                : "No"
                });
            }

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los artículos.", e);
        }
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();

        if (fila < 0) {
            return;
        }

        long id = Long.parseLong(
                modelo.getValueAt(fila, 0).toString()
        );

        String sql = """
                SELECT id, nombre, descripcion, categoria,
                       precio, rareza, imagen, disponible
                FROM articulos
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    campoId.setText(String.valueOf(resultado.getLong("id")));
                    campoNombre.setText(resultado.getString("nombre"));
                    campoDescripcion.setText(
                            resultado.getString("descripcion")
                    );
                    campoCategoria.setText(
                            resultado.getString("categoria")
                    );
                    campoPrecio.setText(
                            String.valueOf(resultado.getLong("precio"))
                    );
                    campoRareza.setText(resultado.getString("rareza"));
                    campoImagen.setText(resultado.getString("imagen"));
                    disponible.setSelected(
                            resultado.getInt("disponible") == 1
                    );
                }
            }

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los datos del artículo.", e);
        }
    }

    private void crearArticulo() {
        try {
            validarFormulario();

            String sql = """
                    INSERT INTO articulos (
                        nombre,
                        descripcion,
                        categoria,
                        precio,
                        rareza,
                        imagen,
                        disponible
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

            try (Connection conexion = ConexionBD.conectar();
                 PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                asignarDatos(sentencia);

                sentencia.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Artículo creado correctamente."
            );

            limpiarFormulario();
            cargarArticulos();

        } catch (Exception e) {
            mostrarError("No se pudo crear el artículo.", e);
        }
    }

    private void actualizarArticulo() {
        if (campoId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un artículo de la tabla."
            );
            return;
        }

        try {
            validarFormulario();

            String sql = """
                    UPDATE articulos
                    SET nombre = ?,
                        descripcion = ?,
                        categoria = ?,
                        precio = ?,
                        rareza = ?,
                        imagen = ?,
                        disponible = ?
                    WHERE id = ?
                    """;

            try (Connection conexion = ConexionBD.conectar();
                 PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                asignarDatos(sentencia);
                sentencia.setLong(8, Long.parseLong(campoId.getText()));

                if (sentencia.executeUpdate() != 1) {
                    throw new IllegalStateException(
                            "El artículo ya no existe."
                    );
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Artículo actualizado correctamente."
            );

            cargarArticulos();

        } catch (Exception e) {
            mostrarError("No se pudo actualizar el artículo.", e);
        }
    }

    private void cambiarDisponibilidad() {
        if (campoId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un artículo de la tabla."
            );
            return;
        }

        long id = Long.parseLong(campoId.getText());

        String sql = """
                UPDATE articulos
                SET disponible = CASE
                    WHEN disponible = 1 THEN 0
                    ELSE 1
                END
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, id);

            if (sentencia.executeUpdate() != 1) {
                throw new IllegalStateException(
                        "No se encontró el artículo."
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Disponibilidad modificada correctamente."
            );

            cargarArticulos();
            cargarArticuloPorId(id);

        } catch (Exception e) {
            mostrarError(
                    "No se pudo cambiar la disponibilidad.",
                    e
            );
        }
    }

    private void eliminarArticulo() {
        if (campoId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un artículo de la tabla."
            );
            return;
        }

        long id = Long.parseLong(campoId.getText());

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar este artículo?\n"
                        + "Si tiene referencias en inventarios o publicaciones, "
                        + "la base de datos puede impedir su eliminación.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM articulos WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, id);
            sentencia.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Artículo eliminado correctamente."
            );

            limpiarFormulario();
            cargarArticulos();

        } catch (Exception e) {
            mostrarError(
                    "No se pudo eliminar el artículo. "
                            + "Puede estar relacionado con otros registros.",
                    e
            );
        }
    }

    private void cargarArticuloPorId(long id) {
        String sql = """
                SELECT id, nombre, descripcion, categoria,
                       precio, rareza, imagen, disponible
                FROM articulos
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    campoId.setText(String.valueOf(resultado.getLong("id")));
                    campoNombre.setText(resultado.getString("nombre"));
                    campoDescripcion.setText(
                            resultado.getString("descripcion")
                    );
                    campoCategoria.setText(
                            resultado.getString("categoria")
                    );
                    campoPrecio.setText(
                            String.valueOf(resultado.getLong("precio"))
                    );
                    campoRareza.setText(resultado.getString("rareza"));
                    campoImagen.setText(resultado.getString("imagen"));
                    disponible.setSelected(
                            resultado.getInt("disponible") == 1
                    );
                }
            }

        } catch (SQLException e) {
            mostrarError("No se pudo recuperar el artículo.", e);
        }
    }

    private void validarFormulario() {
        if (campoNombre.getText().trim().isEmpty()
                || campoCategoria.getText().trim().isEmpty()
                || campoPrecio.getText().trim().isEmpty()
                || campoRareza.getText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Completa nombre, categoría, precio y rareza."
            );
        }

        long precio = Long.parseLong(campoPrecio.getText().trim());

        if (precio <= 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor que cero."
            );
        }
    }

    private void asignarDatos(PreparedStatement sentencia)
            throws SQLException {

        sentencia.setString(1, campoNombre.getText().trim());
        sentencia.setString(2, campoDescripcion.getText().trim());
        sentencia.setString(3, campoCategoria.getText().trim());
        sentencia.setLong(
                4,
                Long.parseLong(campoPrecio.getText().trim())
        );
        sentencia.setString(5, campoRareza.getText().trim());

        String imagen = campoImagen.getText().trim();

        if (imagen.isEmpty()) {
            sentencia.setNull(6, java.sql.Types.VARCHAR);
        } else {
            sentencia.setString(6, imagen);
        }

        sentencia.setInt(7, disponible.isSelected() ? 1 : 0);
    }

    private void limpiarFormulario() {
        campoId.setText("");
        campoNombre.setText("");
        campoCategoria.setText("");
        campoPrecio.setText("");
        campoRareza.setText("");
        campoImagen.setText("");
        campoDescripcion.setText("");
        disponible.setSelected(true);

        tabla.clearSelection();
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

