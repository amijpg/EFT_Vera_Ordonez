package cl.duoc.arte.model;

public abstract class OrdenDecoracion implements Resumible{
    // codigo es final pq es inmutable, una vez ingresado no debe cambiar
    private final String codigo;
    private String descripcion;
    private int cantidadSectores;
    private String estado;
    private Cliente cliente;


    public OrdenDecoracion(String codigo, String descripcion, int cantidadSectores, String estado, Cliente cliente) throws ReglaNegocioException{
        //Regla: rl codigo que se ingrese tiene que tener la sig. estructura: "MUR-0001"
        boolean valido = codigo != null && codigo.length()==8 && codigo.startsWith("MUR-");

        if(valido){
            //Revisamos que los 4 últimos carácteres (uno por uno) sean NÚMEROS.
            for( int i=4; i < codigo.length(); i++){
                if(!Character.isDigit(codigo.charAt(i))){
                    valido = false;
                }
            }
        }

        if ((!valido)){
            throw new ReglaNegocioException("El código de la orden debe tener el formato 'MUR-0000'");
        }
        this.codigo = codigo;


        //Ponemos qu toda orden parte como "pendiente"
        this.estado = "Pendiente";

        //Los siguientes "set" revisan sus reglas:
        setDescripcion(descripcion);
        setCantidadSectores(cantidadSectores);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ReglaNegocioException{
        if (descripcion == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("La descripción no puede estar vacía.");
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
        // Cambié esto porque antes aceptaba "finalizado", pero la base de datos solo entiende "Finalizada" yaque así está escrita en esta. Por eso al guardar daba error, ahora los dos usan las mismas tres palabras ;).
        if (estado == null) {
            throw new ReglaNegocioException("El estado no puede estar vacío.");
        }
        if (estado.equalsIgnoreCase("pendiente")) {
            this.estado = "Pendiente";

        } else if (estado.equalsIgnoreCase("en proceso")) {
            this.estado = "En proceso";

        } else if (estado.equalsIgnoreCase("finalizada")) {
            this.estado = "Finalizada";

        } else {
            throw new ReglaNegocioException("Estado inválido. Use Pendiente, En proceso o Finalizada.");
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ReglaNegocioException{
        if (cliente == null){
            throw new ReglaNegocioException("La orden debe estar asociada a un cliente.");
        }else{
            this.cliente = cliente;
        }
    }

    public abstract int calcularValor();


    public String getTipo(){ return this instanceof Pintura ? "Pintura" : "Vinilo";}
}
