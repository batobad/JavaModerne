# Module 0 : les lambdas et les bases des streams

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- expliquer ce qu'est une lambda et pourquoi elle existe ;
- lire et écrire une lambda ;
- filtrer, transformer, trier et regrouper des données avec un stream ;
- traduire une boucle en stream ;
- dire ce que les streams changent vraiment, et quand garder une boucle.

**Avant de commencer :** il faut connaître les classes, les méthodes, les listes et la boucle `for`. Si ce n'est pas le cas, suivez d'abord [Les bases de Java](../../../cours-bases-java/README.md). Si vous utilisez déjà `filter`, `map` et `collect` sans hésiter, passez au [module 1](../module-01/README.md).

Les lambdas et les streams existent depuis Java 8. Les programmes de ce module créent leurs listes avec `List.of`, arrivé avec Java 9 : **il faut donc Java 9 au minimum**. Pour lancer les exemples avec les commandes ci-dessous, utilisez le JDK 25, comme dans le reste du cours.

**Vous êtes sous Windows ?** Lisez d'abord la partie [Sous Windows](../../README.md#sous-windows) : elle évite les problèmes d'accents.

Le module commence par les lambdas, depuis zéro. Ensuite, à partir de la partie 4, chaque programme fait le même travail deux fois :

- la méthode `avant` utilise une boucle, comme avant Java 8 ;
- la méthode `apres` utilise un stream.

Les deux affichent le même résultat. Comparez-les ligne par ligne. Tout le code est dans [le dossier src](src/io/github/batobad/module00) :

```text
io/github/batobad/module00
├── Filtrer.java, Transformer.java, etc.   les programmes
├── donnees
│   └── Donnees.java                       la liste des dépenses
├── lambdas
│   └── Etapes.java, Outils.java, etc.     les exemples de la partie 2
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
import java.util.List;

public class Donnees {

    public static List<Depense> depenses() {
        return List.of(
                new Depense("Ordinateurs", "Informatique", 4800),
                new Depense("Salon", "Commercial", 6200),
                new Depense("Écrans", "Informatique", 1500),
                new Depense("Brochures", "Commercial", 780),
                new Depense("Forum emploi", "RH", 120));
    }
}
```

### Pourquoi `List.of` et pas `Arrays.asList` ?

`List.of` crée une liste que personne ne peut modifier. Dans du code plus ancien, vous verrez souvent `Arrays.asList` à la place, car `List.of` n'existe que depuis Java 9 :

```java
// Ancien code
List<String> avant = Arrays.asList("Informatique", "Commercial", "RH");

// Depuis Java 9
List<String> apres = List.of("Informatique", "Commercial", "RH");
```

Les deux créent une liste, mais elles ne se comportent pas pareil :

| | `Arrays.asList` | `List.of` |
| --- | --- | --- |
| Ajouter ou enlever un élément | Interdit | Interdit |
| Remplacer ou trier les éléments | **Permis** | Interdit |
| Contenir `null` | **Permis** | Interdit |
| Import | `java.util.Arrays` et `java.util.List` | `java.util.List` |

« Interdit » veut dire que le code compile, mais lance une exception quand on l'exécute. Avec `List.of`, vous êtes donc sûr que personne ne modifiera la liste.

Pour une liste que l'on veut modifier, partez d'une copie : `new ArrayList<>(List.of(...))`. Le [module 5](../module-05/README.md) présente `List.of`, `Set.of` et `Map.of` en détail.

## 2. D'abord, la lambda

Les streams utilisent des lambdas partout. Si vous n'en avez jamais vu, prenez le temps de lire cette partie : le reste du module sera beaucoup plus simple.

**En une phrase :** une lambda est une petite méthode sans nom, que l'on peut donner à une autre méthode, comme on lui donne un nombre ou un texte.

### Pourquoi les lambdas existent-elles ?

**La raison en une phrase :** pouvoir donner une **action** à une méthode, aussi facilement qu'on lui donne un nombre ou un texte.

Ce besoin est partout dans un programme :

- « Trie cette liste, **et voici comment comparer** deux éléments. »
- « Quand on clique sur ce bouton, **voici ce qu'il faut faire**. »
- « Garde certaines dépenses, **et voici lesquelles**. »

**Avant Java 8**, sorti en 2014, une méthode ne pouvait recevoir que des valeurs simples ou des objets. Pour donner une action, il fallait donc fabriquer un objet autour d'elle, en général avec une **classe anonyme** : une classe sans nom, écrite à l'endroit où l'on s'en sert.

**Le programme : `lambdas/AvantApres.java`**

```java
package io.github.batobad.module00.lambdas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AvantApres {

    public static void main(String[] args) {
        List<String> departements = List.of("Informatique", "RH", "Commercial");

        // Avant Java 8 : trier du nom le plus court au plus long.
        List<String> avant = new ArrayList<>(departements);
        Collections.sort(avant, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println("Avant : " + avant);

        // Depuis Java 8 : le même tri.
        List<String> apres = new ArrayList<>(departements);
        apres.sort((a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println("Après : " + apres);
    }
}
```

Toutes les commandes se lancent depuis le dossier `gestion-budget` :

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/AvantApres.java
```

```text
Avant : [RH, Commercial, Informatique]
Après : [RH, Commercial, Informatique]
```

`new ArrayList<>(departements)` crée une copie que l'on peut trier, car une liste créée avec `List.of` ne se modifie pas.

Dans la première version, une seule ligne est utile : celle qui compare les longueurs. Tout le reste est de l'emballage.

**Les difficultés des développeurs, et ce qui a changé :**

| Avant les lambdas | Avec les lambdas |
| --- | --- |
| Cinq ou six lignes pour une seule ligne utile | On écrit seulement la ligne utile |
| L'idée se perd au milieu de `new`, `@Override` et des accolades | On lit directement ce que fait le code |
| C'était si long que l'on préférait souvent recopier une boucle et changer une ligne | On écrit la boucle une fois, et on lui donne l'action |
| Une erreur corrigée dans une boucle restait dans ses copies | On corrige à un seul endroit |
| Une API comme les streams aurait été trop lourde à utiliser | `filter`, `map` et les autres deviennent naturels |

Le dernier point est important : **les lambdas et les streams sont arrivés ensemble**, dans Java 8, parce que les streams ont besoin des lambdas pour être agréables à écrire.

**Ce que les lambdas ne changent pas :** elles ne rendent pas possible ce qui était impossible, et ne rendent pas un programme plus rapide par elles-mêmes. Elles rendent le code plus court, plus clair et plus facile à réutiliser.

Voyons maintenant ce problème pas à pas, sur nos dépenses.

### Le problème : deux méthodes presque identiques

On veut les dépenses de plus de 1 000, puis celles du département Informatique.

**Le programme : `lambdas/Probleme.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Probleme {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Grosses : " + grosses(depenses));
        System.out.println("Informatique : " + informatique(depenses));
    }

    static List<Depense> grosses(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    static List<Depense> informatique(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getDepartement().equals("Informatique")) {
                resultat.add(depense);
            }
        }
        return resultat;
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Probleme.java
```

```text
Grosses : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
Informatique : [Ordinateurs (4800), Écrans (1500)]
```

Comparez les deux méthodes. **Une seule ligne change : la condition du `if`.** Pour une troisième recherche, il faudrait encore tout recopier.

On sait déjà donner un nombre ou un texte à une méthode. Ici, on voudrait lui donner **la condition elle-même**.

### La solution, en trois étapes

On commence par décrire ce qu'est une condition : elle reçoit une dépense, et répond par vrai ou faux.

**Fichier 1, la condition : `lambdas/Condition.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;

public interface Condition {

    boolean accepte(Depense depense);
}
```

On écrit ensuite la boucle **une seule fois**. La condition arrive en paramètre :

**Fichier 2, la boucle : `lambdas/Selection.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Selection {

    public static List<Depense> garder(List<Depense> depenses, Condition condition) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (condition.accepte(depense)) {
                resultat.add(depense);
            }
        }
        return resultat;
    }
}
```

Il reste à fournir une condition. Voici d'abord la façon la plus longue, une classe complète :

**Fichier 3, une condition : `lambdas/GrosseDepense.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;

public class GrosseDepense implements Condition {

    @Override
    public boolean accepte(Depense depense) {
        return depense.getMontant() > 1000;
    }
}
```

Le programme donne la même condition de trois façons :

**Fichier 4, le programme : `lambdas/Etapes.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Etapes {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();

        // Étape 1 : une classe dans son propre fichier.
        System.out.println("Classe : " + Selection.garder(depenses, new GrosseDepense()));

        // Étape 2 : une classe anonyme, écrite sur place et sans nom.
        System.out.println("Anonyme : " + Selection.garder(depenses, new Condition() {
            @Override
            public boolean accepte(Depense depense) {
                return depense.getMontant() > 1000;
            }
        }));

        // Étape 3 : une lambda.
        System.out.println("Lambda : " + Selection.garder(depenses, depense -> depense.getMontant() > 1000));

        // Une autre condition ? Une autre lambda, et rien d'autre à écrire.
        System.out.println("RH : " + Selection.garder(depenses, depense -> depense.getDepartement().equals("RH")));
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Etapes.java
```

```text
Classe : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
Anonyme : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
Lambda : [Ordinateurs (4800), Salon (6200), Écrans (1500)]
RH : [Forum emploi (120)]
```

Les trois premières lignes sont identiques. Seule la quantité de code change :

| Étape | Ce qu'il faut écrire |
| --- | --- |
| Classe | Un fichier entier |
| Classe anonyme | Six lignes, dont une seule utile |
| Lambda | La ligne utile |

### Comment passe-t-on de la méthode à la lambda ?

Partez de la méthode, et enlevez ce que Java peut deviner :

| On enlève | Il reste |
| --- | --- |
| Rien | `public boolean accepte(Depense depense) { return depense.getMontant() > 1000; }` |
| Le nom et le type de retour, et on ajoute `->` | `(Depense depense) -> { return depense.getMontant() > 1000; }` |
| Le type du paramètre | `(depense) -> { return depense.getMontant() > 1000; }` |
| Les accolades et `return` | `(depense) -> depense.getMontant() > 1000` |
| Les parenthèses | `depense -> depense.getMontant() > 1000` |

**Comment Java devine-t-il ?** La méthode `garder` attend une `Condition`. Cette interface n'a qu'une méthode, `accepte`. Java sait donc que la lambda remplace `accepte`, qu'elle reçoit une `Depense` et qu'elle renvoie un `boolean`.

Une interface avec **une seule méthode à écrire** s'appelle une **interface fonctionnelle**. Une lambda ne peut remplacer que ce type d'interface.

### Lire une lambda à voix haute

`depense -> depense.getMontant() > 1000` a trois parties :

- **à gauche**, `depense` : ce que l'action reçoit. Vous choisissez ce nom ;
- **au milieu**, `->` : « donne » ;
- **à droite**, `depense.getMontant() > 1000` : ce qu'elle renvoie.

On lit : « pour une dépense, dis-moi si son montant dépasse 1 000 ».

### Les formes possibles

| Situation | Exemple |
| --- | --- |
| Aucun paramètre | `() -> 0` |
| Un paramètre | `depense -> depense.getLibelle()` |
| Deux paramètres | `(a, b) -> a + b` |
| Plusieurs instructions | `depense -> { String nom = depense.getLibelle(); return nom.toUpperCase(); }` |

Avec des accolades, il faut écrire `return` et les points-virgules, comme dans une méthode ordinaire.

### Quand la lambda s'exécute-t-elle ?

C'est la surprise la plus courante. **Écrire une lambda ne l'exécute pas.** On prépare une action, et quelqu'un d'autre la lancera plus tard.

**Le programme : `lambdas/Moment.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;

public class Moment {

    public static void main(String[] args) {
        System.out.println("1. J'écris la lambda");
        Condition grosse = depense -> {
            System.out.println("3. La lambda s'exécute");
            return depense.getMontant() > 1000;
        };

        System.out.println("2. La lambda est rangée dans une variable");
        boolean reponse = grosse.accepte(new Depense("Salon", "Commercial", 6200));

        System.out.println("4. Réponse : " + reponse);
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Moment.java
```

```text
1. J'écris la lambda
2. La lambda est rangée dans une variable
3. La lambda s'exécute
4. Réponse : true
```

Pensez à une recette de cuisine : l'écrire sur une feuille ne prépare pas le plat. La lambda s'exécute quand on appelle `accepte`. Dans l'exemple d'avant, c'est la boucle de `garder` qui l'appelait, une fois par dépense.

### Les interfaces déjà prêtes

Notre interface `Condition` nous a servi à comprendre. En pratique, Java en fournit déjà, dans le package `java.util.function` :

| Interface | Elle reçoit | Elle renvoie | Méthode à appeler |
| --- | --- | --- | --- |
| `Predicate<T>` | Un élément | Vrai ou faux | `test` |
| `Function<T, R>` | Un élément | Autre chose | `apply` |
| `Consumer<T>` | Un élément | Rien | `accept` |
| `Supplier<T>` | Rien | Un élément | `get` |
| `BinaryOperator<T>` | Deux éléments du même type | Un élément de ce type | `apply` |

Les lettres `T` et `R` représentent des types. `Function<Depense, String>` veut dire « reçoit une `Depense`, renvoie un `String` ».

**Le programme : `lambdas/Outils.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Outils {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200);

        Predicate<Depense> grosse = depense -> depense.getMontant() > 1000;
        Function<Depense, String> libelle = depense -> depense.getLibelle();
        Consumer<Depense> afficher = depense -> System.out.println("Consumer : " + depense);
        Supplier<Depense> vide = () -> new Depense("À compléter", "RH", 0);
        BinaryOperator<Integer> additionner = (a, b) -> a + b;

        System.out.println("Predicate : " + grosse.test(salon));
        System.out.println("Function : " + libelle.apply(salon));
        afficher.accept(salon);
        System.out.println("Supplier : " + vide.get());
        System.out.println("BinaryOperator : " + additionner.apply(4800, 1500));
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Outils.java
```

```text
Predicate : true
Function : Salon
Consumer : Salon (6200)
Supplier : À compléter (0)
BinaryOperator : 6300
```

Ne les apprenez pas par cœur. Retenez les deux premières : `filter` attend un `Predicate`, et `map` attend une `Function`.

### Exemple concret 1 : nettoyer et trier une liste

Les listes ont des méthodes qui acceptent des lambdas, sans stream :

**Le programme : `lambdas/Listes.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Listes {

    public static void main(String[] args) {
        List<Depense> depenses = new ArrayList<>(Donnees.depenses());

        // Enlever les dépenses de moins de 1 000.
        depenses.removeIf(depense -> depense.getMontant() < 1000);

        // Trier de la plus petite à la plus grande.
        depenses.sort((a, b) -> Integer.compare(a.getMontant(), b.getMontant()));

        // Afficher chaque dépense.
        depenses.forEach(depense -> System.out.println("- " + depense));
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Listes.java
```

```text
- Écrans (1500)
- Ordinateurs (4800)
- Salon (6200)
```

- `removeIf` reçoit une condition, et enlève les éléments qui y répondent.
- `sort` reçoit une comparaison entre deux éléments, `a` et `b`.
- `forEach` reçoit une action, et l'applique à chaque élément.

`new ArrayList<>(...)` crée une copie, car la liste de `Donnees` a une taille fixe. `removeIf` et `sort` modifient vraiment la liste. Un stream, lui, ne le fait jamais.

### Exemple concret 2 : les frais d'un transfert d'argent

Imaginez une application de paiement mobile. Quand on envoie 25 000, les frais dépendent de la formule choisie. Les formules de cet exemple sont inventées.

**Le programme : `lambdas/Transfert.java`**

```java
package io.github.batobad.module00.lambdas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class Transfert {

    public static void main(String[] args) {
        int montant = 25000;

        // Chaque formule a son propre calcul des frais.
        Map<String, Function<Integer, Integer>> formules = new LinkedHashMap<>();
        formules.put("Gratuit", somme -> 0);
        formules.put("Un pour cent", somme -> somme / 100);
        formules.put("Forfait", somme -> 200);
        formules.put("Avec plafond", somme -> Math.min(somme / 50, 400));

        formules.forEach((nom, calcul) ->
                System.out.println(nom + " : " + calcul.apply(montant) + " de frais"));
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/Transfert.java
```

```text
Gratuit : 0 de frais
Un pour cent : 250 de frais
Forfait : 200 de frais
Avec plafond : 400 de frais
```

Ici, les lambdas sont **rangées dans une table**, comme des valeurs ordinaires. Chaque nom est associé à un calcul. Pour ajouter une formule, il suffit d'une ligne. Sans lambda, il faudrait une suite de `if`, ou une classe par formule.

### Encore plus court : la référence de méthode

Quand la lambda appelle une seule méthode, on peut l'écrire avec `::`.

| Lambda | Référence de méthode |
| --- | --- |
| `depense -> depense.getMontant()` | `Depense::getMontant` |
| `depense -> depense.getLibelle()` | `Depense::getLibelle` |
| `depense -> System.out.println(depense)` | `System.out::println` |

Les deux écritures font la même chose. Remarquez qu'il n'y a pas de parenthèses après le nom : on **désigne** la méthode, on ne l'appelle pas.

**Le programme : `lambdas/References.java`**

```java
package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class References {

    public static void main(String[] args) {
        List<Depense> depenses = new ArrayList<>(Donnees.depenses());

        Function<Depense, String> avecLambda = depense -> depense.getLibelle();
        Function<Depense, String> avecReference = Depense::getLibelle;
        System.out.println(avecLambda.apply(depenses.get(0)));
        System.out.println(avecReference.apply(depenses.get(0)));

        depenses.sort(Comparator.comparing(Depense::getMontant));
        depenses.forEach(System.out::println);
    }
}
```

```bash
java cours/module-00/src/io/github/batobad/module00/lambdas/References.java
```

```text
Ordinateurs
Ordinateurs
Forum emploi (120)
Brochures (780)
Écrans (1500)
Ordinateurs (4800)
Salon (6200)
```

`Comparator.comparing(Depense::getMontant)` se lit : « compare les dépenses par leur montant ».

### Les erreurs fréquentes

**Modifier une variable extérieure.** Une lambda peut lire une variable de la méthode, mais pas la modifier :

```java
int total = 0;
depenses.forEach(depense -> total = total + depense.getMontant());
```

```text
error: local variables referenced from a lambda expression must be final or effectively final
```

« Effectively final » veut dire : une variable qui ne change jamais après sa première valeur. Pour un total, utilisez une boucle, ou `sum`, présenté dans la partie 6.

**Réutiliser un nom.** Si la méthode contient déjà une variable `depense`, choisissez un autre nom dans la lambda. Sinon, Java répond `variable depense is already defined`.

**Oublier `return` avec des accolades.** `depense -> { depense.getMontant() > 1000; }` ne compile pas. Enlevez les accolades, ou ajoutez `return`.

### Quand ne pas utiliser une lambda ?

Si l'action dépasse trois ou quatre lignes, écrivez une vraie méthode, avec un nom clair. Vous pourrez toujours la donner avec `::`. Une lambda doit se lire d'un coup d'œil.

### Essayez tout de suite

Écrivez ces quatre lambdas sur papier, puis comparez :

1. Une dépense appartient-elle au département Commercial ?
2. Le libellé d'une dépense, en majuscules.
3. Afficher seulement le montant d'une dépense.
4. Le plus grand de deux nombres.

<details>
<summary>Réponses</summary>

```java
Predicate<Depense> commercial = depense -> depense.getDepartement().equals("Commercial");
Function<Depense, String> majuscules = depense -> depense.getLibelle().toUpperCase();
Consumer<Depense> montant = depense -> System.out.println(depense.getMontant());
BinaryOperator<Integer> maximum = (a, b) -> Math.max(a, b);
```

La dernière peut aussi s'écrire `Math::max`.

</details>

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

1. Que signifie `depense -> depense.getMontant()` ? S'exécute-t-elle dès qu'on l'écrit ?
2. Quelle est la différence entre `filter` et `map` ?
3. Que se passe-t-il si l'on n'appelle jamais `collect`, `sum` ou une autre opération finale ?
4. La liste de départ change-t-elle après `sorted` ?
5. Un stream est-il toujours plus rapide qu'une boucle ?
6. Quelles interfaces une lambda peut-elle remplacer ?
7. Comment donnait-on une action à une méthode avant Java 8 ?

<details>
<summary>Réponses</summary>

1. L'action reçoit une dépense et renvoie son montant. Elle s'exécute seulement quand une autre méthode l'appelle.
2. `filter` garde certains éléments. `map` transforme chaque élément.
3. Rien ne s'exécute.
4. Non. Un stream ne modifie jamais la liste de départ.
5. Non. Son intérêt est surtout d'écrire un code plus clair.
6. Celles qui ont une seule méthode à écrire : les interfaces fonctionnelles.
7. Avec un objet, souvent créé par une classe anonyme. Il fallait plusieurs lignes pour une seule ligne utile.

</details>

**Module suivant :** [prise en main de Java 25](../module-01/README.md)
