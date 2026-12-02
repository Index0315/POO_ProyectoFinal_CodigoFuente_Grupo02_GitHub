package avanceobra;

public class GestorAvanceObra {

    private TorreObra[] torres;
    private int cantidadTorres;
    private ObservacionGarantia[] observaciones;
    private int cantidadObservaciones;

    public GestorAvanceObra() {
        torres = new TorreObra[100];
        observaciones = new ObservacionGarantia[200];
        cantidadTorres = 0;
        cantidadObservaciones = 0;
    }

    public boolean registrarTorre(String proyecto, String torre) {
        if (cantidadTorres == torres.length || buscarTorre(proyecto, torre) != null) {
            return false;
        }
        torres[cantidadTorres] = new TorreObra(proyecto, torre);
        cantidadTorres++;
        return true;
    }

    public TorreObra buscarTorre(String proyecto, String torre) {
        for (int i = 0; i < cantidadTorres; i++) {
            if (torres[i].getProyecto().equalsIgnoreCase(proyecto) && torres[i].getTorre().equalsIgnoreCase(torre)) {
                return torres[i];
            }
        }
        return null;
    }

    public TorreObra[] getTorres() {
        return torres;
    }

    public int getCantidadTorres() {
        return cantidadTorres;
    }

    public boolean registrarObservacion(String contrato, String cliente, String descripcion, String fecha) {
        if (cantidadObservaciones >= observaciones.length) {
            return false;
        }
        observaciones[cantidadObservaciones] = new ObservacionGarantia(contrato, cliente, descripcion, fecha);
        cantidadObservaciones++;
        return true;
    }

    public ObservacionGarantia[] getObservaciones() {
        return observaciones;
    }

    public int getCantidadObservaciones() {
        return cantidadObservaciones;
    }
}