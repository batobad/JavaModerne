package io.github.batobad.module06.service;

import io.github.batobad.module06.contexte.Session;

public class Journal {

    public void ecrire(String action) {
        IO.println(Session.UTILISATEUR.orElse("inconnu") + " : " + action);
    }
}
