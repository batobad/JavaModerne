package io.github.batobad.module02;

import io.github.batobad.module02.modele.Departement;

public class Affichage {

    void main() {
        Departement departement = new Departement();
        IO.println(departement.titre());
        IO.println(departement.resume());
    }
}
