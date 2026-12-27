# Module 0 : les bases des streams

À la fin de ce module, vous saurez :

- lire et écrire une lambda ;
- filtrer, transformer, trier et regrouper des données avec un stream ;
- traduire une boucle en stream ;
- dire ce que les streams changent vraiment, et quand garder une boucle.

**Avant de commencer :** il faut connaître les classes, les méthodes, les listes et la boucle `for`. Si vous utilisez déjà `filter`, `map` et `collect` sans hésiter, passez au [module 1](../module-01/README.md).

Les streams existent depuis Java 8. Tout le code de ce module s'écrit donc en Java 8. Pour lancer les exemples avec les commandes ci-dessous, utilisez le JDK 25, comme dans le reste du cours.

**Vous êtes sous Windows ?** Lisez d'abord la partie [Sous Windows](../../README.md#sous-windows) : elle évite les problèmes d'accents.

Chaque programme fait le même travail deux fois :

- la méthode `avant` utilise une boucle, comme avant Java 8 ;
- la méthode `apres` utilise un stream.

Les deux affichent le même résultat. Comparez-les ligne par ligne. Tout le code est dans [le dossier src](src/io/github/batobad/module00) :

```text
io/github/batobad/module00
├── Filtrer.java, Transformer.java, etc.   les programmes
├── donnees
│   └── Donnees.java                       la liste des dépenses
└── modele
    ├── Depense.java                       une dépense
    └── Monnaie.java                       une devise, pour la partie 11
```

## 1. Les données

Tous les exemples utilisent les cinq mêmes dépenses :

| Libellé | Département | Montant |
| --- | --- | --- |
| Ordinateurs | Informatique | 4800 |
| Salon | Commercial | 6200 |
| Écrans | Informatique | 1500 |
| Brochures | Commercial | 780 |
| Forum emploi | RH | 120 |

Les montants sont donnés sans devise, pour que chacun s'y retrouve. La partie 11 affiche ce budget en euros, en francs CFA et en dollars.

**Fichier 1, une dépense : `modele/Depense.java`**

```java
package io.github.batobad.module00.modele;

public class Depense {

    private final String libelle;
    private final String departement;
    private final int montant;

    public Depense(String libelle, String departement, int montant) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
    }

    public int getMontant() {
        return montant;
    }

    @Override
    public String toString() {
        return libelle + " (" + montant + ")";
    }
}
```

**Fichier 2, la liste : `donnees/Donnees.java`**

```java
package io.github.batobad.module00.donnees;

import io.github.batobad.module00.modele.Depense;
import java.util.Arrays;
import java.util.List;

public class Donnees {

    public static List<Depense> depenses() {
        return Arrays.asList(
                new Depense("Ordinateurs", "Informatique", 4800),
                new Depense("Salon", "Commercial", 6200),
                new Depense("Écrans", "Informatique", 1500),
                new Depense("Brochures", "Commercial", 780),
                new Depense("Forum emploi", "RH", 120));
    }
}
```

## 2. D'abord, la lambda

Les streams reçoivent souvent une petite action à appliquer : « le montant dépasse-t-il 1 000 ? ». Avant Java 8, il fallait créer une classe pour l'écrire. Une **lambda** l'écrit en une ligne.

**Le programme : `Lambdas.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.function.Predicate;

public class Lambdas {

    public static void main(String[] args) {
        Depense premiere = Donnees.depenses().get(0);

        // Avant : une classe anonyme.
        Predicate<Depense> grosseAvant = new Predicate<Depense>() {
            @Override
            public boolean test(Depense depense) {
                return depense.getMontant() > 1000;
            }
        };

        // Après : une lambda.
        Predicate<Depense> grosseApres = depense -> depense.getMontant() > 1000;

        System.out.println("Avant : " + grosseAvant.test(premiere));
        System.out.println("Après : " + grosseApres.test(premiere));
    }
}
```

La lambda `depense -> depense.getMontant() > 1000` se lit en trois parties :

- `depense` : ce que l'action reçoit ;
- `->` : « donne » ;
- `depense.getMontant() > 1000` : ce qu'elle renvoie, ici vrai ou faux.

Java connaît le type de `depense`, car `Predicate<Depense>` l'indique. Un `Predicate` est une action qui répond par vrai ou faux.

Toutes les commandes se lancent depuis le dossier `gestion-budget` :

```bash
java cours/module-00/src/io/github/batobad/module00/Lambdas.java
```

```text
Avant : true
Après : true
```

### La référence de méthode

Quand la lambda appelle une seule méthode, on peut l'écrire plus court avec `::`.

| Lambda | Référence de méthode |
| --- | --- |
| `depense -> depense.getMontant()` | `Depense::getMontant` |
| `depense -> depense.getLibelle()` | `Depense::getLibelle` |

Les deux font exactement la même chose.

## 3. Qu'est-ce qu'un stream ?

Un stream fait passer les éléments d'une liste dans une suite d'opérations, comme sur une chaîne de montage.

```mermaid
flowchart LR
    A[Liste de dépenses] -->|"stream()"| B["filter : garder"]
    B --> C["map : transformer"]
    C -->|"collect()"| D[Nouvelle liste]
```

Il y a toujours trois étapes :

1. **On ouvre le stream** avec `liste.stream()`.
2. **On décrit les opérations** : `filter`, `map`, `sorted`, etc. Il peut y en avoir zéro, une ou plusieurs.
3. **On demande le résultat** : `collect`, `sum`, `findFirst`, etc.

> [!IMPORTANT]
> **Rien ne s'exécute tant que l'on ne demande pas le résultat.** Un stream ne modifie jamais la liste de départ, et il ne sert qu'une seule fois.

## 4. Garder certains éléments : `filter`

On veut les dépenses de plus de 1 000.

**Le programme : `Filtrer.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Filtrer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<Depense> avant(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    static List<Depense> apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .collect(Collectors.toList());
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Filtrer.java
```

```text
Avant : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
Après : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
```

**Ce qui change :** dans la boucle, on crée une liste vide, on parcourt, on teste, puis on ajoute. Dans le stream, on dit seulement ce qu'on garde. `collect(Collectors.toList())` range le résultat dans une liste.

## 5. Transformer chaque élément : `map`

On veut seulement les libellés.

**Le programme : `Transformer.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Transformer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<String> avant(List<Depense> depenses) {
        List<String> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            resultat.add(depense.getLibelle());
        }
        return resultat;
    }

    static List<String> apres(List<Depense> depenses) {
        return depenses.stream()
                .map(depense -> depense.getLibelle())
                .collect(Collectors.toList());
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Transformer.java
```

```text
Avant : [Ordinateurs, Salon, Écrans, Brochures, Forum emploi]
Après : [Ordinateurs, Salon, Écrans, Brochures, Forum emploi]
```

**Ce qui change :** `map` remplace chaque élément par un autre. On part d'une dépense et on obtient un texte. Il y a autant d'éléments à la sortie qu'à l'entrée.

**Ne pas confondre :** `filter` choisit les éléments, `map` les transforme. Cette méthode `map` n'a rien à voir avec la collection `Map`.

## 6. Calculer un total : `mapToInt` et `sum`

**Le programme : `Additionner.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Additionner {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static int avant(List<Depense> depenses) {
        int total = 0;
        for (Depense depense : depenses) {
            total = total + depense.getMontant();
        }
        return total;
    }

    static int apres(List<Depense> depenses) {
        return depenses.stream()
                .mapToInt(Depense::getMontant)
                .sum();
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Additionner.java
```

```text
Avant : 13400
Après : 13400
```

**Ce qui change :** la variable `total`, modifiée à chaque tour, a disparu. `mapToInt` transforme chaque dépense en nombre, ce qui donne accès à `sum()`, `max()`, `min()` et `average()`.

Pour des montants en `BigDecimal`, comme dans l'application de budget, `sum()` n'existe pas. On utilise `reduce(BigDecimal.ZERO, BigDecimal::add)` : on part de zéro et on ajoute chaque montant.

## 7. Trier et limiter : `sorted` et `limit`

On veut les deux plus petites dépenses.

**Le programme : `Trier.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Trier {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<Depense> avant(List<Depense> depenses) {
        List<Depense> copie = new ArrayList<>(depenses);
        Collections.sort(copie, new Comparator<Depense>() {
            @Override
            public int compare(Depense a, Depense b) {
                return Integer.compare(a.getMontant(), b.getMontant());
            }
        });
        return copie.subList(0, 2);
    }

    static List<Depense> apres(List<Depense> depenses) {
        return depenses.stream()
                .sorted(Comparator.comparing(Depense::getMontant))
                .limit(2)
                .collect(Collectors.toList());
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Trier.java
```

```text
Avant : [Forum emploi (120), Brochures (780)]
Après : [Forum emploi (120), Brochures (780)]
```

**Ce qui change :** avant, il fallait copier la liste pour ne pas la modifier, puis écrire une classe de comparaison. Avec le stream, `sorted` ne touche pas à la liste de départ.

Pour trier du plus grand au plus petit, ajoutez `.reversed()` après `comparing(...)`.

## 8. Chercher un élément : `findFirst`

On cherche la première dépense du département Juridique. Il n'y en a pas.

**Le programme : `Chercher.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Chercher {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static String avant(List<Depense> depenses) {
        for (Depense depense : depenses) {
            if (depense.getDepartement().equals("Juridique")) {
                return depense.getLibelle();
            }
        }
        return "Aucune dépense";
    }

    static String apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getDepartement().equals("Juridique"))
                .findFirst()
                .map(Depense::getLibelle)
                .orElse("Aucune dépense");
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Chercher.java
```

```text
Avant : Aucune dépense
Après : Aucune dépense
```

**Ce qui change :** `findFirst` renvoie un `Optional`, c'est-à-dire une boîte qui contient une valeur ou rien. On ne peut pas oublier le cas « rien trouvé » : `orElse` indique quoi répondre. Le module 5 présente les autres méthodes d'`Optional`.

## 9. Regrouper : `groupingBy`

On veut le total de chaque département.

**Le programme : `Regrouper.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Regrouper {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static Map<String, Integer> avant(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            Integer total = totaux.get(depense.getDepartement());
            if (total == null) {
                total = 0;
            }
            totaux.put(depense.getDepartement(), total + depense.getMontant());
        }
        return totaux;
    }

    static Map<String, Integer> apres(List<Depense> depenses) {
        return depenses.stream()
                .collect(Collectors.groupingBy(
                        Depense::getDepartement,
                        TreeMap::new,
                        Collectors.summingInt(Depense::getMontant)));
    }
}
```

`groupingBy` reçoit ici trois informations :

- `Depense::getDepartement` : comment former les groupes ;
- `TreeMap::new` : dans quelle table ranger le résultat, ici triée par nom ;
- `Collectors.summingInt(...)` : que calculer pour chaque groupe.

```bash
java cours/module-00/src/io/github/batobad/module00/Regrouper.java
```

```text
Avant : {Commercial=6980, Informatique=6300, RH=120}
Après : {Commercial=6980, Informatique=6300, RH=120}
```

**Ce qui change :** c'est ici que le gain est le plus net. Il n'y a plus de test `null` ni de total à relire et à remettre dans la table.

## 10. Enchaîner les opérations

On veut les libellés des dépenses de plus de 1 000, en majuscules, triés et séparés par des virgules.

**Le programme : `Enchainer.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Enchainer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static String avant(List<Depense> depenses) {
        List<String> libelles = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                libelles.add(depense.getLibelle().toUpperCase());
            }
        }
        Collections.sort(libelles);
        return String.join(", ", libelles);
    }

    static String apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .map(depense -> depense.getLibelle().toUpperCase())
                .sorted()
                .collect(Collectors.joining(", "));
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/Enchainer.java
```

```text
Avant : ORDINATEURS, SALON, ÉCRANS
Après : ORDINATEURS, SALON, ÉCRANS
```

Le stream se lit comme la demande : garder, transformer, trier, réunir. Chaque ligne fait une seule chose.

## 11. Afficher le budget dans sa devise

Une entreprise de Dakar compte en francs CFA, une entreprise de Paris en euros. Le budget est le même : seul l'affichage change. La devise devient donc un **paramètre**.

Ici, on considère que les montants de départ sont en euros. Il n'y a pas d'avant et d'après : ce programme réutilise `filter`, `map` et `joining`.

**Fichier 1, la devise : `modele/Monnaie.java`**

```java
package io.github.batobad.module00.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public class Monnaie {

    private final Currency devise;
    private final BigDecimal valeurDUnEuro;
    private final Locale pays;

    public Monnaie(String code, String valeurDUnEuro, String pays) {
        this.devise = Currency.getInstance(code);
        this.valeurDUnEuro = new BigDecimal(valeurDUnEuro);
        this.pays = Locale.forLanguageTag(pays);
    }

    public String formater(int euros) {
        int decimales = devise.getDefaultFractionDigits();
        BigDecimal montant = BigDecimal.valueOf(euros)
                .multiply(valeurDUnEuro)
                .setScale(decimales, RoundingMode.HALF_UP);

        NumberFormat format = NumberFormat.getCurrencyInstance(pays);
        format.setCurrency(devise);
        format.setMinimumFractionDigits(decimales);
        format.setMaximumFractionDigits(decimales);
        return format.format(montant);
    }
}
```

- `Currency` représente une devise. Son code a trois lettres : `EUR`, `XOF` pour le franc CFA d'Afrique de l'Ouest, `USD` pour le dollar.
- `Locale` représente une langue et un pays. `fr-SN` veut dire « français, Sénégal ».
- `NumberFormat` écrit le montant selon les habitudes du pays : place du symbole, séparateur des milliers, virgule ou point.
- `getDefaultFractionDigits()` donne le nombre de décimales : 2 pour l'euro, 0 pour le franc CFA.
- `BigDecimal` calcule sans erreur d'arrondi cachée. On l'utilise toujours pour de l'argent.

**Fichier 2, le programme : `Devises.java`**

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import io.github.batobad.module00.modele.Monnaie;
import java.util.List;
import java.util.stream.Collectors;

public class Devises {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("France     : " + afficher(depenses, new Monnaie("EUR", "1", "fr-FR")));
        System.out.println("Sénégal    : " + afficher(depenses, new Monnaie("XOF", "655.957", "fr-SN")));
        System.out.println("États-Unis : " + afficher(depenses, new Monnaie("USD", "1.11", "en-US")));
    }

    static String afficher(List<Depense> depenses, Monnaie monnaie) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .map(depense -> monnaie.formater(depense.getMontant()))
                .collect(Collectors.joining(" | "));
    }
}
```

La méthode `afficher` ne connaît pas la devise. Elle la reçoit en paramètre, dans `monnaie`. Pour une autre devise, il suffit de lui donner une autre `Monnaie`.

```bash
java cours/module-00/src/io/github/batobad/module00/Devises.java
```

```text
France     : 4 800,00 € | 6 200,00 € | 1 500,00 €
Sénégal    : 3 148 594 F CFA | 4 066 933 F CFA | 983 936 F CFA
États-Unis : $5,328.00 | $6,882.00 | $1,665.00
```

Un euro vaut toujours 655,957 francs CFA : c'est un taux fixe. Le taux du dollar est fictif.

**Essayez :** ajoutez une ligne pour votre pays, avec son code de devise et un taux de votre choix.

## 12. Alors, qu'est-ce que ça change vraiment ?

| | Avec une boucle | Avec un stream |
| --- | --- | --- |
| Ce qu'on écrit | Comment faire, étape par étape | Ce qu'on veut obtenir |
| Variables modifiées | Souvent : liste, total, table | Aucune à gérer |
| Lecture | Il faut suivre toute la boucle | Une opération par ligne |
| Ajouter une étape | On modifie l'intérieur de la boucle | On ajoute une ligne |
| Vitesse | Très rapide | Comparable le plus souvent, pas forcément meilleure |

**Un stream n'est donc pas là pour aller plus vite.** Il rend le code plus clair et évite des erreurs, comme un `null` oublié ou une liste modifiée par accident.

### Quand garder une boucle ?

- Quand on doit modifier quelque chose à l'extérieur, comme écrire dans un fichier à chaque tour.
- Quand on a besoin de `break`, de `continue` ou du numéro de la ligne.
- Quand le stream devient plus difficile à lire que la boucle.

### Deux erreurs fréquentes

**Utiliser deux fois le même stream.** Java lance alors cette erreur :

```text
java.lang.IllegalStateException: stream has already been operated upon or closed
```

Il faut rouvrir un stream avec `liste.stream()`.

**Oublier de demander le résultat.** `depenses.stream().filter(...)` seul ne fait rien. Il faut terminer par `collect`, `sum`, `findFirst`, etc.

## 13. Aide-mémoire

| Je veux | J'utilise |
| --- | --- |
| Garder certains éléments | `filter` |
| Transformer chaque élément | `map` |
| Obtenir des nombres | `mapToInt` |
| Trier | `sorted` |
| Garder les premiers | `limit` |
| Enlever les doublons | `distinct` |
| Compter | `count` |
| Additionner des nombres | `sum` |
| Trouver le premier | `findFirst` |
| Savoir si au moins un élément convient | `anyMatch` |
| Obtenir une liste | `collect(Collectors.toList())` |
| Réunir des textes | `collect(Collectors.joining(", "))` |
| Regrouper | `collect(Collectors.groupingBy(...))` |

## 14. À vous de jouer

### Exercice 1 : s'échauffer

Créez une classe `Echauffement` dans le package `io.github.batobad.module00`, à côté des autres programmes. Avec un stream, affichez :

1. le nombre de dépenses du département Informatique ;
2. la liste des départements, sans doublon et triée ;
3. le total des dépenses du département Commercial.

<details>
<summary>Solution</summary>

```java
package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;
import java.util.stream.Collectors;

public class Echauffement {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();

        long nombre = depenses.stream()
                .filter(depense -> depense.getDepartement().equals("Informatique"))
                .count();
        System.out.println(nombre);

        List<String> departements = depenses.stream()
                .map(Depense::getDepartement)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        System.out.println(departements);

        int total = depenses.stream()
                .filter(depense -> depense.getDepartement().equals("Commercial"))
                .mapToInt(Depense::getMontant)
                .sum();
        System.out.println(total);
    }
}
```

Résultat : `2`, puis `[Commercial, Informatique, RH]`, puis `6980`.

</details>

### Exercice 2 : lire un fichier

Dans `budget-java8`, ouvrez la classe `LecteurDepenses`. La méthode `lire` utilise une boucle `while`. Réécrivez-la avec `lecteur.lines()`, qui donne un stream de lignes.

Lancez ensuite `mvn verify` depuis `gestion-budget` : les tests doivent toujours réussir.

<details>
<summary>Solution</summary>

Ajoutez l'import `java.util.stream.Collectors`, puis remplacez la méthode :

```java
public List<Depense> lire(InputStream source) throws IOException {
    try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8))) {
        return lecteur.lines()
                .filter(ligne -> !ligne.trim().isEmpty() && !ligne.startsWith("#"))
                .map(ligne -> lireLigne(ligne))
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
    }
}
```

`collectingAndThen` fait une dernière action sur la liste. Ici, elle empêche de la modifier. Le module 5 montre une écriture plus courte.

</details>

### Exercice 3 : additionner par département

Dans `Rapports`, réécrivez `totalParDepartement` avec un stream. La méthode reçoit une table : `montants.entrySet().stream()` donne un stream de paires. `getKey()` donne la dépense, et `getValue()` son montant converti en euros.

<details>
<summary>Solution</summary>

Ajoutez l'import `java.util.stream.Collectors`, puis remplacez la méthode :

```java
public Map<String, BigDecimal> totalParDepartement(Map<Depense, BigDecimal> montants) {
    return montants.entrySet().stream()
            .collect(Collectors.groupingBy(
                    entree -> entree.getKey().getDepartement(),
                    TreeMap::new,
                    Collectors.reducing(BigDecimal.ZERO, entree -> entree.getValue(), BigDecimal::add)));
}
```

`reducing` part de zéro, prend le montant de chaque paire et l'ajoute au total.

</details>

## 15. Vérifier ses acquis

1. Que signifie `depense -> depense.getMontant()` ?
2. Quelle est la différence entre `filter` et `map` ?
3. Que se passe-t-il si l'on n'appelle jamais `collect`, `sum` ou une autre opération finale ?
4. La liste de départ change-t-elle après `sorted` ?
5. Un stream est-il toujours plus rapide qu'une boucle ?

<details>
<summary>Réponses</summary>

1. L'action reçoit une dépense et renvoie son montant.
2. `filter` garde certains éléments. `map` transforme chaque élément.
3. Rien ne s'exécute.
4. Non. Un stream ne modifie jamais la liste de départ.
5. Non. Son intérêt est surtout d'écrire un code plus clair.

</details>

**Module suivant :** [prise en main de Java 25](../module-01/README.md)
