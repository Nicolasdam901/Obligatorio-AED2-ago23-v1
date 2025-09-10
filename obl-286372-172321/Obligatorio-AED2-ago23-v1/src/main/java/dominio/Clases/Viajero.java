package dominio.Clases;

import interfaz.TipoViajero;

import java.util.Objects;

public class Viajero implements Comparable<Viajero> {
    private String cedula;
    private String nombre;
    private int edad;
    private TipoViajero tipo;

    public Viajero(String cedula, String nombre, int edad, TipoViajero tipo) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.edad = edad;
        this.tipo = tipo;
    }


    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public void setTipo(TipoViajero tipo) {
        this.tipo = tipo;
    }

    public TipoViajero getTipo() {
        return tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Viajero viajero = (Viajero) o;
        return Objects.equals(cedula, viajero.cedula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cedula, nombre, edad, tipo);
    }

    @Override
    public String toString() {
        return cedula + ";" + nombre + ";" + edad + ";" + tipo;
    }


    @Override
    public int compareTo(Viajero otro) {
        String cedula1 = this.cedula.replaceAll("[.-]", "");
        String cedula2 = otro.cedula.replaceAll("[.-]", "");

        return Integer.parseInt(cedula1) - Integer.parseInt(cedula2);
    }
}