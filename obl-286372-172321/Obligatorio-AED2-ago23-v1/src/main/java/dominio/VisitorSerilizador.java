package dominio;

import interfaz.Visitor;

public class VisitorSerilizador<T> implements Visitor<T> {
private String resultado="";
    @Override
    public void aceptar(T dato) {
        if(resultado.isEmpty()){
            resultado=dato.toString();
        }else{
            resultado+="|"+dato.toString();
        }
    }

    @Override
    public String toString() {
        return resultado;
    }
}
