package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;

/// Une dépense de l'entreprise.
///
/// L'interface est scellée : le compilateur connaît tous les types possibles
/// et signale tout `switch` qui en oublie un.
public sealed interface Depense permits Achat, Abonnement, NoteDeFrais {

    /// Tarif fictif, choisi pour les exercices.
    BigDecimal TARIF_KILOMETRE = new BigDecimal("0.50");

    String id();

    String libelle();

    LocalDate date();

    String departement();

    String devise();

    /// Montant total, dans la devise de la dépense.
    default BigDecimal montant() {
        return switch (this) {
            case Achat a -> a.prix();
            case Abonnement a -> a.mensualite().multiply(BigDecimal.valueOf(a.mois()));
            case NoteDeFrais n -> TARIF_KILOMETRE.multiply(BigDecimal.valueOf(n.kilometres()));
        };
    }
}
