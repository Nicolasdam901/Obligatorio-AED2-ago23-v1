package interfaz;

public interface Visitable<T> {
    void visitarInOrder(Visitor<T> visitor);



    void visitarDescendente(Visitor<T> visitor);

}