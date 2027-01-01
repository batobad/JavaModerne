# Module 14 : Maven, tests et projet final

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- créer un projet Maven et comprendre son fichier `pom.xml` ;
- utiliser une bibliothèque écrite par d'autres ;
- écrire des tests qui vérifient votre code à votre place ;
- terminer mini-budget, une application complète.

**Avant de commencer :** faites le [module 13](../module-13/README.md).

## 1. Le problème de départ

Votre application marche. Puis vous changez une ligne dans `Rapport`. **Marche-t-elle encore ?** Pour le savoir, il faut la relancer et relire tout l'affichage, à chaque changement. Au bout de trois fois, plus personne ne le fait.

Autre difficulté : votre projet fonctionne dans IntelliJ, sur votre ordinateur. Une autre personne doit deviner la version de Java, les bibliothèques à télécharger et l'ordre des opérations.

Deux outils répondent à cela : **JUnit** vérifie le code, et **Maven** décrit et construit le projet.

## 2. Un projet que tout le monde sait construire : Maven

Maven demande de ranger chaque chose à sa place :

| Emplacement | Contenu |
| --- | --- |
| `pom.xml` | La description du projet |
| `src/main/java` | Le code de l'application |
| `src/test/java` | Le code qui vérifie l'application |
| `target` | Ce que Maven fabrique. On peut le supprimer sans risque |

Tous les projets Maven du monde ont cette forme. Quand vous en ouvrez un, vous savez déjà où regarder.

### Créer le projet dans IntelliJ

1. Choisissez **File > New > Project**, puis le langage **Java**, comme au module 1.
2. Donnez le nom `mini-budget-maven`. Sur la ligne **Build system**, choisissez cette fois **Maven**.
3. Dans **JDK**, choisissez la version 25.
4. Décochez **Add sample code**. Dans **Advanced Settings**, écrivez votre *GroupId*, par exemple `io.github.votrenom`.
5. Cliquez sur **Create**.

### Lire le `pom.xml`

Remplacez son contenu par celui-ci :

**Le fichier : `premier-test/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>io.github.batobad</groupId>
    <artifactId>mini-budget</artifactId>
    <version>1.0</version>

    <properties>
        <maven.compiler.release>25</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.14.5</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.15.0</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.6.1</version>
            </plugin>
        </plugins>
    </build>
</project>
```

- **`groupId`, `artifactId`, `version`** : qui, quoi, quelle version. Ces trois lignes identifient un projet dans le monde entier.
- **`properties`** : la version de Java et l'encodage des fichiers.
- **`dependencies`** : les bibliothèques à utiliser. Maven les télécharge tout seul. Ici, JUnit.
- **`<scope>test</scope>`** : JUnit sert seulement aux tests, et ne fait pas partie de l'application.
- **`build`** : la version des deux outils de Maven qui compilent le code et lancent les tests.

Après chaque changement du `pom.xml`, IntelliJ affiche une petite icône Maven en haut à droite de l'éditeur. **Cliquez dessus** pour qu'il en tienne compte. C'est l'oubli le plus fréquent.

## 3. Un code qui vérifie votre code : le test

Prenons une petite classe. Dans `src/main/java`, créez le package `minibudget`, puis :

**Le fichier : `premier-test/src/main/java/minibudget/Plafond.java`**

```java
package minibudget;

public class Plafond {
    private final int maximum;

    public Plafond(int maximum) {
        if (maximum < 0) {
            throw new IllegalArgumentException("Plafond négatif : " + maximum);
        }
        this.maximum = maximum;
    }

    /** Rend le montant dépassé, ou 0 si le total reste dans le plafond. */
    public int depassement(int total) {
        return total > maximum ? total - maximum : 0;
    }
}
```

Dans `src/test/java`, créez le même package `minibudget`, puis :

**Le fichier : `premier-test/src/test/java/minibudget/PlafondTest.java`**

```java
package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlafondTest {
    private Plafond plafond;

    @BeforeEach
    void preparer() {
        plafond = new Plafond(6000);
    }

    @Test
    void sousLePlafond() {
        assertEquals(0, plafond.depassement(5000));
    }

    @Test
    void auDessusDuPlafond() {
        assertEquals(980, plafond.depassement(6980));
    }

    @Test
    void exactementAuPlafond() {
        assertEquals(0, plafond.depassement(6000));
    }

    @Test
    void plafondNegatifRefuse() {
        try {
            new Plafond(-1);
        } catch (IllegalArgumentException e) {
            assertEquals("Plafond négatif : -1", e.getMessage());
            return;
        }
        fail("Un plafond négatif doit être refusé");
    }
}
```

- **`@Test`** marque une méthode que JUnit doit lancer. Pas besoin de `main`.
- **`assertEquals(attendu, obtenu)`** compare deux valeurs. Si elles sont différentes, le test échoue. La valeur **attendue** vient en premier.
- **`@BeforeEach`** marque une méthode lancée avant **chaque** test. Chacun part ainsi d'un objet neuf, et ne dépend pas des autres.
- **`fail`** fait échouer le test. Dans le dernier, on n'y arrive que si aucune exception n'est venue.
- **`import static`** permet d'écrire `assertEquals` sans le nom de sa classe.

### Lancer les tests

**Dans IntelliJ :** cliquez sur le triangle vert à côté de `class PlafondTest`. Une coche verte apparaît pour chaque test réussi.

**Avec Maven,** qui compile tout, lance tous les tests, puis fabrique l'application :

- dans IntelliJ, ouvrez la fenêtre **Maven** à droite, puis **Lifecycle**, et double-cliquez sur **verify** ;
- dans le terminal, si vous avez [installé Maven](https://maven.apache.org/install.html) :

```bash
mvn verify
```

La fin de l'affichage doit contenir :

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

La première fois, Maven télécharge ses outils. Il lui faut donc une connexion à Internet.

### Voir un test échouer

Un test que l'on n'a jamais vu échouer ne prouve rien. Dans `Plafond`, remplacez `total - maximum` par `total`, puis relancez :

```text
[ERROR]   PlafondTest.auDessusDuPlafond:24 expected: <980> but was: <6980>
[ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

JUnit donne le test, la ligne, la valeur attendue, 980, et la valeur obtenue, 6980. Maven refuse de construire l'application. Remettez la bonne ligne, et le vert revient.

**Ce qui change :** vérifier l'application entière prend quelques secondes et un clic. On peut donc modifier le code sans peur.

### Que faut-il tester ?

- Le cas normal.
- **Les limites :** zéro, une liste vide, une valeur exactement égale au plafond.
- Les erreurs : une valeur interdite est-elle bien refusée ?
- **Chaque bug trouvé.** Écrivez d'abord un test qui échoue à cause de lui, puis corrigez. Il ne reviendra plus.

Il est inutile de tester un simple `getMontant()`.

## 4. Livrer l'application : le `.jar`

`mvn verify` a fabriqué `target/mini-budget-1.0.jar`. Un **jar** est une archive qui contient vos classes compilées. On peut le donner à quelqu'un qui a seulement Java.

Pour le lancer, on indique à Java **où chercher les classes** : c'est le **classpath**, avec l'option `-cp`. On donne ensuite le nom complet de la classe à démarrer. Avec le projet final que vous allez écrire :

```bash
java -cp target/mini-budget-1.0.jar minibudget.Application depenses.csv
```

`ClassNotFoundException` ou « *Could not find or load main class* » veulent presque toujours dire que le classpath ou le nom de la classe est incorrect.

## 5. Le projet final

Vous avez tout ce qu'il faut pour terminer mini-budget.

**Le programme demandé :**

1. Il lit un fichier de dépenses, dont le nom est donné au lancement.
2. Il ignore les lignes vides. À la première ligne incorrecte, il s'arrête et affiche son numéro avec la raison.
3. Il affiche le total par département, par ordre alphabétique, puis le total général.
4. Il signale chaque dépassement de plafond : 12000 pour Informatique, 6000 pour Commercial, 2000 pour RH.
5. Il contient au moins cinq tests.

Avec le fichier `depenses.csv` du module 13, il affiche :

```text
Commercial        6980.25
Informatique      6300.50
RH                 120.00
Total            13400.75
Commercial dépasse son plafond de 980.25
```

Avec un fichier qui contient une date impossible à la ligne 3 :

```text
Ligne 3 : date incorrecte : 2026-02-31
```

**Une organisation possible :**

| Classe | Son seul travail |
| --- | --- |
| `modele.Depense` | Décrire une dépense, et refuser les valeurs incorrectes |
| `LecteurDepenses` | Transformer des lignes de texte en dépenses |
| `LigneInvalideException` | Dire quelle ligne est incorrecte, et pourquoi |
| `Rapport` | Calculer les totaux et les dépassements, sans rien afficher |
| `Application` | Relier les autres, et afficher |

**Avancez par étapes.** Écrivez `Depense` et ses tests, puis `Rapport` et ses tests, puis la lecture. Terminez par `Application`. Lancez les tests après chaque étape.

<details>
<summary>Indice 1 : comment tester la lecture sans fichier ?</summary>

Séparez deux méthodes : l'une ouvre le fichier, l'autre reçoit un `BufferedReader`. Dans un test, `new BufferedReader(new StringReader("..."))` lit un simple texte comme si c'était un fichier.

</details>

<details>
<summary>Indice 2 : comment comparer deux montants dans un test ?</summary>

`assertEquals` utilise `equals`, qui distingue `2.0` et `2.00`. Écrivez le montant attendu avec le même nombre de chiffres après la virgule que dans le calcul.

</details>

<details>
<summary>Solution complète</summary>

Tous les fichiers sont dans le dossier [`mini-budget`](mini-budget). Le `pom.xml` est celui de la partie 2.

```java
package minibudget.modele;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Une dépense d'un département. Elle ne change plus après sa création. */
public class Depense {
    private final LocalDate date;
    private final String libelle;
    private final String departement;
    private final BigDecimal montant;

    public Depense(LocalDate date, String libelle, String departement, BigDecimal montant) {
        if (libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("libellé absent");
        }
        if (departement.trim().isEmpty()) {
            throw new IllegalArgumentException("département absent");
        }
        if (montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montant incorrect : " + montant);
        }
        this.date = date;
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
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
package minibudget;

/** Une ligne du fichier ne peut pas être lue. */
public class LigneInvalideException extends RuntimeException {

    public LigneInvalideException(int numero, String raison, Throwable cause) {
        super("Ligne " + numero + " : " + raison, cause);
    }
}
```

```java
package minibudget;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import minibudget.modele.Depense;

public class LecteurDepenses {

    public List<Depense> lire(Path fichier) throws IOException {
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            return lire(lecteur);
        }
    }

    public List<Depense> lire(BufferedReader lecteur) throws IOException {
        List<Depense> depenses = new ArrayList<>();
        int numero = 0;
        String ligne = lecteur.readLine();
        while (ligne != null) {
            numero++;
            if (!ligne.trim().isEmpty()) {
                depenses.add(lireLigne(numero, ligne));
            }
            ligne = lecteur.readLine();
        }
        return depenses;
    }

    private Depense lireLigne(int numero, String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 4) {
            String raison = "4 valeurs attendues, " + morceaux.length + " trouvées";
            throw new LigneInvalideException(numero, raison, null);
        }
        try {
            LocalDate date = LocalDate.parse(morceaux[0]);
            BigDecimal montant = new BigDecimal(morceaux[3]);
            return new Depense(date, morceaux[1], morceaux[2], montant);
        } catch (DateTimeException e) {
            throw new LigneInvalideException(numero, "date incorrecte : " + morceaux[0], e);
        } catch (NumberFormatException e) {
            throw new LigneInvalideException(numero, "montant incorrect : " + morceaux[3], e);
        } catch (IllegalArgumentException e) {
            throw new LigneInvalideException(numero, e.getMessage(), e);
        }
    }
}
```

```java
package minibudget;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import minibudget.modele.Depense;

/** Les calculs de mini-budget. Cette classe n'affiche rien. */
public class Rapport {
    private final List<Depense> depenses;

    public Rapport(List<Depense> depenses) {
        this.depenses = depenses;
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (Depense depense : depenses) {
            total = total.add(depense.getMontant());
        }
        return total;
    }

    public Map<String, BigDecimal> totalParDepartement() {
        Map<String, BigDecimal> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            BigDecimal dejaVu = totaux.getOrDefault(departement, BigDecimal.ZERO);
            totaux.put(departement, dejaVu.add(depense.getMontant()));
        }
        return totaux;
    }

    /** Rend seulement les départements qui dépassent leur plafond, avec le montant dépassé. */
    public Map<String, BigDecimal> depassements(Map<String, BigDecimal> plafonds) {
        Map<String, BigDecimal> resultat = new TreeMap<>();
        for (Map.Entry<String, BigDecimal> ligne : totalParDepartement().entrySet()) {
            BigDecimal plafond = plafonds.getOrDefault(ligne.getKey(), BigDecimal.ZERO);
            if (ligne.getValue().compareTo(plafond) > 0) {
                resultat.put(ligne.getKey(), ligne.getValue().subtract(plafond));
            }
        }
        return resultat;
    }
}
```

```java
package minibudget;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import minibudget.modele.Depense;

public class Application {
    private static final Map<String, BigDecimal> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", new BigDecimal("12000.00"));
        PLAFONDS.put("Commercial", new BigDecimal("6000.00"));
        PLAFONDS.put("RH", new BigDecimal("2000.00"));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Indiquez le fichier des dépenses, par exemple depenses.csv");
            return;
        }
        try {
            List<Depense> depenses = new LecteurDepenses().lire(Paths.get(args[0]));
            afficher(new Rapport(depenses));
        } catch (NoSuchFileException e) {
            System.out.println("Fichier introuvable : " + e.getMessage());
        } catch (LigneInvalideException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void afficher(Rapport rapport) {
        for (Map.Entry<String, BigDecimal> ligne : rapport.totalParDepartement().entrySet()) {
            System.out.println(String.format("%-14s %10s", ligne.getKey(), ligne.getValue()));
        }
        System.out.println(String.format("%-14s %10s", "Total", rapport.total()));

        for (Map.Entry<String, BigDecimal> ligne : rapport.depassements(PLAFONDS).entrySet()) {
            System.out.println(ligne.getKey() + " dépasse son plafond de " + ligne.getValue());
        }
    }
}
```

```java
package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import minibudget.modele.Depense;

class RapportTest {
    private Rapport rapport;

    @BeforeEach
    void preparer() {
        rapport = new Rapport(List.of(
            depense("Salon", "Commercial", "6200.00"),
            depense("Écrans", "Informatique", "1500.50"),
            depense("Brochures", "Commercial", "780.25")
        ));
    }

    @Test
    void additionneToutesLesDepenses() {
        assertEquals(new BigDecimal("8480.75"), rapport.total());
    }

    @Test
    void regroupeParDepartement() {
        Map<String, BigDecimal> totaux = rapport.totalParDepartement();
        assertEquals(2, totaux.size());
        assertEquals(new BigDecimal("6980.25"), totaux.get("Commercial"));
    }

    @Test
    void signaleSeulementLesDepassements() {
        Map<String, BigDecimal> plafonds = new HashMap<>();
        plafonds.put("Commercial", new BigDecimal("6000.00"));
        plafonds.put("Informatique", new BigDecimal("1500.50"));

        Map<String, BigDecimal> depassements = rapport.depassements(plafonds);
        assertEquals(1, depassements.size());
        assertEquals(new BigDecimal("980.25"), depassements.get("Commercial"));
    }

    @Test
    void accepteUneListeVide() {
        Rapport vide = new Rapport(List.of());
        assertEquals(BigDecimal.ZERO, vide.total());
        assertEquals(0, vide.totalParDepartement().size());
    }

    private static Depense depense(String libelle, String departement, String montant) {
        return new Depense(LocalDate.of(2026, 1, 12), libelle, departement, new BigDecimal(montant));
    }
}
```

```java
package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import minibudget.modele.Depense;

class LecteurDepensesTest {

    @Test
    void litUneDepenseEtIgnoreLesLignesVides() throws IOException {
        List<Depense> depenses = lire("\n2026-02-20;Écrans;Informatique;1500.50\n\n");
        assertEquals(1, depenses.size());
        assertEquals("Écrans", depenses.get(0).getLibelle());
        assertEquals(new BigDecimal("1500.50"), depenses.get(0).getMontant());
    }

    @Test
    void donneLeNumeroDeLaLigneIncorrecte() throws IOException {
        verifierRefus("\n2026-02-31;Salon;Commercial;6200.00", "Ligne 2 : date incorrecte : 2026-02-31");
    }

    @Test
    void refuseUnMontantNegatif() throws IOException {
        verifierRefus("2026-02-03;Salon;Commercial;-5.00", "Ligne 1 : montant incorrect : -5.00");
    }

    @Test
    void refuseUneLigneIncomplete() throws IOException {
        verifierRefus("2026-03-18;Forum emploi;RH", "Ligne 1 : 4 valeurs attendues, 3 trouvées");
    }

    private static void verifierRefus(String texte, String messageAttendu) throws IOException {
        try {
            lire(texte);
        } catch (LigneInvalideException e) {
            assertEquals(messageAttendu, e.getMessage());
            return;
        }
        fail("La ligne aurait dû être refusée");
    }

    private static List<Depense> lire(String texte) throws IOException {
        return new LecteurDepenses().lire(new BufferedReader(new StringReader(texte)));
    }
}
```


`Rapport` calcule sans rien afficher : c'est pour cela qu'on peut le tester. `Application` affiche et ne calcule rien.

**Pour lancer l'application dans IntelliJ,** il faut lui donner le nom du fichier. Ouvrez le menu à côté du triangle vert, choisissez **Edit Configurations**, et écrivez `depenses.csv` dans **Program arguments**. Placez `depenses.csv` à la racine du projet, à côté de `pom.xml`.

</details>

### Aller plus loin

- Ajoutez les trois sortes de dépenses du module 10, avec une première colonne `ACHAT`, `ABONNEMENT` ou `NOTE_DE_FRAIS`.
- Lisez aussi les plafonds dans un fichier.
- Écrivez le rapport dans un fichier, en plus de l'écran.

## 6. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `package org.junit.jupiter.api does not exist` | `pom.xml` non rechargé, ou test placé dans `src/main/java` | Cliquer sur l'icône Maven, vérifier le dossier |
| `mvn` n'est pas reconnu | Maven n'est pas installé dans le terminal | Utiliser la fenêtre Maven d'IntelliJ |
| `release version 25 not supported` | Maven utilise un JDK plus ancien | Vérifier avec `mvn -version`, et corriger `JAVA_HOME` |
| `Tests run: 0`, ou test ignoré | Nom de classe qui ne finit pas par `Test`, ou `@Test` oublié | Corriger le nom ou ajouter `@Test` |
| `Could not transfer artifact` | Pas de connexion au moment du téléchargement | Se connecter et relancer |

`JAVA_HOME` est un réglage de votre système qui indique où se trouve le JDK.

## 7. Vérifier ses acquis

1. Où place-t-on le code de l'application ? Et les tests ?
2. À quoi sert une `dependency` ?
3. Dans quel ordre écrit-on les deux valeurs d'`assertEquals` ?
4. Quand la méthode marquée `@BeforeEach` est-elle lancée ?
5. Qu'est-ce que le classpath ?

<details>
<summary>Réponses</summary>

1. Dans `src/main/java`, et les tests dans `src/test/java`.
2. À indiquer une bibliothèque que Maven doit télécharger et ajouter au projet.
3. La valeur attendue, puis la valeur obtenue.
4. Avant chaque test.
5. La liste des endroits où Java cherche les classes.

</details>

## À retenir

- Maven décrit le projet dans `pom.xml`. N'importe qui peut le construire avec `mvn verify`.
- Un test vérifie le code en quelques secondes, et protège contre le retour d'un bug.
- Séparer le calcul de l'affichage rend le code facile à tester.

## Et maintenant ?

**Bravo, vous connaissez les bases de Java.** Vous savez écrire une application complète, la protéger et la vérifier.

La suite s'appelle [JavaModerne](../../gestion-budget/README.md#suivre-le-cours). Ce cours reprend une application de budget semblable à la vôtre, et la modernise pas à pas avec les nouveautés du langage. Vous comprendrez alors quelle difficulté chacune résout, car vous l'aurez déjà rencontrée ici.
