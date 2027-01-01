public abstract class Depense {
    private final String libelle;
    private final String departement;

    protected Depense(String libelle, String departement) {
        this.libelle = libelle;
        this.departement = departement;
    }

    public abstract int montant();
}
