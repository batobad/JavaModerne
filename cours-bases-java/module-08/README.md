# Module 8 : protéger et ranger son code

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- empêcher le reste du programme d'abîmer vos objets ;
- partager une valeur entre tous les objets d'une classe ;
- remplacer un texte libre par une liste fermée de choix ;
- ranger vos classes dans des packages ;
- expliquer chaque mot de `public static void main(String[] args)`.

**Avant de commencer :** faites le [module 7](../module-07/README.md) et gardez votre projet `mini-budget`.

## 1. Le problème de départ

Avec la classe `Depense` du module 7, rien n'interdit ceci :

```java
Depense salon = new Depense("Salon", "Commercial", 6200);
salon.montant = -500;
```

Le programme l'accepte, et le total devient faux. Dans une application de cent fichiers, comment retrouver la ligne fautive ? Elle peut être **n'importe où**.

## 2. Fermer la porte : `private`

`private` réserve un champ à sa propre classe. `public` l'ouvre à tout le monde :

**Le fichier : `protege/Depense.java`**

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

**Le fichier : `protege/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200);
        System.out.println(salon.getLibelle() + " : " + salon.getMontant());
    }
}
```

```bash
java protege/Application.java
```

```text
Salon : 6200
```

On lit un champ par une méthode, appelée **accesseur**, ou *getter* en anglais. Son nom commence par `get`, suivi du nom du champ. Pour un `boolean`, on écrit plutôt `is` : `isPaye()`.

Et si l'on essaie de modifier le montant ?

**Le fichier : `pannes/Triche.java`**

```java
public class Triche {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200);
        salon.montant = -500;
    }
}
```

```bash
java pannes/Triche.java
```

```text
pannes/Triche.java:5: error: montant has private access in Depense
        salon.montant = -500;
             ^
1 error
error: compilation failed
```

La porte est fermée. Cacher les champs et ne montrer que des méthodes s'appelle **l'encapsulation**.

### Deux protections différentes

- **`private`** : personne d'autre que la classe ne peut toucher au champ.
- **`final`** : le champ reçoit sa valeur dans le constructeur, et n'en change plus jamais, même à l'intérieur de la classe.

Avec les deux, une dépense ne peut plus changer après sa création. On peut la confier à n'importe quelle méthode sans crainte.

Si un champ doit vraiment changer, enlevez `final` et écrivez une méthode qui **contrôle** le changement. Beaucoup de code existant contient des méthodes `setMontant`, appelées *setters*, créées d'office pour chaque champ. Un *setter* sans contrôle rouvre la porte que `private` venait de fermer.

**Il reste une porte ouverte :** `new Depense("Salon", "Commercial", -500)` marche encore. Le module 12 donne le moyen de refuser cette création.

> [!TIP]
> IntelliJ écrit les accesseurs pour vous : dans le code, tapez `Alt+Inser`, puis choisissez **Getter**.

## 3. Partager entre tous les objets : `static`

**La difficulté.** On veut compter les dépenses créées. Un champ normal ne convient pas : chaque dépense aurait son propre compteur, qui vaudrait toujours 1.

`static` attache un champ à **la classe**, et non à chaque objet :

**Le fichier : `partage/Depense.java`**

```java
public class Depense {
    public static final int SEUIL_IMPORTANT = 5000;

    private static int nombre = 0;

    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
        nombre++;
    }

    public boolean estImportante() {
        return montant >= SEUIL_IMPORTANT;
    }

    public static int getNombre() {
        return nombre;
    }
}
```

**Le fichier : `partage/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", 6200);
        Depense brochures = new Depense("Brochures", 780);

        System.out.println("Créées : " + Depense.getNombre());
        System.out.println("Seuil : " + Depense.SEUIL_IMPORTANT);
        System.out.println("Salon importante : " + salon.estImportante());
    }
}
```

```bash
java partage/Application.java
```

```text
Créées : 2
Seuil : 5000
Salon importante : true
```

On écrit le nom de la **classe** devant le point : `Depense.getNombre()`.

| | Sans `static` | Avec `static` |
| --- | --- | --- |
| Appartient à | Chaque objet | La classe |
| Combien d'exemplaires ? | Un par objet | Un seul |
| Comment l'utiliser ? | `salon.getMontant()` | `Depense.getNombre()` |

**Une constante** s'écrit `static final` : une seule valeur pour tous, qui ne change jamais. Un seuil a enfin un nom, et on le modifie à un seul endroit.

**La limite :** un champ `static` qui peut changer est visible par tout le programme, et l'on ne sait plus qui l'a modifié. Gardez `static` pour les constantes et pour les calculs qui n'ont besoin d'aucun objet, comme `Integer.parseInt` ou `Math.max`.

### L'erreur que tout le monde rencontre

**Le fichier : `pannes/Contexte.java`**

```java
public class Contexte {

    int doubler(int montant) {
        return montant * 2;
    }

    public static void main(String[] args) {
        System.out.println(doubler(100));
    }
}
```

```bash
java pannes/Contexte.java
```

```text
pannes/Contexte.java:8: error: non-static method doubler(int) cannot be referenced from a static context
        System.out.println(doubler(100));
                           ^
1 error
error: compilation failed
```

`main` est `static` : elle tourne sans objet. Or `doubler` a besoin d'un objet. Deux solutions : ajouter `static` à `doubler`, si elle n'utilise aucun champ, ou créer un objet avec `new`.

## 4. Lire enfin la première ligne

Vous avez maintenant tout pour comprendre `public static void main(String[] args)` :

| Mot | Ce qu'il veut dire |
| --- | --- |
| `public` | Java doit pouvoir l'appeler depuis l'extérieur |
| `static` | Au démarrage, aucun objet n'existe encore |
| `void` | Elle ne rend pas de résultat |
| `main` | Le nom que Java cherche |
| `String[] args` | Les mots tapés après la commande |

**Le fichier : `demarrage/Arguments.java`**

```java
public class Arguments {

    public static void main(String[] args) {
        System.out.println("Nombre de mots : " + args.length);
        for (String mot : args) {
            System.out.println("- " + mot);
        }
    }
}
```

```bash
java demarrage/Arguments.java Commercial 2026
```

```text
Nombre de mots : 2
- Commercial
- 2026
```

## 5. Une liste fermée de choix : `enum`

**La difficulté.** On veut donner une priorité à chaque dépense. Avec un `String`, rien n'empêche d'écrire `"haute"`, `"Haute"` ou `"hautte"`. Le programme compile, et le test `equals("haute")` échoue en silence.

Un **`enum`** est un type dont on donne toutes les valeurs possibles :

**Le fichier : `priorites/Priorite.java`**

```java
public enum Priorite {
    BASSE, NORMALE, HAUTE
}
```

**Le fichier : `priorites/Application.java`**

```java
public class Application {

    static String delai(Priorite priorite) {
        switch (priorite) {
            case HAUTE:
                return "aujourd'hui";
            case NORMALE:
                return "cette semaine";
            default:
                return "ce mois-ci";
        }
    }

    public static void main(String[] args) {
        Priorite priorite = Priorite.HAUTE;
        System.out.println(priorite + " : " + delai(priorite));
        System.out.println(priorite == Priorite.HAUTE);

        for (Priorite valeur : Priorite.values()) {
            System.out.println(valeur + " : " + delai(valeur));
        }
    }
}
```

```bash
java priorites/Application.java
```

```text
HAUTE : aujourd'hui
true
BASSE : ce mois-ci
NORMALE : cette semaine
HAUTE : aujourd'hui
```

- `Priorite.HAUTTE` ne compile pas : la faute de frappe est vue tout de suite, et IntelliJ propose les bonnes valeurs.
- On compare avec `==`, car chaque valeur n'existe qu'une seule fois.
- `values()` donne toutes les valeurs, dans l'ordre où elles sont écrites.
- `Priorite.valueOf("HAUTE")` transforme un texte en valeur.

Dans un `case`, on écrit `HAUTE` seul, sans `Priorite.` devant.

**Quand l'utiliser ?** Quand la liste est connue et change rarement : jours, priorités, états d'une commande. Les départements, eux, changent d'une entreprise à l'autre : on les garde en texte.

## 6. Ranger ses classes : les packages

**La difficulté.** Au bout de cinquante classes dans un seul dossier, on ne trouve plus rien. Et si une bibliothèque a aussi une classe `Depense`, laquelle Java doit-il prendre ?

Un **package** est un dossier de classes. Il leur donne un nom complet et unique :

```text
src/io/github/batobad/minibudget/Application.java
src/io/github/batobad/minibudget/modele/Depense.java
src/io/github/batobad/minibudget/modele/Priorite.java
```

La première ligne de chaque fichier donne son package :

**Le fichier : `src/io/github/batobad/minibudget/modele/Priorite.java`**

```java
package io.github.batobad.minibudget.modele;

public enum Priorite {
    BASSE, NORMALE, HAUTE
}
```

**Le fichier : `src/io/github/batobad/minibudget/modele/Depense.java`**

```java
package io.github.batobad.minibudget.modele;

/** Une dépense d'un département. Elle ne change plus après sa création. */
public class Depense {
    private final String libelle;
    private final String departement;
    private final int montant;
    private final Priorite priorite;

    public Depense(String libelle, String departement, int montant, Priorite priorite) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
        this.priorite = priorite;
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

    public Priorite getPriorite() {
        return priorite;
    }

    /**
     * Dit si cette dépense dépasse un plafond.
     *
     * @param plafond le montant à ne pas dépasser
     * @return true si le montant est plus grand que le plafond
     */
    public boolean depasse(int plafond) {
        return montant > plafond;
    }
}
```

**Le fichier : `src/io/github/batobad/minibudget/Application.java`**

```java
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
```

```bash
java src/io/github/batobad/minibudget/Application.java
```

```text
Salon, priorité HAUTE
Dépasse 6000 : true
```

**`import`** évite d'écrire le nom complet à chaque fois. Sans lui, il faudrait `io.github.batobad.minibudget.modele.Depense` partout. Les classes d'un même package se voient sans `import`, comme `Priorite` dans `Depense`. `String` et `System` viennent du package `java.lang`, toujours importé.

**Comment choisir un nom de package ?** On part d'une adresse que l'on est seul à posséder, écrite à l'envers. Le compte GitHub de ce cours s'appelle `batobad`. GitHub lui réserve l'adresse `batobad.github.io`, d'où `io.github.batobad`. Si vous avez un compte GitHub, faites de même avec votre nom. Sinon, `minibudget` suffit pour apprendre. Tout s'écrit en minuscules.

**Dans IntelliJ :** clic droit sur `src`, puis **New > Package**. Pour déplacer une classe, faites-la glisser dans le package : IntelliJ corrige la ligne `package` et les `import`.

### Qui peut voir quoi ?

| Mot | La classe | Le même package | Les autres packages |
| --- | --- | --- | --- |
| `private` | Oui | Non | Non |
| (rien) | Oui | Oui | Non |
| `public` | Oui | Oui | Oui |

Il existe un quatrième mot, `protected`, que le module 10 présente. **Commencez toujours par `private`**, et n'ouvrez que ce dont les autres ont besoin.

### Expliquer sa classe : la Javadoc

Les commentaires entre `/**` et `*/` s'appellent la **Javadoc**. IntelliJ les affiche quand on passe la souris sur la classe ou la méthode. `@param` décrit un paramètre, et `@return` le résultat. Expliquez ce que le nom ne dit pas déjà : inutile de commenter `getMontant`.

## 7. Lire le clavier dans le code existant : `Scanner`

`IO.readln` n'existe que depuis Java 25. Dans le code plus ancien, vous verrez `Scanner` :

**Le fichier : `clavier/Saisie.java`**

```java
import java.util.Scanner;

public class Saisie {

    public static void main(String[] args) {
        Scanner clavier = new Scanner(System.in);

        System.out.print("Libellé : ");
        String libelle = clavier.nextLine();

        System.out.print("Montant : ");
        int montant = Integer.parseInt(clavier.nextLine());

        System.out.println(libelle + " : " + montant);
    }
}
```

```bash
java clavier/Saisie.java
```

```text
Libellé : Salon
Montant : 6200
Salon : 6200
```

`Scanner` est dans le package `java.util`, donc il faut un `import`. `System.in` représente le clavier.

**Un piège connu :** `Scanner` propose aussi `nextInt()`. Elle lit le nombre, mais laisse la touche Entrée derrière elle. Le `nextLine()` suivant lit alors un texte vide. Lire toute la ligne, puis la convertir, évite le problème.

## 8. Erreurs fréquentes

| Message | Cause | Solution |
| --- | --- | --- |
| `montant has private access in Depense` | Champ `private` lu de l'extérieur | Utiliser `getMontant()` |
| `non-static method ... cannot be referenced from a static context` | Méthode d'objet appelée sans objet | Créer l'objet, ou ajouter `static` |
| `cannot find symbol: class Depense` | `import` oublié | L'ajouter. IntelliJ le propose |
| `package ... does not exist` | Nom de package mal écrit | Comparer avec les dossiers |
| `variable montant not initialized in the default constructor` | Champ `final` sans valeur | Lui donner une valeur dans le constructeur |

## 9. À vous de jouer

### Exercice 1 : ranger mini-budget

Dans votre projet, créez les packages `minibudget` et `minibudget.modele`. Placez-y `Application`, `Depense` et `Priorite`, avec des champs `private final`. Ajoutez à `Depense` une méthode `estUrgente()`, vraie si la priorité est haute. Affichez les dépenses urgentes parmi les cinq du module 7.

<details>
<summary>Solution</summary>

Dans `Depense`, on ajoute :

```java
public boolean estUrgente() {
    return priorite == Priorite.HAUTE;
}
```

```java
package minibudget;

import minibudget.modele.Depense;
import minibudget.modele.Priorite;

public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800, Priorite.HAUTE),
            new Depense("Salon", "Commercial", 6200, Priorite.NORMALE),
            new Depense("Écrans", "Informatique", 1500, Priorite.NORMALE),
            new Depense("Brochures", "Commercial", 780, Priorite.BASSE),
            new Depense("Forum emploi", "RH", 120, Priorite.HAUTE)
        };

        for (Depense depense : depenses) {
            if (depense.estUrgente()) {
                System.out.println(depense.getLibelle() + " : " + depense.getMontant());
            }
        }
    }
}
```

```text
Ordinateurs : 4800
Forum emploi : 120
```

</details>

### Exercice 2 : trouver les portes ouvertes

Que faut-il corriger dans cette classe, et pourquoi ?

```java
public class Compte {
    public static int solde;

    public void setSolde(int nouveau) {
        solde = nouveau;
    }
}
```

<details>
<summary>Solution</summary>

1. `public` : n'importe quelle ligne peut changer le solde.
2. `static` : tous les comptes partagent le même solde !
3. `setSolde` accepte tout, sans contrôle.

```java
public class Compte {
    private int solde;

    public int getSolde() {
        return solde;
    }

    /** Ajoute un montant. Rend false, sans rien changer, s'il n'est pas positif. */
    public boolean deposer(int montant) {
        if (montant <= 0) {
            return false;
        }
        solde += montant;
        return true;
    }

    public static void main(String[] args) {
        Compte compte = new Compte();
        System.out.println(compte.deposer(100) + ", solde " + compte.getSolde());
        System.out.println(compte.deposer(-500) + ", solde " + compte.getSolde());
    }
}
```

```text
true, solde 100
false, solde 100
```

Le nom `deposer` dit aussi ce qui se passe, bien mieux que `setSolde`.

</details>

## 10. Vérifier ses acquis

1. Quelle est la différence entre `private` et `final` ?
2. Combien y a-t-il d'exemplaires d'un champ `static` si l'on crée dix objets ?
3. Pourquoi `main` est-elle `static` ?
4. Quel est l'avantage d'un `enum` sur un `String` ?
5. À quoi sert un `import` ?

<details>
<summary>Réponses</summary>

1. `private` limite qui peut voir le champ. `final` interdit de changer sa valeur.
2. Un seul.
3. Parce qu'au démarrage, aucun objet n'existe.
4. Une valeur inconnue ou mal écrite ne compile pas.
5. À utiliser une classe d'un autre package sans écrire son nom complet.

</details>

## À retenir

- Les champs sont `private`, et `final` dès que c'est possible. Le reste du programme passe par des méthodes.
- `static` appartient à la classe, pas aux objets. On le garde surtout pour les constantes.
- Un `enum` ferme une liste de choix. Un package range les classes et leur donne un nom unique.

**Module suivant :** [listes et tables](../module-09/README.md). Vos dépenses pourront être aussi nombreuses que nécessaire.
