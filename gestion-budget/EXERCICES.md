# Exercices

Toutes les commandes se lancent depuis le dossier `gestion-budget`. Chaque exercice part de `budget-java8`. Après chaque changement, lancez `mvn verify` : les tests doivent rester verts. La ligne « Solution » renvoie au code de `budget-moderne` quand il existe.

## Module 0 : remise à niveau Java 8

Dans `Rapports`, réécrivez `totalParDepartement` avec un stream et `Collectors.groupingBy`.

Solution : `Rapports.totalParDepartement`

## Module 1 : prise en main de Java 25

1. Passez `maven.compiler.release` à `25` dans `budget-java8/pom.xml`.
2. Hors du projet, créez un fichier `Depenses.java` sans classe, avec une méthode `void main()`. Il lit `depenses.csv` et affiche chaque ligne. Lancez-le avec `java Depenses.java`.
3. Dans `Application`, simplifiez la méthode `main` et remplacez les imports par `import module java.base;`.

Solution : `Application`

## Module 2 : écrire du code plus clair

1. Dans `LecteurDepenses`, transformez le `switch` en expression.
2. Dans `Rapports`, écrivez le JSON avec un bloc de texte.
3. Utilisez `var` seulement là où le type se lit déjà sur la ligne.

Solution : `LecteurDepenses.lireLigne`, `Rapports.enJson`

## Module 3 : modéliser les données

1. Transformez `Depense` en interface scellée.
2. Transformez `Achat`, `Abonnement` et `NoteDeFrais` en records qui valident leurs champs.
3. Créez `LigneInvalideException`, qui prépare son message avant d'appeler `super(...)`.

Solution : `Depense`, `Achat`, `Abonnement`, `NoteDeFrais`, `LigneInvalideException`

## Module 4 : pattern matching

1. Réécrivez `Rapports.decrire` avec un `switch` sur le type, une garde `when` et un pattern de record.
2. Ajoutez un type `Formation` à l'interface scellée. Quelles méthodes le compilateur vous oblige-t-il à compléter ?

Solution de la partie 1 : `Rapports.decrire`

## Module 5 : collections et streams modernes

1. Remplacez les collections construites à la main par `List.of` et `Map.of`.
2. Utilisez `getLast()` dans `derniereDepense`.
3. Réécrivez `moyennesGlissantes` avec `Gatherers.windowSliding`. Que se passe-t-il s'il y a moins de montants que la taille demandée ?

Solution : `TauxSimules`, `Rapports.derniereDepense`, `Rapports.moyennesGlissantes`

## Module 6 : concurrence moderne

1. Dans `Convertisseur`, remplacez le pool de quatre threads par un thread virtuel par dépense.
2. Mesurez la durée de la conversion avec 1 000 dépenses, avant et après.
3. Partagez le nom du demandeur du rapport avec un `ScopedValue`.

Solution des parties 1 et 3 : `Convertisseur`, `Rapports.entete`, `Application`

## Module 7 : API du quotidien

1. Créez un dossier `taux` avec un fichier par devise, par exemple `USD.txt` qui contient `0.90`.
2. Servez ce dossier avec `jwebserver -d "$PWD/taux" -p 8000`.
3. Écrivez `TauxHttp`, une version de `ServiceTaux` qui lit `http://localhost:8000/USD.txt` avec `HttpClient`.

## Module 8 : modules et livraison

1. Ajoutez un fichier `module-info.java`.
2. Construisez une image autonome, puis lancez-la :

```bash
jlink -p budget-moderne/target/classes --add-modules fr.javamoderne.budget \
  --launcher budget=fr.javamoderne.budget/fr.javamoderne.budget.Application --output image
image/bin/budget
```

Solution de la partie 1 : `module-info.java`

## Module 9 : performance et observabilité

1. Créez un cache AOT, puis comparez la durée de démarrage avec et sans lui :

```bash
JAR=budget-moderne/target/budget-moderne-1.0-SNAPSHOT.jar
java -XX:AOTCacheOutput=budget.aot -cp $JAR fr.javamoderne.budget.Application
time java -cp $JAR fr.javamoderne.budget.Application
time java -XX:AOTCache=budget.aot -cp $JAR fr.javamoderne.budget.Application
```

2. Enregistrez l'exécution avec JDK Flight Recorder, puis affichez son résumé :

```bash
java -XX:StartFlightRecording:filename=budget.jfr -cp $JAR fr.javamoderne.budget.Application
jfr summary budget.jfr
```

## Module 10 : migrer une application existante

Reprenez une version intacte de `budget-java8` et cherchez ce qui pourrait bloquer sa migration :

```bash
jdeps --jdk-internals budget-java8/target/classes
jdeprscan --release 25 budget-java8/target/classes
```

Les deux outils ne signalent rien ici, car l'application n'utilise que des API publiques et toujours présentes. Une application plus ancienne donne souvent un autre résultat.

Passez ensuite de Java 8 à 11, 17, 21 et 25, une version à la fois, et notez chaque correction. Refaites l'exercice sur une application à vous.

## Module 11 : sujets avancés

Au choix :

- appelez la fonction C `strlen` avec l'API Foreign Function & Memory ;
- signez `depenses.csv` avec l'algorithme ML-DSA, puis vérifiez la signature.
