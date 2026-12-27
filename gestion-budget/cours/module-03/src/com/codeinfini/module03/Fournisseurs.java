package com.codeinfini.module03;

import com.codeinfini.module03.modele.Fournisseur;

public class Fournisseurs {

    void main() {
        Fournisseur premier = new Fournisseur("TechPro", "Dakar");
        Fournisseur second = new Fournisseur("TechPro", "Dakar");

        IO.println(premier.nom());
        IO.println(premier);
        IO.println(premier.equals(second));
    }
}
