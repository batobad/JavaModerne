# Module 4 : pattern matching

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- tester le type d'un objet et l'utiliser aussitôt, sans conversion ;
- traiter chaque type avec un `switch` ;
- ajouter une condition à un cas avec `when` ;
- lire directement les valeurs contenues dans un record ;
- choisir entre un `switch` et une méthode dans chaque classe.

**Avant de commencer :** faites le [module 3](../module-03/README.md). Les exemples reprennent ses moyens de paiement : une interface scellée `Paiement` et trois records.

*Pattern matching* se traduit par « filtrage par motif ». Un motif décrit la forme attendue d'un objet, par exemple « une carte ». Si l'objet a cette forme, Java le range dans une variable prête à l'emploi.

Tout le code est dans [le dossier src](src/io/github/batobad/module04) :

```text
io/github/batobad/module04
├── Titulaires.java, Descriptions.java, etc.  les programmes
├── modele
│   └── Facture.java                          une facture et son paiement
└── paiement
    ├── Paiement.java                         l'interface scellée
    └── Carte.java, Virement.java, Especes.java
```

Voici les données utilisées dans tout le module. Chaque type est dans son propre fichier du package `io.github.batobad.module04.paiement` :

| Type | Valeurs |
| --- | --- |
| `Carte` | `int montant`, `String titulaire` |
| `Virement` | `int montant`, `String banque` |
| `Especes` | `int montant` |

## 1. Le problème de départ

En Java 8, pour traiter un objet selon son type, on écrit :

```java
String decrire(Paiement paiement) {
    if (paiement instanceof Carte) {
        Carte carte = (Carte) paiement;
        return "Carte de " + carte.titulaire();
    } else if (paiement instanceof Virement) {
        Virement virement = (Virement) paiement;
        return "Virement depuis " + virement.banque();
    }
    throw new IllegalArgumentException("Type inconnu");
}
```

Ce code a deux défauts :

- **Il se répète.** Le mot `Carte` apparaît trois fois pour une seule idée.
- **Il cache les oublis.** Les espèces ne sont pas traitées. Le programme compile quand même, et l'erreur n'apparaît qu'à l'exécution.

## 2. Tester et convertir en une étape (Java 16)

On donne un nom à l'objet directement dans le test `instanceof`.

**Le programme : `Titulaires.java`**

```java
package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;

public class Titulaires {

    void main() {
        IO.println(titulaire(new Carte(120, "Awa Diallo")));
        IO.println(titulaire(new Especes(35)));
        IO.println(estGrosPaiementParCarte(new Carte(1500, "Luc Martin")));
    }

    String titulaire(Paiement paiement) {
        if (paiement instanceof Carte carte) {
            return carte.titulaire();
        }
        return "Pas de titulaire";
    }

    boolean estGrosPaiementParCarte(Paiement paiement) {
        return paiement instanceof Carte carte && carte.montant() > 1000;
    }
}
```

- `paiement instanceof Carte carte` se lit : « si `paiement` est une `Carte`, appelle-la `carte` ».
- La conversion `(Carte) paiement` a disparu.
- Après `&&`, `carte` est déjà utilisable, car Java sait que le test a réussi. Avec `||`, ce serait refusé : le test a pu échouer.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-04/src/io/github/batobad/module04/Titulaires.java
```

```text
Awa Diallo
Pas de titulaire
true
```

**À retenir :** si l'objet vaut `null`, le test donne `false`. Il n'y a donc pas d'erreur.

## 3. Traiter chaque type avec `switch` (Java 21)

Quand il y a plusieurs types, un `switch` est plus lisible qu'une suite de `if`.

**Le programme : `Descriptions.java`**

```java
package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;
import io.github.batobad.module04.paiement.Virement;

public class Descriptions {

    void main() {
        IO.println(decrire(new Carte(120, "Awa Diallo")));
        IO.println(decrire(new Virement(4800, "Banque du Sud")));
        IO.println(decrire(new Especes(35)));
    }

    String decrire(Paiement paiement) {
        return switch (paiement) {
            case Carte carte -> "Carte de " + carte.titulaire();
            case Virement virement -> "Virement depuis " + virement.banque();
            case Especes especes -> "Espèces : " + especes.montant();
        };
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-04/src/io/github/batobad/module04/Descriptions.java
```

```text
Carte de Awa Diallo
Virement depuis Banque du Sud
Espèces : 35
```

Il n'y a pas de `default`. L'interface `Paiement` est scellée, donc le compilateur connaît tous les types possibles et vérifie qu'ils sont tous traités.

> [!IMPORTANT]
> **Une interface scellée et un `switch` sans `default` se complètent.** Quand vous ajoutez un type, le compilateur montre chaque `switch` à compléter.

Faites l'essai. Créez `Cheque.java` dans le package `paiement`, puis ajoutez `Cheque` à la liste `permits` de `Paiement` :

```java
package io.github.batobad.module04.paiement;

public record Cheque(int montant) implements Paiement {
}
```

Relancez `Descriptions`. Java refuse de compiler, et indique la ligne du `switch` :

```text
error: the switch expression does not cover all possible input values
```

Avec le code Java 8 du début, cet oubli serait passé sans bruit.

## 4. Ajouter une condition avec `when` (Java 21)

L'entreprise paie des frais différents selon le moyen de paiement. Pour une carte, ils dépendent aussi du montant. Les tarifs sont fictifs.

**Le programme : `Frais.java`**

```java
package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;
import io.github.batobad.module04.paiement.Virement;

public class Frais {

    void main() {
        IO.println(frais(new Carte(1500, "Luc Martin")));
        IO.println(frais(new Carte(120, "Awa Diallo")));
        IO.println(frais(new Virement(4800, "Banque du Sud")));
        IO.println(frais(null));
    }

    int frais(Paiement paiement) {
        return switch (paiement) {
            case null -> 0;
            case Carte carte when carte.montant() > 1000 -> carte.montant() / 100;
            case Carte _ -> 1;
            case Virement _ -> 2;
            case Especes _ -> 0;
        };
    }
}
```

Cas par cas :

- `case null -> 0;` traite l'absence de paiement. Sans ce cas, le `switch` lancerait une `NullPointerException`.
- `case Carte carte when carte.montant() > 1000` ne s'applique qu'aux paiements par carte de plus de 1 000.
- `case Carte _ -> 1;` traite toutes les autres cartes. Le `_` du module 2 indique qu'on n'a pas besoin de l'objet.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-04/src/io/github/batobad/module04/Frais.java
```

```text
15
1
2
0
```

### L'ordre des cas compte

Java lit les cas de haut en bas et s'arrête au premier qui convient. Placez donc le cas précis avant le cas général. Si `case Carte _` est écrit en premier, le cas avec `when` ne sert plus à rien, et Java le signale :

```text
error: this case label is dominated by a preceding case label
```

## 5. Lire l'intérieur d'un record (Java 21)

Un motif de record nomme directement les valeurs d'un record. Il fonctionne aussi avec un record contenu dans un autre.

**Fichier 1, les données : `modele/Facture.java`**

```java
package io.github.batobad.module04.modele;

import io.github.batobad.module04.paiement.Paiement;

public record Facture(String fournisseur, Paiement paiement) {
}
```

`Facture` et `Paiement` sont dans deux packages différents, donc `Facture` importe `Paiement`.

**Fichier 2, le programme : `Factures.java`**

```java
package io.github.batobad.module04;

import io.github.batobad.module04.modele.Facture;
import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Virement;

public class Factures {

    void main() {
        IO.println(resumer(new Facture("TechPro", new Carte(1500, "Luc Martin"))));
        IO.println(resumer(new Facture("ExpoSud", new Virement(6200, "Banque du Sud"))));
        IO.println(resumer(new Facture("ImprimPlus", new Especes(35))));
    }

    String resumer(Facture facture) {
        return switch (facture) {
            case Facture(String fournisseur, Carte(int montant, String titulaire)) ->
                titulaire + " a payé " + montant + " à " + fournisseur;
            case Facture(var fournisseur, Virement(var montant, _)) ->
                "Virement de " + montant + " à " + fournisseur;
            case Facture(var fournisseur, Especes _) ->
                "Paiement en espèces à " + fournisseur;
        };
    }
}
```

Lisons le premier cas : `Facture(String fournisseur, Carte(int montant, String titulaire))`.

- L'objet est une `Facture`. Sa première valeur s'appellera `fournisseur`.
- Sa deuxième valeur est une `Carte`. Ses valeurs s'appelleront `montant` et `titulaire`.
- Après la flèche, on utilise ces trois noms, sans écrire `facture.paiement().montant()`.

Les autres cas montrent deux raccourcis. Avec `var`, Java trouve le type. Avec `_`, on ignore une valeur dont on n'a pas besoin.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-04/src/io/github/batobad/module04/Factures.java
```

```text
Luc Martin a payé 1500 à TechPro
Virement de 6200 à ExpoSud
Paiement en espèces à ImprimPlus
```

**À retenir :** l'ordre des valeurs dans le motif est celui du record. Pour un record de plus de trois ou quatre valeurs, `case Carte carte` avec `carte.montant()` reste souvent plus lisible.

## 6. `switch` ou méthode dans chaque classe ?

Il y a deux façons de donner un comportement différent à chaque type :

| | Une méthode dans chaque classe | Un `switch` sur le type |
| --- | --- | --- |
| Où est le code ? | Réparti dans chaque type | Réuni au même endroit |
| Ajouter un type | Facile : une nouvelle classe | Le compilateur montre chaque `switch` à compléter |
| Ajouter une opération | Il faut modifier chaque classe | Facile : une nouvelle méthode avec un `switch` |
| Bon choix si | Les types changent souvent, ou d'autres peuvent en créer | La liste des types est stable et connue |

La deuxième approche s'appelle la programmation orientée données : les records décrivent les données, l'interface scellée fixe la liste des types, et le `switch` contient les règles.

**Pour les professionnels :** un `switch` sur une interface scellée remplace souvent le patron de conception Visiteur.

## 7. À vous de jouer

Ces exercices partent de `budget-java8`, avec les exercices du module 3 terminés : `Depense` est scellée, et les trois types de dépense sont des records. Lancez `mvn verify` depuis `gestion-budget` après chaque exercice.

### Exercice 1 : décrire une dépense

Dans `Rapports`, réécrivez `decrire` avec un `switch` :

- pour `Achat`, utilisez un motif de record et ne gardez que `fournisseur` ;
- pour `Abonnement`, utilisez `when` pour distinguer l'abonnement annuel, à partir de 12 mois ;
- n'écrivez pas de `default`.

<details>
<summary>Indice</summary>

`Achat` a sept valeurs, et `fournisseur` est la sixième : `case Achat(_, _, _, _, _, var fournisseur, _)`.

</details>

Solution : `decrire` dans [Rapports](../../budget-moderne/src/main/java/io/github/batobad/budget/Rapports.java)

### Exercice 2 : réunir le calcul du montant

Dans le module 3, chaque record a sa méthode `montant()`. Déplacez ce calcul dans `Depense`, dans une seule méthode `default` avec un `switch (this)`. Supprimez ensuite `montant()` des trois records.

Solution : `montant` dans [Depense](../../budget-moderne/src/main/java/io/github/batobad/budget/Depense.java)

### Exercice 3 : ajouter un type de dépense

L'entreprise veut suivre ses formations. Créez un record `Formation` avec un nombre de participants et un prix par personne, puis ajoutez-le à `permits`. Lancez `mvn verify`.

1. Quelles méthodes le compilateur vous demande-t-il de compléter ? Complétez-les.
2. Un endroit reste à modifier, et le compilateur ne dit rien. Lequel, et pourquoi ?

<details>
<summary>Réponses</summary>

1. `montant` dans `Depense`, puis `decrire` dans `Rapports`. Maven peut les signaler l'une après l'autre : corrigez la première erreur, puis relancez. Voici le record :

    ```java
    package io.github.batobad.budget;

    import java.math.BigDecimal;
    import java.time.LocalDate;
    import java.util.Objects;

    public record Formation(String id, String libelle, LocalDate date, String departement,
            int participants, BigDecimal prixParPersonne, String devise) implements Depense {

        public Formation {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(libelle, "libelle");
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(departement, "departement");
            Objects.requireNonNull(devise, "devise");
            if (participants <= 0 || prixParPersonne.signum() <= 0) {
                throw new IllegalArgumentException("Les participants et le prix doivent être positifs");
            }
        }
    }
    ```

    Dans `Depense` :

    ```java
    case Formation f -> f.prixParPersonne().multiply(BigDecimal.valueOf(f.participants()));
    ```

    Dans `Rapports` :

    ```java
    case Formation f -> "Formation pour " + f.participants() + " personnes";
    ```

2. `lireLigne` dans `LecteurDepenses`. Ce `switch` porte sur un texte lu dans le fichier. Java ne peut pas connaître tous les textes possibles, donc il exige un `default`, et ce `default` cache l'oubli.

</details>

## 8. Vérifier ses acquis

1. Que signifie `paiement instanceof Carte carte` ?
2. Pourquoi peut-on se passer de `default` avec une interface scellée ?
3. Que se passe-t-il si un `switch` reçoit `null` sans `case null` ?
4. Dans quel ordre écrire un cas avec `when` et le cas général du même type ?
5. Que fait `case Virement(var montant, _)` ?

<details>
<summary>Réponses</summary>

1. Si `paiement` est une `Carte`, elle devient disponible sous le nom `carte`.
2. Le compilateur connaît tous les types autorisés et vérifie qu'ils sont tous traités.
3. Il lance une `NullPointerException`.
4. Le cas avec `when` d'abord, le cas général ensuite.
5. Il lit le montant du virement et ignore la banque.

</details>

## Pour aller plus loin

- [JEP 394 : pattern matching pour `instanceof`](https://openjdk.org/jeps/394)
- [JEP 441 : pattern matching pour `switch`](https://openjdk.org/jeps/441)
- [JEP 440 : motifs de records](https://openjdk.org/jeps/440)
- [JEP 456 : variables et motifs anonymes](https://openjdk.org/jeps/456)

**Module suivant :** [collections et streams modernes](../module-05/README.md)
