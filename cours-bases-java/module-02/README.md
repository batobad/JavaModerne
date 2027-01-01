# Module 2 : variables, types et calculs

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- donner un nom à une valeur pour la réutiliser ;
- choisir le bon type : nombre entier, nombre à virgule, texte, vrai ou faux ;
- faire des calculs, et éviter les pièges de la division et des centimes ;
- demander une valeur à la personne qui utilise votre programme.

**Avant de commencer :** faites le [module 1](../module-01/README.md). Pour chaque exemple, créez un fichier dans IntelliJ, comme au module 1, ou tapez la commande dans le terminal.

## 1. Le problème de départ

On achète 4 ordinateurs à 1200 l'unité. Voici un programme qui affiche le prix, le total et une remise de 10 % :

**Le fichier : `SansVariable.java`**

```java
void main() {
    IO.println("Prix : 1200");
    IO.println("Total : " + 1200 * 4);
    IO.println("Remise : " + 1200 * 4 / 10);
    IO.println("À payer : " + (1200 * 4 - 1200 * 4 / 10));
}
```

```bash
java SansVariable.java
```

```text
Prix : 1200
Total : 4800
Remise : 480
À payer : 4320
```

Le résultat est juste. Mais le prix passe à 1300 : il faut corriger `1200` à **cinq endroits**. Si l'on en oublie un, le programme affiche un résultat faux, sans aucune erreur. Et dans six mois, qui saura si `4` est une quantité ou un nombre de mois ?

## 2. Donner un nom à une valeur : la variable

Une **variable** est une boîte qui a un nom et qui contient une valeur.

**Le fichier : `AvecVariables.java`**

```java
void main() {
    int prix = 1200;
    int quantite = 4;
    int total = prix * quantite;
    int remise = total / 10;

    IO.println("Prix : " + prix);
    IO.println("Total : " + total);
    IO.println("Remise : " + remise);
    IO.println("À payer : " + (total - remise));
}
```

```bash
java AvecVariables.java
```

```text
Prix : 1200
Total : 4800
Remise : 480
À payer : 4320
```

Lisons `int prix = 1200;` de gauche à droite :

- **`int`** est le **type** : cette boîte contient un nombre entier ;
- **`prix`** est le **nom** de la boîte ;
- **`=`** veut dire « range dans » : on range 1200 dans `prix` ;
- **`1200`** est la **valeur**.

Écrire le type et le nom s'appelle **déclarer** la variable. Y mettre une première valeur s'appelle **l'initialiser**.

**Ce qui change :**

| Sans variable | Avec une variable |
| --- | --- |
| La valeur est recopiée partout | Elle est écrite une seule fois |
| Un oubli donne un résultat faux | On corrige à un seul endroit |
| `1200 * 4` ne dit rien | `prix * quantite` s'explique tout seul |

### Changer la valeur

Une variable peut changer de valeur. On n'écrit plus le type, car la boîte existe déjà :

**Le fichier : `Changement.java`**

```java
void main() {
    int stock = 10;
    IO.println("Matin : " + stock);

    stock = 7;
    IO.println("Midi : " + stock);

    stock = stock - 2;
    IO.println("Soir : " + stock);
}
```

```bash
java Changement.java
```

```text
Matin : 10
Midi : 7
Soir : 5
```

La ligne `stock = stock - 2` surprend souvent. **`=` n'est pas une égalité de mathématiques.** Java calcule d'abord la partie droite, `7 - 2`, puis range le résultat dans `stock`.

### Bien nommer

Un nom commence par une minuscule, et chaque mot suivant par une majuscule : `prixUnitaire`, `nombreDeMois`. Choisissez un nom qui dit ce que contient la boîte. `p`, `x2` ou `truc` obligent le lecteur à deviner.

## 3. Pourquoi donner un type ?

**La difficulté.** Pour l'ordinateur, tout est une suite de 0 et de 1. Sans indication, il pourrait essayer de multiplier un prénom par 3, et vous ne le découvririez que devant un résultat absurde.

**Ce que le type change.** Le compilateur sait ce que contient chaque boîte. Il refuse les mélanges impossibles **avant** que le programme démarre :

**Le fichier : `pannes/MauvaisType.java`**

```java
void main() {
    int prix = "1200";
    IO.println(prix * 4);
}
```

```bash
java pannes/MauvaisType.java
```

```text
pannes/MauvaisType.java:2: error: incompatible types: String cannot be converted to int
    int prix = "1200";
               ^
1 error
error: compilation failed
```

« *incompatible types* » veut dire « types incompatibles ». À cause des guillemets, `"1200"` est un texte (`String`), et non un nombre.

### Les types à connaître d'abord

| Type | Contient | Exemple |
| --- | --- | --- |
| `int` | Un nombre entier | `int quantite = 4;` |
| `double` | Un nombre à virgule | `double taux = 7.5;` |
| `boolean` | Vrai ou faux | `boolean paye = true;` |
| `char` | Un seul caractère, entre apostrophes | `char categorie = 'A';` |
| `String` | Un texte, entre guillemets | `String libelle = "Salon";` |

Deux détails : la virgule s'écrit avec un **point**, `7.5`. Et `String` prend une majuscule, car c'est une classe. Le module 7 explique ce que cela veut dire.

**Le fichier : `Types.java`**

```java
void main() {
    String libelle = "Ordinateurs";
    int quantite = 4;
    double poidsEnKilos = 1.4;
    char categorie = 'A';
    boolean paye = false;

    IO.println(libelle + ", catégorie " + categorie);
    IO.println("Quantité : " + quantite);
    IO.println("Poids d'un ordinateur : " + poidsEnKilos + " kg");
    IO.println("Payé : " + paye);
}
```

```bash
java Types.java
```

```text
Ordinateurs, catégorie A
Quantité : 4
Poids d'un ordinateur : 1.4 kg
Payé : false
```

### Les huit types primitifs

Java a huit types de base, appelés **types primitifs**. `String` n'en fait pas partie. Inutile d'apprendre ce tableau par cœur :

| Type | Taille | Valeurs | Quand l'utiliser |
| --- | --- | --- | --- |
| `byte` | 8 bits | De -128 à 127 | Contenu d'un fichier, d'une image |
| `short` | 16 bits | De -32 768 à 32 767 | Très rarement |
| `int` | 32 bits | Environ ±2 milliards | **Les entiers, par défaut** |
| `long` | 64 bits | Environ ±9 milliards de milliards | Les très grands entiers |
| `float` | 32 bits | Environ 7 chiffres exacts | Rarement, pour gagner de la mémoire |
| `double` | 64 bits | Environ 15 chiffres exacts | **Les nombres à virgule, par défaut** |
| `char` | 16 bits | Un caractère | Une lettre, un symbole |
| `boolean` | Non fixée | `true` ou `false` | Une réponse par oui ou non |

**Un numéro n'est pas toujours un nombre.** Un numéro de téléphone ou d'identité se range dans un `String` : on ne calcule jamais avec, et un `int` perdrait le zéro du début.

### Quand un nombre est trop grand

Un `int` s'arrête à 2 147 483 647. Que se passe-t-il au-delà ?

**Le fichier : `TropGrand.java`**

```java
void main() {
    int habitants = 2_147_483_647;
    IO.println(habitants + 1);

    long population = 8_000_000_000L;
    IO.println(population + 1);
}
```

```bash
java TropGrand.java
```

```text
-2147483648
8000000001
```

Le premier résultat est faux et négatif : comme un vieux compteur de voiture, le nombre est reparti de l'autre côté. **Java ne prévient pas.** Pour un nombre qui peut dépasser deux milliards, prenez un `long`, et ajoutez `L` à la fin de la valeur.

Les `_` ne servent qu'à la lecture : `8_000_000_000` et `8000000000` sont le même nombre.

## 4. Une valeur qui ne doit pas changer : `final`

**La difficulté.** Le taux d'une taxe ne doit pas changer pendant le calcul. Rien n'empêche pourtant une ligne, plus loin, de le modifier par erreur.

**Ce que `final` change.** Le compilateur refuse toute modification. On parle alors de **constante** :

**Le fichier : `pannes/Constante.java`**

```java
void main() {
    final double TAUX_TAXE = 18.0;
    TAUX_TAXE = 20.0;
    IO.println(TAUX_TAXE);
}
```

```bash
java pannes/Constante.java
```

```text
pannes/Constante.java:3: error: cannot assign a value to final variable TAUX_TAXE
    TAUX_TAXE = 20.0;
    ^
1 error
error: compilation failed
```

« *cannot assign a value to final variable* » : on ne peut pas donner une nouvelle valeur à une variable `final`. Le nom d'une constante s'écrit en majuscules, avec `_` entre les mots.

## 5. Calculer

**Le fichier : `Calculs.java`**

```java
void main() {
    int a = 17;
    int b = 5;

    IO.println("a + b = " + (a + b));
    IO.println("a - b = " + (a - b));
    IO.println("a * b = " + (a * b));
    IO.println("a / b = " + (a / b));
    IO.println("a % b = " + (a % b));
    IO.println("a / 5.0 = " + (a / 5.0));
}
```

```bash
java Calculs.java
```

```text
a + b = 22
a - b = 12
a * b = 85
a / b = 3
a % b = 2
a / 5.0 = 3.4
```

### Le piège de la division

`17 / 5` donne `3`, et non `3.4` ! **Entre deux entiers, Java donne un résultat entier** et jette ce qui suit la virgule. Dès que l'un des deux nombres est à virgule, comme `5.0`, le résultat l'est aussi.

### Le reste : `%`

`17 % 5` donne `2`, le **reste** de la division : 17, c'est 3 fois 5, et il reste 2. Il sert souvent à savoir si un nombre est pair : dans ce cas, `nombre % 2` vaut 0.

### L'ordre des calculs

Comme en mathématiques, `*`, `/` et `%` passent avant `+` et `-`. Les parenthèses passent avant tout. En cas de doute, mettez des parenthèses : elles ne coûtent rien et aident le lecteur.

### Le `+` et les textes

Avec un texte, `+` ne calcule plus : il **colle** les morceaux.

**Le fichier : `Coller.java`**

```java
void main() {
    IO.println("Total : " + 2 + 3);
    IO.println("Total : " + (2 + 3));
}
```

```bash
java Coller.java
```

```text
Total : 23
Total : 5
```

Java lit de gauche à droite. Il colle `2` au texte, puis colle `3`. Avec les parenthèses, il calcule d'abord.

## 6. Écrire plus court

On modifie souvent une variable à partir d'elle-même. Java propose des raccourcis :

| Écriture longue | Raccourci |
| --- | --- |
| `total = total + 5;` | `total += 5;` |
| `total = total - 5;` | `total -= 5;` |
| `total = total * 2;` | `total *= 2;` |
| `total = total / 2;` | `total /= 2;` |
| `nombre = nombre + 1;` | `nombre++;` |
| `nombre = nombre - 1;` | `nombre--;` |

### `i++` ou `++i` ?

Seuls sur une ligne, les deux font la même chose. La différence apparaît quand on utilise le résultat aussitôt :

**Le fichier : `Increment.java`**

```java
void main() {
    int i = 5;
    int x = i++;
    IO.println("x = " + x + ", i = " + i);

    int j = 5;
    int y = ++j;
    IO.println("y = " + y + ", j = " + j);
}
```

```bash
java Increment.java
```

```text
x = 5, i = 6
y = 6, j = 6
```

- `i++` donne l'ancienne valeur, **puis** ajoute 1.
- `++j` ajoute 1, **puis** donne la nouvelle valeur.

**Conseil :** écrivez `i++;` seul sur sa ligne. Personne n'aura à se poser la question.

## 7. Passer d'un type à un autre

Quand la nouvelle boîte est assez grande, Java convertit tout seul. Quand on risque de perdre une partie de la valeur, il demande votre accord : on écrit le type voulu entre parenthèses. Cela s'appelle un **cast**.

**Le fichier : `Conversions.java`**

```java
void main() {
    int quantite = 25;
    double enDouble = quantite;
    IO.println(enDouble);

    double prix = 9.8;
    int enEntier = (int) prix;
    IO.println(enEntier);

    int valeur = 130;
    byte petit = (byte) valeur;
    IO.println(petit);

    long precis = 123456789;
    float approche = precis;
    IO.println((long) approche);
}
```

```bash
java Conversions.java
```

```text
25.0
9
-126
123456792
```

- De `int` vers `double`, rien n'est perdu : la conversion est automatique.
- `(int) 9.8` donne `9`. Le cast **coupe** la partie après la virgule, il n'arrondit pas.
- `(byte) 130` donne `-126`, car un `byte` s'arrête à 127.
- De `long` vers `float`, la conversion est automatique, mais les derniers chiffres changent. C'est une raison de plus de préférer `double`.

Un cast sert aussi à obtenir une moyenne juste avec des entiers : `(double) total / nombre`.

## 8. Attention à l'argent

**Le fichier : `Centimes.java`**

```java
void main() {
    IO.println(0.1 + 0.2);
}
```

```bash
java Centimes.java
```

```text
0.30000000000000004
```

Ce n'est pas une erreur de Java. L'ordinateur compte en base 2, et `0.1` n'y tombe pas juste, un peu comme un tiers en base 10 : 0,3333... Pour un poids ou une température, l'écart ne gêne pas. Pour une facture, si.

**N'utilisez pas `double` pour de l'argent.** D'ici au module 13, qui présente l'outil adapté, nos montants seront des nombres entiers.

## 9. Demander une valeur

**La difficulté.** Pour changer le prix, il faut encore modifier le programme. La personne qui l'utilise ne sait pas forcément programmer.

`IO.readln` pose une question, attend la réponse, et la donne au programme :

**Le fichier : `Prenom.java`**

```java
void main() {
    String prenom = IO.readln("Votre prénom : ");
    IO.println("Bonjour " + prenom + " !");
}
```

Le programme s'arrête après la question. Tapez votre réponse, puis la touche Entrée :

```bash
java Prenom.java
```

```text
Votre prénom : Awa
Bonjour Awa !
```

### Lire un nombre

`IO.readln` donne **toujours un texte**, même si l'on tape des chiffres. Pour calculer, il faut transformer ce texte en nombre avec `Integer.parseInt` :

**Le fichier : `Achat.java`**

```java
void main() {
    String reponse = IO.readln("Prix : ");
    int prix = Integer.parseInt(reponse);
    int quantite = Integer.parseInt(IO.readln("Quantité : "));

    IO.println("Total : " + prix * quantite);
}
```

```bash
java Achat.java
```

```text
Prix : 1200
Quantité : 4
Total : 4800
```

La quantité est lue et transformée en une seule ligne. Java commence par les parenthèses les plus à l'intérieur. Pour un nombre à virgule, utilisez `Double.parseDouble`.

Et si l'on tape un mot à la place d'un nombre ?

```bash
java Achat.java
```

```text
Prix : douze
Exception in thread "main" java.lang.NumberFormatException: For input string: "douze"
	at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
	at java.base/java.lang.Integer.parseInt(Integer.java:565)
	at java.base/java.lang.Integer.parseInt(Integer.java:662)
	at Achat.main(Achat.java:3)
```

La première ligne dit tout : « pour le texte `douze` », il n'y a pas de nombre. Le programme s'arrête. Le module 12 montre comment redemander la valeur.

## 10. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `cannot find symbol` | Variable non déclarée, ou nom mal écrit | Vérifier le nom, majuscules comprises |
| `variable ... might not have been initialized` | Boîte encore vide | Lui donner une valeur avant de la lire |
| `variable ... is already defined` | Type écrit deux fois | Ne garder le type qu'à la première ligne |
| `possible lossy conversion from double to int` | Une partie de la valeur serait perdue | Changer le type, ou écrire `(int)` si c'est voulu |
| Le résultat vaut 0 ou perd ses décimales | Division entre deux entiers | Écrire `5.0`, ou `(double)` devant l'un des deux |

## 11. À vous de jouer

### Exercice 1 : choisir le type

Quel type choisissez-vous pour chaque information ?

1. Le nombre d'élèves dans une classe
2. La température moyenne d'un patient
3. Le résultat d'un test : réussi ou non
4. La première lettre d'un prénom
5. Un numéro de téléphone
6. Le nombre d'habitants sur Terre

<details>
<summary>Solution</summary>

1. `int`
2. `double`
3. `boolean`
4. `char`
5. `String`, car on ne calcule pas avec, et il peut commencer par 0 ou par +
6. `long`, car il dépasse deux milliards

</details>

### Exercice 2 : l'aire d'un cercle

Écrivez un programme `Cercle.java`. Il contient une constante `PI` qui vaut `3.14159` et une variable `rayon` qui vaut `5`. Il affiche l'aire du cercle : PI × rayon × rayon.

<details>
<summary>Solution</summary>

```java
void main() {
    final double PI = 3.14159;
    double rayon = 5;
    double aire = PI * rayon * rayon;

    IO.println("Aire : " + aire);
}
```

```text
Aire : 78.53975
```

Java connaît déjà cette constante, avec plus de chiffres : elle s'appelle `Math.PI`.

</details>

### Exercice 3 : une dépense de mini-budget

Écrivez un programme `Depense.java` qui demande le libellé, le prix et la quantité, puis affiche le total et ce qu'il reste sur un budget de 12000 :

```text
Libellé : Ordinateurs
Prix : 1200
Quantité : 4
Ordinateurs : 4800
Reste : 7200
```

<details>
<summary>Indice</summary>

Le libellé reste un texte : pas besoin de `Integer.parseInt`. Le budget est une bonne occasion d'utiliser `final`.

</details>

<details>
<summary>Solution</summary>

```java
void main() {
    final int BUDGET = 12000;

    String libelle = IO.readln("Libellé : ");
    int prix = Integer.parseInt(IO.readln("Prix : "));
    int quantite = Integer.parseInt(IO.readln("Quantité : "));
    int total = prix * quantite;

    IO.println(libelle + " : " + total);
    IO.println("Reste : " + (BUDGET - total));
}
```

Sans les parenthèses autour de `BUDGET - total`, Java collerait d'abord `BUDGET` au texte, puis refuserait de lui soustraire un nombre.

</details>

## 12. Vérifier ses acquis

1. Que veut dire `=` en Java ?
2. Que vaut `9 / 2` ? Et `9 / 2.0` ?
3. Que vaut `8 % 3` ?
4. Laquelle de ces lignes est incorrecte : `int a = 5;`, `char c = "c";` ou `boolean ok = true;` ?
5. Que donne `IO.readln` : un nombre ou un texte ?
6. Si `a` vaut 10, que vaut `b` après `int b = a++;` ? Et `a` ?

<details>
<summary>Réponses</summary>

1. « Range la valeur de droite dans la boîte de gauche. »
2. `4`, puis `4.5`.
3. `2`, car 8 = 2 × 3 + 2.
4. `char c = "c";`. Un `char` s'écrit entre apostrophes : `'c'`.
5. Un texte. On le transforme avec `Integer.parseInt`.
6. `b` vaut 10 et `a` vaut 11.

</details>

## À retenir

- Une variable donne un nom à une valeur, que l'on n'écrit qu'une fois.
- Le type permet au compilateur de refuser les erreurs avant le démarrage.
- Entre deux entiers, la division donne un entier. Et `double` ne convient pas à l'argent.

**Module suivant :** [prendre une décision](../module-03/README.md). Votre programme saura dire si une dépense dépasse le budget.
