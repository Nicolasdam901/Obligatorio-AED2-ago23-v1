package dominio;


import dominio.Exceptions.DuplicadoException;
import interfaz.Visitable;
import interfaz.Visitor;

import java.util.Comparator;

public class ABB<T> implements Visitable<T> {

    private class NodoABB {
        private T dato;
        private NodoABB izq;
        private NodoABB der;

        public NodoABB(T dato) {
            this.dato = dato;
        }
    }

    private NodoABB raiz;
    private final Comparator<T> comparador;

    public ABB(Comparator<T> comparador) {
        this.comparador = comparador;
    }

    public void agregar(T dato) throws DuplicadoException {
        raiz = this.agregarCorto(dato, raiz);
    }

    private NodoABB agregarCorto(T dato, NodoABB nodoAbb) throws DuplicadoException {
        if (nodoAbb == null)
            return new NodoABB(dato);
        else if (nodoAbb.dato.equals(dato)) throw new DuplicadoException("no acepto duplicados");

        else if (comparador.compare(dato, nodoAbb.dato) > 0) {
            nodoAbb.der = agregarCorto(dato, nodoAbb.der);
            return nodoAbb;
        } else {
            nodoAbb.izq = agregarCorto(dato, nodoAbb.izq);
            return nodoAbb;
        }
    }

    public boolean existe(T dato) {
        return existe(raiz, dato);
    }

    private boolean existe(NodoABB nodo, T dato) {
        if (nodo == null) return false;
        else if (dato.equals(nodo.dato)) return true;
        else if (comparador.compare(dato, nodo.dato) > 0) return existe(nodo.der, dato);
        else return existe(nodo.izq, dato);

    }

    public T buscar(Comparable<T> string) {
        return buscarRec(raiz, string);
    }


    private T buscarRec(NodoABB nodo, Comparable<T> string) {
        if (nodo == null) return null;
        if (string.equals(nodo.dato)) return nodo.dato;
        else if (string.compareTo(nodo.dato) > 0) return buscarRec(nodo.der, string);
        else return buscarRec(nodo.izq, string);
    }

    public int contador(Comparable<T> string) {
        int contador = 0;
        return contadorRec(raiz, string, contador);
    }

    private int contadorRec(NodoABB nodo, Comparable<T> string, int contador) {
        if (nodo == null) return contador;
        if (string.equals(nodo.dato)) return contador;
        else contador++;
        if (string.compareTo(nodo.dato) > 0) return contadorRec(nodo.der, string, contador);
        else return contadorRec(nodo.izq, string, contador);
    }

//    public void imprimirInOrder() {
//        imprimirInOrderRec(raiz);
//        System.out.println();
//    }
//
//    private void imprimirInOrderRec(NodoABB nodo) {
//        if (nodo != null) {
//            imprimirInOrderRec(nodo.izq);
//            System.out.print(nodo.dato + " ");
//            imprimirInOrderRec(nodo.der);
//        }
//    }


    @Override
    public String toString() {
        return VisualizadorGraphViz.arbolBinToUrl(raiz,
                v -> v.dato,
                v -> v.izq,
                v -> v.der);
    }

    @Override
    public void visitarInOrder(Visitor<T> visitor) {
        inOrder(visitor);
    }

    @Override
    public void visitarDescendente(Visitor<T> visitor) {
        descendente(visitor);
    }

    private void inOrder(Visitor<T> visitor) {
        InOrderRec(raiz, visitor);
    }

    private void descendente(Visitor<T> visitor) {
        descendenteRec(raiz, visitor);
    }

    private void descendenteRec(NodoABB nodo, Visitor<T> visitor) {
        if (nodo != null) {
            descendenteRec(nodo.der, visitor);
            visitor.aceptar(nodo.dato);
            descendenteRec(nodo.izq, visitor);
        }
    }

    private void InOrderRec(NodoABB nodo, Visitor<T> visitor) {
        if (nodo != null) {
            InOrderRec(nodo.izq, visitor);
            visitor.aceptar(nodo.dato);
            InOrderRec(nodo.der, visitor);
        }
    }
}

