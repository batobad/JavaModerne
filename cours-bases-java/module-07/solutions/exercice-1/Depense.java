public class Depense {
    String libelle;
    String departement;
    int montant;

    Depense(String libelle, String departement, int montant) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    boolean estImportante() {
        return montant >= 5000;
    }

    String description() {
        return libelle + " (" + departement + ") : " + montant;
    }
}
