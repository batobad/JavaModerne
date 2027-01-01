# Module 7 : classes et objets

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- lire et écrire un programme Java dans sa forme classique ;
- créer votre propre type avec une classe, et fabriquer des objets ;
- donner des actions à vos objets ;
- comprendre ce qu'est une référence, et l'erreur `NullPointerException`.

**Avant de commencer :** faites le [module 6](../module-06/README.md).

## 1. La forme classique d'un programme

Jusqu'ici, vos programmes commençaient par `void main()`. Cette forme courte est parfaite pour apprendre. Mais dès qu'un programme utilise plusieurs fichiers, on préfère la forme classique. C'est aussi celle que vous verrez dans presque tout le code existant :

**Le fichier : `classique/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        System.out.println("Bienvenue dans mini-budget !");
    }
}
```

```bash
java classique/Application.java
```

```text
Bienvenue dans mini-budget !
```

Deux différences pour l'instant :

- le programme est placé dans une **classe**, qui porte le nom du fichier ;
- on affiche avec `System.out.println`, qui marche dans toutes les versions de Java.

Ce module explique le mot `class`. Le module 8 explique chacun des autres mots de cette ligne.

### Préparer votre projet

À partir d'ici, vous construisez **mini-budget** dans un seul projet, qui grandit de module en module. Créez un nouveau projet Java nommé `mini-budget`, comme au module 1, toujours avec **IntelliJ** sur la ligne *Build system*. Puis, pour chaque fichier, faites un clic droit sur `src` et choisissez **New > Java Class**. Cette fois, ce n'est plus *Java Compact File* : IntelliJ écrit la classe vide, et vous la complétez.

Quand le cours propose une nouvelle version d'un fichier, remplacez l'ancienne. Dans les fichiers du cours, chaque étape a son propre dossier.

## 2. Le problème de départ

Une dépense a un libellé, un département et un montant. Avec ce que l'on sait, il faut trois tableaux :

**Le fichier : `trois-tableaux/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        String[] libelles = {"Ordinateurs", "Salon", "Brochures"};
        String[] departements = {"Informatique", "Commercial", "Commercial"};
        int[] montants = {4800, 6200, 780};

        // On veut placer le plus petit montant en premier.
        int echange = montants[0];
        montants[0] = montants[2];
        montants[2] = echange;

        for (int i = 0; i < montants.length; i++) {
            System.out.println(libelles[i] + " (" + departements[i] + ") : " + montants[i]);
        }
    }
}
```

```bash
java trois-tableaux/Application.java
```

```text
Ordinateurs (Informatique) : 780
Salon (Commercial) : 6200
Brochures (Commercial) : 4800
```

Les ordinateurs coûtent maintenant 780, et les brochures 4800 ! On a déplacé les montants, mais pas les libellés. **Rien ne dit à Java que ces trois cases vont ensemble.** Et une méthode qui travaille sur une dépense doit recevoir trois paramètres, puis quatre le jour où l'on ajoute une date.

## 3. Créer son propre type : la classe

Une **classe** décrit une sorte de chose. Elle dit quelles informations la composent. On peut la voir comme un formulaire vide :

**Le fichier : `champs/Depense.java`**

```java
public class Depense {
    String libelle;
    String departement;
    int montant;
}
```

`libelle`, `departement` et `montant` sont les **champs** de la classe. Un **objet** est un formulaire rempli. On le crée avec `new` :

**Le fichier : `champs/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense();
        salon.libelle = "Salon";
        salon.departement = "Commercial";
        salon.montant = 6200;

        Depense brochures = new Depense();
        brochures.libelle = "Brochures";
        brochures.departement = "Commercial";
        brochures.montant = 780;

        System.out.println(salon.libelle + " : " + salon.montant);
        System.out.println(brochures.libelle + " : " + brochures.montant);
    }
}
```

```bash
java champs/Application.java
```

```text
Salon : 6200
Brochures : 780
```

- **Une seule classe**, `Depense`, sert à créer autant d'objets que l'on veut.
- Chaque objet a ses propres valeurs. Le point donne accès à un champ : `salon.montant`.
- `Depense` est devenu un type, comme `int` ou `String`.

**La règle des fichiers :** une classe `public` par fichier, et le fichier porte son nom, majuscule comprise. `Depense` va dans `Depense.java`.

## 4. Un objet complet dès le départ : le constructeur

**La difficulté.** Il faut quatre lignes pour créer une dépense. Et si l'on oublie le montant, Java ne dit rien : la dépense vaut 0.

Un **constructeur** demande toutes les valeurs au moment du `new` :

**Le fichier : `mini-budget/Depense.java`**

```java
public class Depense {
    String libelle;
    String departement;
    int montant;

    Depense(String libelle, String departement, int montant) {
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    boolean estImportante() {
        return montant >= 5000;
    }

    String description() {
        return libelle + " (" + departement + ") : " + montant;
    }
}
```

Un constructeur ressemble à une méthode, avec deux différences : il porte **le nom de la classe**, et il n'a **pas de type de résultat**, même pas `void`.

**`this`** veut dire « cet objet ». Dans le constructeur, `libelle` désigne le paramètre, et `this.libelle` le champ de l'objet. La ligne `this.libelle = libelle;` range donc la valeur reçue dans l'objet.

Oublier une valeur est maintenant impossible :

**Le fichier : `pannes/Oubli.java`**

```java
public class Oubli {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial");
    }
}
```

```bash
java pannes/Oubli.java
```

```text
pannes/Oubli.java:4: error: constructor Depense in class Depense cannot be applied to given types;
        Depense salon = new Depense("Salon", "Commercial");
                        ^
  required: String,String,int
  found:    String,String
  reason: actual and formal argument lists differ in length
1 error
error: compilation failed
```

Java compare ce qu'il faut (*required*) à ce qu'il a trouvé (*found*) : il manque un `int`.

Dès que vous écrivez un constructeur, `new Depense()` sans valeur n'existe plus. C'est ce que l'on veut.

## 5. Des objets qui agissent : les méthodes

La classe `Depense` ci-dessus contient aussi deux méthodes, `estImportante` et `description`. Elles n'ont pas de paramètre : elles utilisent directement les champs de l'objet.

**Le fichier : `mini-budget/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Brochures", "Commercial", 780)
        };

        Depense echange = depenses[0];
        depenses[0] = depenses[2];
        depenses[2] = echange;

        for (Depense depense : depenses) {
            System.out.println(depense.description());
            if (depense.estImportante()) {
                System.out.println("  À valider par la direction");
            }
        }
    }
}
```

```bash
java mini-budget/Application.java
```

```text
Brochures (Commercial) : 780
Salon (Commercial) : 6200
  À valider par la direction
Ordinateurs (Informatique) : 4800
```

**Le problème de départ a disparu.** On échange deux dépenses, et tout voyage ensemble : libellé, département et montant.

| Trois tableaux | Une classe |
| --- | --- |
| Trois cases sans lien | Un objet qui garde tout ensemble |
| Trois paramètres par méthode | Un seul |
| Ajouter une date : un tableau de plus partout | Un champ de plus, à un seul endroit |
| `montants[i] >= 5000`, recopié | `depense.estImportante()` |

**Programmer avec des objets**, c'est cela : réunir des informations et les actions qui les concernent. On parle de **programmation orientée objet**.

## 6. La variable contient une adresse : la référence

**Le fichier : `references/Depense.java`**

```java
public class Depense {
    String libelle;
    int montant;

    Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
    }
}
```

**Le fichier : `references/Application.java`**

```java
public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", 6200);
        Depense copie = salon;
        copie.montant = 100;
        System.out.println("Montant de salon : " + salon.montant);

        Depense a = new Depense("Salon", 6200);
        Depense b = new Depense("Salon", 6200);
        System.out.println("a == b : " + (a == b));
    }
}
```

```bash
java references/Application.java
```

```text
Montant de salon : 100
a == b : false
```

La variable `salon` ne contient pas l'objet. Elle contient son adresse, que l'on appelle une **référence**.

- `Depense copie = salon;` recopie **l'adresse**, et non l'objet. Il n'y a qu'une seule dépense, avec deux noms.
- `a == b` compare les adresses. Il y a deux `new`, donc deux objets et deux adresses, même si leur contenu est identique.

C'est la même explication que pour les textes au module 3 et les tableaux au module 6. Un `new` fabrique un objet. Sans `new`, il n'y a pas de nouvel objet.

### Une variable sans objet : `null`

`null` veut dire « aucune adresse ». Que se passe-t-il si l'on y cherche quand même un montant ?

**Le fichier : `pannes/SansObjet.java`**

```java
public class SansObjet {

    public static void main(String[] args) {
        Depense[] depenses = new Depense[2];
        depenses[0] = new Depense("Salon", "Commercial", 6200);

        System.out.println(depenses[0].montant);
        System.out.println(depenses[1].montant);
    }
}
```

```bash
java pannes/SansObjet.java
```

```text
6200
Exception in thread "main" java.lang.NullPointerException: Cannot read field "montant" because "<local1>[1]" is null
	at SansObjet.main(SansObjet.java:8)
```

Dans ce message, `<local1>` désigne notre tableau `depenses`. IntelliJ affiche en général son vrai nom.

`new Depense[2]` crée deux **cases**, mais aucune dépense. La seconde contient `null`. Le message le dit : impossible de lire `montant`, parce que la case 1 vaut `null`.

`NullPointerException` est l'erreur la plus connue de Java. Posez-vous toujours la même question : **quel objet n'a pas été créé ?**

## 7. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `class Depense is public, should be declared in a file named Depense.java` | Le fichier a un autre nom | Renommer le fichier |
| `constructor Depense ... cannot be applied to given types` | Valeurs manquantes ou dans le mauvais ordre | Comparer *required* et *found* |
| Les champs restent à `null` ou à 0 | `libelle = libelle;` dans le constructeur | Écrire `this.libelle = libelle;` |
| `NullPointerException` | L'objet n'a pas été créé | Chercher le `new` manquant |
| `Depense@...` s'affiche | On affiche l'objet lui-même | Appeler `description()`. Le module 10 propose mieux |

## 8. À vous de jouer

### Exercice 1 : le total par département

Complétez `Application` avec les cinq dépenses : Ordinateurs (Informatique, 4800), Salon (Commercial, 6200), Écrans (Informatique, 1500), Brochures (Commercial, 780) et Forum emploi (RH, 120). Affichez le total du département Commercial.

<details>
<summary>Indice</summary>

Il faut une boucle, un `if` et `equals`, car un département est un texte.

</details>

<details>
<summary>Solution</summary>

La classe `Depense` ne change pas.

```java
public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        };

        int total = 0;
        for (Depense depense : depenses) {
            if (depense.departement.equals("Commercial")) {
                total += depense.montant;
            }
        }
        System.out.println("Commercial : " + total);
    }
}
```

```text
Commercial : 6980
```

</details>

### Exercice 2 : la classe `Departement`

Créez une classe `Departement` avec un nom et un plafond. Donnez-lui une méthode `depassement(int total)` : elle rend le montant dépassé, ou 0 si le total reste dans le plafond. Essayez avec Commercial, dont le plafond est 6000, et un total de 6980.

<details>
<summary>Solution</summary>

```java
public class Departement {
    String nom;
    int plafond;

    Departement(String nom, int plafond) {
        this.nom = nom;
        this.plafond = plafond;
    }

    int depassement(int total) {
        return total > plafond ? total - plafond : 0;
    }
}
```

```java
public class Application {

    public static void main(String[] args) {
        Departement commercial = new Departement("Commercial", 6000);
        System.out.println(commercial.nom + ", dépassement : " + commercial.depassement(6980));
        System.out.println(commercial.nom + ", dépassement : " + commercial.depassement(5000));
    }
}
```

```text
Commercial, dépassement : 980
Commercial, dépassement : 0
```

</details>

## 9. Vérifier ses acquis

1. Quelle est la différence entre une classe et un objet ?
2. À quoi sert un constructeur ?
3. Que désigne `this` ?
4. Après `Depense b = a;`, combien y a-t-il d'objets ?
5. Que faut-il chercher devant une `NullPointerException` ?

<details>
<summary>Réponses</summary>

1. La classe est le formulaire vide. L'objet est un formulaire rempli.
2. À créer un objet complet, avec toutes ses valeurs.
3. L'objet sur lequel on travaille.
4. Un seul, avec deux noms.
5. L'objet qui n'a pas été créé, ou la case restée vide.

</details>

## À retenir

- Une classe réunit des informations qui vont ensemble et les actions qui les concernent.
- Le constructeur garantit un objet complet dès le `new`.
- Une variable objet contient une adresse. Deux variables peuvent mener au même objet.

**Module suivant :** [protéger et ranger son code](../module-08/README.md). Pour l'instant, n'importe quelle ligne peut mettre un montant à -500.
