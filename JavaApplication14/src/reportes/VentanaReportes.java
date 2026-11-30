package reportes;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import proyectosdepartamentos.Proyecto;
import proyectosdepartamentos.Unidad;
import ventas.Venta;
import ventas.Cuota;
import avanceobra.TorreObra;

public class VentanaReportes extends JFrame {
    private GestorReportes gestor = new GestorReportes();
    private proyectosdepartamentos.VentanaProyectos fuenteProyectos;
    private ventas.VentanaVentas fuenteVentas;
    private avanceobra.GestorAvanceObra fuenteAvance;
    private DefaultTableModel modeloInventario, modeloProductividad, modeloMorosidad, modeloIngresos;
    private JTextField fechaDesde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10), fechaHasta = new JTextField(LocalDate.now().toString(), 10);
    private JLabel totalIngresos = new JLabel("Total del rango: S/ 0.00");
    public VentanaReportes() { this(null,null,null); }
    public VentanaReportes(proyectosdepartamentos.VentanaProyectos proyectos, ventas.VentanaVentas ventas, avanceobra.GestorAvanceObra avance) {
        fuenteProyectos=proyectos; fuenteVentas=ventas; fuenteAvance=avance; setTitle("Reportes Gerenciales"); setSize(980,620); setLocationRelativeTo(null); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JTabbedPane tabs=new JTabbedPane();
        modeloInventario=model(new String[]{"Proyecto","Torre","Disponibles","Separadas","Vendidas","Entregadas","% vendido"});
        modeloProductividad=model(new String[]{"Empleado","Rol","Proyecto","Ventas cerradas","Monto vendido (S/)","Avance obra (%)"});
        modeloMorosidad=model(new String[]{"Cliente","Contrato","Proyecto","Adeudado (S/)","Días atraso"});
        modeloIngresos=model(new String[]{"Fecha","Proyecto","Unidad","Concepto","Monto (S/)"});
        JTable ti=new JTable(modeloInventario), tp=new JTable(modeloProductividad), tm=new JTable(modeloMorosidad), tg=new JTable(modeloIngresos);
        tabs.addTab("Inventario", panel(ti, "Actualizar desde módulos", this::actualizarInventario));
        tabs.addTab("Productividad", panel(tp, "Agregar registro de asesor", this::agregarProductividad));
        tabs.addTab("Cartera morosa", panel(tm, "Actualizar desde ventas", this::actualizarMorosidad));
        JPanel ingresos=panel(tg,"Actualizar desde pagos",this::actualizarIngresos); JPanel filtros=new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Desde (AAAA-MM-DD):")); filtros.add(fechaDesde); filtros.add(new JLabel("Hasta:")); filtros.add(fechaHasta);
        JButton total=new JButton("Calcular total"); total.addActionListener(e->calcularTotal()); filtros.add(total); filtros.add(totalIngresos); ingresos.add(filtros,BorderLayout.NORTH); tabs.addTab("Ingresos por fechas",ingresos);
        add(tabs); actualizarInventario(); actualizarProductividad(); actualizarMorosidad(); actualizarIngresos();
    }
    private DefaultTableModel model(String[] cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private JPanel panel(JTable t,String accion,Runnable r){JPanel p=new JPanel(new BorderLayout());p.add(new JScrollPane(t),BorderLayout.CENTER);JButton b=new JButton(accion);b.addActionListener(e->r.run());p.add(b,BorderLayout.SOUTH);return p;}
    public void actualizarDatos(){actualizarInventario();actualizarProductividad();actualizarMorosidad();actualizarIngresos();}
    private void actualizarInventario(){modeloInventario.setRowCount(0); if(fuenteProyectos==null)return;
        for(Proyecto p:fuenteProyectos.getProyectos()){
            for(int i=0;i<p.getCantidadUnidades();i++){Unidad u=p.getUnidades()[i]; String torre=u.getTorre(); int d=0,s=0,v=0,en=0;
                for(int j=0;j<p.getCantidadUnidades();j++){Unidad x=p.getUnidades()[j];if(x.getTorre().equalsIgnoreCase(torre)){if(x.getEstado().equalsIgnoreCase("Disponible"))d++;else if(x.getEstado().equalsIgnoreCase("Separada"))s++;else if(x.getEstado().equalsIgnoreCase("Vendida"))v++;else if(x.getEstado().equalsIgnoreCase("Entregada"))en++;}}
                boolean ya=false;for(int r=0;r<modeloInventario.getRowCount();r++)if(modeloInventario.getValueAt(r,0).equals(p.getCodigo())&&modeloInventario.getValueAt(r,1).equals(torre))ya=true;
                if(!ya){int total=d+s+v+en;double pct=total==0?0:(v+en)*100.0/total;modeloInventario.addRow(new Object[]{p.getCodigo()+" - "+p.getNombre(),torre,d,s,v,en,String.format("%.1f%%",pct)});}
            }
        }
    }
    private void actualizarProductividad(){
        modeloProductividad.setRowCount(0);
        if(fuenteProyectos!=null){
            for(Proyecto p:fuenteProyectos.getProyectos()){
                int cerradas=0; double monto=0;
                if(fuenteVentas!=null)for(Venta v:fuenteVentas.getVentas()){if(proyectoNombre(v).equals(p.getCodigo()+" - "+p.getNombre())){if(v.getEstado().equals("Contrato Firmado")||v.getEstado().equals("En Morosidad")||v.getEstado().equals("Entregada")){cerradas++;monto+=v.getPrecioFinal();}}}
                double avance=0;int torres=0;
                if(fuenteAvance!=null)for(int i=0;i<fuenteAvance.getCantidadTorres();i++){TorreObra t=fuenteAvance.getTorres()[i];if(t.getProyecto().equalsIgnoreCase(p.getCodigo())){avance+=t.getAvancePonderado();torres++;}}
                avance=torres==0?0:avance/torres;
                modeloProductividad.addRow(new Object[]{"Ventas del proyecto", "Automático", p.getCodigo()+" - "+p.getNombre(), cerradas, String.format("%.2f",monto), String.format("%.1f",avance)});
            }
        }
        DatoProductividad[] manuales=gestor.getProductividad();
        for(int i=0;i<gestor.getNProductividad();i++){DatoProductividad d=manuales[i];modeloProductividad.addRow(new Object[]{d.getEmpleado(),d.getRol(),d.getProyecto(),d.getVentasCerradas(),String.format("%.2f",d.getMontoVendido()),d.getAvanceObra()});}
    }
    private void actualizarMorosidad(){modeloMorosidad.setRowCount(0);if(fuenteVentas==null)return;LocalDate hoy=LocalDate.now();
        for(Venta v:fuenteVentas.getVentas()){v.actualizarMorosidad(hoy);int vencidas=v.contarCuotasVencidas(hoy);if(vencidas>=3){double ade=0;LocalDate vencimiento=null;Cuota[] cs=v.getCronograma();for(int i=0;i<v.getCantidadCronograma();i++){if(!cs[i].isPagada()&&cs[i].getFechaVencimiento().isBefore(hoy)){ade+=cs[i].getMonto()-cs[i].getPagado();if(vencimiento==null||cs[i].getFechaVencimiento().isBefore(vencimiento))vencimiento=cs[i].getFechaVencimiento();}}
            int dias=vencimiento==null?0:(int)(hoy.toEpochDay()-vencimiento.toEpochDay());modeloMorosidad.addRow(new Object[]{v.getCliente().nombreCompleto(),v.getNumeroContrato(),proyectoNombre(v),String.format("%.2f",ade),dias});}}
    }
    private String proyectoNombre(Venta v){if(fuenteProyectos==null)return "";Proyecto p=fuenteProyectos.buscarProyectoDeUnidad(v.getUnidad());return p==null?"":p.getCodigo()+" - "+p.getNombre();}
    private void actualizarIngresos(){modeloIngresos.setRowCount(0);if(fuenteVentas==null)return;
        for(Venta v:fuenteVentas.getVentas()){String pro=proyectoNombre(v);for(int i=0;i<v.getCantidadIngresos();i++)modeloIngresos.addRow(new Object[]{v.getFechaIngreso(i),pro,v.getUnidad().getCodigo(),v.getConceptoIngreso(i),String.format("%.2f",v.getMontoIngreso(i))});}calcularTotal();}
    private void calcularTotal(){try{LocalDate d=LocalDate.parse(fechaDesde.getText().trim()),h=LocalDate.parse(fechaHasta.getText().trim());if(h.isBefore(d))throw new Exception();double total=0;for(int i=0;i<modeloIngresos.getRowCount();i++){LocalDate f=LocalDate.parse(modeloIngresos.getValueAt(i,0).toString());if(!f.isBefore(d)&&!f.isAfter(h))total+=Double.parseDouble(modeloIngresos.getValueAt(i,4).toString());}totalIngresos.setText("Total del rango: S/ "+String.format("%.2f",total));}catch(Exception e){JOptionPane.showMessageDialog(this,"Ingrese un rango válido (AAAA-MM-DD), con fecha final posterior o igual a la inicial.");}}
    private void agregarProductividad(){JTextField emp=new JTextField(),rol=new JTextField(),pro=new JTextField(),ventas=new JTextField(),monto=new JTextField(),avance=new JTextField();Object[] campos={"Empleado",emp,"Rol",rol,"Proyecto",pro,"Ventas cerradas",ventas,"Monto vendido (S/)",monto,"Avance obra (%)",avance};if(JOptionPane.showConfirmDialog(this,campos,"Productividad manual (no conectada a empleados)",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;try{int n=Integer.parseInt(ventas.getText());double m=Double.parseDouble(monto.getText()),a=Double.parseDouble(avance.getText());if(emp.getText().trim().isEmpty()||rol.getText().trim().isEmpty()||pro.getText().trim().isEmpty()||n<0||m<0||a<0||a>100)throw new Exception();if(!gestor.agregarProductividad(new DatoProductividad(emp.getText(),rol.getText(),pro.getText(),n,m,a)))throw new Exception(); actualizarProductividad();}catch(Exception e){JOptionPane.showMessageDialog(this,"Datos inválidos.");}}
}
