package dominio;

import dominio.Clases.Ciudad;

public class ListaCiudad extends ListaGenerics<Ciudad> {
    public int existe(String codigo) {
        int pos = 0;
        Nodo<Ciudad> aux = inicio;
        while (aux != null) {
            if (aux.getDato().getCodigo().equals(codigo)) {
                return pos;
            }
            aux = aux.getSiguiente();
            pos++;
        }
        return -1;
    }
}
