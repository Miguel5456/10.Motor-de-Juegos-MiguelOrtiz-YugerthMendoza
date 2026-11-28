
package com.motorjuegos.ui.panels;

import com.motorjuegos.economia.Articulo;
import com.motorjuegos.facade.MotorJuegoFacade;
import com.motorjuegos.persistencia.ConexionBD;
import com.motorjuegos.persistencia.InventarioDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PanelEconomia extends JPanel {

    private final MotorJuegoFacade facade;
    private final long jugadorId;

    private JLabel lblSaldo;
    private JLabel lblResumenTienda;

    private JTable tablaTienda;
    private JTable tablaInventario;

    private DefaultTableModel modeloTienda;
    private DefaultTableModel modeloInventario;

    private JButton btnComprar;
    private JButton btnActualizar;

    private final Color fondo = new Color(25, 22, 42);
    private final Color panelColor = new Color(37, 32, 59);
    private final Color morado = new Color(139, 92, 246);
    private final Color texto = new Color(240, 237, 250);
    private final Color secundario = new Color(180, 174, 200);

    private final Set<Long> articulosEnInventario = new HashSet<>();
    private final Set<String> cosmeticosEquipados = new HashSet<>();

    public PanelEconomia(MotorJuegoFacade facade, long jugadorId) {

        if (facade == null || jugadorId <= 0) {
            throw new IllegalArgumentException(
                    "Los datos del panel económico no son válidos."
            );
        }

        this.facade = facade;
        this.jugadorId = jugadorId;

        configurarPanel();
        construirInterfaz();
        actualizarDatos();
    }

    private void configurarPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20
        ));
    }

    private void construirInterfaz() {

        add(crearEncabezado(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();

        pestanas.setBackground(panelColor);
        pestanas.setForeground(texto);
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));

        pestanas.addTab("Tienda", crearPanelTienda());
        pestanas.addTab("Inventario", crearPanelInventario());

        pestanas.addTab(
                "Transferencias y regalos",
                new PanelTransferenciasRegalos(facade, jugadorId)
        );

        add(pestanas, BorderLayout.CENTER);
    }

    // =========================================
    // ENCABEZADO Y BILLETERA
    // =========================================

    private JPanel crearEncabezado() {

        JPanel encabezado = new JPanel(new BorderLayout(15, 10));
        encabezado.setBackground(panelColor);
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JPanel informacion = new JPanel();
        informacion.setLayout(new BoxLayout(
                informacion,
                BoxLayout.Y_AXIS
        ));
        informacion.setOpaque(false);

        JLabel titulo = new JLabel("Economía del jugador");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 23));
        titulo.setForeground(texto);

        JLabel descripcion = new JLabel(
                "Administra tus monedas, compra artículos y personaliza tu experiencia."
        );
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descripcion.setForeground(secundario);

        informacion.add(titulo);
        informacion.add(Box.createVerticalStrut(5));
        informacion.add(descripcion);

        lblSaldo = new JLabel("0 monedas");
        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblSaldo.setForeground(new Color(250, 204, 21));

        encabezado.add(informacion, BorderLayout.CENTER);
        encabezado.add(lblSaldo, BorderLayout.EAST);

        return encabezado;
    }

    // =========================================
    // PANEL DE TIENDA
    // =========================================

    private JPanel crearPanelTienda() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));

        modeloTienda = new DefaultTableModel(
                new Object[]{
                        "ID",
                        "Artículo",
                        "Categoría",
                        "Rareza",
                        "Precio",
                        "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaTienda = crearTabla(modeloTienda);

        JScrollPane scroll = new JScrollPane(tablaTienda);
        scroll.getViewport().setBackground(panelColor);

        lblResumenTienda = new JLabel("Catálogo de artículos");
        lblResumenTienda.setForeground(secundario);
        lblResumenTienda.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);

        btnActualizar = crearBoton("Actualizar catálogo");
        btnComprar = crearBoton("Comprar artículo");

        btnActualizar.addActionListener(e -> actualizarDatos());
        btnComprar.addActionListener(e -> comprarArticulo());

        botones.add(btnActualizar);
        botones.add(btnComprar);

        acciones.add(lblResumenTienda, BorderLayout.WEST);
        acciones.add(botones, BorderLayout.EAST);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);

        return panel;
    }

    // =========================================
    // PANEL DE INVENTARIO
    // =========================================

    private JPanel crearPanelInventario() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(fondo);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));

        modeloInventario = new DefaultTableModel(
                new Object[]{
                        "ID",
                        "Artículo",
                        "Categoría",
                        "Rareza",
                        "Cantidad",
                        "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaInventario = crearTabla(modeloInventario);

        JScrollPane scroll = new JScrollPane(tablaInventario);
        scroll.getViewport().setBackground(panelColor);

        JButton btnActualizarInventario =
                crearBoton("Actualizar inventario");

        btnActualizarInventario.addActionListener(
                e -> actualizarDatos()
        );

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        acciones.add(btnActualizarInventario);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);

        return panel;
    }

    // =========================================
    // CREAR TABLAS
    // =========================================

    private JTable crearTabla(DefaultTableModel modelo) {

        JTable tabla = new JTable(modelo);

        tabla.setBackground(panelColor);
        tabla.setForeground(texto);
        tabla.setSelectionBackground(morado);
        tabla.setSelectionForeground(Color.WHITE);

        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setRowHeight(34);
        tabla.setGridColor(new Color(65, 58, 88));
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabla.setAutoCreateRowSorter(true);

        tabla.getTableHeader().setBackground(
                new Color(49, 42, 75)
        );

        tabla.getTableHeader().setForeground(texto);
        tabla.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        return tabla;
    }

    // =========================================
    // CREAR BOTONES
    // =========================================

    private JButton crearBoton(String nombre) {

        JButton boton = new JButton(nombre);

        boton.setBackground(morado);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return boton;
    }

    // =========================================
    // ACTUALIZAR INFORMACIÓN
    // =========================================

    public void actualizarDatos() {

        actualizarSaldo();
        cargarEstadosJugador();
        actualizarTienda();
        actualizarInventario();
    }

    private void actualizarSaldo() {

        try {

            long saldo = facade.consultarSaldoEconomico(jugadorId);

            lblSaldo.setText(
                    String.format("%,d monedas", saldo)
            );

        } catch (RuntimeException e) {

            mostrarError(
                    "No se pudo consultar el saldo: " + e.getMessage()
            );
        }
    }

    private void cargarEstadosJugador() {

        articulosEnInventario.clear();
        cosmeticosEquipados.clear();

        try {

            List<InventarioDAO.EntradaInventario> entradas =
                    facade.consultarInventario(jugadorId);

            for (InventarioDAO.EntradaInventario entrada : entradas) {

                Articulo articulo = entrada.articulo();

                articulosEnInventario.add(articulo.getId());
            }

        } catch (RuntimeException e) {

            mostrarError(
                    "No se pudo consultar el inventario: " + e.getMessage()
            );
        }

        cargarCosmeticosEquipados();
    }

    private void cargarCosmeticosEquipados() {

        String sql = """
                SELECT avatar, marco, fondo
                FROM jugadores
                WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, jugadorId);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    agregarCosmeticoEquipado(resultado.getString("avatar"));
                    agregarCosmeticoEquipado(resultado.getString("marco"));
                    agregarCosmeticoEquipado(resultado.getString("fondo"));
                }
            }

        } catch (SQLException e) {

            mostrarError(
                    "No se pudieron consultar los cosméticos equipados: "
                            + e.getMessage()
            );
        }
    }

    private void agregarCosmeticoEquipado(String identificador) {

        if (identificador != null && !identificador.isBlank()) {
            cosmeticosEquipados.add(identificador);
        }
    }

    // =========================================
    // ACTUALIZAR TIENDA
    // =========================================

    private void actualizarTienda() {

        modeloTienda.setRowCount(0);

        try {

            List<Articulo> articulos =
                    facade.consultarCatalogoTienda();

            int disponibles = 0;
            int poseidos = 0;

            for (Articulo articulo : articulos) {

                String estado = obtenerEstadoTienda(articulo);

                if ("Disponible".equals(estado)) {
                    disponibles++;
                } else {
                    poseidos++;
                }

                modeloTienda.addRow(new Object[]{
                        articulo.getId(),
                        articulo.getNombre(),
                        articulo.getCategoria(),
                        articulo.getRareza(),
                        String.format(
                                "%,d monedas",
                                articulo.getPrecio()
                        ),
                        estado
                });
            }

            lblResumenTienda.setText(
                    "Artículos disponibles: " + disponibles
                            + " | Ya poseídos: " + poseidos
            );

        } catch (RuntimeException e) {

            mostrarError(
                    "No se pudo cargar la tienda: " + e.getMessage()
            );
        }
    }

    private String obtenerEstadoTienda(Articulo articulo) {

        String imagen = articulo.getImagen();

        if (imagen != null && cosmeticosEquipados.contains(imagen)) {
            return "Equipado";
        }

        if (articulosEnInventario.contains(articulo.getId())) {
            return "En inventario";
        }

        return "Disponible";
    }

    // =========================================
    // ACTUALIZAR INVENTARIO
    // =========================================

    private void actualizarInventario() {

        modeloInventario.setRowCount(0);

        try {

            List<InventarioDAO.EntradaInventario> entradas =
                    facade.consultarInventario(jugadorId);

            for (InventarioDAO.EntradaInventario entrada : entradas) {

                Articulo articulo = entrada.articulo();

                String estado = "Disponible";

                if (articulo.getImagen() != null
                        && cosmeticosEquipados.contains(articulo.getImagen())) {
                    estado = "Equipado";
                }

                modeloInventario.addRow(new Object[]{
                        articulo.getId(),
                        articulo.getNombre(),
                        articulo.getCategoria(),
                        articulo.getRareza(),
                        entrada.cantidad(),
                        estado
                });
            }

        } catch (RuntimeException e) {

            mostrarError(
                    "No se pudo cargar el inventario: " + e.getMessage()
            );
        }
    }

    // =========================================
    // COMPRAR ARTÍCULO
    // =========================================

    private void comprarArticulo() {

        int fila = tablaTienda.getSelectedRow();

        if (fila < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un artículo de la tienda.",
                    "Tienda",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int filaModelo = tablaTienda.convertRowIndexToModel(fila);

        long articuloId = Long.parseLong(
                modeloTienda.getValueAt(filaModelo, 0).toString()
        );

        String nombre = modeloTienda.getValueAt(
                filaModelo,
                1
        ).toString();

        String estado = modeloTienda.getValueAt(
                filaModelo,
                5
        ).toString();

        if (!"Disponible".equals(estado)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ya tienes este artículo. Puedes consultarlo en tu inventario.",
                    "Artículo adquirido",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas comprar " + nombre + "?",
                "Confirmar compra",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            facade.comprarArticuloTienda(
                    jugadorId,
                    articuloId
            );

            JOptionPane.showMessageDialog(
                    this,
                    "¡Has comprado " + nombre + "!",
                    "Compra realizada",
                    JOptionPane.INFORMATION_MESSAGE
            );

            actualizarDatos();

        } catch (RuntimeException e) {

            mostrarError(
                    "No se pudo realizar la compra: " + e.getMessage()
            );
        }
    }

    // =========================================
    // MOSTRAR ERRORES
    // =========================================

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Economía",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
