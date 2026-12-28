# Module 5 : collections et streams modernes

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- créer en une ligne une liste ou une table qui ne change pas ;
- traiter une valeur absente avec `Optional` ;
- utiliser les ajouts récents aux streams ;
- lire le premier et le dernier élément d'une collection ;
- regrouper les éléments d'un stream avec les gatherers.

**Avant de commencer :** faites le [module 4](../module-04/README.md). Il faut aussi connaître les bases des streams, comme `filter` et `map`. Si ce n'est pas le cas, faites d'abord le [module 0](../module-00/README.md), qui les explique depuis le début.

Tout le code est dans [le dossier src](src/io/github/batobad/module05) :

```text
io/github/batobad/module05
├── Creation.java, Recherche.java, etc.   les programmes
├── modele
│   └── Depense.java                      les données
└── outils
    └── Operations.java                   une opération de stream créée par nous
```

## 1. Le problème de départ

En Java 8, voici comment créer une petite liste qui ne change pas, puis lire son dernier élément :

```java
List<Integer> montants = new ArrayList<>();
montants.add(4800);
montants.add(6200);
montants.add(1500);
montants = Collections.unmodifiableList(montants);

int dernier = montants.get(montants.size() - 1);
```

Il faut six lignes pour une idée simple, et le `- 1` est facile à oublier. Avec Java 25 :

```java
List<Integer> montants = List.of(4800, 6200, 1500);
int dernier = montants.getLast();
```

## 2. Créer une collection en une ligne (Java 9)

**Le programme : `Creation.java`**

```java
package io.github.batobad.module05;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Creation {

    void main() {
        List<String> departements = List.of("Informatique", "Commercial", "RH");
        Map<String, Integer> budgets = Map.of("Informatique", 12000, "RH", 2000);

        IO.println(departements);
        IO.println(budgets.get("RH"));

        try {
            departements.add("Juridique");
        } catch (UnsupportedOperationException _) {
            IO.println("Cette liste ne peut pas changer");
        }

        List<String> modifiable = new ArrayList<>(departements);
        modifiable.add("Juridique");
        IO.println(modifiable);
    }
}
```

- `List.of(...)` crée une liste avec les valeurs données.
- `Map.of(...)` crée une table. Les arguments vont par deux : une clé, puis sa valeur.
- `new ArrayList<>(departements)` crée une copie que l'on peut modifier.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Creation.java
```

```text
[Informatique, Commercial, RH]
2000
Cette liste ne peut pas changer
[Informatique, Commercial, RH, Juridique]
```

> [!IMPORTANT]
> **Une collection créée avec `of` ne change jamais.** `add`, `remove` ou `put` lancent une `UnsupportedOperationException`. Elle refuse aussi la valeur `null`.

Deux points à connaître :

- `Set.of` et `Map.of` ne gardent pas l'ordre d'écriture. Si l'ordre compte, utilisez une `LinkedHashMap`.
- `Map.of` accepte dix paires au maximum. Au-delà, utilisez `Map.ofEntries`.

Depuis Java 10, `List.copyOf(liste)` crée une copie qui ne change pas. Vous l'avez utilisée dans le module 3.

## 3. Traiter une valeur absente avec `Optional` (Java 9 à 11)

Une recherche peut ne rien trouver. `Optional` représente ce résultat, présent ou absent.

**Fichier 1, les données : `modele/Depense.java`**

```java
package io.github.batobad.module05.modele;

public record Depense(String libelle, String departement, int montant) {
}
```

**Fichier 2, le programme : `Recherche.java`**

```java
package io.github.batobad.module05;

import io.github.batobad.module05.modele.Depense;
import java.util.List;
import java.util.Optional;

public class Recherche {

    private final List<Depense> depenses = List.of(
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780));

    void main() {
        chercher("Écrans").ifPresentOrElse(
                depense -> IO.println("Trouvé : " + depense.montant()),
                () -> IO.println("Rien trouvé"));

        chercher("Bureau").ifPresentOrElse(
                depense -> IO.println("Trouvé : " + depense.montant()),
                () -> IO.println("Rien trouvé"));

        Depense choix = chercher("Bureau")
                .or(() -> chercher("Brochures"))
                .orElseThrow();
        IO.println(choix.libelle());
    }

    Optional<Depense> chercher(String libelle) {
        return depenses.stream()
                .filter(depense -> depense.libelle().equals(libelle))
                .findFirst();
    }
}
```

- `ifPresentOrElse(...)` reçoit deux actions : la première si la valeur existe, la seconde sinon. `() ->` signifie « sans paramètre ».
- `or(...)` essaie une autre recherche si la première n'a rien donné.
- `orElseThrow()` donne la valeur, ou lance une exception s'il n'y en a pas.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Recherche.java
```

```text
Trouvé : 1500
Rien trouvé
Brochures
```

| Méthode | Depuis | Utilité |
| --- | --- | --- |
| `ifPresentOrElse` | Java 9 | Agir dans les deux cas |
| `or` | Java 9 | Essayer une autre source |
| `stream` | Java 9 | Transformer en stream de zéro ou un élément |
| `orElseThrow()` | Java 10 | Remplacer `get()`, avec un nom plus clair |
| `isEmpty` | Java 11 | Tester l'absence |

**À retenir :** évitez `isPresent()` suivi de `get()`. Les méthodes ci-dessus disent la même chose sans risque d'oublier le test.

## 4. Les ajouts aux streams (Java 9 à 16)

**Le programme : `Flux.java`**

```java
package io.github.batobad.module05;

import io.github.batobad.module05.modele.Depense;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Flux {

    void main() {
        List<Depense> depenses = List.of(
                new Depense("Ordinateurs", "Informatique", 4800),
                new Depense("Salon", "Commercial", 6200),
                new Depense("Écrans", "Informatique", 1500),
                new Depense("Brochures", "Commercial", 780));

        List<String> libelles = depenses.stream()
                .map(Depense::libelle)
                .toList();
        IO.println(libelles);

        List<Depense> grosses = depenses.stream()
                .sorted(Comparator.comparingInt(Depense::montant).reversed())
                .takeWhile(depense -> depense.montant() > 2000)
                .toList();
        IO.println(grosses.size() + " dépenses de plus de 2000");

        String bilan = depenses.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),
                        Collectors.summingInt(Depense::montant),
                        (nombre, total) -> nombre + " dépenses, " + total));
        IO.println(bilan);
    }
}
```

- `toList()` remplace `collect(Collectors.toList())`. La liste obtenue ne peut pas être modifiée.
- `takeWhile(...)` garde les éléments tant que la condition est vraie, puis s'arrête. Ici, le stream est trié du plus grand au plus petit, donc il s'arrête à la première dépense de 2 000 ou moins.
- `teeing(...)` fait deux calculs en un seul passage, puis réunit les résultats. Ici, il compte les dépenses et additionne les montants.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Flux.java
```

```text
[Ordinateurs, Salon, Écrans, Brochures]
2 dépenses de plus de 2000
4 dépenses, 13280
```

| Méthode | Depuis | Utilité |
| --- | --- | --- |
| `takeWhile`, `dropWhile` | Java 9 | Garder ou sauter le début d'un stream |
| `Collectors.teeing` | Java 12 | Faire deux calculs en un passage |
| `toList` | Java 16 | Obtenir une liste |
| `mapMulti` | Java 16 | Remplacer un élément par zéro, un ou plusieurs autres |

**Attention :** `takeWhile` et `filter` sont différents. `filter` examine tous les éléments. `takeWhile` s'arrête au premier refus, donc il s'utilise surtout sur des données triées.

## 5. Le premier et le dernier élément (Java 21)

Avant Java 21, chaque collection avait sa façon de donner son dernier élément. Les collections ordonnées partagent maintenant les mêmes méthodes : on parle de collections séquencées.

**Le programme : `Ordre.java`**

```java
package io.github.batobad.module05;

import java.util.LinkedHashMap;
import java.util.List;

public class Ordre {

    void main() {
        List<Integer> montants = List.of(4800, 6200, 1500);
        IO.println("Premier : " + montants.getFirst());
        IO.println("Dernier : " + montants.getLast());
        IO.println("À l'envers : " + montants.reversed());

        LinkedHashMap<String, Integer> parMois = new LinkedHashMap<>();
        parMois.put("Janvier", 9045);
        parMois.put("Février", 7400);
        IO.println("Dernier mois : " + parMois.lastEntry());
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Ordre.java
```

```text
Premier : 4800
Dernier : 1500
À l'envers : [1500, 6200, 4800]
Dernier mois : Février=7400
```

- `getFirst()` et `getLast()` existent pour les listes, les `Deque` et les ensembles ordonnés comme `LinkedHashSet`.
- `reversed()` donne une vue à l'envers. La liste de départ ne change pas.
- Pour une table ordonnée, on utilise `firstEntry()` et `lastEntry()`.

**Attention :** sur une liste vide, `getFirst()` et `getLast()` lancent une `NoSuchElementException`. Testez d'abord `isEmpty()`.

## 6. Regrouper des éléments avec les gatherers (Java 24)

Certaines opérations manquaient aux streams. Comment calculer une moyenne sur trois dépenses qui se suivent ? Il fallait revenir à deux boucles. La méthode `gather` ajoute ces opérations, appelées gatherers. Java en fournit plusieurs dans la classe `Gatherers`.

**Le programme : `Fenetres.java`**

```java
package io.github.batobad.module05;

import java.util.List;
import java.util.stream.Gatherers;

public class Fenetres {

    void main() {
        List<Integer> montants = List.of(100, 200, 300, 400, 500);

        IO.println("Par paquets de 2 : " + montants.stream()
                .gather(Gatherers.windowFixed(2))
                .toList());

        IO.println("Fenêtres de 3 : " + montants.stream()
                .gather(Gatherers.windowSliding(3))
                .toList());

        IO.println("Cumul : " + montants.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .toList());
    }
}
```

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Fenetres.java
```

```text
Par paquets de 2 : [[100, 200], [300, 400], [500]]
Fenêtres de 3 : [[100, 200, 300], [200, 300, 400], [300, 400, 500]]
Cumul : [100, 300, 600, 1000, 1500]
```

- `windowFixed(2)` coupe le stream en paquets de deux. Le dernier peut être incomplet.
- `windowSliding(3)` avance d'un élément à la fois. Chaque fenêtre contient trois éléments qui se suivent.
- `scan(...)` donne chaque résultat intermédiaire. Ici, il part de `0` et ajoute chaque montant.

### Créer son propre gatherer

*Cette partie est plus avancée. Les débutants peuvent la garder pour plus tard.*

L'entreprise accepte les dépenses dans l'ordre, jusqu'à un plafond. Aucune opération toute prête ne le fait, donc on l'écrit.

**Fichier 1, l'opération : `outils/Operations.java`**

```java
package io.github.batobad.module05.outils;

import java.util.stream.Gatherer;

public class Operations {

    private Operations() {
    }

    /// Garde les montants jusqu'à ce que leur total atteigne le plafond.
    public static Gatherer<Integer, ?, Integer> jusquAuPlafond(int plafond) {
        return Gatherer.ofSequential(
                () -> new int[1],
                (total, montant, suite) -> {
                    total[0] += montant;
                    return total[0] <= plafond && suite.push(montant);
                });
    }
}
```

`Gatherer.ofSequential` reçoit deux éléments :

- `() -> new int[1]` prépare la mémoire de l'opération, ici le total. On utilise un tableau d'une case, car une lambda ne peut pas modifier une variable locale.
- La seconde partie est appelée pour chaque montant. Elle met le total à jour. Si le plafond est respecté, `suite.push(montant)` envoie le montant à l'étape suivante. Sinon, elle renvoie `false` et le stream s'arrête.

**Fichier 2, le programme : `Plafond.java`**

```java
package io.github.batobad.module05;

import io.github.batobad.module05.outils.Operations;
import java.util.List;

public class Plafond {

    void main() {
        List<Integer> montants = List.of(100, 200, 300, 400, 500);

        List<Integer> acceptes = montants.stream()
                .gather(Operations.jusquAuPlafond(700))
                .toList();
        IO.println(acceptes);
    }
}
```

`Operations` est dans un autre package, donc le programme l'importe.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-05/src/io/github/batobad/module05/Plafond.java
```

```text
[100, 200, 300]
```

Le total atteint 600. Avec 400 de plus, il dépasserait 700, donc le stream s'arrête.

## 7. À vous de jouer

Travaillez dans `budget-java8`, avec les exercices des modules précédents terminés. Lancez `mvn verify` depuis `gestion-budget` après chaque exercice.

### Exercice 1 : des tables plus courtes

Dans `TauxSimules`, remplacez le bloc `static` par un seul `Map.of(...)`. Faites la même chose pour les budgets dans `Application`.

Solution : [TauxSimules](../../budget-moderne/src/main/java/io/github/batobad/budget/TauxSimules.java) et [Application](../../budget-moderne/src/main/java/io/github/batobad/budget/Application.java)

### Exercice 2 : la dernière dépense

Dans `Rapports`, simplifiez `derniereDepense` avec `getLast()`. La méthode doit toujours renvoyer un `Optional` vide si la liste est vide.

Solution : `derniereDepense` dans [Rapports](../../budget-moderne/src/main/java/io/github/batobad/budget/Rapports.java)

### Exercice 3 : la moyenne glissante

Dans `Rapports`, réécrivez `moyennesGlissantes` avec `Gatherers.windowSliding(taille)`, sans boucle.

Un test échoue sûrement à votre premier essai. Que donne `windowSliding(4)` sur une liste de trois montants ? Corrigez votre méthode.

<details>
<summary>Indice</summary>

S'il y a moins d'éléments que la taille demandée, `windowSliding` donne une seule fenêtre, incomplète. Un `filter` sur la taille de la fenêtre règle le problème.

</details>

Solution : `moyennesGlissantes` dans [Rapports](../../budget-moderne/src/main/java/io/github/batobad/budget/Rapports.java)

## 8. Vérifier ses acquis

1. Que se passe-t-il si l'on appelle `add` sur une liste créée avec `List.of` ?
2. Quelle méthode de `Optional` permet d'agir dans les deux cas, valeur présente ou absente ?
3. Quelle est la différence entre `filter` et `takeWhile` ?
4. Que fait `getLast()` sur une liste vide ?
5. Quelle est la différence entre `windowFixed(3)` et `windowSliding(3)` ?

<details>
<summary>Réponses</summary>

1. Java lance une `UnsupportedOperationException`.
2. `ifPresentOrElse`.
3. `filter` examine tous les éléments. `takeWhile` s'arrête au premier refus.
4. Elle lance une `NoSuchElementException`.
5. `windowFixed` coupe en paquets séparés. `windowSliding` avance d'un élément à la fois, donc les fenêtres se chevauchent.

</details>

## Pour aller plus loin

- [JEP 269 : créer des collections avec `of`](https://openjdk.org/jeps/269)
- [JEP 431 : collections séquencées](https://openjdk.org/jeps/431)
- [JEP 485 : Stream Gatherers](https://openjdk.org/jeps/485)

**Module suivant :** [concurrence moderne](../module-06/README.md)
