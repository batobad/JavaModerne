package fr.javamoderne.module02;

import fr.javamoderne.module02.modele.Departement;

public class Affichage {

    void main() {
        Departement departement = new Departement();
        IO.println(departement.titre());
        IO.println(departement.resume());
    }
}
