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

Si les accents s'affichent mal, ajoutez `-Dstdout.encoding=UTF-8` après `java`.

## Suivre le cours

- [Module 0 : les bases des streams](cours/module-00/README.md), pour ceux qui débutent avec les streams
- [Module 1 : prise en main de Java 25](cours/module-01/README.md)
- [Module 2 : écrire du code plus clair](cours/module-02/README.md)
- [Module 3 : modéliser les données](cours/module-03/README.md)
- [Module 4 : pattern matching](cours/module-04/README.md)
- [Module 5 : collections et streams modernes](cours/module-05/README.md)
- [Module 6 : concurrence moderne](cours/module-06/README.md)
- [Module 7 : l'API du quotidien](cours/module-07/README.md)
- [Module 8 : modules et livraison](cours/module-08/README.md)

Les supports des autres modules suivront.

Les exercices de chaque module sont dans [EXERCICES.md](EXERCICES.md). Travaillez dans `budget-java8`, puis comparez avec `budget-moderne`. À partir du module 1, passez `maven.compiler.release` de `8` à `25` dans `budget-java8/pom.xml`.
