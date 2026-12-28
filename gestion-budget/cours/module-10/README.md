# Module 10 : migrer une application existante

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- préparer le passage d'une application de Java 8 à Java 25 ;
- trouver les problèmes avec `jdeps` et `jdeprscan` ;
- corriger les cinq blocages les plus courants ;
- avancer version par version, avec des tests ;
- automatiser une partie du travail avec OpenRewrite.

**Avant de commencer :** faites le [module 9](../module-09/README.md). Sous Windows, lisez aussi [Sous Windows](../../README.md#sous-windows).

Tout le code est dans [le dossier src](src/io/github/batobad/module10) :

```text
io/github/batobad/module10
├── ancien       du code Java 8, qui pose problème en Java 25
└── moderne      le même travail, écrit pour Java 25
```

## 1. Le problème de départ

Beaucoup d'entreprises utilisent encore Java 8. La bonne nouvelle : le code écrit avec les API publiques de Java fonctionne presque toujours en Java 25, sans changement. Les blocages viennent surtout de trois sources :

- des **bibliothèques trop anciennes** ;
- du code qui utilise l'**intérieur du JDK** ;
- des **éléments retirés** de Java.

### Deux travaux à ne pas mélanger

| Migrer | Moderniser |
| --- | --- |
| Faire **fonctionner** le même code avec Java 25 | **Réécrire** le code avec les nouveautés |
| Se fait en premier | Se fait ensuite, petit à petit |

> [!IMPORTANT]
> Si vous faites les deux en même temps et qu'un test échoue, vous ne saurez pas pourquoi. Migrez d'abord, modernisez après.

## 2. La méthode, étape par étape

1. **Vérifiez vos tests.** Ce sont eux qui diront si l'application marche encore. S'il en manque, écrivez-en pour les parties importantes.
2. **Mettez à jour les outils :** Maven et ses plugins, ou Gradle, et votre éditeur.
3. **Mettez à jour les bibliothèques**, en restant encore en Java 8 quand c'est possible.
4. **Analysez le code** avec `jdeps` et `jdeprscan`.
5. **Montez de version** par étapes : 11, 17, 21, puis 25. Lancez les tests à chaque étape.
6. **Essayez l'application en vrai** avant de la livrer.

Les versions 11, 17, 21 et 25 sont des versions **LTS**, maintenues longtemps. Il est inutile de s'arrêter sur les autres.

Tenez un journal. Il servira pour l'application suivante :

| Version | Problème | Correction |
| --- | --- | --- |
| 11 | `javax.xml.bind` introuvable | Remplacé par `java.util.Base64` |

## 3. Du code Java 8 qui pose problème

Compilons le dossier `ancien` **pour Java 8**, avec le JDK 25. L'option `--release 8` le permet. Depuis le dossier `gestion-budget` :

```bash
javac --release 8 -d target/module-10 cours/module-10/src/io/github/batobad/module10/ancien/Empreinte.java cours/module-10/src/io/github/batobad/module10/ancien/LecturePrivee.java cours/module-10/src/io/github/batobad/module10/ancien/Arret.java cours/module-10/src/io/github/batobad/module10/ancien/Export.java cours/module-10/src/io/github/batobad/module10/ancien/Archive.java
```

Des avertissements s'affichent, mais la compilation réussit. Nous avons maintenant une « vieille application » à lancer avec Java 25.

### Problème 1 : une API retirée (Java 11)

**Avant : `ancien/Empreinte.java`**

```java
package io.github.batobad.module10.ancien;

import java.nio.charset.StandardCharsets;
import javax.xml.bind.DatatypeConverter;

public class Empreinte {

    public static void main(String[] args) {
        byte[] octets = "D001".getBytes(StandardCharsets.UTF_8);
        System.out.println(DatatypeConverter.printBase64Binary(octets));
    }
}
```

```bash
java -cp target/module-10 io.github.batobad.module10.ancien.Empreinte
```

```text
Exception in thread "main" java.lang.NoClassDefFoundError: javax/xml/bind/DatatypeConverter
```

Java 11 a retiré les modules Java EE, dont `javax.xml.bind`. Ici, `Base64` fait le même travail, et existe déjà en Java 8 :

**Après : `moderne/Empreinte.java`**

```java
package io.github.batobad.module10.moderne;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Empreinte {

    void main() {
        byte[] octets = "D001".getBytes(StandardCharsets.UTF_8);
        IO.println(Base64.getEncoder().encodeToString(octets));
    }
}
```

```bash
java cours/module-10/src/io/github/batobad/module10/moderne/Empreinte.java
```

```text
RDAwMQ==
```

Si votre application lit vraiment du XML avec JAXB, ne réécrivez pas tout : ajoutez JAXB comme bibliothèque dans le `pom.xml`. Attention, dans les versions récentes, le package s'appelle `jakarta.xml.bind`.

### Problème 2 : lire l'intérieur du JDK (Java 17)

**Avant : `ancien/LecturePrivee.java`**

```java
package io.github.batobad.module10.ancien;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class LecturePrivee {

    public static void main(String[] args) throws Exception {
        List<String> depenses = new ArrayList<>(20);
        Field champ = ArrayList.class.getDeclaredField("elementData");
        champ.setAccessible(true);
        Object[] cases = (Object[]) champ.get(depenses);
        System.out.println("Places réservées : " + cases.length);
    }
}
```

```bash
java -cp target/module-10 io.github.batobad.module10.ancien.LecturePrivee
```

```text
Exception in thread "main" java.lang.reflect.InaccessibleObjectException: Unable to make field transient java.lang.Object[] java.util.ArrayList.elementData accessible: module java.base does not "opens java.util" to unnamed module
```

Ce code lit un champ privé d'`ArrayList`. Java 8 laissait faire. Depuis Java 17, l'accès est fermé.

- **La vraie correction :** ne plus dépendre d'un détail interne. Ici, le programme n'a pas besoin de cette valeur.
- **Si l'erreur vient d'une bibliothèque :** mettez-la à jour.
- **En attendant :** l'option `--add-opens` rouvre l'accès. Notez-la dans votre journal, pour l'enlever ensuite.

```bash
java --add-opens java.base/java.util=ALL-UNNAMED -cp target/module-10 io.github.batobad.module10.ancien.LecturePrivee
```

```text
Places réservées : 20
```

### Problème 3 : arrêter un thread de force (Java 20)

**Avant : `ancien/Arret.java`**

```java
package io.github.batobad.module10.ancien;

public class Arret {

    public static void main(String[] args) {
        Thread calcul = new Thread(() -> {
            while (true) {
                Thread.yield();
            }
        });
        calcul.setDaemon(true);
        calcul.start();
        calcul.stop();
        System.out.println("Calcul arrêté");
    }
}
```

```bash
java -cp target/module-10 io.github.batobad.module10.ancien.Arret
```

```text
Exception in thread "main" java.lang.UnsupportedOperationException
```

`stop()` pouvait laisser des données à moitié écrites. Depuis Java 20, la méthode lance toujours une exception. On demande maintenant au thread de s'arrêter, et il choisit le bon moment :

**Après : `moderne/Arret.java`**

```java
package io.github.batobad.module10.moderne;

public class Arret {

    void main() throws InterruptedException {
        Thread calcul = Thread.ofVirtual().start(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.yield();
            }
        });
        calcul.interrupt();
        calcul.join();
        IO.println("Calcul arrêté");
    }
}
```

```bash
java cours/module-10/src/io/github/batobad/module10/moderne/Arret.java
```

```text
Calcul arrêté
```

### Problème 4 : `finalize` (dépréciée)

**Avant : `ancien/Export.java`**

```java
package io.github.batobad.module10.ancien;

public class Export {

    public static void main(String[] args) {
        Export export = new Export();
        System.out.println("Export en cours");
    }

    @Override
    protected void finalize() {
        System.out.println("Export fermé");
    }
}
```

```bash
java -cp target/module-10 io.github.batobad.module10.ancien.Export
```

```text
Export en cours
```

« Export fermé » ne s'affiche pas. Java n'a jamais garanti que `finalize` serait appelée. Elle est dépréciée, et sera retirée un jour. `AutoCloseable` et `try` ferment à coup sûr :

**Après : `moderne/Export.java`**

```java
package io.github.batobad.module10.moderne;

public class Export implements AutoCloseable {

    void main() {
        try (Export export = new Export()) {
            IO.println("Export en cours");
        }
    }

    @Override
    public void close() {
        IO.println("Export fermé");
    }
}
```

```bash
java cours/module-10/src/io/github/batobad/module10/moderne/Export.java
```

```text
Export en cours
Export fermé
```

### Problème 5 : les bibliothèques

C'est souvent le plus long. Cette commande de Maven liste les nouvelles versions disponibles :

```bash
mvn versions:display-dependency-updates
```

Par exemple, Spring Boot 3 demande au moins Java 17. Ses packages `javax`, comme `javax.persistence`, sont devenus `jakarta`.

### Les autres changements à connaître

| Changement | Version | Que faire |
| --- | --- | --- |
| JavaFX n'est plus dans le JDK | 11 | L'ajouter comme bibliothèque |
| Le ramasse-miettes CMS est retiré | 14 | Enlever son option de la commande, G1 le remplace |
| Le moteur JavaScript Nashorn est retiré | 15 | Utiliser GraalJS, ou s'en passer |
| UTF-8 devient l'encodage par défaut | 18 | Indiquer l'encodage pour lire les anciens fichiers |
| `sun.misc.Unsafe` affiche des avertissements | 24 | Mettre à jour la bibliothèque concernée |
| Le Security Manager est désactivé | 24 | Isoler l'application autrement, par exemple avec un conteneur |

> [!NOTE]
> Depuis Java 9, certaines dates et certains montants s'écrivent un peu autrement selon la langue. Si un test compare un texte affiché, il peut échouer sans que le calcul soit faux.

## 4. Analyser sans lancer : `jdeprscan` et `jdeps`

Attendre une erreur en production n'est pas une méthode. Ces deux outils du JDK lisent les classes compilées.

**`jdeprscan`** cherche les API dépréciées ou retirées :

```bash
jdeprscan --release 25 target/module-10
```

```text
error: cannot find class javax/xml/bind/DatatypeConverter
class io/github/batobad/module10/ancien/Archive uses deprecated method java/lang/Integer::<init>(I)V
class io/github/batobad/module10/ancien/Arret uses deprecated method java/lang/Thread::stop()V (forRemoval=true)
class io/github/batobad/module10/ancien/Export overrides deprecated method java/lang/Object::finalize()V (forRemoval=true)
```

`forRemoval=true` veut dire « sera retiré ». Traitez ces lignes en premier.

**`jdeps`** montre de quoi dépend le code. Avec `--missing-deps`, il liste ce qui manque :

```bash
jdeps --missing-deps target/module-10
```

```text
   io.github.batobad.module10.ancien.Archive          -> javax.xml.bind.DatatypeConverter                   not found
   io.github.batobad.module10.ancien.Empreinte        -> javax.xml.bind.DatatypeConverter                   not found
```

Avec `--jdk-internals`, il cherche les classes internes du JDK, comme `sun.misc.Unsafe`.

> [!IMPORTANT]
> Aucun outil ne voit tout. `LecturePrivee` n'apparaît dans **aucune** des deux listes : le champ est cherché par son nom, pendant l'exécution. Seul un test qui lance vraiment ce code peut trouver le problème.

## 5. Automatiser : OpenRewrite

[OpenRewrite](https://docs.openrewrite.org) est un outil gratuit qui modifie le code à votre place, avec des recettes. Il ne fait pas partie du JDK. Lisez la licence des recettes avant de l'utiliser en entreprise.

La recette `UpgradeToJava25` change la version dans le `pom.xml`, remplace des API retirées et modernise une partie du code. Vous l'essaierez dans l'exercice 3.

**Trois précautions :**

1. Enregistrez votre travail dans Git avant de lancer l'outil.
2. Relisez toutes les modifications.
3. Lancez les tests.

Cette recette migre **et** modernise. Sur une grosse application, avancez plutôt par étapes, avec `UpgradeToJava11`, `UpgradeToJava17`, puis `UpgradeToJava21`.

## 6. À vous de jouer

Vous avez déjà modifié `budget-java8` dans les modules précédents. Repartez donc d'une copie neuve. Placez-vous dans un dossier **en dehors** du projet :

```text
git clone https://github.com/batobad/JavaModerne.git migration
cd migration/gestion-budget
```

### Exercice 1 : monter version par version

1. Compilez `budget-java8`, puis analysez `budget-java8/target/classes` avec `jdeprscan` et `jdeps --missing-deps`.
2. Lancez les tests pour Java 11, 17, 21, puis 25, sans modifier le `pom.xml`.
3. Tenez votre journal.

<details>
<summary>Indice</summary>

L'option `"-Dmaven.compiler.release=11"` remplace la version écrite dans le `pom.xml`, le temps d'une commande.

</details>

<details>
<summary>Solution</summary>

```bash
mvn -pl budget-java8 clean verify
jdeprscan --release 25 budget-java8/target/classes
jdeps --missing-deps budget-java8/target/classes
mvn -pl budget-java8 clean verify "-Dmaven.compiler.release=11"
mvn -pl budget-java8 clean verify "-Dmaven.compiler.release=17"
mvn -pl budget-java8 clean verify "-Dmaven.compiler.release=21"
mvn -pl budget-java8 clean verify "-Dmaven.compiler.release=25"
```

Les outils ne signalent rien, et les 10 tests réussissent à chaque étape. L'application n'utilise que des API publiques : la migration se résume à changer un nombre dans le `pom.xml`.

**Attention :** ici, les tests tournent toujours avec le JDK 25. Pour une vraie application, installez aussi le JDK de la version que vous livrez, et lancez les tests avec lui.

</details>

### Exercice 2 : réparer `Archive`

Revenez dans votre projet habituel. Le programme [Archive](src/io/github/batobad/module10/ancien/Archive.java) ne marche plus en Java 25. Trouvez ses deux problèmes avec les outils, puis écrivez `moderne/Archive.java`.

<details>
<summary>Indice</summary>

Java 17 a ajouté la classe `java.util.HexFormat`, pour lire et écrire en hexadécimal.

</details>

<details>
<summary>Solution</summary>

`DatatypeConverter` n'existe plus, et `new Integer(...)` est déprécié : un simple `int` suffit.

```java
package io.github.batobad.module10.moderne;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class Archive {

    void main() {
        byte[] code = HexFormat.of().parseHex("44303031");
        int taille = code.length;
        IO.println(new String(code, StandardCharsets.UTF_8) + " : " + taille + " octets");
    }
}
```

Résultat : `D001 : 4 octets`.

</details>

### Exercice 3 : laisser faire OpenRewrite

Dans la copie neuve, lancez la recette pour Java 25 sur `budget-java8`. Regardez les changements avec `git diff`, puis lancez les tests. Quelles modifications garderiez-vous ?

<details>
<summary>Solution</summary>

```bash
mvn -pl budget-java8 org.openrewrite.maven:rewrite-maven-plugin:run "-Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-migrate-java:RELEASE" "-Drewrite.activeRecipes=org.openrewrite.java.migrate.UpgradeToJava25"
git diff
mvn -pl budget-java8 verify
```

La première exécution télécharge beaucoup de fichiers. L'outil modifie par exemple quatre fichiers :

- la version passe de 8 à 25 dans le `pom.xml` ;
- `System.out.println` devient `IO.println` ;
- `instanceof` utilise les patterns du module 4 ;
- `get(size() - 1)` devient `getLast()`, vu au module 5.

Les 10 tests réussissent. En revanche, l'outil n'a créé ni record, ni interface `sealed`. Il change l'écriture, pas la conception : ce travail reste le vôtre.

</details>

## 7. Vérifier ses acquis

1. Pourquoi migrer avant de moderniser ?
2. Que signifie `forRemoval=true` ?
3. Par quoi remplacer `Thread.stop()` ?
4. `jdeps` et `jdeprscan` trouvent-ils tous les problèmes ?
5. À quoi sert `--add-opens`, et pourquoi l'enlever ensuite ?

<details>
<summary>Réponses</summary>

1. Pour savoir d'où vient un problème si un test échoue.
2. L'élément sera retiré d'une future version de Java.
3. Par `interrupt()`, que le thread vérifie lui-même.
4. Non. Ils ne voient pas ce qui est cherché par son nom pendant l'exécution. Il faut des tests.
5. À rouvrir l'accès à une partie interne du JDK. C'est provisoire : cette partie peut changer à chaque version.

</details>

## Pour aller plus loin

- [Guide de migration d'Oracle vers Java 25](https://docs.oracle.com/en/java/javase/25/migrate/)
- [JEP 320 : retrait des modules Java EE](https://openjdk.org/jeps/320)
- [JEP 403 : fermeture de l'intérieur du JDK](https://openjdk.org/jeps/403)
- [JEP 421 : finalisation dépréciée](https://openjdk.org/jeps/421)
- [JEP 486 : Security Manager désactivé](https://openjdk.org/jeps/486)

**Module suivant :** [sujets avancés](../module-11/README.md)
