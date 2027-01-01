package minibudget.modele;

public class Depense {
    private final String libelle;
    private final String departement;
    private final int montant;
    private final Priorite priorite;

    public Depense(String libelle, String departement, int montant, Priorite priorite) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
        this.priorite = priorite;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
    }

    public int getMontant() {
        return montant;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public boolean estUrgente() {
        return priorite == Priorite.HAUTE;
    }
}
