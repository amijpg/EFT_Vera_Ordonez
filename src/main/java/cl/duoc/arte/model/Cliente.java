package cl.duoc.arte.model;
import cl.duoc.arte.model.ReglaNegocioException;
public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    // constructores con parametros y sin parametros
    public Cliente(String codigo, String nombre, String correo) throws ReglaNegocioException {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public Cliente() {
        this.codigo = "no codigo";
        this.nombre = "no nombre";
        this.correo = "no correo";
    }


    // getters and setters

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;

        //// ME FALTA ESTA REGLA DE NEGOCIO
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ReglaNegocioException{
        if (nombre == null || nombre.isBlank()){
            throw new ReglaNegocioException("el nombre del cliente no puede estar vacio");
        }else{
            this.nombre = nombre.trim();
        }
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;

        //// ME FALTA ESTA REGLA DE NEGOCIO
    }

    @Override
    public String toString(){
        return codigo + "-" + nombre;
    }

}
