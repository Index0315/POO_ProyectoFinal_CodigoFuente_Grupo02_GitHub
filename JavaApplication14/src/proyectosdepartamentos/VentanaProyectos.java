package proyectosdepartamentos;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaProyectos extends JFrame {

    private Proyecto[] proyectos = new Proyecto[100];
    private int cantidadProyectos = 0;

    private DefaultTableModel modeloProyectos;
    private DefaultTableModel modeloUnidades;
    private JTable tablaProyectos;
    private JTable tablaUnidades;
    private int[] indicesUnidadesMostradas = new int[200];
    private int cantidadUnidadesMostradas = 0;
    private JComboBox<String> filtroTorre = new JComboBox<>();
    private JComboBox<String> filtroPiso = new JComboBox<>();
    private boolean cargandoFiltros;
    private boolean soloDisponibles;
    private ventas.VentanaVentas ventas;
    private adicionales.VentanaAdicionales adicionales;
    private avanceobra.GestorAvanceObra avance;
    private personal.GestionEmpleados personal;

    public void setFuentes(ventas.VentanaVentas ventas, adicionales.VentanaAdicionales adicionales,
            avanceobra.GestorAvanceObra avance, personal.GestionEmpleados personal) {
        this.ventas = ventas;
        this.adicionales = adicionales;
        this.avance = avance;
        this.personal = personal;
    }

    private boolean proyectoTieneRegistros(String codigo) {
        if (ventas != null && ventas.proyectoEnVenta(codigo)) {
            return true;
        }
        if (adicionales != null && (adicionales.getAdicionales(codigo).length > 0
                || adicionales.getPaquetes(codigo).length > 0)) {
            return true;
        }
        if (avance != null) {
            for (int i = 0; i < avance.getCantidadTorres(); i++) {
                if (avance.getTorres()[i].getProyecto().equalsIgnoreCase(codigo)) {
                    return true;
                }
            }
        }
        if (personal != null) {
            for (int i = 0; i < personal.getCantidad(); i++) {
                if (personal.getEmpleados()[i].getProyecto().equalsIgnoreCase(codigo)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean ultimaUnidadConAvance(Proyecto proyecto, Unidad unidad) {
        if (avance == null || avance.buscarTorre(proyecto.getCodigo(), unidad.getTorre()) == null) {
            return false;
        }
        for (int i = 0; i < proyecto.getCantidadUnidades(); i++) {
            Unidad otra = proyecto.getUnidades()[i];
            if (otra != unidad && otra.getTorre().equalsIgnoreCase(unidad.getTorre())) {
                return false;
            }
        }
        return true;
    }

    private void cargarFiltros() {
        cargandoFiltros = true;
        filtroTorre.removeAllItems();
        filtroPiso.removeAllItems();
        filtroTorre.addItem("Todas");
        filtroPiso.addItem("Todos");
        Proyecto p = proyectoSeleccionado();
        if (p != null) {
            for (int i = 0; i < p.getCantidadUnidades(); i++) {
                String torre = p.getUnidades()[i].getTorre();
                boolean existe = false;
                for (int j = 1; j < filtroTorre.getItemCount(); j++) {
                    if (filtroTorre.getItemAt(j).equalsIgnoreCase(torre)) existe = true;
                }
                if (!existe) filtroTorre.addItem(torre);
            }
            for (int i = 1; i <= p.getPisosPorTorre(); i++) filtroPiso.addItem(String.valueOf(i));
        }
        cargandoFiltros = false;
    }


    public VentanaProyectos() {
        setTitle("Gestión de proyectos y departamentos");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        construirInterfaz();
    }

    public Proyecto[] getProyectos() {
        Proyecto[] copia = new Proyecto[cantidadProyectos];
        for (int i = 0; i < cantidadProyectos; i++) {
            copia[i] = proyectos[i];
        }
        return copia;
    }

    public int getCantidadProyectos() {
        return cantidadProyectos;
    }
    public Proyecto buscarProyectoDeUnidad(Unidad unidad) {
        for (int i = 0; i < cantidadProyectos; i++) if (proyectos[i].buscarUnidad(unidad.getCodigo()) == unidad) return proyectos[i];
        return null;
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        JLabel titulo = new JLabel("PROYECTOS Y DEPARTAMENTOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);

        modeloProyectos = new DefaultTableModel(new String[]{"Código", "Proyecto", "Distrito", "Torres", "Pisos", "Entrega"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaProyectos = new JTable(modeloProyectos);
        modeloUnidades = new DefaultTableModel(new String[]{"Código", "Torre", "Piso", "Tipo", "Área techada", "Área libre", "Dorm.", "Vista", "Precio", "Estado"}, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaUnidades = new JTable(modeloUnidades);
        // Colores en la columna Estado; no cambian los datos de la unidad.
        tablaUnidades.getColumnModel().getColumn(9).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionado, boolean foco, int fila, int columna) {
                Component celda = super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
                if (!seleccionado) {
                    celda.setForeground(Color.BLACK);
                    celda.setBackground(Color.WHITE);
                    if ("Disponible".equals(valor)) celda.setBackground(new Color(190, 235, 195));
                    if ("Separada".equals(valor)) celda.setBackground(new Color(255, 235, 160));
                    if ("Vendida".equals(valor)) celda.setBackground(new Color(250, 185, 185));
                    if ("Entregada".equals(valor)) celda.setBackground(new Color(185, 215, 250));
                }
                return celda;
            }
        });

        JPanel centro = new JPanel(new GridLayout(2, 1, 5, 5));
        centro.add(new JScrollPane(tablaProyectos));
        centro.add(new JScrollPane(tablaUnidades));
        add(centro, BorderLayout.CENTER);

        JPanel botonesProyecto = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNuevoProyecto = new JButton("Registrar proyecto");
        JButton btnEditarProyecto = new JButton("Modificar proyecto");
        JButton btnEliminarProyecto = new JButton("Eliminar proyecto");
        botonesProyecto.add(btnNuevoProyecto);
        botonesProyecto.add(btnEditarProyecto);
        botonesProyecto.add(btnEliminarProyecto);

        JPanel botonesUnidad = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNuevaUnidad = new JButton("Registrar departamento");
        JButton btnEditarUnidad = new JButton("Modificar departamento");
        JButton btnEliminarUnidad = new JButton("Eliminar departamento");
        JButton btnVerDisponibles = new JButton("Ver disponibles");
        JButton btnVerTodas = new JButton("Mostrar todas");
        botonesUnidad.add(btnNuevaUnidad);
        botonesUnidad.add(btnEditarUnidad);
        botonesUnidad.add(btnEliminarUnidad);
        botonesUnidad.add(btnVerDisponibles);
        botonesUnidad.add(btnVerTodas);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Torre:"));
        filtros.add(filtroTorre);
        filtros.add(new JLabel("Piso:"));
        filtros.add(filtroPiso);
        JPanel inferior = new JPanel(new GridLayout(3, 1));
        inferior.add(filtros);
        inferior.add(botonesProyecto);
        inferior.add(botonesUnidad);
        add(inferior, BorderLayout.SOUTH);

        btnNuevoProyecto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarProyecto();
            }
        });
        btnEditarProyecto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarProyecto();
            }
        });
        btnEliminarProyecto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarProyecto();
            }
        });
        btnNuevaUnidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrarUnidad();
            }
        });
        btnEditarUnidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarUnidad();
            }
        });
        btnEliminarUnidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarUnidad();
            }
        });
        btnVerDisponibles.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarDisponibles();
            }
        });
        btnVerTodas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarTablaUnidades(false);
            }
        });

        filtroTorre.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!cargandoFiltros) actualizarTablaUnidades(soloDisponibles);
            }
        });
        filtroPiso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!cargandoFiltros) actualizarTablaUnidades(soloDisponibles);
            }
        });
        cargarFiltros();
        tablaProyectos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarFiltros();
                    actualizarTablaUnidades(false);
                }
            }
        });
    }

    private int indiceProyectoSeleccionado() {
        return tablaProyectos.getSelectedRow();
    }

    private Proyecto proyectoSeleccionado() {
        int fila = indiceProyectoSeleccionado();
        if (fila >= 0 && fila < cantidadProyectos) {
            return proyectos[fila];
        }
        return null;
    }

    private void registrarProyecto() {
        JTextField codigo = new JTextField();
        JTextField nombre = new JTextField();
        JTextField direccion = new JTextField();
        JTextField distrito = new JTextField();
        JTextField torres = new JTextField();
        JTextField pisos = new JTextField();
        JTextField entrega = new JTextField("AAAA-MM-DD");
        Object[] campos = {"Código", codigo, "Nombre del condominio", nombre, "Dirección", direccion,
            "Distrito", distrito, "Cantidad de torres", torres, "Pisos por torre", pisos, "Fecha estimada de entrega", entrega};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar proyecto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (buscarProyecto(codigo.getText()) != null) {
                    throw new Exception("El código de proyecto ya existe.");
                }
                validarTexto(codigo.getText(), "Código");
                validarTexto(nombre.getText(), "Nombre");
                validarTexto(direccion.getText(), "Direccion");
                validarTexto(distrito.getText(), "Distrito");
                validarTexto(entrega.getText(), "Fecha estimada");
                java.time.LocalDate.parse(entrega.getText().trim());
                int nTorres = Integer.parseInt(torres.getText());
                int nPisos = Integer.parseInt(pisos.getText());
                if (nTorres <= 0 || nPisos <= 0) {
                    throw new Exception("Torres y pisos deben ser mayores que cero.");
                }
                if (cantidadProyectos == proyectos.length) {
                    throw new Exception("Se alcanzó el límite de proyectos.");
                }
                proyectos[cantidadProyectos] = new Proyecto(codigo.getText().trim(), nombre.getText().trim(), direccion.getText().trim(),
                        distrito.getText().trim(), nTorres, nPisos, entrega.getText().trim());
                cantidadProyectos++;
                actualizarTablaProyectos();
            } catch (Exception ex) {
                mensajeError(ex.getMessage());
            }
        }
    }

    private void modificarProyecto() {
        Proyecto p = proyectoSeleccionado();
        if (p == null) {
            mensajeError("Selecciona un proyecto en la tabla.");
            return;
        }
        JTextField nombre = new JTextField(p.getNombre());
        JTextField direccion = new JTextField(p.getDireccion());
        JTextField distrito = new JTextField(p.getDistrito());
        JTextField torres = new JTextField(String.valueOf(p.getCantidadTorres()));
        JTextField pisos = new JTextField(String.valueOf(p.getPisosPorTorre()));
        JTextField entrega = new JTextField(p.getFechaEntrega());
        Object[] campos = {"Nombre", nombre, "Dirección", direccion, "Distrito", distrito, "Torres", torres, "Pisos por torre", pisos, "Entrega", entrega};
        if (JOptionPane.showConfirmDialog(this, campos, "Modificar proyecto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int nTorres = Integer.parseInt(torres.getText());
                int nPisos = Integer.parseInt(pisos.getText());
                if (nTorres <= 0 || nPisos <= 0) {
                    throw new Exception("Torres y pisos deben ser mayores que cero.");
                }
                validarTexto(nombre.getText(), "Nombre");
                validarTexto(direccion.getText(), "Direccion");
                validarTexto(distrito.getText(), "Distrito");
                java.time.LocalDate.parse(entrega.getText().trim());
                for (int i = 0; i < p.getCantidadUnidades(); i++) {
                    if (p.getUnidades()[i].getPiso() > nPisos) {
                        throw new Exception("Hay unidades registradas en pisos superiores.");
                    }
                }
                if (nTorres < p.contarTorres(null)) {
                    throw new Exception("No puede reducir las torres por debajo de las registradas.");
                }
                p.setNombre(nombre.getText().trim());
                p.setDireccion(direccion.getText().trim());
                p.setDistrito(distrito.getText().trim());
                p.setCantidadTorres(nTorres);
                p.setPisosPorTorre(nPisos);
                p.setFechaEntrega(entrega.getText().trim());
                actualizarTablaProyectos();
            } catch (Exception ex) {
                mensajeError(ex.getMessage());
            }
        }
    }

    private void eliminarProyecto() {
        int fila = indiceProyectoSeleccionado();
        if (fila < 0) {
            mensajeError("Selecciona un proyecto.");
            return;
        }
        Proyecto proyecto = proyectos[fila];
        if (proyectoTieneRegistros(proyecto.getCodigo())) {
            mensajeError("El proyecto tiene ventas, adicionales, obra o ingenieros asociados.");
            return;
        }
        for (int i = 0; i < proyecto.getCantidadUnidades(); i++) {
            if (!proyecto.getUnidades()[i].getEstado().equals("Disponible")) {
                mensajeError("El proyecto tiene unidades comprometidas en ventas.");
                return;
            }
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar el proyecto seleccionado y sus departamentos?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            for (int i = fila; i < cantidadProyectos - 1; i++) {
                proyectos[i] = proyectos[i + 1];
            }
            proyectos[cantidadProyectos - 1] = null;
            cantidadProyectos--;
            actualizarTablaProyectos();
            actualizarTablaUnidades(false);
        }
    }

    private void registrarUnidad() {
        Proyecto p = proyectoSeleccionado();
        if (p == null) {
            mensajeError("Primero selecciona un proyecto.");
            return;
        }
        Unidad nueva = formularioUnidad(null);
        if (nueva != null) {
            if (p.agregarUnidad(nueva)) {
                cargarFiltros();
                actualizarTablaUnidades(false);
            } else {
                mensajeError("Código repetido, torre/piso inválido o límite de departamentos alcanzado.");
            }
        }
    }

    private void modificarUnidad() {
        Proyecto p = proyectoSeleccionado();
        int fila = tablaUnidades.getSelectedRow();
        if (p == null || fila < 0 || fila >= p.getCantidadUnidades()) {
            mensajeError("Selecciona un departamento.");
            return;
        }
        Unidad actual = p.getUnidades()[indicesUnidadesMostradas[fila]];
        if (!actual.getEstado().equals("Disponible") || (ventas != null && ventas.unidadEnVenta(actual))) {
            mensajeError("No modifique unidades comprometidas en una venta.");
            return;
        }
        Unidad editada = formularioUnidad(actual);
        if (editada != null) {
            if (!editada.getCodigo().equalsIgnoreCase(actual.getCodigo()) && p.buscarUnidad(editada.getCodigo()) != null) {
                mensajeError("Ya existe un departamento con ese código en este proyecto.");
                return;
            }
            if (!editada.getTorre().equalsIgnoreCase(actual.getTorre()) && ultimaUnidadConAvance(p, actual)) {
                mensajeError("La torre tiene avance registrado y debe conservar al menos una unidad.");
                return;
            }
            p.getUnidades()[indicesUnidadesMostradas[fila]] = editada;
            cargarFiltros();
            actualizarTablaUnidades(false);
        }
    }

    private Unidad formularioUnidad(Unidad u) {
        JTextField codigo = new JTextField("");
        JTextField torre = new JTextField("A");
        JTextField piso = new JTextField("1");
        JTextField areaTechada = new JTextField("");
        JTextField areaLibre = new JTextField("0");
        JTextField dormitorios = new JTextField("1");
        JComboBox<String> vista = new JComboBox<>(new String[]{"Exterior", "Interior"});
        if (u != null) {
            vista.setSelectedItem(u.getVista());
        }
        JTextField precioBase = new JTextField("");
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Flat", "Dúplex", "Penthouse"});
        JComboBox<String> estado = new JComboBox<>(new String[]{"Disponible", "Separada", "Vendida", "Entregada"});
        if (u != null) {
            tipo.setSelectedItem(u.getTipo());
            estado.setSelectedItem(u.getEstado());
        }
        estado.setEnabled(false);
        String titulo = "Registrar departamento";
        if (u != null) {
            titulo = "Modificar departamento";
            codigo.setText(u.getCodigo());
            torre.setText(u.getTorre());
            piso.setText(String.valueOf(u.getPiso()));
            areaTechada.setText(String.valueOf(u.getAreaTechada()));
            areaLibre.setText(String.valueOf(u.getAreaLibre()));
            dormitorios.setText(String.valueOf(u.getDormitorios()));
            precioBase.setText(String.valueOf(u.getPrecioBaseM2()));
        }
        Object[] campos = {"Código de departamento", codigo, "Torre", torre, "Piso", piso, "Área techada (m²)", areaTechada,
            "Área libre / terraza (m²)", areaLibre, "Dormitorios", dormitorios, "Vista", vista, "Precio base por m²", precioBase,
            "Tipo", tipo, "Estado", estado};
        if (JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            validarTexto(codigo.getText(), "Código");
            validarTexto(torre.getText(), "Torre");
            int nPiso = Integer.parseInt(piso.getText());
            int nDorm = Integer.parseInt(dormitorios.getText());
            double aTech = Double.parseDouble(areaTechada.getText());
            double aLibre = Double.parseDouble(areaLibre.getText());
            double pBase = Double.parseDouble(precioBase.getText());
            if (nPiso <= 0 || nPiso > proyectoSeleccionado().getPisosPorTorre() || nDorm < 0
                    || !Double.isFinite(aTech) || !Double.isFinite(aLibre) || !Double.isFinite(pBase)
                    || aTech <= 0 || aLibre < 0 || pBase <= 0) {
                throw new Exception("Verifica que piso, áreas y precio sean válidos.");
            }
            if (!proyectoSeleccionado().puedeUsarTorre(torre.getText().trim(), u)) {
                throw new Exception("La cantidad de torres supera el máximo del proyecto.");
            }
            String est = String.valueOf(estado.getSelectedItem());
            String v = String.valueOf(vista.getSelectedItem());
            String t = String.valueOf(tipo.getSelectedItem());
            if (t.equals("Flat")) {
                return new Flat(codigo.getText().trim(), torre.getText().trim(), nPiso, aTech, aLibre, nDorm, v, pBase, est);
            }
            if (t.equals("Dúplex")) {
                return new Duplex(codigo.getText().trim(), torre.getText().trim(), nPiso, aTech, aLibre, nDorm, v, pBase, est);
            }
            return new Penthouse(codigo.getText().trim(), torre.getText().trim(), nPiso, aTech, aLibre, nDorm, v, pBase, est);
        } catch (Exception ex) {
            mensajeError("Datos inválidos: " + ex.getMessage());
            return null;
        }
    }

    private void eliminarUnidad() {
        Proyecto p = proyectoSeleccionado();
        int fila = tablaUnidades.getSelectedRow();
        if (p == null || fila < 0 || fila >= p.getCantidadUnidades()) {
            mensajeError("Selecciona un departamento.");
            return;
        }
        Unidad unidad = p.getUnidades()[indicesUnidadesMostradas[fila]];
        if (!unidad.getEstado().equals("Disponible") || (ventas != null && ventas.unidadEnVenta(unidad))) {
            mensajeError("No elimine unidades comprometidas en una venta.");
            return;
        }
        if (ultimaUnidadConAvance(p, unidad)) {
            mensajeError("No elimine la última unidad de una torre con avance registrado.");
            return;
        }
        String codigo = unidad.getCodigo();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el departamento " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            p.eliminarUnidad(codigo);
            cargarFiltros();
            actualizarTablaUnidades(false);
        }
    }

    public void refrescarUnidades() {
        cargarFiltros();
        actualizarTablaUnidades(false);
    }

    private void mostrarDisponibles() {
        actualizarTablaUnidades(true);
    }

    private void actualizarTablaProyectos() {
        modeloProyectos.setRowCount(0);
        for (int i = 0; i < cantidadProyectos; i++) {
            Proyecto p = proyectos[i];
            modeloProyectos.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getDistrito(), p.getCantidadTorres(), p.getPisosPorTorre(), p.getFechaEntrega()});
        }
    }

    private void actualizarTablaUnidades(boolean soloDisponibles) {
        this.soloDisponibles = soloDisponibles;
        modeloUnidades.setRowCount(0);
        cantidadUnidadesMostradas = 0;
        Proyecto p = proyectoSeleccionado();
        if (p == null) {
            return;
        }
        for (int i = 0; i < p.getCantidadUnidades(); i++) {
            Unidad u = p.getUnidades()[i];
            String torre = (String) filtroTorre.getSelectedItem();
            String piso = (String) filtroPiso.getSelectedItem();
            boolean torreCoincide = torre == null || torre.equals("Todas") || torre.equalsIgnoreCase(u.getTorre());
            boolean pisoCoincide = piso == null || piso.equals("Todos") || piso.equals(String.valueOf(u.getPiso()));
            if (torreCoincide && pisoCoincide && (!soloDisponibles || u.getEstado().equals("Disponible"))) {
                indicesUnidadesMostradas[cantidadUnidadesMostradas] = i;
                cantidadUnidadesMostradas++;
                modeloUnidades.addRow(new Object[]{u.getCodigo(), u.getTorre(), u.getPiso(), u.getTipo(), u.getAreaTechada(), u.getAreaLibre(),
                    u.getDormitorios(), u.getVista(), String.format("S/ %.2f", u.calcularPrecio()), u.getEstado()});
            }
        }
    }

    private Proyecto buscarProyecto(String codigo) {
        for (int i = 0; i < cantidadProyectos; i++) {
            if (proyectos[i].getCodigo().equalsIgnoreCase(codigo.trim())) {
                return proyectos[i];
            }
        }
        return null;
    }

    private void validarTexto(String valor, String campo) throws Exception {
        if (valor == null || valor.trim().isEmpty()) {
            throw new Exception("El campo " + campo + " es obligatorio.");
        }
    }

    private void mensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}