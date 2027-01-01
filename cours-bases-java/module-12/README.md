# Module 12 : les erreurs

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- refuser une valeur impossible, avec un message clair ;
- lire une erreur jusqu'à la ligne à corriger ;
- réagir à une erreur sans arrêter le programme ;
- créer votre propre type d'erreur.

**Avant de commencer :** faites le [module 11](../module-11/README.md).

## 1. Le problème de départ

Au module 8, une porte restait ouverte : `new Depense("Salon", "Commercial", -500)`. Et que doit répondre une méthode qui ne peut pas faire son travail ? Une vieille habitude consiste à rendre une valeur spéciale, comme `-1` :

**Le fichier : `code-retour/Application.java`**

```java
import java.util.HashMap;
import java.util.Map;

public class Application {
    private static final Map<String, Integer> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", 12000);
        PLAFONDS.put("RH", 2000);
    }

    /** Rend le plafond, ou -1 si le département est inconnu. */
    static int plafond(String departement) {
        return PLAFONDS.getOrDefault(departement, -1);
    }

    public static void main(String[] args) {
        int total = plafond("Informatique") + plafond("Rh");
        System.out.println("Budget total : " + total);
    }
}
```

```bash
java code-retour/Application.java
```

```text
Budget total : 11999
```

On a écrit `Rh` au lieu de `RH`. Le programme a additionné `-1` et affiche 11999, comme si tout allait bien. **Celui qui appelle peut oublier de vérifier**, et rien ne le lui rappelle. L'erreur se découvre des semaines plus tard, loin de sa cause.

## 2. Refuser tout de suite : `throw`

Une **exception** est un objet qui décrit un problème. `throw` la lance, et la méthode s'arrête aussitôt :

**Le fichier : `refuser/Depense.java`**

```java
public class Depense {
    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        if (libelle == null || libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("Le libellé est obligatoire");
        }
        if (montant <= 0) {
            throw new IllegalArgumentException("Montant incorrect pour " + libelle + " : " + montant);
        }
        this.libelle = libelle;
        this.montant = montant;
    }

    public int getMontant() {
        return montant;
    }
}
```

**Le fichier : `refuser/Application.java`**

```java
public class Application {

    static Depense creerSalon() {
        return new Depense("Salon", -500);
    }

    public static void main(String[] args) {
        Depense salon = creerSalon();
        System.out.println("Montant : " + salon.getMontant());
    }
}
```

```bash
java refuser/Application.java
```

```text
Exception in thread "main" java.lang.IllegalArgumentException: Montant incorrect pour Salon : -500
	at Depense.<init>(Depense.java:10)
	at Application.creerSalon(Application.java:4)
	at Application.main(Application.java:8)
```

`IllegalArgumentException` veut dire « valeur reçue incorrecte ». Java la fournit.

**Ce qui change :**

| Rendre `-1` | Lancer une exception |
| --- | --- |
| On peut l'oublier | On ne peut pas l'ignorer sans le vouloir |
| Le calcul continue avec une valeur fausse | Tout s'arrête avant le mauvais calcul |
| `-1` n'explique rien | Le message dit quoi, et pour quelle dépense |

La dernière porte est fermée : **une dépense incorrecte ne peut plus exister**. Le reste du programme n'a plus à vérifier.

## 3. Lire une erreur

Reprenons ces quatre lignes. Beaucoup de débutants les ferment sans les lire. Elles donnent pourtant la réponse :

1. **La première ligne** dit quoi : le type de l'exception, puis le message.
2. **Les lignes `at`** disent où. On les lit de haut en bas : l'erreur est partie du constructeur (`<init>`), appelé par `creerSalon`, elle-même appelée par `main`.

Cette liste s'appelle la **trace d'appels**, *stack trace* en anglais.

**La méthode :** lisez la première ligne. Descendez ensuite jusqu'à la **première ligne qui vient de votre code**, en passant celles qui commencent par `java.base`. Dans IntelliJ, cliquez dessus : le bon fichier s'ouvre à la bonne ligne.

Ici, la vraie erreur est à la deuxième ligne `at`, dans `creerSalon` : c'est elle qui donne `-500`.

## 4. Réagir sans s'arrêter : `try` et `catch`

Une personne tape « douze » au lieu de 12. Arrêter tout le programme serait brutal. Mieux vaut redemander :

**Le fichier : `rattraper/Saisie.java`**

```java
import java.util.Scanner;

public class Saisie {

    static int lireMontant(Scanner clavier) {
        while (true) {
            System.out.print("Montant : ");
            String texte = clavier.nextLine();
            try {
                int montant = Integer.parseInt(texte.trim());
                if (montant > 0) {
                    return montant;
                }
                System.out.println("Le montant doit être plus grand que 0.");
            } catch (NumberFormatException e) {
                System.out.println("« " + texte + " » n'est pas un nombre entier.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner clavier = new Scanner(System.in);
        System.out.println("Montant accepté : " + lireMontant(clavier));
    }
}
```

```bash
java rattraper/Saisie.java
```

```text
Montant : douze
« douze » n'est pas un nombre entier.
Montant : -5
Le montant doit être plus grand que 0.
Montant : 120
Montant accepté : 120
```

- **`try`** entoure les instructions qui peuvent échouer.
- **`catch`** dit quoi faire si une exception de ce type arrive. `e` contient l'exception, et `e.getMessage()` son message.
- Si une ligne du `try` échoue, Java saute directement au `catch`. Les lignes suivantes du `try` ne s'exécutent pas.

`while (true)` est une boucle volontairement sans fin : c'est `return` qui en sort.

### Toujours exécuter une action : `finally`

**Le fichier : `toujours/Application.java`**

```java
public class Application {

    static void traiter(String texte) {
        System.out.println("Début : " + texte);
        try {
            System.out.println("Double : " + Integer.parseInt(texte) * 2);
        } catch (NumberFormatException e) {
            System.out.println("Problème : " + e.getMessage());
        } finally {
            System.out.println("Fin");
        }
    }

    public static void main(String[] args) {
        traiter("21");
        traiter("abc");
    }
}
```

```bash
java toujours/Application.java
```

```text
Début : 21
Double : 42
Fin
Début : abc
Problème : For input string: "abc"
Fin
```

Le bloc `finally` s'exécute dans tous les cas, erreur ou non. Il sert à ranger derrière soi. Le module 13 montre une écriture plus simple pour fermer un fichier.

### Le pire des `catch`

```java
try {
    enregistrer(depense);
} catch (Exception e) {
}
```

Le bloc est vide : l'erreur disparaît. La dépense n'est pas enregistrée, et **personne ne le saura jamais**. Deux règles :

- N'attrapez une exception que si vous savez quoi en faire. Sinon, laissez-la monter.
- Attrapez le type précis, comme `NumberFormatException`, et non `Exception`, qui avalerait aussi vos propres bugs.

## 5. Deux familles d'exceptions

| Famille | Exemples | Le compilateur oblige à réagir ? | Vient souvent |
| --- | --- | --- | --- |
| **Non contrôlées** : elles héritent de `RuntimeException` | `NullPointerException`, `IllegalArgumentException`, `NumberFormatException` | Non | D'une erreur dans le code ou d'une valeur incorrecte |
| **Contrôlées** : elles héritent de `Exception`, sans passer par `RuntimeException` | `IOException`, `FileNotFoundException` | Oui | De l'extérieur : fichier absent, réseau coupé |

Un fichier peut manquer même si votre code est parfait. Java vous oblige donc à y penser :

**Le fichier : `pannes/Lecture.java`**

```java
import java.nio.file.Files;
import java.nio.file.Paths;

public class Lecture {

    public static void main(String[] args) {
        long taille = Files.size(Paths.get("depenses.csv"));
        System.out.println(taille);
    }
}
```

```bash
java pannes/Lecture.java
```

```text
pannes/Lecture.java:7: error: unreported exception IOException; must be caught or declared to be thrown
        long taille = Files.size(Paths.get("depenses.csv"));
                                ^
1 error
error: compilation failed
```

« Cette exception doit être attrapée ou déclarée. » Vous avez donc deux choix :

- **L'attraper** avec `try` et `catch`, si vous savez quoi faire ici.
- **La déclarer** avec `throws`, pour laisser celui qui appelle décider :

```java
static long taille(String nom) throws IOException {
    return Files.size(Paths.get(nom));
}
```

Ne confondez pas : `throw` **lance** une exception, `throws` **prévient** qu'une méthode peut en lancer une.

## 6. Créer sa propre exception

**La difficulté.** Une ligne du fichier des dépenses est incorrecte. `NumberFormatException` ne dit pas laquelle. Dans un fichier de mille lignes, cela n'aide pas beaucoup.

Une exception est une classe comme une autre. On en crée une qui porte l'information utile :

**Le fichier : `maison/LigneInvalideException.java`**

```java
public class LigneInvalideException extends RuntimeException {
    private final int numero;

    public LigneInvalideException(int numero, String raison, Throwable cause) {
        super("Ligne " + numero + " : " + raison, cause);
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }
}
```

**Le fichier : `maison/Application.java`**

```java
public class Application {

    static int montant(int numero, String ligne) {
        String[] morceaux = ligne.split(";");
        try {
            return Integer.parseInt(morceaux[1]);
        } catch (NumberFormatException e) {
            throw new LigneInvalideException(numero, "montant incorrect", e);
        }
    }

    public static void main(String[] args) {
        System.out.println(montant(1, "Salon;6200"));
        System.out.println(montant(2, "Brochures;78O"));
    }
}
```

```text
6200
Exception in thread "main" LigneInvalideException: Ligne 2 : montant incorrect
	at Application.montant(Application.java:8)
	at Application.main(Application.java:14)
Caused by: java.lang.NumberFormatException: For input string: "78O"
	at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
	at java.base/java.lang.Integer.parseInt(Integer.java:565)
	at java.base/java.lang.Integer.parseInt(Integer.java:662)
	at Application.montant(Application.java:6)
	... 1 more
```

On a tapé la lettre O au lieu d'un zéro. Avec le numéro de la ligne, on la trouve tout de suite.

**`Caused by`**, « causée par », montre l'erreur d'origine. Elle apparaît parce que l'on a transmis `e` au constructeur. **Transmettez toujours la cause** quand vous remplacez une exception par une autre. Sinon, l'information la plus utile est perdue.

`Throwable` est l'ancêtre de toutes les exceptions. Et avant de créer un type, demandez-vous si un type existant suffit : `IllegalArgumentException` convient très souvent.

## 7. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `unreported exception ...; must be caught or declared to be thrown` | Exception contrôlée non traitée | `try` et `catch`, ou `throws` |
| `exception ... has already been caught` | Un `catch` général est placé avant un précis | Mettre le plus précis en premier |
| `exception ... is never thrown in body of corresponding try statement` | On attrape une exception contrôlée impossible ici | Supprimer le `catch` |
| Le programme ne fait rien et ne dit rien | `catch` vide | Afficher ou relancer l'erreur |
| `cannot find symbol` dans le `catch` | Variable déclarée dans le `try` | La déclarer avant |

## 8. À vous de jouer

### Exercice 1 : protéger la note

Écrivez une classe `Note` dont la valeur doit être comprise entre 0 et 20. Une valeur incorrecte lance une exception avec un message utile. Essayez avec 15, puis avec 25 dans un `try`.

<details>
<summary>Solution</summary>

```java
public class Note {
    private final int valeur;

    public Note(int valeur) {
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("Une note va de 0 à 20, et non " + valeur);
        }
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }

    public static void main(String[] args) {
        System.out.println(new Note(15).getValeur());
        try {
            System.out.println(new Note(25).getValeur());
        } catch (IllegalArgumentException e) {
            System.out.println("Refusée : " + e.getMessage());
        }
    }
}
```

```text
15
Refusée : Une note va de 0 à 20, et non 25
```

</details>

### Exercice 2 : une saisie complète

Demandez un libellé et un montant, et créez une `Depense` comme celle de la partie 2. Si la création échoue, affichez la raison et recommencez depuis le début.

```text
Libellé : Salon
Montant : -500
Montant incorrect pour Salon : -500
Libellé : Salon
Montant : cent
« cent » n'est pas un nombre entier.
Libellé : Salon
Montant : 6200
Enregistrée : 6200
```

<details>
<summary>Indice</summary>

`NumberFormatException` hérite de `IllegalArgumentException`. Un seul `catch` peut donc attraper les deux.

</details>

<details>
<summary>Solution</summary>

```java
import java.util.Scanner;

public class Application {

    static Depense lireDepense(Scanner clavier) {
        while (true) {
            System.out.print("Libellé : ");
            String libelle = clavier.nextLine();
            System.out.print("Montant : ");
            String montant = clavier.nextLine();
            try {
                return new Depense(libelle, Integer.parseInt(montant));
            } catch (NumberFormatException e) {
                System.out.println("« " + montant + " » n'est pas un nombre entier.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Depense depense = lireDepense(new Scanner(System.in));
        System.out.println("Enregistrée : " + depense.getMontant());
    }
}
```

On a gardé deux `catch` pour donner un message plus clair que celui de Java. Le plus précis vient en premier.

</details>

## 9. Vérifier ses acquis

1. Pourquoi une exception est-elle plus sûre que `-1` ?
2. Dans une trace d'appels, quelle ligne `at` regarder en premier ?
3. Quelle est la différence entre `throw` et `throws` ?
4. Quand le bloc `finally` s'exécute-t-il ?
5. Pourquoi un `catch` vide est-il dangereux ?

<details>
<summary>Réponses</summary>

1. On ne peut pas l'ignorer par oubli, et elle explique le problème.
2. La première qui vient de votre propre code.
3. `throw` lance une exception. `throws` prévient que la méthode peut en lancer une.
4. Toujours, qu'il y ait une erreur ou non.
5. L'erreur disparaît, et personne ne sait que le travail n'a pas été fait.

</details>

## À retenir

- Refusez une valeur impossible dès le constructeur, avec un message précis.
- Lisez la première ligne d'une erreur, puis cherchez votre code dans la trace.
- N'attrapez une exception que si vous savez quoi en faire, et transmettez toujours la cause.

**Module suivant :** [fichiers, argent et dates](../module-13/README.md). Vos dépenses vont enfin survivre à la fin du programme.
