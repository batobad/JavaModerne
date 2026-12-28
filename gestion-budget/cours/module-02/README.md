# Module 2 : écrire du code plus clair

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- utiliser `var` sans nuire à la lecture ;
- renvoyer une valeur avec un `switch` ;
- écrire du JSON ou du SQL lisible avec un bloc de texte ;
- lire un message `NullPointerException` détaillé ;
- ignorer une valeur avec `_` ;
- partager du code entre les méthodes d'une interface ;
- écrire la Javadoc en Markdown.

**Avant de commencer :** faites le [module 1](../module-01/README.md). Ce module contient deux sortes d'exemples :

- **Les petits essais tiennent dans un seul fichier, sans classe ni package.** Leur première ligne donne le nom du fichier. Copiez l'exemple dans ce fichier, puis lancez-le, par exemple avec `java TypesLocaux.java`. Les imports y sont facultatifs, mais nous les écrivons pour montrer d'où vient chaque classe.
- **Les exemples à plusieurs fichiers sont organisés comme une vraie application.** Chaque classe a son fichier et son package. Ils sont prêts à lancer dans [le dossier src](src/io/github/batobad/module02).

> [!IMPORTANT]
> Un fichier sans classe ne peut pas avoir de package : il sert seulement aux essais. Dans une application, écrivez toujours une classe dans un package. Le [module 1](../module-01/README.md#et-le-package-) explique cette règle.

## 1. Le problème de départ

Voici une méthode écrite en Java 8. Elle donne le plafond de dépense d'un département :

```java
int plafond(String departement) {
    int resultat;
    switch (departement) {
        case "Informatique":
            resultat = 12000;
            break;
        case "Commercial":
            resultat = 7000;
            break;
        default:
            resultat = 2000;
            break;
    }
    return resultat;
}
```

L'idée tient en trois lignes : un département, un plafond. Le reste est de la mécanique. Et si l'on oublie un `break`, Java continue dans le cas suivant sans rien signaler. Ce module montre comment écrire l'idée et presque rien d'autre.

## 2. Laisser Java trouver le type avec `var` (Java 10)

Avec `var`, Java déduit le type d'une variable à partir de la valeur qu'on lui donne :

```java
// TypesLocaux.java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

void main() {
    // Sans var : le type est écrit deux fois.
    HashMap<String, List<Integer>> avant = new HashMap<String, List<Integer>>();

    // Avec var : le type se lit à droite.
    var montants = new HashMap<String, List<Integer>>();
    montants.put("RH", new ArrayList<>(List.of(90, 240)));

    for (var entree : montants.entrySet()) {
        IO.println(entree.getKey() + " : " + entree.getValue());
    }
    IO.println("Taille de la première table : " + avant.size());
}
```

```text
RH : [90, 240]
Taille de la première table : 0
```

La variable garde un type fixe. Après `var total = 10;`, la ligne `total = "dix";` ne compile pas : `total` est un `int` et le reste.

**Où `var` est permis :** pour une variable locale qui reçoit tout de suite une valeur, et dans une boucle `for`. On ne peut pas l'utiliser pour un champ, un paramètre de méthode ou un type de retour.

**Quand l'utiliser ?** Posez-vous une question : le lecteur connaît-il le type en lisant la ligne ?

| Code | Avis |
| --- | --- |
| `var montants = new ArrayList<Integer>();` | Clair : le type est écrit à droite |
| `var date = LocalDate.parse("2025-01-06");` | Clair : le nom de la classe est visible |
| `var resultat = service.traiter(d);` | Peu clair : écrivez le type |
| `var liste = new ArrayList<>();` | Piège : Java crée une `ArrayList<Object>` |

## 3. Renvoyer une valeur avec `switch` (Java 14)

La méthode du début devient :

```java
// Plafonds.java
void main() {
    IO.println("Commercial : " + plafond("Commercial"));
    IO.println("RH : " + plafond("RH"));
}

int plafond(String departement) {
    return switch (departement) {
        case "Informatique" -> 12000;
        case "Commercial" -> 7000;
        default -> 2000;
    };
}
```

```text
Commercial : 7000
RH : 2000
```

Ligne par ligne :

- `return switch (...)` : le `switch` donne maintenant une valeur, que la méthode renvoie.
- `case "Commercial" -> 7000;` : la flèche `->` relie un cas à sa valeur. Il n'y a plus de `break` et Java ne passe jamais au cas suivant.
- `};` : le point-virgule final termine l'instruction `return`.

On peut regrouper plusieurs cas avec des virgules. Quand un cas demande plusieurs lignes, on ouvre des accolades et on donne la valeur avec `yield` :

```java
// Remises.java
void main() {
    IO.println(prixApresRemise("Écrans", 1500));
    IO.println(prixApresRemise("Brochures", 780));
}

int prixApresRemise(String article, int prix) {
    return switch (article) {
        case "Écrans", "Ordinateurs" -> {
            int remise = prix / 10;
            yield prix - remise;
        }
        default -> prix;
    };
}
```

```text
1350
780
```

### Le compilateur vérifie les oublis

Un `switch` qui donne une valeur doit prévoir tous les cas. Avec une énumération, on peut se passer de `default`.

**Fichier 1, l'énumération : `modele/Priorite.java`**

```java
package io.github.batobad.module02.modele;

public enum Priorite {
    BASSE, NORMALE, URGENTE
}
```

**Fichier 2, le programme : `Delais.java`**

```java
package io.github.batobad.module02;

import io.github.batobad.module02.modele.Priorite;

public class Delais {

    void main() {
        IO.println(delaiEnJours(Priorite.URGENTE));
    }

    int delaiEnJours(Priorite priorite) {
        return switch (priorite) {
            case BASSE -> 30;
            case NORMALE -> 10;
            case URGENTE -> 1;
        };
    }
}
```

Le programme et l'énumération sont dans deux packages différents. `Delais` doit donc importer `Priorite`. Depuis le dossier `gestion-budget` :

```bash
java cours/module-02/src/io/github/batobad/module02/Delais.java
```

```text
1
```

Supprimez la ligne `case BASSE` dans `Delais.java` et relancez. Java refuse de compiler :

```text
error: the switch expression does not cover all possible input values
```

**À retenir :** sans `default`, le compilateur vous prévient quand quelqu'un ajoute une valeur à l'énumération. Avec `default`, l'oubli passe sans bruit.

## 4. Écrire du texte sur plusieurs lignes (Java 15)

En Java 8, un petit JSON est difficile à lire :

```java
String json = "{\n"
        + "  \"departement\": \"RH\",\n"
        + "  \"total\": 1200\n"
        + "}\n";
```

Un bloc de texte commence par trois guillemets suivis d'un retour à la ligne :

```java
// RapportJson.java
void main() {
    String json = """
            {
              "departement": "%s",
              "total": %d
            }
            """.formatted("RH", 1200);
    IO.print(json);
}
```

```text
{
  "departement": "RH",
  "total": 1200
}
```

Trois règles suffisent :

- **Les guillemets s'écrivent tels quels,** sans barre oblique.
- **Java retire l'indentation commune.** La ligne la plus à gauche sert de repère, y compris celle des trois guillemets de fin.
- **La place des guillemets de fin compte.** Seuls sur leur ligne, ils ajoutent un retour à la ligne à la fin du texte.

`formatted` remplace `%s` par un texte et `%d` par un nombre entier.

**Attention :** `formatted` ne protège pas les caractères spéciaux. Un guillemet dans le nom d'un département casserait ce JSON. Dans une vraie application, utilisez une bibliothèque JSON. Pour du SQL, utilisez les paramètres `?` de `PreparedStatement`, jamais `formatted`.

## 5. Comprendre une `NullPointerException` (Java 14)

```java
// Responsables.java
import java.util.Map;

void main() {
    Map<String, String> responsables = Map.of("RH", "Luc Martin");
    IO.println(responsables.get("Commercial").toUpperCase());
}
```

Le Commercial n'a pas de responsable dans la table. Avant Java 14, le message indiquait seulement la ligne. Il précise maintenant la cause :

```text
Cannot invoke "String.toUpperCase()" because the return value of "java.util.Map.get(Object)" is null
```

Lisez-le en deux temps. Java n'a pas pu appeler `toUpperCase()`, car `Map.get` a renvoyé `null`. On corrige donc la recherche, par exemple avec `getOrDefault("Commercial", "Personne")`.

## 6. Ignorer une valeur avec `_` (Java 22)

Java oblige parfois à nommer une valeur dont on ne se sert pas. Le caractère `_` dit clairement : « je l'ignore volontairement ».

```java
// Lecture.java
import java.util.List;

void main() {
    IO.println(lireMontant("350"));
    IO.println(lireMontant("inconnu"));

    int nombre = 0;
    for (String _ : List.of("Achat", "Abonnement", "Frais")) {
        nombre++;
    }
    IO.println(nombre + " types de dépense");
}

int lireMontant(String texte) {
    try {
        return Integer.parseInt(texte);
    } catch (NumberFormatException _) {
        return 0;
    }
}
```

```text
350
0
3 types de dépense
```

Ici, l'exception annonce que le texte n'est pas un nombre. La réponse est toujours `0`, donc son contenu ne sert à rien. Le module 4 utilise aussi `_` pour ignorer une partie d'un objet.

**Attention :** n'ignorez pas une exception que vous n'attendiez pas. Vous cacheriez une vraie erreur.

## 7. Partager du code dans une interface (Java 9)

Depuis Java 8, une interface peut contenir des méthodes `default`. Depuis Java 9, elle peut aussi contenir des méthodes `private`, qui évitent de répéter le même code.

L'exemple comporte trois fichiers, car chacun a un seul rôle. Ils sont rangés dans deux packages :

```text
io/github/batobad/module02
├── Affichage.java          le programme
└── modele
    ├── Affichable.java     l'interface
    └── Departement.java    la classe
```

Séparer ainsi les rôles s'appelle la séparation des responsabilités, ou *separation of concerns*. On sait où chercher, et on peut changer une partie sans toucher aux autres.

**Fichier 1, l'interface : `modele/Affichable.java`**

```java
package io.github.batobad.module02.modele;

public interface Affichable {

    String nom();

    default String titre() {
        return encadrer(nom().toUpperCase());
    }

    default String resume() {
        return encadrer(nom());
    }

    private String encadrer(String texte) {
        return "[ " + texte + " ]";
    }
}
```

- `nom()` n'a pas de corps : chaque classe doit l'écrire.
- `titre()` et `resume()` sont des méthodes `default` : les classes les reçoivent toutes prêtes.
- `encadrer(...)` est `private` : seules les méthodes de l'interface peuvent l'appeler. Sans elle, il faudrait écrire les crochets deux fois.

**Fichier 2, la classe : `modele/Departement.java`**

```java
package io.github.batobad.module02.modele;

public class Departement implements Affichable {

    @Override
    public String nom() {
        return "Informatique";
    }
}
```

`implements Affichable` signifie que la classe respecte l'interface. Elle écrit seulement `nom()`. `Affichable` est dans le même package, donc il n'y a pas d'import.

**Fichier 3, le programme : `Affichage.java`**

```java
package io.github.batobad.module02;

import io.github.batobad.module02.modele.Departement;

public class Affichage {

    void main() {
        Departement departement = new Departement();
        IO.println(departement.titre());
        IO.println(departement.resume());
    }
}
```

Ce fichier contient seulement `main`. `Departement` est dans un autre package, `io.github.batobad.module02.modele` : il faut l'importer. `String` et `IO` n'ont pas besoin d'import, car ils sont dans `java.lang`.

Depuis le dossier `gestion-budget` :

```bash
java cours/module-02/src/io/github/batobad/module02/Affichage.java
```

```text
[ INFORMATIQUE ]
[ Informatique ]
```

Java trouve et compile lui-même les deux autres fichiers, comme dans le module 1.

## 8. Écrire la Javadoc en Markdown (Java 23)

La Javadoc est la documentation écrite dans le code. Jusqu'ici, sa mise en forme demandait des balises HTML :

```java
/**
 * Calcule le total des dépenses.
 * <ul>
 *   <li>Les montants sont dans la même devise.</li>
 *   <li>Une liste vide donne {@code 0}.</li>
 * </ul>
 */
```

Avec trois barres obliques, elle s'écrit en Markdown :

```java
/// Calcule le total des dépenses.
///
/// - Les montants sont dans la même devise.
/// - Une liste vide donne `0`.
///
/// @param montants les montants à additionner
/// @return le total, dans cette devise
```

Les étiquettes comme `@param` et `@return` ne changent pas.

## 9. À vous de jouer

Travaillez dans `budget-java8`, réglé sur Java 25 dans le module 1. Lancez `mvn verify` après chaque exercice, depuis le dossier `gestion-budget` : les tests doivent toujours réussir.

### Exercice 1 : un `switch` qui renvoie la dépense

Dans `LecteurDepenses`, la méthode `lireLigne` déclare une variable `depense`, puis la remplit dans un `switch`. Transformez-le en `return switch (...)` avec des flèches. La variable `depense` disparaît.

<details>
<summary>Indice</summary>

Le cas par défaut peut lancer l'exception directement : `default -> throw new IllegalArgumentException(...);`

</details>

Solution : `lireLigne` dans [LecteurDepenses](../../budget-moderne/src/main/java/io/github/batobad/budget/LecteurDepenses.java). Elle utilise une exception propre au projet, que vous créerez au module 3.

### Exercice 2 : un JSON lisible

Dans `Rapports`, réécrivez `enJson` avec un bloc de texte. Le résultat doit rester exactement le même, ce que vérifie le test `produitDuJson`.

<details>
<summary>Indice</summary>

`total` et `budget` sont des `BigDecimal`. Utilisez `%s`, car `%d` n'accepte que les nombres entiers.

</details>

Solution : `enJson` dans [Rapports](../../budget-moderne/src/main/java/io/github/batobad/budget/Rapports.java)

### Exercice 3 : `var` avec mesure

Dans `Application`, trouvez trois variables où `var` rend la ligne plus claire. Trouvez-en aussi une où vous gardez le type, et expliquez pourquoi.

<details>
<summary>Exemple de réponse</summary>

- `var budgets = new HashMap<String, BigDecimal>();`, car le type est écrit à droite. Il faut alors l'écrire en entier à droite, et non `new HashMap<>()`.
- `var rapports = new Rapports();`, pour la même raison.
- `for (var entree : montants.entrySet())`, car le type complet est long et n'apprend rien de plus.
- `List<Depense> depenses;` garde son type. Elle est déclarée sans valeur, donc `var` est interdit.

</details>

## 10. Vérifier ses acquis

1. Après `var total = 10;`, peut-on écrire `total = "dix";` ?
2. À quoi sert `yield` ?
3. Pourquoi éviter `default` dans un `switch` sur une énumération ?
4. Que signifie `_` dans `catch (NumberFormatException _)` ?

<details>
<summary>Réponses</summary>

1. Non. `total` est un `int`, et son type ne change pas.
2. À donner la valeur d'un cas écrit entre accolades.
3. Pour que le compilateur signale les valeurs oubliées.
4. Que l'on n'utilise pas l'exception, et que c'est voulu.

</details>

## Pour aller plus loin

- [JEP 286 : `var`](https://openjdk.org/jeps/286)
- [JEP 361 : expressions `switch`](https://openjdk.org/jeps/361)
- [JEP 378 : blocs de texte](https://openjdk.org/jeps/378)
- [JEP 358 : messages `NullPointerException` détaillés](https://openjdk.org/jeps/358)
- [JEP 456 : variables et patterns anonymes](https://openjdk.org/jeps/456)
- [JEP 467 : Javadoc en Markdown](https://openjdk.org/jeps/467)

**Module suivant :** [modéliser les données](../module-03/README.md)
