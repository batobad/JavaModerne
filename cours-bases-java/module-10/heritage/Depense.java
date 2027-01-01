public abstract class Depense {
    private final String libelle;
    private final String departement;

    protected Depense(String libelle, String departement) {
        this.libelle = libelle;
        this.departement = departement;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
    }

    /** Chaque sorte de dépense calcule son montant à sa façon. */
    public abstract int montant();

    @Override
    public String toString() {
        return libelle + " (" + departement + ") : " + montant();
    }
}
