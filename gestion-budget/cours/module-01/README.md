# Module 1 : prise en main de Java 25

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- tester une idée avec JShell ;
- lancer un fichier Java sans le compiler à part ;
- écrire un programme sans classe ni `static` ;
- savoir quand écrire un package et des imports ;
- importer un module entier en une ligne ;
- choisir une version de Java et essayer une fonctionnalité en preview.

**Vous débutez avec les streams ?** Le [module 0](../module-00/README.md) en explique les bases. Il sera utile à partir du module 5.

**Vous êtes sous Windows ?** La partie [Sous Windows](../../README.md#sous-windows) explique comment installer Java 25 et afficher les accents.

**Avant de commencer :** la commande `java -version` doit afficher une version 25. Pour l'exercice, il faut aussi Maven.

## 1. Le problème de départ

Voici le premier programme que l'on écrit en Java 8 :

```java
public class Classique {
    public static void main(String[] args) {
        System.out.println("Bonjour, Java 8 !");
    }
}
```

Pour afficher une phrase, il faut déjà écrire `public`, `class`, `static`, `void` et `String[]`. Il faut ensuite compiler avec `javac`, puis lancer avec `java`. C'est beaucoup de notions pour un débutant, et beaucoup de gestes pour un professionnel qui veut juste vérifier une idée.

## 2. Tester une idée avec JShell (Java 9)

JShell exécute chaque ligne dès que vous la validez. Lancez-le avec la commande `jshell` :

```text
jshell> int total(int prix, int mois) { return prix * mois; }
|  created method total(int,int)

jshell> total(350, 12)
$2 ==> 4200

jshell> var departements = List.of("RH", "Commercial")
departements ==> [RH, Commercial]

jshell> /exit
```

Le point-virgule final est facultatif, et les classes courantes comme `List` sont déjà importées. JShell range chaque résultat sans nom dans une variable, ici `$2`.

**À retenir :** JShell sert à essayer une méthode ou une API. Pour garder le code, passez à un fichier.

## 3. Lancer un fichier source directement (Java 11 et 22)

Depuis Java 11, la commande `java` accepte un fichier source :

```bash
java Classique.java
```

Java compile le programme en mémoire et ne crée pas de fichier `.class`.

Depuis Java 22, le programme peut utiliser d'autres fichiers. Voici deux classes du même package, chacune dans son fichier.

**Fichier 1, le calcul : `Calcul.java`**

```java
package io.github.batobad.module01;

public class Calcul {

    public static int total(int prix, int quantite) {
        return prix * quantite;
    }
}
```

**Fichier 2, le programme : `Facture.java`**

```java
package io.github.batobad.module01;

public class Facture {

    public static void main(String[] args) {
        System.out.println("Total : " + Calcul.total(1200, 4));
    }
}
```

La première ligne indique le package, c'est-à-dire le groupe auquel la classe appartient. Il correspond aux dossiers : `io.github.batobad.module01` se trouve dans `io/github/batobad/module01`. `Facture` et `Calcul` sont dans le même package, donc `Facture` utilise `Calcul` sans import.

Les deux fichiers sont [dans le dépôt](src/io/github/batobad/module01). Depuis le dossier `gestion-budget` :

```bash
java cours/module-01/src/io/github/batobad/module01/Facture.java
```

```text
Total : 4800
```

**À retenir :** ce mode convient aux scripts et aux essais. Une application livrée garde un outil de construction comme Maven.

## 4. Écrire un programme sans classe ni `static` (Java 25)

En Java 25, le programme de départ devient :

```java
void main() {
    IO.println("Bonjour, Java 25 !");
}
```

Ligne par ligne :

- `void main()` déclare la méthode que Java exécute au lancement. `void` signifie qu'elle ne renvoie aucun résultat.
- Les accolades `{` et `}` entourent les instructions à exécuter.
- `IO.println(...)` affiche un texte, puis passe à la ligne.

Trois choses ont changé par rapport à Java 8 :

- **La classe est implicite.** Java la crée à partir du nom du fichier. On parle de fichier source compact.
- **`main` est une méthode d'instance.** Les mots `public` et `static` et le paramètre `String[] args` deviennent facultatifs.
- **`IO.println` remplace `System.out.println`.** La classe `IO` propose aussi `IO.readln` pour lire une réponse au clavier.

### Et les imports ?

Le programme ci-dessus est complet : il ne lui manque aucun import. `IO` se trouve dans le package `java.lang`, comme `String` et `System`, et Java importe toujours ce package.

En général, les autres classes demandent un import. Voici un fichier `Echeance.java` avec ses imports écrits en entier :

```java
import java.time.LocalDate;
import java.util.List;

void main() {
    List<String> departements = List.of("Informatique", "Commercial", "RH");
    LocalDate echeance = LocalDate.of(2025, 12, 31);

    IO.println("Départements : " + departements);
    IO.println("Budget à rendre le " + echeance);
}
```

```text
Départements : [Informatique, Commercial, RH]
Budget à rendre le 2025-12-31
```

Chaque import indique où se trouve une classe : `LocalDate` est dans `java.time`, et `List` dans `java.util`.

Supprimez maintenant les deux lignes `import` et relancez `java Echeance.java` : le résultat est le même. Dans un fichier compact, Java importe automatiquement tout le module `java.base`, qui contient ces deux packages.

| Où écrivez-vous le code ? | `String`, `System`, `IO` | `List`, `LocalDate`, `Path` |
| --- | --- | --- |
| Fichier compact, sans classe | Aucun import | Import facultatif |
| Classe ordinaire | Aucun import | Import obligatoire |

**Conseil pour débuter :** écrivez les imports même quand ils sont facultatifs. Vous apprendrez où se trouve chaque classe, et votre code marchera encore si vous le placez dans une classe ordinaire.

### Et le package ?

> [!IMPORTANT]
> **Dans une application, chaque classe appartient à un package.** Il range le code et évite les conflits entre deux classes de même nom.
>
> **Un fichier sans classe ne peut pas avoir de package.** C'est une exception, réservée aux essais et aux petits scripts.

| | Fichier compact, sans classe | Classe ordinaire |
| --- | --- | --- |
| Package | Interdit | À écrire toujours |
| Import de `List`, `LocalDate`, etc. | Facultatif | Obligatoire |
| Usage | Essais, petits scripts | Applications |

Si vous ajoutez un package à un fichier compact, Java refuse de compiler :

```text
error: compact source file should not have package declaration
```

Voici `Echeance.java` transformé en classe ordinaire, avec son package :

```java
package io.github.batobad.module01;

import java.time.LocalDate;
import java.util.List;

public class Echeance {

    void main() {
        List<String> departements = List.of("Informatique", "Commercial", "RH");
        LocalDate echeance = LocalDate.of(2025, 12, 31);

        IO.println("Départements : " + departements);
        IO.println("Budget à rendre le " + echeance);
    }
}
```

**Pourquoi `io.github.batobad` ?** Par convention, un package commence par un nom de domaine écrit à l'envers, comme `com.google` ou `org.apache`. On évite ainsi que deux projets utilisent le même nom. Sans nom de domaine, on peut utiliser son compte GitHub : `batobad` est le compte qui publie ce cours, et `io.github` vient de l'adresse `github.io`. Dans vos projets, écrivez `io.github` suivi de votre propre identifiant, ou le domaine de votre entreprise.

L'ordre est toujours le même : le package, puis les imports, puis la classe. Le contenu de `main` n'a pas changé, mais les imports sont maintenant obligatoires.

```bash
java cours/module-01/src/io/github/batobad/module01/Echeance.java
```

**Pour les professionnels :** la méthode `main` d'instance marche donc aussi dans une classe ordinaire. Vous la retrouverez dans [`Application`](../../budget-moderne/src/main/java/io/github/batobad/budget/Application.java), dans `budget-moderne`.

## 5. Importer un module entier (Java 25)

Dans une classe ordinaire, une seule ligne peut remplacer une longue liste d'imports :

```java
import module java.base;
```

Elle importe tous les packages publics du module : `java.util`, `java.io`, `java.time`, etc. Votre propre code n'a pas besoin d'être organisé en modules.

Deux modules peuvent contenir le même nom. Ce programme ne compile pas :

```java
import module java.base;
import module java.desktop;

void main() {
    List<String> departements = List.of("RH", "Commercial");
    IO.println(departements);
}
```

```text
error: reference to List is ambiguous
```

Java hésite entre `java.util.List` et `java.awt.List`. Un import précis règle le problème, car il est prioritaire :

```java
import module java.base;
import module java.desktop;
import java.util.List;
```

**À retenir :** l'import de module est pratique pour les scripts et l'apprentissage. Dans une équipe, décidez ensemble : des imports précis montrent mieux d'où vient chaque classe.

## 6. Choisir une version de Java

Une nouvelle version de Java sort tous les six mois, en mars et en septembre. Certaines sont dites LTS : les fournisseurs les maintiennent pendant plusieurs années. Les plus récentes sont Java 17, 21 et 25.

| Situation | Choix conseillé |
| --- | --- |
| Application en production | La dernière LTS que vos outils prennent en charge |
| Apprentissage, essais | La LTS la plus récente, ici Java 25 |
| Découverte des nouveautés | La toute dernière version |

Avec Maven, la version visée se règle dans `pom.xml` :

```xml
<maven.compiler.release>25</maven.compiler.release>
```

Le compilateur refuse alors tout ce qui n'existe pas dans cette version.

### Les fonctionnalités en preview

Une fonctionnalité en preview est complète, mais elle peut encore changer ou disparaître. Elle est désactivée par défaut. Par exemple, Java 25 permet en preview de tester un `int` dans un `switch`. Enregistrez ce code dans `Validation.java` :

```java
void main() {
    int montant = 4800;
    String niveau = switch (montant) {
        case int m when m >= 5000 -> "à valider par la direction";
        case int m when m >= 1000 -> "à valider par le responsable";
        case int m -> "accepté";
    };
    IO.println(niveau);
}
```

`java Validation.java` échoue avec ce message :

```text
error: primitive patterns are a preview feature and are disabled by default.
```

Pour l'essayer, activez les previews :

```bash
java --enable-preview Validation.java
```

```text
à valider par le responsable
```

**À retenir :** essayez les previews, mais ne les mettez pas en production. Un programme compilé avec une preview ne fonctionne que sur cette version précise de Java.

## 7. À vous de jouer

Toutes les commandes se lancent depuis le dossier `gestion-budget`.

### Exercice 1 : passer le projet à Java 25

Dans `budget-java8/pom.xml`, remplacez `8` par `25` dans `maven.compiler.release`. Lancez `mvn verify` : les tests doivent toujours réussir, sans autre changement.

### Exercice 2 : écrire un script

Créez un fichier `Depenses.java` hors de `budget-java8`. Sans déclarer de classe, il lit `budget-java8/src/main/resources/depenses.csv` et affiche la date, le libellé et le département de chaque dépense. Les lignes vides et celles qui commencent par `#` sont ignorées.

Résultat attendu, pour les deux premières dépenses :

```text
Dépenses de l'entreprise
- 2025-01-06 : Ordinateurs portables (Informatique)
- 2025-01-10 : Hébergement cloud (Informatique)
```

<details>
<summary>Indice</summary>

`Files.readAllLines(Path.of("..."))` renvoie les lignes du fichier, et `ligne.split(";")` en sépare les colonnes. La méthode `main` peut déclarer `throws IOException`.

Les imports utiles sont `java.io.IOException`, `java.nio.file.Files` et `java.nio.file.Path`.

</details>

Solution : [Depenses.java](Depenses.java)

### Exercice 3 : simplifier `Application`

Dans la classe `Application` de `budget-java8` :

1. remplacez tous les imports par `import module java.base;` ;
2. transformez `public static void main(String[] args)` en `void main(String[] args)`. On garde `args`, car il contient la devise choisie ;
3. remplacez `System.out.println` par `IO.println`, et `System.out.print` par `IO.print`.

Lancez `mvn verify`, puis l'application. L'affichage doit être le même qu'avant.

## 8. Vérifier ses acquis

1. Quelle commande lance `Classique.java` sans utiliser `javac` ?
2. Pourquoi peut-on écrire `List.of(...)` sans import dans un fichier compact ?
3. Que faire si deux modules importés contiennent une classe `List` ?
4. Pourquoi éviter une fonctionnalité en preview en production ?
5. Un fichier compact peut-il avoir un package ?

<details>
<summary>Réponses</summary>

1. `java Classique.java`.
2. Un fichier compact importe automatiquement le module `java.base`.
3. Ajouter un import précis, par exemple `import java.util.List;`.
4. Elle peut changer ou disparaître, et le programme compilé ne marche que sur cette version de Java.
5. Non. Il faut alors écrire une classe ordinaire.

</details>

## Pour aller plus loin

- [JEP 512 : fichiers source compacts et `main` d'instance](https://openjdk.org/jeps/512)
- [JEP 511 : imports de modules](https://openjdk.org/jeps/511)
- [JEP 458 : lancer un programme de plusieurs fichiers](https://openjdk.org/jeps/458)
- [JEP 222 : JShell](https://openjdk.org/jeps/222)

**Module suivant :** [écrire du code plus clair](../module-02/README.md)
