package io.github.batobad.module03.modele;

import java.util.List;

public record Rapport(String titre, List<String> lignes) {

    public Rapport {
        lignes = List.copyOf(lignes);
    }
}
