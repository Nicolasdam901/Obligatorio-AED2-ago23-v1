package sistema;

import dominio.*;
import dominio.Clases.Ciudad;
import dominio.Clases.Viajero;
import dominio.Exceptions.*;
import dominio.Grafo;
import interfaz.*;

import java.util.Comparator;

public class ImplementacionSistema implements Sistema {

    private ABB<Viajero> viajeros;
    private ABB<Viajero> Premium;
    private ABB<Viajero> Estandar;
    private ABB<Viajero> Casual;
    private Grafo grafo;

    @Override
    public Retorno inicializarSistema(int maxCiudades) {
        viajeros = new ABB<>(Comparator.<Viajero>naturalOrder());
        Premium = new ABB<>(Comparator.<Viajero>naturalOrder());
        Estandar = new ABB<>(Comparator.<Viajero>naturalOrder());
        Casual = new ABB<>(Comparator.<Viajero>naturalOrder());
        if (maxCiudades <= 5) {
            return Retorno.error1("cantidad de ciudades menor a 5");
        } else {
            grafo = new Grafo(maxCiudades);
        }
        return Retorno.ok();
    }

    public Retorno registrarViajero(String cedula, String nombre, int edad, TipoViajero tipo) {
        try {
            cedula = validador.noVacio(cedula);
            String regexUruguay = "^([1-9]\\.\\d{3}\\.\\d{3}-\\d{1}|[1-9]{3}\\.\\d{3}-\\d{1})$";
//        String regexUruguay = "^(?!0{7}-[0-9Kk]|0{1}\\.0{3}\\.0{3}-[0-9Kk])([1-9]\\d{6}-[0-9Kk]|[1-9]\\.\\d{3}\\.\\d{3}-[0-9Kk])$";
            if (!cedula.matches(regexUruguay)) {
                return Retorno.error2("Formato de cedula incorrecta");
            }
            nombre = validador.noVacio(nombre);
            edad = validador.noVacio(edad);
            tipo = validador.noVacio(tipo);
            viajeros.agregar(new Viajero(cedula, nombre, edad, tipo));
            if (tipo == TipoViajero.ESTANDAR) {
                Estandar.agregar(new Viajero(cedula, nombre, edad, tipo));
            } else if (tipo == TipoViajero.PREMIUM) {
                Premium.agregar(new Viajero(cedula, nombre, edad, tipo));
            } else if (tipo == TipoViajero.CASUAL) {
                Casual.agregar(new Viajero(cedula, nombre, edad, tipo));
            }
            return Retorno.ok();
        } catch (DuplicadoException e) {
            return Retorno.error3("Ya existe un viajero registrado con esa cédula.");
        } catch (VacioException e) {
            return Retorno.error1("Alguno de los parámetros es vacío o null");
        }
    }

    @Override
    public Retorno buscarViajero(String cedula) {
        try {
            cedula = validador.noVacio(cedula);
            String regexUruguay = "^([1-9]\\.\\d{3}\\.\\d{3}-\\d{1}|[1-9]{3}\\.\\d{3}-\\d{1})$";
            if (!cedula.matches(regexUruguay) || cedula == null) {
                return Retorno.error1("Formato de cedula incorrecta");
            }
            Viajero viajeroBuscado = viajeros.buscar(new Viajero(cedula, null, 0, null));
            int valorEntero = viajeros.contador(new Viajero(cedula, null, 0, null));
            if (viajeroBuscado == null) {
                return Retorno.error2("No existe un viajero registrado con esa cédula");
            }
            String valorString = viajeroBuscado.getCedula() + ";" +
                    viajeroBuscado.getNombre() + ";" +
                    viajeroBuscado.getEdad() + ";" +
                    viajeroBuscado.getTipo();
            return Retorno.ok(valorEntero, valorString);
        } catch (VacioException e) {
            return Retorno.error1("Formato de cedula incorrecta");
        }
    }

    @Override
    public Retorno listarViajerosAscendente() {
        VisitorSerilizador<Viajero> visitorSerilizador = new VisitorSerilizador<>();
        viajeros.visitarInOrder(visitorSerilizador);
        String valorString = visitorSerilizador.toString();
        return Retorno.ok(valorString);
    }

    @Override
    public Retorno listarViajerosDescendente() {
        VisitorSerilizador<Viajero> visitorSerilizador = new VisitorSerilizador<>();
        viajeros.visitarDescendente(visitorSerilizador);
        String valorString = visitorSerilizador.toString();
        return Retorno.ok(valorString);
    }

    @Override
    public Retorno listarViajerosPorTipo(TipoViajero tipo) {
        try {
            tipo = validador.noVacio(tipo);
            if (tipo.getIndice() == 2) {
                VisitorSerilizador<Viajero> visitorSerilizador = new VisitorSerilizador<>();
                Casual.visitarInOrder(visitorSerilizador);
                String valorString = visitorSerilizador.toString();
                return Retorno.ok(valorString);
            } else if (tipo.getIndice() == 1) {
                VisitorSerilizador<Viajero> visitorSerilizador = new VisitorSerilizador<>();
                Estandar.visitarInOrder(visitorSerilizador);
                String valorString = visitorSerilizador.toString();
                return Retorno.ok(valorString);
            } else if (tipo.getIndice() == 0) {
                VisitorSerilizador<Viajero> visitorSerilizador = new VisitorSerilizador<>();
                Premium.visitarInOrder(visitorSerilizador);
                String valorString = visitorSerilizador.toString();
                return Retorno.ok(valorString);
            }
        } catch (VacioException e) {
            return Retorno.error1("Alguno de los parámetros es vacío o null");
        }
        return Retorno.error1("El tipo no coincide con ninguno");
    }

    @Override
    public Retorno registrarCiudad(String codigo, String nombre) {
        try {
//            String codigoRegex = "^([A-Z]{3}[0-9]+)$";
            String codigoRegex = "^[A-Z0-9]{5,}$";
            codigo = validador.noVacio(codigo);
            nombre = validador.noVacio(nombre);
            if (!codigo.matches(codigoRegex)) {
                return Retorno.error3("Formato de codigo incorrecto");
            }
            Ciudad c = new Ciudad(codigo, nombre);
            grafo.registrarCiudad(c);
        } catch (EstructuraLLenaException e) {
            return Retorno.error1("En el sistema ya hay registrados el max de Ciudades");
        } catch (VacioException e) {
            return Retorno.error2("Alguno de los parámetros es vacío o null");
        } catch (DuplicadoException e) {
            return Retorno.error4("Ya existe una ciudad con ese código.");
        }
        return Retorno.ok();
    }

    @Override
    public Retorno registrarConexion(String codigoCiudadOrigen, String codigoCiudadDestino, int identificadorConexion, double costo, double tiempo, TipoConexion tipo) {

        try {
            costo = validador.noVacio(costo);
            tiempo = validador.noVacio(tiempo);
        } catch (VacioException e) {
            return Retorno.error1("Alguno de los parámetros double es menor o igual a 0");
        }
        try {
            String codigoRegex = "^[A-Z0-9]{5,}$";
            codigoCiudadOrigen = validador.noVacio(codigoCiudadOrigen);
            codigoCiudadDestino = validador.noVacio(codigoCiudadDestino);
            identificadorConexion = validador.noVacio(identificadorConexion);
            tipo = validador.noVacio(tipo);
            if (!codigoCiudadOrigen.matches(codigoRegex) || !codigoCiudadDestino.matches(codigoRegex)) {
                return Retorno.error3("Formato de codigo incorrecto");
            }

        } catch (VacioException e) {
            return Retorno.error2("Alguno de los parámetros String o enum es vacío o null.");
        }
        if (!grafo.buscarPorCodigoCiudad(codigoCiudadOrigen)) {
            return Retorno.error4("No existe el origen");
        }
        if (!grafo.buscarPorCodigoCiudad(codigoCiudadDestino)) {
            return Retorno.error5("No existe el destino");
        }
        if (grafo.existeIdentificadorConexion(grafo.buscarPorCodigo(codigoCiudadOrigen), grafo.buscarPorCodigo(codigoCiudadDestino), identificadorConexion)) {
            return Retorno.error6("Ya existe una conexión entre el origen y el destino, con ese identificador");
        }
        grafo.registrarConexion(codigoCiudadOrigen, codigoCiudadDestino, identificadorConexion, costo, tiempo, tipo);
        return Retorno.ok();
    }

    @Override
    public Retorno actualizarConexion(String codigoCiudadOrigen, String codigoCiudadDestino, int identificadorConexion, double costo, double tiempo, TipoConexion tipo) {
        try {
            costo = validador.noVacio(costo);
            tiempo = validador.noVacio(tiempo);
        } catch (VacioException e) {
            return Retorno.error1("Alguno de los parámetros double es menor o igual a 0");
        }
        try {
            String codigoRegex = "^[A-Z0-9]{5,}$";
            codigoCiudadOrigen = validador.noVacio(codigoCiudadOrigen);
            codigoCiudadDestino = validador.noVacio(codigoCiudadDestino);
            identificadorConexion = validador.noVacio(identificadorConexion);
            tipo = validador.noVacio(tipo);
            if (!codigoCiudadOrigen.matches(codigoRegex) || !codigoCiudadDestino.matches(codigoRegex)) {
                return Retorno.error3("Formato de codigo incorrecto");
            }

        } catch (VacioException e) {
            return Retorno.error2("Alguno de los parámetros String o enum es vacío o null.");
        }
        if (!grafo.buscarPorCodigoCiudad(codigoCiudadOrigen)) {
            return Retorno.error4("No existe el origen");
        }
        if (!grafo.buscarPorCodigoCiudad(codigoCiudadDestino)) {
            return Retorno.error5("No existe el destino");
        }
        if (!grafo.existeIdentificadorConexion(grafo.buscarPorCodigo(codigoCiudadOrigen), grafo.buscarPorCodigo(codigoCiudadDestino), identificadorConexion)) {
            return Retorno.error6("No existe una conexión entre el origen y el destino, con ese identificador");
        }
        grafo.actualizarConexion(codigoCiudadOrigen, codigoCiudadDestino, identificadorConexion, costo, tiempo, tipo);
        return Retorno.ok();
    }

    @Override
    public Retorno listadoCiudadesCantTrasbordos(String codigo, int cantidad) {
        if (cantidad < 0) {
            return Retorno.error1("La cantidad es menor que cero");
        }
        try {
            codigo = validador.noVacio(codigo);
        } catch (VacioException e) {
            return Retorno.error2("Alguno de los parámetros String o enum es vacío o null.");
        }
        String codigoRegex = "^[A-Z0-9]{5,}$";
        if (!codigo.matches(codigoRegex)) {
            return Retorno.error3("Formato de codigo incorrecto");
        }
        if (!grafo.buscarPorCodigoCiudad(codigo)) {
            return Retorno.error4("La ciudad no está registrada en el sistema.");
        }
        ListaGenerics<Ciudad> ciudades = grafo.obtenerCiudades(codigo, cantidad);
        String txtRetorno = "";
        for (int i = 0; i < ciudades.largo(); i++) {
            Ciudad c = ciudades.recuperarPos(i);
            if (txtRetorno.isEmpty()) {
                txtRetorno = c.getCodigo() + ";" + c.getNombre();
            } else {
                txtRetorno += "|" + c.getCodigo() + ";" + c.getNombre();
            }
        }
        return Retorno.ok(txtRetorno);
    }

    @Override
    public Retorno viajeCostoMinimo(String codigoCiudadOrigen, String codigoCiudadDestino) {
        try {
            String codigoRegex = "^[A-Z0-9]{5,}$";
            codigoCiudadOrigen = validador.noVacio(codigoCiudadOrigen);
            codigoCiudadDestino = validador.noVacio(codigoCiudadDestino);

            if (!codigoCiudadOrigen.matches(codigoRegex) || !codigoCiudadDestino.matches(codigoRegex)) {
                return Retorno.error2("Formato de codigo incorrecto");
            }

            if (!grafo.buscarPorCodigoCiudad(codigoCiudadOrigen)) {
                return Retorno.error4("No existe el origen");
            }
            if (!grafo.buscarPorCodigoCiudad(codigoCiudadDestino)) {
                return Retorno.error5("No existe el destino");
            }
            Grafo.RetornoCamino camino = grafo.viajeTiempoMinimo(codigoCiudadOrigen, codigoCiudadDestino);
            if (camino == null) {
                return Retorno.error3("No hay camino entre el origen y el destino.");
            } else {
                return Retorno.ok((int) camino.getValue(), camino.getCamino());
            }

        } catch (VacioException e) {
            return Retorno.error1("Alguno de los códigos es vacío o null.");
        }
    }
}
