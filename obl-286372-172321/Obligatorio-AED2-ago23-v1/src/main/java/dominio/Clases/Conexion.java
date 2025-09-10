package dominio.Clases;

import interfaz.TipoConexion;

import java.util.Objects;

public class Conexion implements Comparable<Conexion> {
    private String codigoCiudadOrigen;
    private String codigoCiudadDestino;
    private int identificadorConexion;
    private double costo;
    private double tiempo;
    private TipoConexion tipo;

    public Conexion(String codigoCiudadOrigen, String codigoCiudadDestino, int identificadorConexion, double costo, double tiempo, TipoConexion tipo) {
        this.codigoCiudadOrigen = codigoCiudadOrigen;
        this.codigoCiudadDestino = codigoCiudadDestino;
        this.identificadorConexion = identificadorConexion;
        this.costo = costo;
        this.tiempo = tiempo;
        this.tipo = tipo;
    }

    public String getCodigoCiudadOrigen() {
        return codigoCiudadOrigen;
    }

    public String getCodigoCiudadDestino() {
        return codigoCiudadDestino;
    }

    public int getIdentificadorConexion() {
        return identificadorConexion;
    }

    public double getCosto() {
        return costo;
    }

    public double getTiempo() {
        return tiempo;
    }

    public TipoConexion getTipo() {
        return tipo;
    }

    public void setCodigoCiudadOrigen(String codigoCiudadOrigen) {
        this.codigoCiudadOrigen = codigoCiudadOrigen;
    }

    public void setCodigoCiudadDestino(String codigoCiudadDestino) {
        this.codigoCiudadDestino = codigoCiudadDestino;
    }

    public void setIdentificadorConexion(int identificadorConexion) {
        this.identificadorConexion = identificadorConexion;
    }

    public void setCosto(double costo) {
        this.costo = costo;
    }

    public void setTiempo(double tiempo) {
        this.tiempo = tiempo;
    }

    public void setTipo(TipoConexion tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Conexion conexion = (Conexion) o;
        return identificadorConexion == conexion.identificadorConexion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(identificadorConexion);
    }

    @Override
    public int compareTo(Conexion o) {
        return Integer.compare(identificadorConexion, o.identificadorConexion);
    }
}
