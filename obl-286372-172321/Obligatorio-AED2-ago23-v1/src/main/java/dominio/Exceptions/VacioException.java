package dominio.Exceptions;

public class VacioException extends Exception {

    public VacioException() {
        super("El valor es vacio");
    }
}
