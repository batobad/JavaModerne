package io.github.batobad.module06;

import io.github.batobad.module06.contexte.Session;
import io.github.batobad.module06.service.Journal;

public class Contexte {

    private final Journal journal = new Journal();

    void main() {
        ScopedValue.where(Session.UTILISATEUR, "Awa").run(() -> validerBudget());
        ScopedValue.where(Session.UTILISATEUR, "Luc").run(() -> validerBudget());
        validerBudget();
    }

    void validerBudget() {
        journal.ecrire("budget validé");
    }
}
