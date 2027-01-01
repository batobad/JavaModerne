# Module 13 : fichiers, argent et dates

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- lire et écrire un fichier texte, sans perdre les accents ;
- calculer avec de l'argent, au centime près ;
- travailler avec de vraies dates ;
- signaler les lignes incorrectes d'un fichier.

**Avant de commencer :** faites le [module 12](../module-12/README.md).

## 1. Le problème de départ

Mini-budget a trois défauts :

1. **Les données disparaissent.** Tout est écrit dans le code, ou perdu à la fin du programme.
2. **Les centimes sont faux** avec `double`, et impossibles avec `int`.
3. **Une date écrite en texte** accepte le 31 février, et `"02/03/2026"` veut dire le 2 mars pour les uns, le 3 février pour les autres.

Ce module règle les trois.

## 2. Lire un fichier

Voici `depenses.csv`. Dans ce format, une ligne contient une dépense, et des points-virgules séparent les valeurs. Un tableur sait l'ouvrir.

**Le fichier : `depenses.csv`**

```text
2026-01-12;Ordinateurs;Informatique;4800.00
2026-02-03;Salon;Commercial;6200.00
2026-02-20;Écrans;Informatique;1500.50
2026-03-05;Brochures;Commercial;780.25
2026-03-18;Forum emploi;RH;120.00
```

Placez-le **à la racine de votre projet**, à côté de `src`, et non dedans. IntelliJ lance vos programmes depuis cet endroit.

**Le fichier : `lire/Application.java`**

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Application {

    public static void main(String[] args) throws IOException {
        Path fichier = Paths.get("depenses.csv");

        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            String ligne = lecteur.readLine();
            while (ligne != null) {
                String[] morceaux = ligne.split(";");
                System.out.println(morceaux[1] + " : " + morceaux[3]);
                ligne = lecteur.readLine();
            }
        }
    }
}
```

```bash
java lire/Application.java
```

```text
Ordinateurs : 4800.00
Salon : 6200.00
Écrans : 1500.50
Brochures : 780.25
Forum emploi : 120.00
```

- **`Paths.get`** donne le chemin du fichier.
- **`readLine()`** rend la ligne suivante, ou `null` quand le fichier est fini.
- **`throws IOException`** : la lecture peut échouer, et ici on laisse le programme s'arrêter avec un message.

### Fermer le fichier : `try (...)`

Un fichier ouvert doit être refermé. Sinon, le système garde la place, et sous Windows on ne peut parfois plus le supprimer. On l'oublie facilement, surtout quand une erreur survient au milieu.

Ce qui est ouvert entre les parenthèses de `try (...)` est **fermé automatiquement**, même en cas d'erreur. Il n'y a besoin ni de `close()`, ni de `finally`.

### Les accents : UTF-8

Un fichier ne contient que des nombres. Un **encodage** dit quel nombre correspond à quelle lettre. Si l'on écrit avec un encodage et que l'on lit avec un autre, « Écrans » devient « Ã‰crans ». Indiquez toujours **`StandardCharsets.UTF_8`** : c'est l'encodage le plus répandu, et il connaît toutes les langues.

### Le fichier est introuvable

```text
Exception in thread "main" java.nio.file.NoSuchFileException: depenses.csv
	at Application.main(Application.java:13)
```

`NoSuchFileException` veut dire « ce fichier n'existe pas ». Java l'a cherché dans le dossier où le programme est lancé. Pour connaître ce dossier, affichez `fichier.toAbsolutePath()`.

## 3. Écrire dans un fichier

**Le fichier : `ecrire/Application.java`**

```java
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class Application {

    public static void main(String[] args) throws IOException {
        Path fichier = Paths.get("journal.txt");

        try (BufferedWriter sortie = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
            sortie.write("Écrans;1500.50");
            sortie.newLine();
        }

        try (BufferedWriter sortie = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            sortie.write("Brochures;780.25");
            sortie.newLine();
        }

        System.out.println("Taille : " + Files.size(fichier) + " octets");
    }
}
```

```bash
java ecrire/Application.java
```

```text
Taille : 33 octets
```

Le fichier contient maintenant :

```text
Écrans;1500.50
Brochures;780.25
```

> [!WARNING]
> Sans option, `newBufferedWriter` **efface l'ancien contenu**. Pour ajouter à la fin, donnez `StandardOpenOption.APPEND`.

## 4. L'argent : `BigDecimal`

Le module 2 l'annonçait : `0.1 + 0.2` ne donne pas `0.3` avec `double`. Pour une facture, un centime d'écart suffit à fausser les comptes. **`BigDecimal`** calcule comme on le fait à la main, chiffre par chiffre :

**Le fichier : `argent/Application.java`**

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Application {

    public static void main(String[] args) {
        System.out.println("double : " + (0.1 + 0.2));

        BigDecimal a = new BigDecimal("0.1");
        BigDecimal b = new BigDecimal("0.2");
        System.out.println("BigDecimal : " + a.add(b));

        BigDecimal prix = new BigDecimal("1500.50");
        BigDecimal total = prix.multiply(new BigDecimal("3"));
        System.out.println("Total : " + total);

        BigDecimal taxe = total.multiply(new BigDecimal("0.18"));
        System.out.println("Taxe : " + taxe);
        System.out.println("Taxe arrondie : " + taxe.setScale(2, RoundingMode.HALF_UP));

        BigDecimal part = total.divide(new BigDecimal("7"), 2, RoundingMode.HALF_UP);
        System.out.println("Un septième : " + part);
    }
}
```

```bash
java argent/Application.java
```

```text
double : 0.30000000000000004
BigDecimal : 0.3
Total : 4501.50
Taxe : 810.2700
Taxe arrondie : 810.27
Un septième : 643.07
```

- `BigDecimal` est un objet : on n'écrit pas `a + b`, mais `a.add(b)`. Il y a aussi `subtract`, `multiply` et `divide`.
- **Il ne change jamais**, comme un `String`. Écrivez `total = total.add(prix);`, sinon le résultat est perdu.
- **`setScale(2, RoundingMode.HALF_UP)`** garde deux chiffres après la virgule, et arrondit 5 vers le haut.
- Une division peut ne jamais tomber juste. Donnez donc toujours le nombre de chiffres et l'arrondi, sinon le programme s'arrête avec une `ArithmeticException`.

### Deux pièges

**Le fichier : `pieges/Application.java`**

```java
import java.math.BigDecimal;

public class Application {

    public static void main(String[] args) {
        System.out.println(new BigDecimal(0.1));
        System.out.println(new BigDecimal("0.1"));

        BigDecimal x = new BigDecimal("2.0");
        BigDecimal y = new BigDecimal("2.00");
        System.out.println("equals : " + x.equals(y));
        System.out.println("compareTo : " + (x.compareTo(y) == 0));
    }
}
```

```bash
java pieges/Application.java
```

```text
0.1000000000000000055511151231257827021181583404541015625
0.1
equals : false
compareTo : true
```

1. **Créez-le toujours à partir d'un texte.** `new BigDecimal(0.1)`, sans guillemets, recopie l'erreur du `double`.
2. **Comparez avec `compareTo`.** `equals` trouve différents `2.0` et `2.00`, car ils n'ont pas le même nombre de chiffres.

`a.compareTo(b)` rend un nombre négatif si `a` est plus petit, 0 s'ils sont égaux, et un nombre positif si `a` est plus grand. On écrit donc `a.compareTo(b) > 0` pour dire `a > b`.

## 5. Les dates : `LocalDate`

**Le fichier : `dates/Application.java`**

```java
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Application {

    public static void main(String[] args) {
        LocalDate achat = LocalDate.parse("2026-01-31");
        System.out.println("Un mois après : " + achat.plusMonths(1));

        LocalDate limite = LocalDate.of(2026, 3, 15);
        System.out.println("Avant la limite : " + achat.isBefore(limite));
        System.out.println("Jours restants : " + ChronoUnit.DAYS.between(achat, limite));

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        System.out.println("Pour l'écran : " + achat.format(format));

        try {
            LocalDate.parse("2026-02-31");
        } catch (DateTimeException e) {
            System.out.println("Refusée : " + e.getMessage());
        }
    }
}
```

```bash
java dates/Application.java
```

```text
Un mois après : 2026-02-28
Avant la limite : true
Jours restants : 43
Pour l'écran : 31/01/2026
Refusée : Text '2026-02-31' could not be parsed: Invalid date 'FEBRUARY 31'
```

- Le 31 février est **refusé**, et un mois après le 31 janvier tombe bien le 28 février.
- `LocalDate.now()` donne la date du jour.
- Le format `2026-01-31`, année, mois, jour, est une norme internationale : personne ne peut confondre le mois et le jour. Gardez-le dans vos fichiers, et ne changez de format qu'à l'affichage.
- Dans `ofPattern`, `MM` est le mois et `mm` les minutes. La confusion est fréquente.

Vous croiserez aussi `java.util.Date` et `Calendar` dans du code ancien. Pour du nouveau code, prenez `java.time`.

## 6. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `NoSuchFileException` | Fichier absent du dossier de lancement | Afficher `toAbsolutePath()` |
| `MalformedInputException`, ou accents abîmés | Fichier enregistré dans un autre encodage | L'enregistrer en UTF-8 |
| Le premier texte lu n'est pas reconnu | Marque invisible au début, ajoutée par certains tableurs | Enregistrer en « UTF-8 » sans BOM |
| `ArithmeticException: Non-terminating decimal expansion` | Division sans arrondi | `divide(b, 2, RoundingMode.HALF_UP)` |
| Le total reste à zéro | `total.add(x);` sans ranger le résultat | `total = total.add(x);` |
| `DateTimeParseException` | Texte qui n'est pas au format `2026-01-31` | Donner un `DateTimeFormatter` à `parse` |

## 7. À vous de jouer

### Exercice 1 : l'addition partagée

Un repas coûte 100.00, partagé entre trois personnes. Calculez la part de chacune, arrondie au centime. Que vaut la somme des trois parts ? Qui paie la différence ?

<details>
<summary>Solution</summary>

```java
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Partage {

    public static void main(String[] args) {
        BigDecimal repas = new BigDecimal("100.00");
        BigDecimal trois = new BigDecimal("3");

        BigDecimal part = repas.divide(trois, 2, RoundingMode.HALF_UP);
        BigDecimal reste = repas.subtract(part.multiply(trois));

        System.out.println("Part : " + part);
        System.out.println("Il manque : " + reste);
        System.out.println("La dernière personne paie : " + part.add(reste));
    }
}
```

```text
Part : 33.33
Il manque : 0.01
La dernière personne paie : 33.34
```

`BigDecimal` ne supprime pas la question de l'arrondi. Il la rend visible, et c'est à vous de décider.

</details>

### Exercice 2 : lire un fichier imparfait

Voici un fichier comme on en reçoit dans la vraie vie :

**Le fichier : `depenses-a-verifier.csv`**

```text
2026-01-12;Ordinateurs;Informatique;4800.00

2026-02-31;Salon;Commercial;6200.00
2026-02-20;Écrans;Informatique;1500.50
2026-03-05;Brochures;Commercial;sept cents
2026-03-18;Forum emploi;RH
2026-03-20;Affiches;Commercial;80.00
```

Écrivez un programme qui lit ce fichier, ignore les lignes vides, garde les dépenses correctes, et signale chaque ligne incorrecte **avec son numéro**. Il affiche à la fin le total.

```text
2026-01-12 Ordinateurs (Informatique) : 4800.00
Ligne 3 ignorée, date incorrecte : 2026-02-31
2026-02-20 Écrans (Informatique) : 1500.50
Ligne 5 ignorée, montant incorrect : sept cents
Ligne 6 ignorée, 4 valeurs attendues, 3 trouvées
2026-03-20 Affiches (Commercial) : 80.00
Total : 6380.50
```

<details>
<summary>Indice</summary>

Une ligne vide compte aussi dans la numérotation : augmentez le numéro à chaque lecture. Placez le `try` **dans** la boucle, sinon la première erreur arrête tout.

</details>

<details>
<summary>Solution</summary>

```java
import java.math.BigDecimal;
import java.time.LocalDate;

public class Depense {
    private final LocalDate date;
    private final String libelle;
    private final String departement;
    private final BigDecimal montant;

    public Depense(LocalDate date, String libelle, String departement, BigDecimal montant) {
        if (montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montant incorrect : " + montant);
        }
        this.date = date;
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    @Override
    public String toString() {
        return date + " " + libelle + " (" + departement + ") : " + montant;
    }
}
```

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.LocalDate;

public class Application {

    static Depense lireLigne(String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 4) {
            throw new IllegalArgumentException("4 valeurs attendues, " + morceaux.length + " trouvées");
        }
        try {
            LocalDate date = LocalDate.parse(morceaux[0]);
            BigDecimal montant = new BigDecimal(morceaux[3]);
            return new Depense(date, morceaux[1], morceaux[2], montant);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("date incorrecte : " + morceaux[0], e);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("montant incorrect : " + morceaux[3], e);
        }
    }

    public static void main(String[] args) throws IOException {
        BigDecimal total = BigDecimal.ZERO;
        int numero = 0;

        try (BufferedReader lecteur = Files.newBufferedReader(
                Paths.get("depenses-a-verifier.csv"), StandardCharsets.UTF_8)) {
            String ligne = lecteur.readLine();
            while (ligne != null) {
                numero++;
                if (!ligne.trim().isEmpty()) {
                    try {
                        Depense depense = lireLigne(ligne);
                        System.out.println(depense);
                        total = total.add(depense.getMontant());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ligne " + numero + " ignorée, " + e.getMessage());
                    }
                }
                ligne = lecteur.readLine();
            }
        }
        System.out.println("Total : " + total);
    }
}
```

</details>

## 8. Vérifier ses acquis

1. Que rend `readLine()` à la fin du fichier ?
2. À quoi servent les parenthèses de `try (...)` ?
3. Pourquoi écrire `new BigDecimal("0.1")` avec des guillemets ?
4. Comment tester si un `BigDecimal` est plus grand qu'un autre ?
5. Quel format de date choisir dans un fichier ?

<details>
<summary>Réponses</summary>

1. `null`.
2. À fermer automatiquement ce que l'on a ouvert, même en cas d'erreur.
3. Sinon, on recopie l'erreur du `double`.
4. `a.compareTo(b) > 0`.
5. Année, mois, jour : `2026-01-31`.

</details>

## À retenir

- On ouvre un fichier dans `try (...)`, en UTF-8.
- L'argent se calcule avec `BigDecimal`, créé à partir d'un texte.
- Une date est un `LocalDate`, et non un texte.

**Module suivant :** [Maven, tests et projet final](../module-14/README.md). Vous allez terminer mini-budget, et prouver qu'il marche.
