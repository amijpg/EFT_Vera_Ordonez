package cl.duoc.arte.model;

public class Pintura extends OrdenDecoracion{
    private int metrosCuadrados;
    private String superficie;

    public Pintura(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente, int metrosCuadrados, String superficie) throws ReglaNegocioException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);
        this.metrosCuadrados = metrosCuadrados;
        this.superficie = superficie;
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        if(metrosCuadrados < 1 || metrosCuadrados > 500){
            throw new ReglaNegocioException("los metros cuadrados deben de ser entre 1 y 500");
        }else{
            this.metrosCuadrados = metrosCuadrados;
        }
    }

    public String getSuperficie() {
        return superficie;
    }

    public void setSuperficie(String superficie) {
        if (superficie == null || !superficie.equalsIgnoreCase("lisa") && !superficie.equalsIgnoreCase("rugosa")){
            throw new ReglaNegocioException("la superficie debe ser o rugosa o lisa");
        }else{
            this.superficie=superficie;
        }
    }

    @Override
    public int calcularValor() {
        int tarifa = superficie.equals("lisa") ? 50 : 150;
        return getCantidadSectores() * metrosCuadrados * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "";
        //aun no se como hacerlo
    }
}
