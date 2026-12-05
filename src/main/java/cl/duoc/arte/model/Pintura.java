package cl.duoc.arte.model;

public class Pintura extends OrdenDecoracion {
    private int metrosCuadrados;
    private String superficie;

    public Pintura(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente, int metrosCuadrados, String superficie) throws ReglaNegocioException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);

        // CAMBIO : usamos los "set" en vez de guardar directo. Así se revisa que los metros cuadrados estén entre 1 y 500 y que la superficie sea lisa o rugosa, también cuando se crea la pintura (no solo al editarla).
        setMetrosCuadrados(metrosCuadrados);
        setSuperficie(superficie);
    }

    public int getMetrosCuadrados() {

        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        if (metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new ReglaNegocioException("Los metros cuadrados deben de ser entre 1 y 500");
        } else {

            this.metrosCuadrados = metrosCuadrados;
        }
    }

    public String getSuperficie() {

        return superficie;
    }

    public void setSuperficie(String superficie) {
        if (superficie == null || !superficie.equalsIgnoreCase("lisa") && !superficie.equalsIgnoreCase("rugosa")) {
            throw new ReglaNegocioException("la superficie debe ser o rugosa o lisa");
        } else {
            this.superficie = superficie;
        }
    }

    @Override
    public int calcularValor() {
        // CAMBIO: "equalsIgnoreCase" compara sin fijarse en mayúsculas.
        // Antes, si escribían "Lisa" con L mayúscula, el programa creía que no era lisa
        // y cobraba 150 en vez de 50.
        int tarifa = superficie.equalsIgnoreCase("lisa") ? 50 : 150;
        return getCantidadSectores() * metrosCuadrados * tarifa;
    }

    @Override
    public String obtenerResumen() {
        //Se arma una frase con los datos y el valor, por ejemplo:
        // MUR-0001 | Pintura | 2 sectores | 10 m² | Rugosa | $3000
        // Usa calcularValor(), así el resumen siempre muestra el valor correcto.
        return getCodigo() + " | Pintura | " + getCantidadSectores() + " sectores | "
                + metrosCuadrados + " m² | " + superficie + " | $" + calcularValor();
    }
}
