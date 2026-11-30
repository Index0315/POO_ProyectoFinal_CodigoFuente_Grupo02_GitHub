package proyectosdepartamentos;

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

    public VentanaProyectos() {
        setTitle("Gestión de proyectos y departamentos");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        construirInterfaz();
    }

    public Proyecto[] getProyectos() {
        Proyecto[] copia = new Proyecto[cantidadProyectos];
        System.arraycopy(proyectos, 0, copia, 0, cantidadProyectos);
        return copia;
    }

    public int getCantidadProyectos() { return cantidadProyectos; }
    public Proyecto buscarProyectoDeUnidad(Unidad unidad) {
        for (int i = 0; i < cantidadProyectos; i++) if (proyectos[i].buscarUnidad(unidad.getCodigo()) == unidad) return proyectos[i];
        return null;
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        JLabel titulo = new JLabel("PROYECTOS Y DEPARTAMENTOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);

        modeloProyectos = new DefaultTableModel(new String[]{"Código", "Proyecto", "Distrito", "Torres", "Pisos", "Entrega"}, 0);
        tablaProyectos = new JTable(modeloProyectos);
        modeloUnidades = new DefaultTableModel(new String[]{"Código", "Torre", "Piso", "Tipo", "Área techada", "Área libre", "Dorm.", "Vista", "Precio", "Estado"}, 0);
        tablaUnidades = new JTable(modeloUnidades);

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

        JPanel inferior = new JPanel(new GridLayout(2, 1));
        inferior.add(botonesProyecto);
        inferior.add(botonesUnidad);
        add(inferior, BorderLayout.SOUTH);

        btnNuevoProyecto.addActionListener(e -> registrarProyecto());
        btnEditarProyecto.addActionListener(e -> modificarProyecto());
        btnEliminarProyecto.addActionListener(e -> eliminarProyecto());
        btnNuevaUnidad.addActionListener(e -> registrarUnidad());
        btnEditarUnidad.addActionListener(e -> modificarUnidad());
        btnEliminarUnidad.addActionListener(e -> eliminarUnidad());
        btnVerDisponibles.addActionListener(e -> mostrarDisponibles());
        btnVerTodas.addActionListener(e -> actualizarTablaUnidades(false));

        tablaProyectos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarTablaUnidades(false);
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
        JTextField entrega = new JTextField("dd/mm/aaaa");
        Object[] campos = {"Código", codigo, "Nombre del condominio", nombre, "Dirección", direccion,
            "Distrito", distrito, "Cantidad de torres", torres, "Pisos por torre", pisos, "Fecha estimada de entrega", entrega};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar proyecto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (buscarProyecto(codigo.getText()) != null) {
                    throw new Exception("El código de proyecto ya existe.");
                }
                validarTexto(codigo.getText(), "Código");
                validarTexto(nombre.getText(), "Nombre");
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
                actualizarTablaUnidades(false);
            } else {
                mensajeError("Código repetido en este proyecto o límite de departamentos alcanzado.");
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
        Unidad editada = formularioUnidad(actual);
        if (editada != null) {
            if (!editada.getCodigo().equalsIgnoreCase(actual.getCodigo()) && p.buscarUnidad(editada.getCodigo()) != null) {
                mensajeError("Ya existe un departamento con ese código en este proyecto.");
                return;
            }
            p.getUnidades()[indicesUnidadesMostradas[fila]] = editada;
            actualizarTablaUnidades(false);
        }
    }

    private Unidad formularioUnidad(Unidad u) {
        JTextField codigo = new JTextField(u == null ? "" : u.getCodigo());
        JTextField torre = new JTextField(u == null ? "A" : u.getTorre());
        JTextField piso = new JTextField(u == null ? "1" : String.valueOf(u.getPiso()));
        JTextField areaTechada = new JTextField(u == null ? "" : String.valueOf(u.getAreaTechada()));
        JTextField areaLibre = new JTextField(u == null ? "0" : String.valueOf(u.getAreaLibre()));
        JTextField dormitorios = new JTextField(u == null ? "1" : String.valueOf(u.getDormitorios()));
        JComboBox<String> vista = new JComboBox<>(new String[]{"Exterior", "Interior"});
        if (u != null) {
            vista.setSelectedItem(u.getVista());
        }
        JTextField precioBase = new JTextField(u == null ? "" : String.valueOf(u.getPrecioBaseM2()));
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Flat", "Dúplex", "Penthouse"});
        JComboBox<String> estado = new JComboBox<>(new String[]{"Disponible", "Separada", "Vendida", "Entregada"});
        if (u != null) {
            tipo.setSelectedItem(u.getTipo());
            estado.setSelectedItem(u.getEstado());
        }
        Object[] campos = {"Código de departamento", codigo, "Torre", torre, "Piso", piso, "Área techada (m²)", areaTechada,
            "Área libre / terraza (m²)", areaLibre, "Dormitorios", dormitorios, "Vista", vista, "Precio base por m²", precioBase,
            "Tipo", tipo, "Estado", estado};
        if (JOptionPane.showConfirmDialog(this, campos, u == null ? "Registrar departamento" : "Modificar departamento", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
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
            if (nPiso <= 0 || nDorm < 0 || aTech <= 0 || aLibre < 0 || pBase <= 0) {
                throw new Exception("Verifica que piso, áreas y precio sean válidos.");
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
        String codigo = p.getUnidades()[indicesUnidadesMostradas[fila]].getCodigo();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el departamento " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            p.eliminarUnidad(codigo);
            actualizarTablaUnidades(false);
        }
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
        modeloUnidades.setRowCount(0);
        cantidadUnidadesMostradas = 0;
        Proyecto p = proyectoSeleccionado();
        if (p == null) {
            return;
        }
        for (int i = 0; i < p.getCantidadUnidades(); i++) {
            Unidad u = p.getUnidades()[i];
            if (!soloDisponibles || u.getEstado().equals("Disponible")) {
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
