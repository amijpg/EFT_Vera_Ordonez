package cl.duoc.arte.model;

public class Vinilo extends OrdenDecoracion{
    private String material;
    private String acabado;

    public Vinilo(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente, String material, String acabado) throws ReglaNegocioException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);
        this.material = material;
        this.acabado = acabado;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ReglaNegocioException {
        if (material == null || !material.equalsIgnoreCase("papel") && !material.equalsIgnoreCase("pvc")){
            throw new ReglaNegocioException("el material debe ser papel o pvc");
        }else{
            this.material = material;
        }
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) throws ReglaNegocioException{
        if (acabado == null || !acabado.equalsIgnoreCase("mate") && !acabado.equalsIgnoreCase("brillante")){
            throw new ReglaNegocioException("el acabado debe ser mate o brillante");
        }else{
            this.acabado = acabado;
        }
    }

    @Override
    public int calcularValor() {
        int tarifaMaterial = material.equals("papel") ? 2000 : 3500;
        int recargoAcabado = acabado.equals("mate") ? 0 : 500;
        return getCantidadSectores() * (tarifaMaterial + recargoAcabado);
    }

    @Override
    public String obtenerResumen() {
        return "";
        //este tambien me falto pq no entiendo como hacerlo
    }
}
