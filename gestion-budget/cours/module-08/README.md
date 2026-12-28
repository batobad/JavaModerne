# Module 8 : modules et livraison

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- expliquer ce qu'est un module Java, et ce qu'il ajoute aux packages ;
- écrire un fichier `module-info.java` ;
- comprendre les erreurs courantes liées aux modules ;
- livrer une application qui fonctionne sans installer Java ;
- créer un installateur avec `jpackage`.

**Avant de commencer :** faites le [module 7](../module-07/README.md).

## 1. Le problème de départ

L'application de budget est prête. Deux questions se posent.

**Comment protéger le code interne ?** En Java 8, une classe `public` est visible de tout le monde. Si une classe d'un package « interne » est publique, n'importe quel projet peut l'utiliser. On ne peut alors plus la modifier sans risque.

**Comment livrer l'application ?** En Java 8, l'utilisateur doit d'abord installer Java, dans la bonne version.

Les **modules** (Java 9) répondent à la première question. `jlink` (Java 9) et `jpackage` (Java 16) répondent à la seconde.

## 2. Qu'est-ce qu'un module ?

Un module regroupe plusieurs packages, et dit clairement deux choses :

- ce qu'il **montre** aux autres ;
- ce dont il a **besoin**.

| Niveau | Contient | Exemple |
| --- | --- | --- |
| Classe | Des méthodes et des champs | `Totaux` |
| Package | Des classes | `io.github.batobad.calcul` |
| Module | Des packages | `io.github.batobad.calcul` |

Un module porte souvent le nom de son package principal, comme ici.

> [!IMPORTANT]
> Ne confondez pas les modules Java, les modules Maven (`budget-java8`, `budget-moderne`) et les modules de ce cours. Ce sont trois choses différentes.

Le JDK est lui-même découpé en modules. `java.base` contient les classes de tous les jours, comme `String` et `List`. Tous les modules y ont accès, sans le demander. `java.net.http` contient le client HTTP du module 7.

## 3. Écrire deux modules

L'exemple contient deux modules. Le premier calcule, le second affiche.

```text
cours/module-08/src
├── io.github.batobad.calcul                 premier module
│   ├── module-info.java
│   └── io/github/batobad/calcul
│       ├── Totaux.java
│       └── interne
│           └── Verification.java
└── io.github.batobad.rapport                second module
    ├── module-info.java
    └── io/github/batobad/rapport
        └── Rapport.java
```

Chaque module a son dossier, avec un fichier `module-info.java` à la racine. À l'intérieur, on retrouve les packages habituels.

### Le module `io.github.batobad.calcul`

**Fichier 1 : `module-info.java`**

```java
module io.github.batobad.calcul {
    exports io.github.batobad.calcul;
}
```

`exports` montre un package aux autres modules. Le package `io.github.batobad.calcul.interne` n'est pas cité : il reste caché.

**Fichier 2 : `Totaux.java`**

```java
package io.github.batobad.calcul;

import io.github.batobad.calcul.interne.Verification;
import java.util.List;

public class Totaux {

    public static int additionner(List<Integer> montants) {
        int total = 0;
        for (int montant : montants) {
            Verification.verifier(montant);
            total = total + montant;
        }
        return total;
    }
}
```

**Fichier 3 : `interne/Verification.java`**

```java
package io.github.batobad.calcul.interne;

public class Verification {

    public static void verifier(int montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Montant négatif : " + montant);
        }
    }
}
```

`Verification` est `public`, car `Totaux` se trouve dans un autre package. Pourtant, seul ce module peut l'utiliser.

### Le module `io.github.batobad.rapport`

**Fichier 1 : `module-info.java`**

```java
module io.github.batobad.rapport {
    requires io.github.batobad.calcul;
}
```

`requires` indique le module dont on a besoin.

**Fichier 2 : `Rapport.java`**

```java
package io.github.batobad.rapport;

import io.github.batobad.calcul.Totaux;
import java.util.List;

public class Rapport {

    void main() {
        int total = Totaux.additionner(List.of(4800, 1500));
        IO.println("Total Informatique : " + total);
    }
}
```

**`requires` ou `import` ?** Il faut les deux. `requires` donne accès au module, dans `module-info.java`. `import` évite d'écrire le nom complet de la classe, dans chaque fichier.

## 4. Compiler et lancer des modules

Jusqu'ici, `java` lançait directement un fichier source. Avec plusieurs modules, on compile d'abord. Depuis le dossier `gestion-budget` :

```bash
javac -d target/module-08 --module-source-path cours/module-08/src --module "io.github.batobad.calcul,io.github.batobad.rapport"
```

- `-d` donne le dossier où ranger les classes compilées.
- `--module-source-path` donne le dossier qui contient les modules.
- `--module` donne les modules à compiler.

Cette commande est la même sous Linux, macOS et Windows. Dans PowerShell, gardez les guillemets autour des noms séparés par une virgule. Les commandes plus longues, dans la suite, ont une version pour Windows. Voir aussi [Sous Windows](../../README.md#sous-windows).

On lance ensuite le programme :

```bash
java -p target/module-08 -m io.github.batobad.rapport/io.github.batobad.rapport.Rapport
```

```text
Total Informatique : 6300
```

- `-p` indique où chercher les modules. C'est le **module path**, qui remplace le classpath (`-cp`).
- `-m` indique quoi lancer : le module, puis `/`, puis la classe.

## 5. Les trois erreurs à connaître

### Utiliser un package caché

Dans `Rapport`, ajoutez `import io.github.batobad.calcul.interne.Verification;` et recompilez :

```text
error: package io.github.batobad.calcul.interne is not visible
  (package io.github.batobad.calcul.interne is declared in module io.github.batobad.calcul, which does not export it)
```

Java protège le code interne. C'est le but des modules. Enlevez ensuite cet import.

### Oublier `requires`

Enlevez la ligne `requires`, puis recompilez :

```text
error: package io.github.batobad.calcul is not visible
  (package io.github.batobad.calcul is declared in module io.github.batobad.calcul, but module io.github.batobad.rapport does not read it)
```

Le message donne la solution : ajoutez `requires io.github.batobad.calcul;`.

### Oublier un module au lancement

Si le dossier donné à `-p` ne contient pas tous les modules, le programme ne démarre pas :

```text
java.lang.module.FindException: Module io.github.batobad.calcul not found, required by io.github.batobad.rapport
```

C'est un progrès. Avec le classpath, une classe absente n'est signalée que lorsque le programme en a besoin, parfois longtemps après le démarrage.

### Les autres mots-clés

| Mot-clé | Rôle |
| --- | --- |
| `requires transitive` | Donne aussi ce module à ceux qui utilisent le vôtre |
| `opens` | Autorise un outil comme Spring ou Hibernate à lire les classes par réflexion |
| `uses` et `provides` | Relient un service et ses implémentations, sans les citer dans le code |

Vous n'en avez pas besoin pour ce cours. Retenez surtout `exports` et `requires`.

## 6. Faut-il des modules partout ?

Non. Une application sans `module-info.java` fonctionne très bien en Java 25.

| Situation | Conseil |
| --- | --- |
| Vous écrivez une bibliothèque utilisée par d'autres | Un module protège votre code interne |
| Vous voulez livrer l'application avec `jlink` | Un module rend la commande simple |
| Votre application utilise beaucoup de bibliothèques anciennes | Restez sur le classpath |
| Vous débutez un petit projet | Commencez sans module |

## 7. Livrer sans installer Java : `jlink`

`jlink` crée un dossier qui contient votre application et **seulement** les parties de Java dont elle a besoin. On l'appelle une image. L'utilisateur n'installe rien.

L'application `budget-moderne` est déjà un module. Son fichier [module-info.java](../../budget-moderne/src/main/java/module-info.java) est très court.

```bash
mvn verify
```

**Linux et macOS :**

```bash
jlink -p budget-moderne/target/classes \
  --add-modules io.github.batobad.budget,jdk.localedata \
  --include-locales fr \
  --strip-debug --no-header-files --no-man-pages --compress zip-6 \
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application \
  --output image
```

**Windows (PowerShell) :**

```powershell
jlink -p budget-moderne/target/classes `
  --add-modules "io.github.batobad.budget,jdk.localedata" `
  --include-locales fr `
  --strip-debug --no-header-files --no-man-pages --compress zip-6 `
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application `
  --output image
```

| Option | Rôle |
| --- | --- |
| `-p` | Où trouver le module de l'application |
| `--add-modules` | Les modules à mettre dans l'image |
| `--include-locales fr` | Garder les règles d'écriture françaises |
| `--strip-debug`, `--no-header-files`, `--no-man-pages` | Enlever ce qui ne sert pas à l'utilisateur |
| `--compress zip-6` | Compresser |
| `--launcher` | Créer une commande `budget` qui lance l'application |
| `--output` | Le dossier à créer |

`jlink` refuse d'écrire dans un dossier qui existe déjà. Pour recommencer, supprimez d'abord le dossier `image`, avec `rm -r image` ou, dans PowerShell, `Remove-Item -Recurse image`.

Lancez l'application en francs CFA.

**Linux et macOS :**

```bash
image/bin/budget XOF
```

**Windows (PowerShell) :**

```powershell
image/bin/budget.bat XOF
```

Le début du résultat :

```text
Rapport de budget demandé par la direction
  D001 Achat chez TechPro : 3 148 594 F CFA
```

Pour voir ce que contient l'image :

```bash
image/bin/java --list-modules
```

Il n'y a que trois modules : le vôtre, `java.base` et `jdk.localedata`. Les numéros de version changent selon votre JDK.

**Et la taille ?** Par exemple, pour un JDK complet d'environ 330 Mo, cette image occupe environ 42 Mo. Les tailles changent selon le système et le JDK.

> [!IMPORTANT]
> **Le piège des langues.** Sans `jdk.localedata`, l'application démarre, mais les montants s'affichent à l'américaine : `F CFA 3,148,594` au lieu de `3 148 594 F CFA`. Il n'y a **aucun message d'erreur**. `java.base` ne contient que les règles de l'anglais des États-Unis. Testez donc toujours l'image elle-même, pas seulement le projet.

**Deux limites à connaître :**

- Une image marche seulement sur le système où elle a été créée. Pour Windows, macOS et Linux, il faut en créer trois.
- L'image contient sa propre version de Java. Pour profiter d'une mise à jour de sécurité, il faut la recréer.

## 8. Créer un installateur : `jpackage`

`jlink` crée un dossier. `jpackage` crée une application prête à installer, avec le format habituel du système :

| Système | Formats | Outil à installer |
| --- | --- | --- |
| Windows | `exe`, `msi` | WiX |
| macOS | `dmg`, `pkg` | Outils en ligne de commande de Xcode |
| Linux | `deb`, `rpm` | `fakeroot` pour `deb`, `rpm-build` pour `rpm` |

Le type `app-image` marche partout sans autre outil. Il crée un simple dossier, utile pour un premier essai. On réutilise l'image de la partie 7 :

**Linux et macOS :**

```bash
jpackage --type app-image --name budget \
  --runtime-image image \
  --module io.github.batobad.budget/io.github.batobad.budget.Application \
  --dest target/livraison
```

**Windows (PowerShell) :**

```powershell
jpackage --type app-image --name budget --win-console `
  --runtime-image image `
  --module io.github.batobad.budget/io.github.batobad.budget.Application `
  --dest target/livraison
```

L'option `--win-console` permet d'afficher le texte dans le terminal de Windows. Lancez ensuite l'application. Sous macOS, le programme est dans `target/livraison/budget.app/Contents/MacOS/budget`.

**Linux :**

```bash
target/livraison/budget/bin/budget
```

**Windows (PowerShell) :**

```powershell
target/livraison/budget/budget.exe
```

Le début du résultat :

```text
Rapport de budget demandé par la direction
  D001 Achat chez TechPro : 4 800,00 €
```

Pour un vrai installateur, remplacez `app-image` par le format voulu, par exemple `--type msi`.

### Et sur un serveur ?

Pour un serveur, on livre en général un conteneur, par exemple avec Docker. L'image de `jlink` y est utile : elle rend le conteneur plus léger.

## 9. À vous de jouer

Les exercices se font dans `budget-java8`, réglé sur Java 25 depuis le module 1.

### Exercice 1 : transformer l'application en module

1. Créez `module-info.java` dans `budget-java8/src/main/java`, avec un module nommé `io.github.batobad.budget`.
2. Lancez `mvn verify`.
3. Si vous avez créé `TauxHttp` au module 7, la compilation échoue. Lisez le message et corrigez.

<details>
<summary>Indice</summary>

`HttpClient` se trouve dans le module `java.net.http`.

</details>

<details>
<summary>Solution</summary>

```java
module io.github.batobad.budget {
    requires java.net.http;
}
```

Sans `TauxHttp`, la ligne `requires` est inutile. `exports` n'est pas nécessaire non plus, car aucun autre module n'utilise cette application.

</details>

### Exercice 2 : créer l'image, et voir le piège

1. Créez une image de `budget-java8` dans le dossier `image/sans-langues`, sans `jdk.localedata` ni `--include-locales`.
2. Créez-en une autre dans `image/avec-langues`, avec ces deux options.
3. Lancez les deux avec `XOF` et comparez les montants.

Si vous utilisez `TauxHttp`, lancez d'abord `jwebserver`, comme au module 7. Supprimez aussi le dossier `image` créé dans la partie 7.

<details>
<summary>Solution</summary>

**Linux et macOS :**

```bash
jlink -p budget-java8/target/classes --add-modules io.github.batobad.budget \
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application \
  --output image/sans-langues
jlink -p budget-java8/target/classes --add-modules io.github.batobad.budget,jdk.localedata \
  --include-locales fr \
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application \
  --output image/avec-langues
image/sans-langues/bin/budget XOF
image/avec-langues/bin/budget XOF
```

**Windows (PowerShell) :**

```powershell
jlink -p budget-java8/target/classes --add-modules io.github.batobad.budget `
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application `
  --output image/sans-langues
jlink -p budget-java8/target/classes --add-modules "io.github.batobad.budget,jdk.localedata" `
  --include-locales fr `
  --launcher budget=io.github.batobad.budget/io.github.batobad.budget.Application `
  --output image/avec-langues
image/sans-langues/bin/budget.bat XOF
image/avec-langues/bin/budget.bat XOF
```

La première écrit `F CFA 3,148,594`, la seconde `3 148 594 F CFA`.

</details>

### Exercice 3 : cacher un package

Dans l'exemple de la partie 3, ajoutez au module `io.github.batobad.calcul` une classe `Moyenne` dans le package `interne`. Elle calcule la moyenne d'une liste de montants.

Faites afficher cette moyenne par `Rapport`, **sans** ajouter de ligne `exports`.

<details>
<summary>Indice</summary>

`Rapport` ne voit pas le package `interne`, mais il voit `Totaux`.

</details>

<details>
<summary>Solution</summary>

`interne/Moyenne.java` :

```java
package io.github.batobad.calcul.interne;

import java.util.List;

public class Moyenne {

    public static int calculer(List<Integer> montants) {
        if (montants.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int montant : montants) {
            total = total + montant;
        }
        return total / montants.size();
    }
}
```

Dans `Totaux`, ajoutez l'import `io.github.batobad.calcul.interne.Moyenne`, puis cette méthode :

```java
    public static int moyenne(List<Integer> montants) {
        return Moyenne.calculer(montants);
    }
```

Dans `main` de `Rapport`, ajoutez :

```java
        IO.println("Moyenne : " + Totaux.moyenne(List.of(4800, 1500)));
```

Résultat : `Moyenne : 3150`. Vous pouvez changer ou renommer `Moyenne` sans gêner les autres modules.

</details>

## 10. Vérifier ses acquis

1. Quelle est la différence entre `exports` et `requires` ?
2. Une classe `public` d'un package non exporté est-elle visible des autres modules ?
3. Une application Java 25 doit-elle avoir un `module-info.java` ?
4. Que contient une image créée par `jlink` ?
5. Peut-on créer sous Windows une image pour Linux avec les commandes de ce module ?
6. Pourquoi ajouter `jdk.localedata` ?

<details>
<summary>Réponses</summary>

1. `exports` montre un package aux autres. `requires` demande l'accès à un autre module.
2. Non. Elle reste réservée à son module.
3. Non, c'est facultatif.
4. L'application et les seuls modules Java dont elle a besoin.
5. Non. Elles créent une image pour le système où on les lance.
6. Pour que les montants et les dates suivent les règles du français.

</details>

## Pour aller plus loin

- [JEP 261 : système de modules](https://openjdk.org/jeps/261)
- [JEP 282 : jlink](https://openjdk.org/jeps/282)
- [JEP 392 : jpackage](https://openjdk.org/jeps/392)

**Module suivant :** [performance et observabilité](../module-09/README.md)
