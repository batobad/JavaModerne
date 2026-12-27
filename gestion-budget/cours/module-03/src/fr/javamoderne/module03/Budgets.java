package fr.javamoderne.module03;

import fr.javamoderne.module03.modele.Budget;

public class Budgets {

    void main() {
        Budget budget = new Budget("RH", 2000);
        IO.println("Reste : " + budget.reste(1200) + " EUR");

        try {
            new Budget("Commercial", -500);
        } catch (IllegalArgumentException e) {
            IO.println("Refusé : " + e.getMessage());
        }
    }
}
