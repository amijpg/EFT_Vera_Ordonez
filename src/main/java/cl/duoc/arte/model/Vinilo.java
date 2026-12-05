package cl.duoc.arte.model;

public class Vinilo extends OrdenDecoracion{
    private String material;
    private String acabado;

    public Vinilo(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente, String material, String acabado) throws ReglaNegocioException {
        super(codigo, descripcion, cantidadSectores, estado, cliente);

        // CAMBIO: usamos los "set" en vez de guardar directo, con esto se revisa que el material sea papel o PVC y el acabado sea mate o brillante desde que se crea el vinilo.
        setMaterial(material);
        setAcabado(acabado);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ReglaNegocioException {
        if (material == null || !material.equalsIgnoreCase("papel") && !material.equalsIgnoreCase("pvc")){
            throw new ReglaNegocioException("El material debe ser papel o pvc.");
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
        // CAMBIO: comparamos sin fijarnos en mayúsculas con esto, ya que antes si se escribía con mayúscula el programa se equivocaba y cobraba como si fuera PVC (3500) y sumaba el recargo de brillante (500).
        int tarifaMaterial = material.equalsIgnoreCase("papel") ? 2000 : 3500;
        int recargoAcabado = acabado.equalsIgnoreCase("mate") ? 0 : 500;
        return getCantidadSectores() * (tarifaMaterial + recargoAcabado);
    }

    @Override
    public String obtenerResumen() {
        // Ahora arma una frase con los datos y el valor, por ejemplo:
        // MUR-0002 | Vinilo | 3 sectores | PVC | Brillante | $12000
        return getCodigo() + " | Vinilo | " + getCantidadSectores() + " sectores | "
                + material + " | " + acabado + " | $" + calcularValor();
    }
}
