package io.github.batobad.minibudget.modele;

/** Une dépense d'un département. Elle ne change plus après sa création. */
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

    /**
     * Dit si cette dépense dépasse un plafond.
     *
     * @param plafond le montant à ne pas dépasser
     * @return true si le montant est plus grand que le plafond
     */
    public boolean depasse(int plafond) {
        return montant > plafond;
    }
}
