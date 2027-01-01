# Module 9 : listes et tables

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- garder autant de valeurs que nécessaire, sans fixer de taille ;
- retrouver une information par son nom, sans tout parcourir ;
- éliminer les doublons ;
- choisir entre une liste, une table et un ensemble.

**Avant de commencer :** faites le [module 8](../module-08/README.md).

## 1. Le problème de départ

Au module 5, on avait réservé 100 cases « pour être large ». C'est trop pour trois dépenses, et trop peu pour la 101e :

**Le fichier : `tableau/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        String[] libelles = new String[2];
        libelles[0] = "Ordinateurs";
        libelles[1] = "Salon";
        libelles[2] = "Brochures";
    }
}
```

```bash
java tableau/Application.java
```

```text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 2 out of bounds for length 2
	at Application.main(Application.java:7)
```

Un tableau ne grandit pas. Supprimer une case oblige à décaler toutes les suivantes. Et pour trouver le budget du département RH, il faut parcourir le tableau en entier.

Java fournit des classes prêtes à l'emploi pour tout cela. On les appelle les **collections**. Elles sont dans le package `java.util`.

## 2. Une suite qui grandit : la liste

**Le fichier : `liste/Application.java`**

```java
import java.util.ArrayList;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<String> libelles = new ArrayList<>();
        libelles.add("Ordinateurs");
        libelles.add("Salon");
        libelles.add("Brochures");

        System.out.println(libelles);
        System.out.println("Taille : " + libelles.size());
        System.out.println("Première : " + libelles.get(0));
        System.out.println("Contient Salon : " + libelles.contains("Salon"));

        libelles.remove("Salon");
        libelles.set(0, "Écrans");
        System.out.println(libelles);

        for (String libelle : libelles) {
            System.out.println("- " + libelle);
        }
    }
}
```

```bash
java liste/Application.java
```

```text
[Ordinateurs, Salon, Brochures]
Taille : 3
Première : Ordinateurs
Contient Salon : true
[Écrans, Brochures]
- Écrans
- Brochures
```

`add` ajoute à la fin, et la liste grandit toute seule. `remove` retire un élément, et les suivants se décalent. Les indices commencent toujours à 0.

| Tableau | Liste |
| --- | --- |
| `tableau.length` | `liste.size()` |
| `tableau[0]` | `liste.get(0)` |
| `tableau[0] = x` | `liste.set(0, x)` |
| Taille fixe | `liste.add(x)`, `liste.remove(x)` |
| `System.out.println` affiche `[I@...` | Affiche le contenu |

### Que veut dire `<String>` ?

Entre `<` et `>`, on indique **ce que contient** la liste. Le compilateur vérifie alors chaque ajout :

**Le fichier : `pannes/MauvaisAjout.java`**

```java
import java.util.ArrayList;
import java.util.List;

public class MauvaisAjout {

    public static void main(String[] args) {
        List<String> libelles = new ArrayList<>();
        libelles.add(4800);
    }
}
```

```bash
java pannes/MauvaisAjout.java
```

```text
pannes/MauvaisAjout.java:8: error: no suitable method found for add(int)
        libelles.add(4800);
                ^
    method List.add(String) is not applicable
      (argument mismatch; int cannot be converted to String)
    method List.add(int,String) is not applicable
      (actual and formal argument lists differ in length)
1 error
error: compilation failed
```

À droite, `new ArrayList<>()` évite de répéter le type : Java le reprend de la partie gauche.

### Pourquoi `List` à gauche et `ArrayList` à droite ?

`List` dit ce que l'on peut faire : ajouter, lire, retirer. `ArrayList` est une façon de le réaliser, avec un tableau interne remplacé par un plus grand quand il est plein. En écrivant `List` à gauche, on pourra changer la partie droite sans toucher au reste. Le module 11 explique cette idée en détail.

### Des nombres dans une liste : `Integer`

Une collection ne contient que des **objets**. Or `int` n'en est pas un. Java propose donc une version objet de chaque type primitif : `Integer` pour `int`, `Double` pour `double`, `Boolean` pour `boolean`.

**Le fichier : `nombres/Application.java`**

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Integer> montants = new ArrayList<>();
        montants.add(4800);
        montants.add(6200);
        montants.add(780);

        int total = 0;
        for (int montant : montants) {
            total += montant;
        }
        System.out.println("Total : " + total);
        System.out.println("Maximum : " + Collections.max(montants));

        Collections.sort(montants);
        System.out.println("Triés : " + montants);

        Integer a = 6200;
        Integer b = 6200;
        System.out.println("== : " + (a == b));
        System.out.println("equals : " + a.equals(b));
    }
}
```

```bash
java nombres/Application.java
```

```text
Total : 11780
Maximum : 6200
Triés : [780, 4800, 6200]
== : false
equals : true
```

Java passe de `int` à `Integer` sans que l'on écrive rien. Mais `Integer` reste un objet, avec ses deux pièges :

- on compare avec `equals`, et non avec `==` ;
- il peut valoir `null`. Le ranger dans un `int` arrête alors le programme avec une `NullPointerException`.

**Utilisez `int` partout, et `Integer` seulement dans les collections.**

La classe `Collections`, avec un `s`, réunit des outils pour les listes : `max`, `min`, `sort`, `reverse`, `shuffle`.

## 3. Une liste qui ne change pas : `List.of`

**Le fichier : `fixe/Application.java`**

```java
import java.util.ArrayList;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<String> fixe = List.of("Informatique", "Commercial", "RH");
        List<String> copie = new ArrayList<>(fixe);
        copie.add("Production");
        System.out.println(fixe);
        System.out.println(copie);

        fixe.add("Production");
    }
}
```

```bash
java fixe/Application.java
```

```text
[Informatique, Commercial, RH]
[Informatique, Commercial, RH, Production]
Exception in thread "main" java.lang.UnsupportedOperationException
	at java.base/java.util.ImmutableCollections.uoe(ImmutableCollections.java:159)
	at java.base/java.util.ImmutableCollections$AbstractImmutableCollection.add(ImmutableCollections.java:164)
	at Application.main(Application.java:13)
```

`List.of` crée une liste en une ligne, et personne ne peut la modifier : `add` arrête le programme. C'est utile pour des données de départ. Pour obtenir une liste modifiable, on en fait une **copie** avec `new ArrayList<>(fixe)`.

Rappelez-vous que `List<String> autre = copie;` ne copie rien : ce serait deux noms pour la même liste.

`List.of` existe depuis Java 9.

## 4. Retrouver par un nom : la table

**La difficulté.** On cherche le plafond de RH. Avec une liste, il faut regarder chaque élément jusqu'au bon. Et il faut écrire cette boucle à chaque recherche.

Une **table** associe une **clé** à une **valeur**, comme un dictionnaire associe un mot à sa définition :

**Le fichier : `table/Application.java`**

```java
import java.util.HashMap;
import java.util.Map;

public class Application {

    public static void main(String[] args) {
        Map<String, Integer> plafonds = new HashMap<>();
        plafonds.put("Informatique", 12000);
        plafonds.put("Commercial", 6000);
        plafonds.put("RH", 2000);

        System.out.println("RH : " + plafonds.get("RH"));
        System.out.println("Production : " + plafonds.get("Production"));
        System.out.println("Production : " + plafonds.getOrDefault("Production", 0));

        plafonds.put("RH", 2500);
        System.out.println("RH, corrigé : " + plafonds.get("RH"));

        for (Map.Entry<String, Integer> ligne : plafonds.entrySet()) {
            System.out.println(ligne.getKey() + " a droit à " + ligne.getValue());
        }
    }
}
```

```bash
java table/Application.java
```

```text
RH : 2000
Production : null
Production : 0
RH, corrigé : 2500
Commercial a droit à 6000
RH a droit à 2500
Informatique a droit à 12000
```

- `Map<String, Integer>` se lit : « à chaque texte, on associe un nombre ».
- `put` range une valeur. **Chaque clé est unique** : un second `put` sur `"RH"` remplace l'ancienne valeur.
- `get` rend `null` si la clé n'existe pas. `getOrDefault` rend la valeur que vous choisissez.
- `entrySet()` donne toutes les lignes de la table. Chaque ligne a une clé et une valeur.

`HashMap` retrouve une clé presque aussi vite parmi un million que parmi dix.

### L'ordre d'une table

`HashMap` **ne garantit aucun ordre**. Regardez l'affichage : ce n'est pas l'ordre des ajouts. Ne comptez jamais dessus.

Si l'ordre compte, remplacez seulement la partie droite :

| Écriture | Ordre |
| --- | --- |
| `new HashMap<>()` | Aucun ordre garanti. Le choix par défaut |
| `new TreeMap<>()` | Clés triées, par exemple par ordre alphabétique |
| `new LinkedHashMap<>()` | Ordre des ajouts |

### La recette à connaître : un total par clé

**Le fichier : `totaux/Depense.java`**

```java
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
}
```

**Le fichier : `totaux/Application.java`**

```java
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Application {

    static Map<String, Integer> totalParDepartement(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            int dejaVu = totaux.getOrDefault(departement, 0);
            totaux.put(departement, dejaVu + depense.getMontant());
        }
        return totaux;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );
        System.out.println(totalParDepartement(depenses));
    }
}
```

```bash
java totaux/Application.java
```

```text
{Commercial=6980, Informatique=6300, RH=120}
```

Pour chaque dépense, on lit le total déjà connu, ou 0 la première fois, puis on range le nouveau total. Un nouveau département apparaît tout seul : on n'a écrit aucun nom de département dans la méthode.

Cette recette sert partout : compter les mots d'un texte, les ventes par ville, les visites par jour.

## 5. Sans doublon : l'ensemble

**Le fichier : `ensemble/Application.java`**

```java
import java.util.HashSet;
import java.util.Set;

public class Application {

    public static void main(String[] args) {
        Set<String> departements = new HashSet<>();
        System.out.println(departements.add("Commercial"));
        System.out.println(departements.add("RH"));
        System.out.println(departements.add("Commercial"));
        System.out.println("Taille : " + departements.size());
        System.out.println("Contient RH : " + departements.contains("RH"));
    }
}
```

```bash
java ensemble/Application.java
```

```text
true
true
false
Taille : 2
Contient RH : true
```

Un **ensemble** garde chaque valeur une seule fois. `add` rend `false` si elle y était déjà. Comme `HashMap`, `HashSet` ne garantit pas d'ordre, et `TreeSet` trie. Il n'a pas de `get(0)`, puisqu'il n'a pas d'ordre.

### Que choisir ?

| Votre besoin | Collection |
| --- | --- |
| Garder une suite, avec un ordre et peut-être des doublons | `ArrayList` |
| Retrouver une valeur par sa clé | `HashMap` |
| La même chose, avec des clés triées | `TreeMap` |
| Savoir si une valeur est présente, sans doublon | `HashSet` |
| Une taille fixe et des calculs sur des nombres | Un tableau |

En cas de doute, commencez par une `ArrayList`.

## 6. Remplir une table fixe : le bloc `static`

Une constante qui contient une table a besoin de plusieurs lignes pour se remplir. On les place dans un **bloc `static`**, que Java exécute une seule fois, à la première utilisation de la classe :

**Le fichier : `bloc-static/Plafonds.java`**

```java
import java.util.HashMap;
import java.util.Map;

public class Plafonds {
    private static final Map<String, Integer> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", 12000);
        PLAFONDS.put("Commercial", 6000);
        PLAFONDS.put("RH", 2000);
    }

    public static int de(String departement) {
        return PLAFONDS.getOrDefault(departement, 0);
    }

    public static void main(String[] args) {
        System.out.println("RH : " + Plafonds.de("RH"));
    }
}
```

```bash
java bloc-static/Plafonds.java
```

```text
RH : 2000
```

**Attention :** `final` empêche de remplacer la table, mais pas d'y ajouter des lignes. C'est `private` qui la protège ici.

## 7. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `IndexOutOfBoundsException` | `get` avec un indice trop grand | Vérifier `size()` |
| `UnsupportedOperationException` | On modifie une liste créée par `List.of` | En faire une copie |
| `ConcurrentModificationException` | On modifie la liste pendant qu'on la parcourt | Ranger ce que l'on garde dans une nouvelle liste |
| `NullPointerException` sur `int x = table.get(...)` | Clé absente | `getOrDefault` |
| `unexpected type`, avec `List<int>` | Type primitif entre `< >` | `List<Integer>` |
| `cannot find symbol: class List` | `import` oublié | `import java.util.List;` |

Quand IntelliJ propose plusieurs `List`, choisissez **`java.util.List`**, et non `java.awt.List`.

## 8. À vous de jouer

### Exercice 1 : garder les grosses dépenses

Écrivez une méthode `importantes` qui reçoit une liste de dépenses et rend une **nouvelle** liste, avec seulement celles d'au moins 1500. La liste de départ ne doit pas changer.

<details>
<summary>Solution</summary>

```java
import java.util.ArrayList;
import java.util.List;

public class Application {

    static List<Depense> importantes(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() >= 1500) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );
        for (Depense depense : importantes(depenses)) {
            System.out.println(depense.getLibelle() + " : " + depense.getMontant());
        }
    }
}
```

```text
Ordinateurs : 4800
Salon : 6200
Écrans : 1500
```

</details>

### Exercice 2 : les dépassements

Dans votre projet `mini-budget`, reprenez les cinq dépenses et la table des plafonds de la partie 4. Affichez chaque département, son total, et le dépassement s'il y en a un.

<details>
<summary>Indice</summary>

Calculez d'abord la table des totaux. Parcourez-la ensuite avec `entrySet()`, et cherchez le plafond de chaque clé.

</details>

<details>
<summary>Solution</summary>

```java
package minibudget;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import minibudget.modele.Depense;

public class Rapport {

    public static Map<String, Integer> totalParDepartement(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            int dejaVu = totaux.getOrDefault(departement, 0);
            totaux.put(departement, dejaVu + depense.getMontant());
        }
        return totaux;
    }

    public static void afficher(List<Depense> depenses, Map<String, Integer> plafonds) {
        for (Map.Entry<String, Integer> ligne : totalParDepartement(depenses).entrySet()) {
            String departement = ligne.getKey();
            int total = ligne.getValue();
            int plafond = plafonds.getOrDefault(departement, 0);

            String message = departement + " : " + total;
            if (total > plafond) {
                message += ", dépassement de " + (total - plafond);
            }
            System.out.println(message);
        }
    }
}
```

```java
package minibudget;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import minibudget.modele.Depense;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );

        Map<String, Integer> plafonds = new HashMap<>();
        plafonds.put("Informatique", 12000);
        plafonds.put("Commercial", 6000);
        plafonds.put("RH", 2000);

        Rapport.afficher(depenses, plafonds);
    }
}
```

```text
Commercial : 6980, dépassement de 980
Informatique : 6300
RH : 120
```

Le calcul est dans `Rapport`, et les données dans `Application`. Le module 14 pourra ainsi vérifier le calcul tout seul.

</details>

## 9. Vérifier ses acquis

1. Que gagne-t-on à utiliser une liste plutôt qu'un tableau ?
2. Que se passe-t-il si l'on fait deux fois `put` avec la même clé ?
3. Que rend `get` quand la clé n'existe pas ?
4. Quelle table garde ses clés triées ?
5. Pourquoi écrit-on `List<Integer>` et non `List<int>` ?

<details>
<summary>Réponses</summary>

1. Elle grandit et rétrécit selon les besoins.
2. La seconde valeur remplace la première.
3. `null`.
4. `TreeMap`.
5. Une collection ne contient que des objets, et `int` n'en est pas un.

</details>

## À retenir

- `ArrayList` pour une suite, `HashMap` pour retrouver par une clé, `HashSet` pour éviter les doublons.
- Le type entre `< >` permet au compilateur de vérifier chaque ajout.
- `HashMap` et `HashSet` ne garantissent aucun ordre.

**Module suivant :** [l'héritage](../module-10/README.md). Toutes les dépenses ne se calculent pas de la même façon.
