package io.github.batobad.module02.modele;

public interface Affichable {

    String nom();

    default String titre() {
        return encadrer(nom().toUpperCase());
    }

    default String resume() {
        return encadrer(nom());
    }

    private String encadrer(String texte) {
        return "[ " + texte + " ]";
    }
}
