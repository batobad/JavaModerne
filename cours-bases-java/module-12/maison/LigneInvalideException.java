public class LigneInvalideException extends RuntimeException {
    private final int numero;

    public LigneInvalideException(int numero, String raison, Throwable cause) {
        super("Ligne " + numero + " : " + raison, cause);
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }
}
