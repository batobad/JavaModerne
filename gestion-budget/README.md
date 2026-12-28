# Gestion de budget

Ce projet sert de fil rouge au cours JavaModerne. La même application de gestion de budget d'entreprise y existe en deux versions :

- `budget-java8` : le point de départ, écrit en Java 8 ;
- `budget-moderne` : le résultat visé, écrit en Java 25.

Les deux versions lisent le même fichier de dépenses et calculent les mêmes totaux, ce que vérifient leurs tests. Les montants, le tarif kilométrique et les taux de change sont fictifs, sauf celui du franc CFA.

## Prérequis

- JDK 25
- Maven 3.9 ou plus récent

## Compiler et tester

```bash
cd gestion-budget
mvn verify
```

## Lancer

Depuis le dossier `gestion-budget` :

```bash
java -cp budget-java8/target/classes io.github.batobad.budget.Application
java -cp budget-moderne/target/classes io.github.batobad.budget.Application
```

Les montants s'affichent en euros. Pour une autre devise, ajoutez son code à la fin : `XOF` pour le franc CFA, `USD` pour le dollar ou `GBP` pour la livre.

```bash
java -cp budget-moderne/target/classes io.github.batobad.budget.Application XOF
```

Le budget est le même, converti dans la devise choisie. Le taux du franc CFA est le taux officiel, fixe : 1 euro vaut 655,957 francs CFA. Les autres taux sont fictifs.

## Sous Windows

Toutes les commandes du cours sont prévues pour un terminal **PowerShell**. Quand une commande change sous Windows, le cours donne les deux versions.

**Installer Java 25.** Dans PowerShell :

```powershell
winget install Microsoft.OpenJDK.25
```

Fermez puis rouvrez le terminal, et vérifiez avec `java -version`. Pour Maven, suivez [le guide d'installation officiel](https://maven.apache.org/install.html), puis vérifiez avec `mvn -version`.

**Afficher les accents et les montants.** Au début de chaque session, tapez :

```powershell
chcp 65001
```

Le terminal passe alors en UTF-8. Sans cette commande, des `?` peuvent apparaître à la place de certains caractères, comme `€` ou les espaces dans `3 148 594 F CFA`. Le calcul, lui, reste juste.

**Trois différences à connaître :**

| Situation | Linux et macOS | PowerShell |
| --- | --- | --- |
| Continuer une commande à la ligne suivante | `\` en fin de ligne | `` ` `` en fin de ligne |
| Option `-D` qui contient un point | `-Dstdout.encoding=UTF-8` | `"-Dstdout.encoding=UTF-8"`, avec des guillemets |
| Supprimer un dossier, par exemple `image` | `rm -r image` | `Remove-Item -Recurse image` |

Les chemins avec `/`, comme `cours/module-01`, marchent aussi dans PowerShell.

## Avec IntelliJ IDEA

Il faut la version 2025.2 ou une version plus récente, qui prend en charge Java 25. Ouvrez le dossier `gestion-budget`, puis choisissez le JDK 25 dans **File > Project Structure > Project**.

**Taper les commandes du cours.** Ouvrez l'onglet **Terminal**, en bas de la fenêtre. Si Maven est installé et que son dossier `bin` est dans la variable `PATH`, `mvn verify` y marche directement. Sous Windows, ce terminal ouvre en général PowerShell : utilisez alors les commandes pour Windows.

**Si `mvn` n'est pas reconnu :**

- Vous venez d'installer Maven ? Fermez IntelliJ et rouvrez-le.
- Maven n'est pas installé ? IntelliJ contient le sien. Ouvrez la fenêtre **Maven**, à droite, puis double-cliquez sur **Lifecycle > verify**.

**Lancer l'application.** Ouvrez `Application` et cliquez sur le triangle vert à côté de `main`. Pour choisir la devise, ouvrez **Run > Edit Configurations** et écrivez `XOF` dans **Program arguments**.

Les petits programmes du dossier `cours` se lancent plutôt depuis le terminal, avec la commande donnée dans chaque module.

## Suivre le cours

- [Module 0 : les lambdas et les bases des streams](cours/module-00/README.md), pour ceux qui débutent avec ces notions
- [Module 1 : prise en main de Java 25](cours/module-01/README.md)
- [Module 2 : écrire du code plus clair](cours/module-02/README.md)
- [Module 3 : modéliser les données](cours/module-03/README.md)
- [Module 4 : pattern matching](cours/module-04/README.md)
- [Module 5 : collections et streams modernes](cours/module-05/README.md)
- [Module 6 : concurrence moderne](cours/module-06/README.md)
- [Module 7 : l'API du quotidien](cours/module-07/README.md)
- [Module 8 : modules et livraison](cours/module-08/README.md)
- [Module 9 : performance et observabilité](cours/module-09/README.md)
- [Module 10 : migrer une application existante](cours/module-10/README.md)
- [Module 11 : sujets avancés](cours/module-11/README.md)

Les exercices de chaque module sont dans [EXERCICES.md](EXERCICES.md). Travaillez dans `budget-java8`, puis comparez avec `budget-moderne`. À partir du module 1, passez `maven.compiler.release` de `8` à `25` dans `budget-java8/pom.xml`.
