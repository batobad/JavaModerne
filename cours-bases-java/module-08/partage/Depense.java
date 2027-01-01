public class Depense {
    public static final int SEUIL_IMPORTANT = 5000;

    private static int nombre = 0;

    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
        nombre++;
    }

    public boolean estImportante() {
        return montant >= SEUIL_IMPORTANT;
    }

    public static int getNombre() {
        return nombre;
    }
}
