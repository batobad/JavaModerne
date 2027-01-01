package minibudget;

/** Une ligne du fichier ne peut pas être lue. */
public class LigneInvalideException extends RuntimeException {

    public LigneInvalideException(int numero, String raison, Throwable cause) {
        super("Ligne " + numero + " : " + raison, cause);
    }
}
