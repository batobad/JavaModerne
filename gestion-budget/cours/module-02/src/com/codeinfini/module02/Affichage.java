package com.codeinfini.module02;

import com.codeinfini.module02.modele.Departement;

public class Affichage {

    void main() {
        Departement departement = new Departement();
        IO.println(departement.titre());
        IO.println(departement.resume());
    }
}
