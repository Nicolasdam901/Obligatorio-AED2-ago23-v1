package dominio.Exceptions;

import dominio.Exceptions.VacioException;

public class validador {


    public static String noVacio(String a) throws VacioException {

        if (a == null || a.isEmpty())
            throw new VacioException();
        return a;
    }

    public static int noVacio(int a) throws VacioException {

        if (a <= 0)
            throw new VacioException();
        return a;
    }

    public static double noVacio(double a) throws VacioException {

        if (a <= 0)
            throw new VacioException();
        return a;
    }

    public static <T> T noVacio(T a) throws VacioException {
        if (a == null)
            throw new VacioException();
        return a;
    }
}
