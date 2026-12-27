package io.github.batobad.module00.modele;

public class Depense {

    private final String libelle;
    private final String departement;
    private final int montant;

    public Depense(String libelle, String departement, int montant) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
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

    @Override
    public String toString() {
        return libelle + " (" + montant + " EUR)";
    }
}
