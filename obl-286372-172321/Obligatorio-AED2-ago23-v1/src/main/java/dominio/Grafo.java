package dominio;

import com.sun.source.tree.BinaryTree;
import dominio.Clases.Ciudad;
import dominio.Clases.Conexion;
import dominio.Exceptions.DuplicadoException;
import dominio.Exceptions.EstructuraLLenaException;
import dominio.Exceptions.NoEncontradoException;
import interfaz.TipoConexion;

public class Grafo {

    //    private Ciudad[] ciudades;
    private ListaCiudad ciudadesVisitadas;
    private ListaGenerics<Conexion>[][] matrizConexiones;
    private int maxCiudades;
    private int largo;

    public Grafo(int maxGrafos) {
//        this.ciudades = new Ciudad[maxGrafos];
        this.ciudadesVisitadas = new ListaCiudad();
        this.matrizConexiones = new ListaGenerics[maxGrafos][maxGrafos];
        this.maxCiudades = maxGrafos;
        for (int i = 0; i < maxCiudades; i++) {
            for (int j = 0; j < maxCiudades; j++) {
                matrizConexiones[i][j] = new ListaGenerics<>();
            }
        }
    }

    public RetornoCamino viajeTiempoMinimo(String codigoOrigen, String codigoDestino) {
        boolean[] visitados = new boolean[largo];
        double[] tiempo = new double[largo];
        Ciudad[] padres = new Ciudad[largo];
        int pos_origen = ciudadesVisitadas.existe(codigoOrigen);
        for (int i = 0; i < largo; i++) {
            tiempo[i] = Double.MAX_VALUE;
        }
        tiempo[pos_origen] = 0;
        for (int v = 0; v < largo; v++) {
            int posV = verticeMenorTiempo(visitados, tiempo);
            if (posV != -1) {
                visitados[posV] = true;
                int i = 0;
                while (i < largo) {
                    if (sonAdyacentes(posV, i) && !visitados[i]) {
                        ListaGenerics<Conexion> conexiones = matrizConexiones[posV][i];
                        boolean agregar = false;
                        double tiempoNuevo = tiempo[i];
                        Ciudad ciudad = padres[i];
                        int h = 0;
                        while (h < conexiones.largo()) {
                            Conexion conexion = conexiones.recuperarPos(h);
                            double tiempoTemp = tiempo[posV] + conexion.getTiempo();
                            if (tiempoNuevo > tiempoTemp) {
                                tiempoNuevo = tiempoTemp;
                                ciudad = ciudadesVisitadas.recuperarPos(posV);
                                agregar = true;
                            }
                            h++;
                        }
                        if (agregar) {
                            tiempo[i] = tiempoNuevo;
                            padres[i] = ciudad;
                        }
                    }
                    i++;
                }
            }
        }

        int pos_destino = ciudadesVisitadas.existe(codigoDestino);
        Ciudad ciudad_temp = ciudadesVisitadas.recuperarPos(pos_destino);
        ListaGenerics<Conexion> listaConexiones = new ListaGenerics<>(); // Lista para almacenar conexiones en el camino
        while (ciudad_temp != null) {
            pos_destino = ciudadesVisitadas.existe(ciudad_temp.getCodigo());
            ciudad_temp = padres[pos_destino];
            if (ciudad_temp != null) {
                int posOrigen = ciudadesVisitadas.existe(ciudad_temp.getCodigo());
                ListaGenerics<Conexion> conexiones = matrizConexiones[posOrigen][pos_destino];
                if (conexiones.largo() > 0) {
                    int posMinTiempo = 0;
                    double minTiempo = Double.MAX_VALUE;
                    for (int c = 0; c < conexiones.largo(); c++) {
                        Conexion conexionMin = conexiones.recuperarPos(c);
                        if (conexionMin.getTiempo() < minTiempo) {
                            minTiempo = conexionMin.getTiempo();
                            posMinTiempo = c;
                        }
                    }
                    Conexion conexion = conexiones.recuperarPos(posMinTiempo); // agarro la de menor tiempo
                    listaConexiones.agregarInicio(conexion);
                }
            }
        }

        StringBuilder camino = new StringBuilder();

        // Obtener la estación de destino
        int posDestino = ciudadesVisitadas.existe(codigoDestino);
        double costoTiempo = tiempo[posDestino];


        // Construir el camino incluyendo las conexiones y estaciones
        int lastIndex = listaConexiones.largo() - 1;
        boolean codigoDestinoEncontrado = false;

        for (int i = lastIndex; i >= 0; i--) {
            Conexion conexion = listaConexiones.recuperarPos(i);
            String codigoCiudadDestino = ciudadesVisitadas.recuperarPos(buscarPorCodigo(conexion.getCodigoCiudadDestino())).getCodigo();
            String nombreCiudadDestino = ciudadesVisitadas.recuperarPos(buscarPorCodigo(conexion.getCodigoCiudadDestino())).getNombre();
            camino.insert(0, "|" + conexion.getTipo() + "|"
                    + codigoCiudadDestino + ";" + nombreCiudadDestino);

            // Verificar si el último destino coincide con el código de destino
            if (codigoCiudadDestino.equals(codigoDestino)) {
                codigoDestinoEncontrado = true;
            }
        }

        if (!codigoDestinoEncontrado) {
            return null;
        }

        // Agregar la estación de origen al principio del camino
        int posOrigen = ciudadesVisitadas.existe(codigoOrigen);
        Ciudad ciudadOrigen = ciudadesVisitadas.recuperarPos(posOrigen);
        camino.insert(0, codigoOrigen + ";" + ciudadOrigen.getNombre());


        return new RetornoCamino(camino.toString(), costoTiempo);
    }

    public class RetornoCamino {
        public String camino;
        public double value;

        public RetornoCamino(String camino, double value) {
            this.camino = camino;
            this.value = value;
        }

        public String getCamino() {
            return camino;
        }

        public void setCamino(String camino) {
            this.camino = camino;
        }

        public double getValue() {
            return value;
        }

        public void setValue(double value) {
            this.value = value;
        }
    }

    private int verticeMenorTiempo(boolean[] visitados, double[] tiempo) {
        double min = Double.MAX_VALUE;
        int idxMinimoTiempo = -1;
        for (int i = 0; i < largo; i++) {
            if (!visitados[i] && tiempo[i] < min) {
                min = tiempo[i];
                idxMinimoTiempo = i;
            }
        }
        return idxMinimoTiempo;
    }

    private boolean Visitado(boolean[] visitados, int[] padres) {
        for (int i = 0; i < maxCiudades; i++) {
            if (!visitados[i] && Accesible(padres, i)) {
                return false;
            }
        }
        return true;
    }

    private boolean Accesible(int[] padres, int i) {
        return padres[i] >= 0;
    }

    public ListaGenerics<Ciudad> obtenerCiudades(String codigo, int cantidad) {
        // Marcador para controlar los vértices visitados
        boolean[] visitados = new boolean[largo];

        // Marcar el vértice inicial como visitado y encolarlo
        int pos = ciudadesVisitadas.existe(codigo);

        visitados[pos] = true;
        Ciudad ciudad = ciudadesVisitadas.recuperarPos(pos);

        ListaGenerics<Ciudad> ciudades = new ListaGenerics<>();
        ciudades.agregarOrd(ciudad);

        ListaGenerics<Ciudad> ciudadesAdyacentes = new ListaGenerics<>();
        ciudadesAdyacentes.agregarInicio(ciudad);


        while (cantidad > 0 && ciudades.largo() < largo) {
            ListaGenerics<Ciudad> nuevasAdyacentes = new ListaGenerics<>();
            for (int i = 0; i < ciudadesAdyacentes.largo(); i++) {
                Ciudad ciudadAdy = ciudadesAdyacentes.recuperarPos(i);
                ListaGenerics<Ciudad> ciudadesAdyacentesTemp = ciudadesAdyacentes(ciudadAdy);
                if (ciudadesAdyacentesTemp.largo() != 0) {
                    for (int j = 0; j < ciudadesAdyacentesTemp.largo(); j++) {
                        ciudad = ciudadesAdyacentesTemp.recuperarPos(j);
                        int posCiudad = ciudadesVisitadas.existe(ciudad.getCodigo());
                        if (!visitados[posCiudad]) {
                            visitados[posCiudad] = true;
                            ciudades.agregarOrd(ciudad);
                            nuevasAdyacentes.agregarInicio(ciudad);
                        }
                    }
                }
            }
            ciudadesAdyacentes = nuevasAdyacentes;
            cantidad--;
        }
        return ciudades;
    }

    public ListaGenerics<Ciudad> ciudadesAdyacentes(Ciudad c) {
        int pos = ciudadesVisitadas.existe(c.getCodigo());
        ListaGenerics<Ciudad> ciudadAdy = new ListaGenerics<>();
        for (int i = 0; i < largo; i++) {
            if (sonAdyacentes(pos, i)) {
                ciudadAdy.agregarInicio(ciudadesVisitadas.recuperarPos(i));
            }
        }
        return ciudadAdy;
    }

    private boolean sonAdyacentes(int a, int b) {
        ListaGenerics<Conexion> conexiones = matrizConexiones[a][b];
        return conexiones.largo() > 0;
    }

    public void registrarCiudad(Ciudad c) throws EstructuraLLenaException, DuplicadoException {
        if (largo == maxCiudades)
            throw new EstructuraLLenaException();
        if (duplicado(c)) {
            throw new DuplicadoException("Ya existe una ciudad con ese código.");
        }
//        this.ciudades[largo] = c;
        ciudadesVisitadas.agregarFinal(c);
        largo++;
    }

    public void registrarConexion(String origen, String destino, int identificador, double costo, double tiempo, TipoConexion tipo) {
        int cOrigen = buscarPorCodigo(origen);
        int cDestino = buscarPorCodigo(destino);
        if (cOrigen >= 0 && cDestino >= 0) {
            if (!existeIdentificadorConexion(cOrigen, cDestino, identificador)) {
                Ciudad ciudadOrigen = ciudadesVisitadas.recuperarPos(cOrigen);
                Ciudad ciudadDestino = ciudadesVisitadas.recuperarPos(cDestino);
                this.matrizConexiones[cOrigen][cDestino].agregarInicio(new Conexion(ciudadOrigen.getCodigo(), ciudadDestino.getCodigo(), identificador, costo, tiempo, tipo));
            }
        }
    }

    public void actualizarConexion(String ciudadOrigen, String ciudadDestino, int idConexion, double costo, double tiempo, TipoConexion tipo) {
        int cOrigen = buscarPorCodigo(ciudadOrigen);
        int cDestino = buscarPorCodigo(ciudadDestino);
        if (cOrigen >= 0 && cDestino >= 0) {
            ListaGenerics<Conexion> conexiones = matrizConexiones[cOrigen][cDestino];
            for (int i = 0; i < conexiones.largo(); i++) {
                Conexion conexion = conexiones.recuperarPos(i);
                if (conexion.getIdentificadorConexion() == idConexion) {
                    conexion.setIdentificadorConexion(idConexion);
                    conexion.setCosto(costo);
                    conexion.setTiempo(tiempo);
                    conexion.setTipo(tipo);
                }
            }
        }
    }

    public int buscarPorCodigo(String codigo) {
        for (int i = 0; i < ciudadesVisitadas.largo(); i++) {
            Ciudad c = ciudadesVisitadas.recuperarPos(i);
            if (c.getCodigo().equals(codigo)) {
                return i;
            }
        }
        return -1;
    }

    public boolean buscarPorCodigoCiudad(String codigo) {
        for (int i = 0; i < ciudadesVisitadas.largo(); i++) {
            Ciudad c = ciudadesVisitadas.recuperarPos(i);
            if (c != null && c.getCodigo() != null && c.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    public boolean existeIdentificadorConexion(int origen, int destino, int id) {
        if (!(origen < 0 || origen > maxCiudades || destino < 0 || destino > maxCiudades)) {
            ListaGenerics<Conexion> conexiones = matrizConexiones[origen][destino];
            for (int i = 0; i < conexiones.largo(); i++) {
                if (id == conexiones.recuperarPos(i).getIdentificadorConexion()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean duplicado(Ciudad c) {
        for (int i = 0; i < ciudadesVisitadas.largo(); i++) {
            Ciudad ciu = ciudadesVisitadas.recuperarPos(i);
            if (c.equals(ciu)) {
                return true;
            }
        }
        return false;
    }

//    public String toUrl() {
//        return VisualizadorGraphViz.grafoToUrl(ciudades, matrizConexiones, a -> a.existe, c -> c.getNombre(), a -> "");
//    }
}
