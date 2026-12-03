package cl.duoc.arte.model;

public abstract class OrdenDecoracion implements Resumible{
    // codigo es final pq es inmutable, una vez ingresado no debe cambiar
    private final String codigo;
    private String descripcion;
    private int cantidadSectores;
    private String estado;
    private Cliente cliente;


    public OrdenDecoracion(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente) throws ReglaNegocioException{
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadSectores = cantidadSectores;
        this.estado = "pendiente";
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ReglaNegocioException{
        if (descripcion == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("la descripicion no puede estar vacia");
        }else{
            this.descripcion = descripcion;
        }
    }

    public int getCantidadSectores() {
        return cantidadSectores;
    }

    public void setCantidadSectores(int cantidadSectores) throws ReglaNegocioException{
        if (cantidadSectores < 1 || cantidadSectores > 100) {
            throw new ReglaNegocioException("La cantidad de sectores debe estar entre 1 y 100.");
        }else{
            this.cantidadSectores = cantidadSectores;
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ReglaNegocioException{
        if (estado == null || !estado.equalsIgnoreCase("en proceso") && !estado.equalsIgnoreCase("pendiente") && !estado.equalsIgnoreCase("finalizado")){
            throw new ReglaNegocioException("Estado invalido");
        }else{
            this.estado = estado;
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ReglaNegocioException{
        if (cliente == null){
            throw new ReglaNegocioException("debe de estar asociado a un cliente");
        }else{
            this.cliente = cliente;
        }
    }

    public abstract int calcularValor();


    public String getTipo(){ return this instanceof Pintura ? "Pintura" : "Vinilo";}
}
