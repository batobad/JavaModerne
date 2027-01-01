/** Une valeur, avec la source d'où elle vient. */
public class Releve<T> {
    private final T valeur;
    private final String source;

    public Releve(T valeur, String source) {
        this.valeur = valeur;
        this.source = source;
    }

    public T getValeur() {
        return valeur;
    }

    public String getSource() {
        return source;
    }
}
