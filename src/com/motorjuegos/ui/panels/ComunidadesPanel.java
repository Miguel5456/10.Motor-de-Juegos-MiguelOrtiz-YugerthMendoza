
package com.motorjuegos.ui.panels;

import com.motorjuegos.MotorJuego;
import com.motorjuegos.comunidad.Comunidad;
import com.motorjuegos.jugador.Jugador;
import com.motorjuegos.comunidad.GrupoComunidad;
import com.motorjuegos.comunidad.JugadorComunidad;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashSet;
import java.util.Set;

public class ComunidadesPanel extends JPanel {

    private final MotorJuego motor;

    private JPanel panelTarjetas;

    private JLabel totalComunidades;
    private JLabel totalJugadores;
    private boolean actualizandoFiltros = false;

    private JTextField campoBusqueda;
    private JComboBox<String> filtroPais;
    private JComboBox<String> filtroDepartamento;
    private JComboBox<String> filtroCiudad;



    private static final Color FONDO = new Color(25, 25, 35);
    private static final Color TARJETA = new Color(38, 38, 52);
    private static final Color ACENTO = new Color(130, 95, 230);

    public ComunidadesPanel(MotorJuego motor) {

        this.motor = motor;

        setLayout(new BorderLayout(20, 20));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        construirInterfaz();
        actualizarTarjetas();
    }


    private void construirInterfaz() {

        setLayout(new BorderLayout(20, 20));
        setBackground(FONDO);

        // ENCABEZADO
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Explorar comunidades");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 27));

        JLabel subtitulo = new JLabel(
                "Encuentra jugadores, comparte partidas y crea tu propio espacio."
        );
        subtitulo.setForeground(Color.LIGHT_GRAY);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JButton crear = new JButton("+ Crear comunidad");
        crear.setBackground(ACENTO);
        crear.setForeground(Color.WHITE);
        crear.setFocusPainted(false);
        crear.setFont(new Font("SansSerif", Font.BOLD, 13));
        crear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        crear.addActionListener(e -> crearComunidad());

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(crear, BorderLayout.EAST);

        add(encabezado, BorderLayout.NORTH);

        // CONTENIDO CENTRAL
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BorderLayout(15, 18));

        // ESTADÍSTICAS
        JPanel estadisticas = new JPanel(new GridLayout(1, 2, 15, 0));
        estadisticas.setOpaque(false);

        totalComunidades = crearEstadistica(
                estadisticas, "Comunidades registradas"
        );

        totalJugadores = crearEstadistica(
                estadisticas, "Integrantes registrados"
        );

        contenido.add(estadisticas, BorderLayout.NORTH);

        // FILTROS
        JPanel filtros = new JPanel(new GridLayout(2, 2, 10, 8));
        filtros.setOpaque(false);

        campoBusqueda = new JTextField();
        campoBusqueda.setToolTipText("Buscar por nombre o descripción");

        filtroPais = new JComboBox<>();
        filtroDepartamento = new JComboBox<>();
        filtroCiudad = new JComboBox<>();

        filtros.add(campoBusqueda);
        filtros.add(filtroPais);
        filtros.add(filtroDepartamento);
        filtros.add(filtroCiudad);

        JPanel zonaFiltros = new JPanel(new BorderLayout(0, 8));
        zonaFiltros.setOpaque(false);

        JLabel tituloFiltros = new JLabel("Buscar y filtrar");
        tituloFiltros.setForeground(Color.WHITE);
        tituloFiltros.setFont(new Font("SansSerif", Font.BOLD, 15));

        zonaFiltros.add(tituloFiltros, BorderLayout.NORTH);
        zonaFiltros.add(filtros, BorderLayout.CENTER);

        // TARJETAS
        panelTarjetas = new JPanel(new GridLayout(0, 2, 15, 15));
        panelTarjetas.setOpaque(false);

        JScrollPane scroll = new JScrollPane(panelTarjetas);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(FONDO);
        scroll.getViewport().setOpaque(true);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel zonaComunidades = new JPanel(new BorderLayout(0, 12));
        zonaComunidades.setOpaque(false);

        zonaComunidades.add(zonaFiltros, BorderLayout.NORTH);
        zonaComunidades.add(scroll, BorderLayout.CENTER);

        contenido.add(zonaComunidades, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);

        // ACTUALIZACIÓN DE FILTROS
        campoBusqueda.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        actualizarTarjetas();
                    }

                    @Override
                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        actualizarTarjetas();
                    }

                    @Override
                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        actualizarTarjetas();
                    }
                }
        );

        filtroPais.addActionListener(e -> {
            actualizarFiltrosGeograficos();
            actualizarTarjetas();
        });

        filtroDepartamento.addActionListener(e -> {
            actualizarFiltrosGeograficos();
            actualizarTarjetas();
        });

        filtroCiudad.addActionListener(e -> actualizarTarjetas());

        actualizarFiltrosGeograficos();
    }


    private JLabel crearEstadistica(
            JPanel panel, String titulo) {

        JPanel tarjeta = new JPanel(new BorderLayout(5, 10));
        tarjeta.setBackground(TARJETA);
        tarjeta.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel nombre = new JLabel(titulo);
        nombre.setForeground(Color.LIGHT_GRAY);

        JLabel valor = new JLabel("0");
        valor.setForeground(Color.WHITE);
        valor.setFont(new Font("SansSerif", Font.BOLD, 26));

        tarjeta.add(nombre, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);

        panel.add(tarjeta);

        return valor;
    }


    private void crearComunidad() {

        Jugador creador = motor.getJugadorAutenticado();

        if (creador == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debes iniciar sesión para crear una comunidad."
            );
            return;
        }

        JTextField nombre = new JTextField();
        JTextField descripcion = new JTextField();
        JTextField capacidad = new JTextField();

        JTextField pais = new JTextField("Colombia");
        JTextField departamento = new JTextField();
        JTextField ciudad = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));

        formulario.add(new JLabel("Nombre de la comunidad:"));
        formulario.add(nombre);

        formulario.add(new JLabel("Descripción:"));
        formulario.add(descripcion);

        formulario.add(new JLabel("País:"));
        formulario.add(pais);

        formulario.add(new JLabel("Departamento / Estado:"));
        formulario.add(departamento);

        formulario.add(new JLabel("Ciudad:"));
        formulario.add(ciudad);

        formulario.add(new JLabel("Capacidad máxima:"));
        formulario.add(capacidad);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Crear comunidad",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String nombreComunidad = nombre.getText().trim();
        String descripcionComunidad = descripcion.getText().trim();
        String paisComunidad = pais.getText().trim();
        String departamentoComunidad = departamento.getText().trim();
        String ciudadComunidad = ciudad.getText().trim();

        if (nombreComunidad.isEmpty()
                || descripcionComunidad.isEmpty()
                || paisComunidad.isEmpty()
                || departamentoComunidad.isEmpty()
                || ciudadComunidad.isEmpty()
                || capacidad.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Todos los campos son obligatorios."
            );

            return;
        }

        int capacidadMaxima;

        try {

            capacidadMaxima = Integer.parseInt(
                    capacidad.getText().trim()
            );

            if (capacidadMaxima < 2) {
                JOptionPane.showMessageDialog(
                        this,
                        "La capacidad mínima es de 2 integrantes."
                );
                return;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "La capacidad debe ser un número entero válido."
            );

            return;
        }

        long siguienteId = motor.getComunidades().stream()
                .mapToLong(comunidad -> comunidad.getId())
                .max()
                .orElse(0L) + 1;

        Comunidad comunidad = new Comunidad(
                siguienteId,
                nombreComunidad,
                descripcionComunidad,
                capacidadMaxima,
                paisComunidad,
                departamentoComunidad,
                ciudadComunidad,
                creador.getId()
        );

        // El creador se convierte en el primer integrante.
        comunidad.agregarJugador(creador);

        if (!comunidad.contieneJugador(creador.getId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible registrar al creador."
            );
            return;
        }

        if (motor.registrarComunidad(comunidad)) {

            actualizarFiltrosGeograficos();
            actualizarTarjetas();

            JOptionPane.showMessageDialog(
                    this,
                    "¡Comunidad creada correctamente!\n"
                            + "Ahora eres su fundador."
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible guardar la comunidad."
            );
        }
    }

    private void actualizarTarjetas() {

        panelTarjetas.removeAll();

        String busqueda = campoBusqueda.getText()
                .trim()
                .toLowerCase();

        String pais = (String) filtroPais.getSelectedItem();
        String departamento = (String) filtroDepartamento.getSelectedItem();
        String ciudad = (String) filtroCiudad.getSelectedItem();

        int encontradas = 0;

        for (Comunidad comunidad : motor.getComunidades()) {

            boolean coincideTexto =
                    comunidad.getNombre().toLowerCase().contains(busqueda)
                            || comunidad.getDescripcion().toLowerCase().contains(busqueda);

            boolean coincidePais =
                    "Todos".equals(pais)
                            || comunidad.getPais().equalsIgnoreCase(pais);

            boolean coincideDepartamento =
                    "Todos".equals(departamento)
                            || comunidad.getDepartamento().equalsIgnoreCase(departamento);

            boolean coincideCiudad =
                    "Todos".equals(ciudad)
                            || comunidad.getCiudad().equalsIgnoreCase(ciudad);

            if (coincideTexto && coincidePais
                    && coincideDepartamento && coincideCiudad) {

                panelTarjetas.add(crearTarjetaComunidad(comunidad));
                encontradas++;
            }
        }

        if (encontradas == 0) {

            JLabel vacio = new JLabel(
                    "No se encontraron comunidades con esos filtros.",
                    SwingConstants.CENTER
            );

            vacio.setForeground(Color.LIGHT_GRAY);
            vacio.setFont(new Font("SansSerif", Font.PLAIN, 14));

            panelTarjetas.setLayout(new BorderLayout());
            panelTarjetas.add(vacio, BorderLayout.CENTER);

        } else {
            panelTarjetas.setLayout(new GridLayout(0, 2, 15, 15));
        }

        int cantidadJugadores = motor.getComunidades().stream()
                .mapToInt(c -> c.getJugadores().size())
                .sum();

        totalComunidades.setText(
                String.valueOf(motor.getComunidades().size())
        );

        totalJugadores.setText(String.valueOf(cantidadJugadores));

        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }
    private JPanel crearTarjetaComunidad(Comunidad comunidad) {

        JPanel tarjeta = new JPanel(new BorderLayout(10, 12));
        tarjeta.setBackground(TARJETA);

        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(65, 65, 85), 1
                ),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        tarjeta.setPreferredSize(new Dimension(300, 205));

        // ENCABEZADO
        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel nombre = new JLabel(comunidad.getNombre());
        nombre.setForeground(Color.WHITE);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel ubicacion = new JLabel(
                comunidad.getCiudad() + " · "
                        + comunidad.getDepartamento() + " · "
                        + comunidad.getPais()
        );

        ubicacion.setForeground(new Color(170, 155, 220));
        ubicacion.setFont(new Font("SansSerif", Font.PLAIN, 11));

        encabezado.add(nombre);
        encabezado.add(Box.createVerticalStrut(6));
        encabezado.add(ubicacion);

        tarjeta.add(encabezado, BorderLayout.NORTH);

        // DESCRIPCIÓN Y CAPACIDAD
        JPanel informacion = new JPanel();
        informacion.setOpaque(false);
        informacion.setLayout(new BoxLayout(informacion, BoxLayout.Y_AXIS));

        JLabel descripcion = new JLabel(
                "<html><div style='width:220px'>"
                        + comunidad.getDescripcion()
                        + "</div></html>"
        );

        descripcion.setForeground(new Color(205, 205, 215));
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel integrantes = new JLabel(
                comunidad.getJugadores().size()
                        + " / " + comunidad.getCapacidadMaxima()
                        + " integrantes"
        );

        integrantes.setForeground(Color.LIGHT_GRAY);
        integrantes.setFont(new Font("SansSerif", Font.BOLD, 12));

        informacion.add(descripcion);
        informacion.add(Box.createVerticalStrut(12));
        informacion.add(integrantes);

        tarjeta.add(informacion, BorderLayout.CENTER);

        // ACCIONES
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        acciones.setOpaque(false);

        Jugador actual = motor.getJugadorAutenticado();

        boolean pertenece = actual != null
                && comunidad.contieneJugador(actual.getId());

        boolean esFundador = actual != null
                && actual.getId().equals(comunidad.getCreadorId());

        JButton accionPrincipal;

        if (pertenece) {

            accionPrincipal = new JButton(
                    esFundador ? "Eres fundador" : "Abandonar"
            );

            accionPrincipal.setEnabled(!esFundador);

            accionPrincipal.addActionListener(e ->
                    abandonarComunidad(comunidad.getId())
            );

        } else {

            accionPrincipal = new JButton("Unirme");

            accionPrincipal.setEnabled(comunidad.tieneEspacio());

            accionPrincipal.addActionListener(e ->
                    agregarJugador(comunidad.getId())
            );
        }

        accionPrincipal.setBackground(ACENTO);
        accionPrincipal.setForeground(Color.WHITE);
        accionPrincipal.setFocusPainted(false);

        JButton integrantesBtn = new JButton("Integrantes");

        integrantesBtn.addActionListener(e ->
                verIntegrantes(comunidad.getId())
        );

        acciones.add(accionPrincipal);
        acciones.add(integrantesBtn);

        if (esFundador) {

            JButton eliminarBtn = new JButton("Eliminar");
            eliminarBtn.setForeground(new Color(255, 120, 120));
            eliminarBtn.setFocusPainted(false);

            eliminarBtn.addActionListener(e ->
                    eliminarComunidad(comunidad.getId())
            );

            acciones.add(eliminarBtn);
        }

        tarjeta.add(acciones, BorderLayout.SOUTH);

        return tarjeta;
    }
    private void agregarJugador(Long id) {

        if (motor.getJugadorAutenticado() == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debes iniciar sesión para unirte."
            );
            return;
        }

        if (motor.unirseAComunidad(id)) {

            JOptionPane.showMessageDialog(
                    this,
                    "¡Te has unido a la comunidad!"
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible unirte a la comunidad."
            );
        }

        actualizarTarjetas();
    }

    private void abandonarComunidad(Long id) {

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas abandonar esta comunidad?",
                "Abandonar comunidad",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (motor.abandonarComunidad(id)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Has abandonado la comunidad."
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible abandonar la comunidad."
            );
        }

        actualizarTarjetas();
    }

    private void verIntegrantes(Long id) {

        Comunidad comunidad = motor.getComunidades().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (comunidad == null) {
            return;
        }

        GrupoComunidad grupo = new GrupoComunidad(
                comunidad.getNombre()
        );

        for (Jugador jugador : comunidad.getJugadores()) {

            grupo.agregar(
                    new JugadorComunidad(jugador.getNombreUsuario())
            );
        }

        JPanel contenido = new JPanel(new BorderLayout(10, 10));

        JLabel titulo = new JLabel(
                "Integrantes de " + comunidad.getNombre()
        );

        JTextArea lista = new JTextArea();
        lista.setEditable(false);
        lista.setText(
                comunidad.getJugadores().isEmpty()
                        ? "Todavía no hay integrantes."
                        : comunidad.getJugadores().stream()
                        .map(Jugador::getNombreUsuario)
                        .collect(java.util.stream.Collectors.joining("\n"))
        );

        contenido.add(titulo, BorderLayout.NORTH);
        contenido.add(new JScrollPane(lista), BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
                this,
                contenido,
                "Comunidad",
                JOptionPane.INFORMATION_MESSAGE
        );

        // Mantener el uso del patrón Composite.
        motor.mostrarComunidad(grupo);
    }private void actualizarFiltrosGeograficos() {

        if (actualizandoFiltros) {
            return;
        }

        actualizandoFiltros = true;

        try {

            String paisAnterior = (String) filtroPais.getSelectedItem();
            String departamentoAnterior =
                    (String) filtroDepartamento.getSelectedItem();
            String ciudadAnterior = (String) filtroCiudad.getSelectedItem();

            Set<String> paises = new LinkedHashSet<>();
            Set<String> departamentos = new LinkedHashSet<>();
            Set<String> ciudades = new LinkedHashSet<>();

            for (Comunidad comunidad : motor.getComunidades()) {

                if (!comunidad.getPais().isBlank()) {
                    paises.add(comunidad.getPais());
                }

                if (paisAnterior == null || "Todos".equals(paisAnterior)
                        || comunidad.getPais().equalsIgnoreCase(paisAnterior)) {

                    if (!comunidad.getDepartamento().isBlank()) {
                        departamentos.add(comunidad.getDepartamento());
                    }
                }

                if ((paisAnterior == null || "Todos".equals(paisAnterior)
                        || comunidad.getPais().equalsIgnoreCase(paisAnterior))
                        && (departamentoAnterior == null
                        || "Todos".equals(departamentoAnterior)
                        || comunidad.getDepartamento().equalsIgnoreCase(departamentoAnterior))) {

                    if (!comunidad.getCiudad().isBlank()) {
                        ciudades.add(comunidad.getCiudad());
                    }
                }
            }

            filtroPais.removeAllItems();
            filtroPais.addItem("Todos");
            paises.forEach(filtroPais::addItem);

            if (paisAnterior != null) {
                filtroPais.setSelectedItem(
                        paises.contains(paisAnterior) ? paisAnterior : "Todos"
                );
            }

            String paisActual = (String) filtroPais.getSelectedItem();

            filtroDepartamento.removeAllItems();
            filtroDepartamento.addItem("Todos");

            for (Comunidad comunidad : motor.getComunidades()) {
                if (("Todos".equals(paisActual)
                        || comunidad.getPais().equalsIgnoreCase(paisActual))
                        && !comunidad.getDepartamento().isBlank()) {

                    filtroDepartamento.addItem(comunidad.getDepartamento());
                }
            }

            if (departamentoAnterior != null) {
                filtroDepartamento.setSelectedItem(departamentos.contains(departamentoAnterior)
                        ? departamentoAnterior : "Todos");
            }

            String departamentoActual =
                    (String) filtroDepartamento.getSelectedItem();

            filtroCiudad.removeAllItems();
            filtroCiudad.addItem("Todos");

            for (Comunidad comunidad : motor.getComunidades()) {
                if (("Todos".equals(paisActual)
                        || comunidad.getPais().equalsIgnoreCase(paisActual))
                        && ("Todos".equals(departamentoActual)
                        || comunidad.getDepartamento().equalsIgnoreCase(departamentoActual))
                        && !comunidad.getCiudad().isBlank()) {

                    filtroCiudad.addItem(comunidad.getCiudad());
                }
            }

            if (ciudadAnterior != null) {
                filtroCiudad.setSelectedItem(
                        ciudades.contains(ciudadAnterior) ? ciudadAnterior : "Todos"
                );
            }

        } finally {
            actualizandoFiltros = false;
        }
    }
    private void eliminarComunidad(Long id) {

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas eliminar esta comunidad?\n"
                        + "Esta acción no se puede deshacer.",
                "Eliminar comunidad",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (motor.eliminarComunidad(id)) {

            JOptionPane.showMessageDialog(
                    this,
                    "La comunidad ha sido eliminada."
            );

            actualizarFiltrosGeograficos();
            actualizarTarjetas();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible eliminar la comunidad."
            );
        }
    }
}

