package io.github.batobad.minibudget;

import io.github.batobad.minibudget.modele.Depense;
import io.github.batobad.minibudget.modele.Priorite;

public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200, Priorite.HAUTE);
        System.out.println(salon.getLibelle() + ", priorité " + salon.getPriorite());
        System.out.println("Dépasse 6000 : " + salon.depasse(6000));
    }
}
