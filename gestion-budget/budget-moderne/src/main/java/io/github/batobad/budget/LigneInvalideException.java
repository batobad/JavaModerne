package io.github.batobad.budget;

/// Signale une ligne du fichier CSV impossible à lire.
public class LigneInvalideException extends IllegalArgumentException {

    public LigneInvalideException(String ligne, String raison) {
        // Depuis Java 25, on peut exécuter du code avant super(...).
        var extrait = ligne.length() > 40 ? ligne.substring(0, 40) + "…" : ligne;
        super("Ligne invalide (%s) : %s".formatted(raison, extrait));
    }
}
