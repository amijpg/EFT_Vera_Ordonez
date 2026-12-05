package cl.duoc.arte.model;

public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    // constructores con parametros y sin parametros

    //Cambio: se cambia a set para que se revisen las reglas desde el inicio. Así no se puede crear un cliente con datos malo. Las reglas quedan escritas en un solo lugar
    public Cliente(String codigo, String nombre, String correo) throws ReglaNegocioException {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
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

    //Validamos que el codigo ingresado tenga la estructura solicitada, es decir,
    // que comiente con "ENT-" y luego posea 4 NÚMEROS.
    public void setCodigo(String codigo) {

        // 1. El código existe, tiene exactamente 8 caracteres y empieza con "ENT-".
        boolean valido = codigo !=null && codigo.length()==8 && codigo.startsWith("ENT-");

        //2. Revisamos que los 4 últimos carácteres sean números en su totalidad.
        if (valido){

            for (int i= 4; i <codigo.length(); i++){
                // charAt(i) es el carácter en la posición i (se empieza a contar desde 0).
                // Las posiciones 4, 5, 6 y 7 son las de los números.
                if(!Character. isDigit(codigo.charAt(i))){
                    valido = false; // Encontramos algo que no es un nombre. Ejemp: ENT-00S1
                }
            }
        }

        // 3. si algo está mal, avisamos con un mensaje claro y no se guarda.
        if (!valido) {
            throw new ReglaNegocioException("El código del cliente debe tener el formato ENT-0000.");
        }

        this.codigo = codigo;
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


    // El correo debe tener la sig. estructura: nombre@dominio.cl
    public void setCorreo(String correo) {
        //1. Validamos que el correo existe, no está vacío y no tiene espacios.
        boolean valido = correo !=null && !correo.isBlank() && !correo.contains(" ");

        if(valido){
            int arroba = correo.indexOf("@"); // indexOf("@") dice en qué posición está la arroba (o -1 si no hay).
            int punto = correo.lastIndexOf(".");// lastIndexOf(".") dice en qué posición está el último punto.

            //2. Revisamos:
                //Tiene arroba y no es el primer caracter.
                //Hay una sola "@"
                //Hay un punto después de la arroba, con al menos una letra entre ambos.
                //El punto no es el último carácter
            valido = arroba > 0
                    && arroba == correo.lastIndexOf("@")
                    && punto > arroba + 1
                    && punto < correo.length() - 1;
        }
        //3. Si algo sale mal, muestra el mensaje y no se guarda
        if (!valido) {
            throw new ReglaNegocioException("El correo no tiene un formato válido (ejemplo: nombre@dominio.cl).");
        }
        this.correo = correo;
    }

    @Override
    public String toString(){
        return codigo + "-" + nombre;
    }

}
