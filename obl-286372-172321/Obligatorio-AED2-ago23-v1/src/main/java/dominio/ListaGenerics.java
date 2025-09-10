package dominio;

import dominio.Clases.Ciudad;
import interfaz.Visitable;
import interfaz.Visitor;

public class ListaGenerics<T extends Comparable<T>> {


    protected class Nodo<T extends Comparable<T>> {
        // Atributos
        private T dato;
        private Nodo<T> siguiente;
        private Nodo<T> anterior;

        // Constructor
        public Nodo(T elDato) {
            this.setDato(elDato);
            this.setSiguiente(null);
            this.setAnterior(null);
        }

        // set y get
        public T getDato() {
            return dato;
        }

        public void setDato(T dato) {
            this.dato = dato;
        }

        public Nodo<T> getSiguiente() {
            return siguiente;
        }

        public void setSiguiente(Nodo<T> siguiente) {
            this.siguiente = siguiente;
        }

        public Nodo<T> getAnterior() {
            return anterior;
        }

        public void setAnterior(Nodo<T> anterior) {
            this.anterior = anterior;
        }

    }

    protected Nodo<T> inicio;
    protected Nodo<T> fin;
    protected int cantidad;

    // Constructor
    public ListaGenerics() {
        this.inicio = null;
        fin = null;
        cantidad = 0;
    }

    public int largo() {
        return cantidad;
    }

    public boolean esVacia() {
        return cantidad == 0;
    }

    public void agregarInicio(T n) {
        Nodo<T> nuevo = new Nodo<T>(n);
        if (esVacia()) {
            inicio = nuevo;
            fin = inicio;
            cantidad++;
        } else {
            nuevo.setSiguiente(getInicio());
            inicio.setAnterior(nuevo);
            inicio = nuevo;
            cantidad++;
        }
    }

    public void agregarFinal(T n) {
        Nodo<T> nuevo = new Nodo<T>(n);
        if (this.esVacia()) {
            agregarInicio(n);
        } else {
            fin.setSiguiente(nuevo);
            nuevo.setAnterior(fin);
            fin = nuevo;
            cantidad++;
        }
    }

    public void borrarInicio() {
        if (!this.esVacia()) {
            if (cantidad == 1) {
                inicio = null;
                fin = null;
            } else {
                Nodo<T> aux = inicio;
                inicio = getInicio().getSiguiente();
                inicio.setAnterior(null);
                aux.setSiguiente(null);
            }
            cantidad--;
        } else {
            System.out.println("Esta vacia");
        }
    }

    public void borrarFin() {
        if (!this.esVacia()) {
            // Si tiene un solo elemento
            if (cantidad == 1) {
                inicio = null;
                fin = null;
                cantidad = 0;
            } else {
                Nodo<T> borrar = fin;
                fin = borrar.getAnterior();
                fin.setSiguiente(null);
                borrar.setAnterior(null);
                cantidad--;
            }
        }
    }

    public void mostrar() {
        Nodo<T> mostrar = getInicio();
        while (mostrar != null) {
            System.out.print(mostrar.getDato() + " - ");
            mostrar = mostrar.getSiguiente();
        }
        System.out.println("");
    }

    public void vaciar() {
        inicio = null;
        fin = null;
        cantidad = 0;
    }

    public void vaciarRecursivo(Nodo<T> ultimo) {
        if (ultimo == null) {
            inicio = null;
            fin = null;
            cantidad = 0;
            return;
        }
        Nodo<T> anterior = ultimo.getAnterior();
        ultimo.setSiguiente(null);
        ultimo.setAnterior(null);
        vaciarRecursivo(anterior);
    }

    public void borrarElemento(T n) {
        if (!this.esVacia()) {
            if (inicio.getDato().equals(n)) {
                borrarInicio();
            } else {
                if (fin.getDato().equals(n)) {
                    borrarFin();
                } else {
                    Nodo<T> aux = inicio;
                    while (aux.getSiguiente() != null && !aux.getSiguiente().getDato().equals(n)) {
                        aux = aux.getSiguiente();
                    }
                    if (aux.getSiguiente() != null) {
                        Nodo<T> aBorrar = aux.getSiguiente();
                        aux.setSiguiente(aBorrar.getSiguiente());
                        aux.getSiguiente().setAnterior(aux);
                        aBorrar.setSiguiente(null);
                        aBorrar.setAnterior(null);
                        cantidad--;
                    }
                }
            }
        }
    }

    public Nodo<T> obtenerElemento(T n) {
        Nodo<T> ret = null;
        if (!this.esVacia()) {
            if (inicio.getDato().compareTo(n) == 0) {
                ret = inicio;
            } else {
                if (fin.getDato().compareTo(n) == 0) {
                    ret = fin;
                } else {
                    Nodo<T> actual = getInicio();
                    while (actual != null && actual.getDato() != n) {
                        actual = actual.getSiguiente();
                    }
                    if (actual != null) {
                        ret = actual;
                    }
                }
            }
        }
        return ret;
    }

    public void agregarOrd(T n) {
        if (esVacia() || inicio.getDato().compareTo(n) > 0) {
            agregarInicio(n);
        } else {
            if (fin.getDato().compareTo(n) < 0) {
                agregarFinal(n);
            } else {
                Nodo<T> anterior = inicio;
                while (anterior.getSiguiente() != null && anterior.getSiguiente().getDato().compareTo(n) < 0) {
                    anterior = anterior.getSiguiente();
                }
                Nodo<T> nuevo = new Nodo<T>(n);
                Nodo<T> siguiente = anterior.getSiguiente();
                nuevo.setSiguiente(siguiente);
                anterior.setSiguiente(nuevo);
                nuevo.setAnterior(anterior);
                siguiente.setAnterior(nuevo);
                cantidad++;
            }

        }
    }

    public int existe(String codigo) {
        int pos = 0;
        Nodo<T> aux = inicio;
        while (aux != null) {
            if (aux.getDato().equals(codigo)) {
                return pos;
            }
            aux = aux.getSiguiente();
            pos++;
        }
        return -1;
    }


    public T recuperarPos(int pos) {
        if (pos > cantidad || pos < 0) {
            throw new IndexOutOfBoundsException();
        }
        Nodo<T> aux = inicio;
        for (int i = 0; i < pos; i++) {
            aux = aux.getSiguiente();
        }
        return aux.getDato();
    }

    public Nodo<T> getInicio() {
        return inicio;
    }

    public Nodo<T> getFin() {
        return fin;
    }
}
