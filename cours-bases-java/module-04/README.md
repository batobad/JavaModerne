# Module 4 : répéter

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- répéter des instructions avec `for`, `while` et `do while` ;
- choisir la bonne boucle ;
- calculer un total, un nombre et un maximum ;
- arrêter une boucle qui ne finit jamais ;
- suivre un programme pas à pas avec le débogueur.

**Avant de commencer :** faites le [module 3](../module-03/README.md).

## 1. Le problème de départ

On veut additionner trois dépenses :

```java
int total = 0;
total += Integer.parseInt(IO.readln("Dépense : "));
total += Integer.parseInt(IO.readln("Dépense : "));
total += Integer.parseInt(IO.readln("Dépense : "));
IO.println("Total : " + total);
```

Pour trois dépenses, cela passe. Pour cent, il faudrait cent lignes identiques. Et si l'on ne sait pas d'avance combien il y en aura, c'est impossible.

Une **boucle** écrit l'instruction une seule fois et la répète autant de fois qu'il le faut.

## 2. Quand on connaît le nombre de tours : `for`

**Le fichier : `Additionner.java`**

```java
void main() {
    int total = 0;
    for (int i = 1; i <= 3; i++) {
        total += Integer.parseInt(IO.readln("Dépense " + i + " : "));
    }
    IO.println("Total : " + total);
}
```

```bash
java Additionner.java
```

```text
Dépense 1 : 4800
Dépense 2 : 6200
Dépense 3 : 1500
Total : 12500
```

Pour cent dépenses, on remplace `3` par `100`. Rien d'autre ne change.

Les parenthèses du `for` contiennent trois parties, séparées par des points-virgules :

| Partie | Exemple | Quand s'exécute-t-elle ? |
| --- | --- | --- |
| Le départ | `int i = 1` | Une seule fois, au début |
| La condition | `i <= 3` | Avant chaque tour. Si elle est fausse, la boucle s'arrête |
| Le pas | `i++` | À la fin de chaque tour |

Voici ce que fait Java, tour par tour :

| Tour | `i` | `i <= 3` ? | `total` à la fin du tour |
| --- | --- | --- | --- |
| 1 | 1 | Oui | 4800 |
| 2 | 2 | Oui | 11000 |
| 3 | 3 | Oui | 12500 |
| Fin | 4 | **Non** | La boucle s'arrête |

Un développeur appelle souvent son compteur `i`, et le fait partir de 0. Pour faire trois tours, on écrit alors `for (int i = 0; i < 3; i++)`. Le module 5 montre pourquoi.

Le pas peut être différent : `i--` compte à l'envers, et `i += 2` avance de deux en deux.

## 3. Quand on ne le connaît pas : `while`

`while` veut dire « tant que ». La boucle continue tant que la condition est vraie :

**Le fichier : `Saisir.java`**

```java
void main() {
    int total = 0;
    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));

    while (montant != 0) {
        total += montant;
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }
    IO.println("Total : " + total);
}
```

```bash
java Saisir.java
```

```text
Dépense, 0 pour finir : 4800
Dépense, 0 pour finir : 1500
Dépense, 0 pour finir : 0
Total : 6300
```

La condition est vérifiée **avant** chaque tour. Si l'on tape `0` tout de suite, la boucle ne fait aucun tour.

Remarquez la dernière ligne du bloc : elle change `montant`. Sans elle, la condition resterait vraie pour toujours.

## 4. Au moins une fois : `do while`

Pour un mot de passe, il faut d'abord poser la question, puis vérifier la réponse. `do while` vérifie la condition **après** chaque tour. Le bloc s'exécute donc toujours au moins une fois :

**Le fichier : `MotDePasse.java`**

```java
void main() {
    final String ATTENDU = "java25";
    String saisie;

    do {
        saisie = IO.readln("Mot de passe : ");
    } while (!saisie.equals(ATTENDU));

    IO.println("Accès autorisé");
}
```

```bash
java MotDePasse.java
```

```text
Mot de passe : secret
Mot de passe : java25
Accès autorisé
```

Notez le `;` après la condition. C'est la seule boucle qui en demande un.

Dans une vraie application, on n'écrit jamais un mot de passe dans le code : toute personne qui ouvre le fichier pourrait le lire.

### Quelle boucle choisir ?

| Situation | Boucle |
| --- | --- |
| Le nombre de tours est connu | `for` |
| Il dépend de ce qui se passe, et peut être zéro | `while` |
| Il dépend de ce qui se passe, mais il faut au moins un tour | `do while` |

Les trois peuvent faire le même travail. Bien choisir aide surtout le lecteur à comprendre votre intention.

## 5. Trois recettes à connaître

Presque toutes les boucles font l'une de ces trois choses :

**Le fichier : `Recettes.java`**

```java
void main() {
    int nombre = 0;
    int total = 0;
    int maximum = 0;

    for (int i = 1; i <= 4; i++) {
        int montant = Integer.parseInt(IO.readln("Dépense : "));
        nombre++;
        total += montant;
        if (montant > maximum) {
            maximum = montant;
        }
    }
    IO.println("Nombre : " + nombre);
    IO.println("Total : " + total);
    IO.println("Maximum : " + maximum);
}
```

```bash
java Recettes.java
```

```text
Dépense : 1500
Dépense : 6200
Dépense : 780
Dépense : 120
Nombre : 4
Total : 8600
Maximum : 6200
```

- **Compter :** partir de 0 et ajouter 1.
- **Additionner :** partir de 0 et ajouter la valeur.
- **Chercher le plus grand :** garder le meilleur vu jusque-là, et le remplacer si l'on trouve mieux.

Les trois variables sont déclarées **avant** la boucle. Déclarées dedans, elles repartiraient de zéro à chaque tour, et n'existeraient plus après la dernière accolade.

## 6. Sortir ou passer : `break` et `continue`

**Le fichier : `SortirPasser.java`**

```java
void main() {
    for (int i = 1; i <= 10; i++) {
        if (i == 3) {
            continue;
        }
        if (i == 6) {
            break;
        }
        IO.println("Tour " + i);
    }
    IO.println("Fin");
}
```

```bash
java SortirPasser.java
```

```text
Tour 1
Tour 2
Tour 4
Tour 5
Fin
```

- **`continue`** abandonne ce tour et passe au suivant : 3 ne s'affiche pas.
- **`break`** quitte la boucle : on s'arrête avant 6.

Utilisez-les avec modération. Une boucle qui a quatre sorties est difficile à suivre.

## 7. Une boucle dans une boucle

**Le fichier : `Grille.java`**

```java
void main() {
    for (int ligne = 1; ligne <= 3; ligne++) {
        for (int colonne = 1; colonne <= 4; colonne++) {
            IO.print(ligne * colonne + "  ");
        }
        IO.println();
    }
}
```

```bash
java Grille.java
```

```text
1  2  3  4  
2  4  6  8  
3  6  9  12  
```

Pour **chaque** ligne, la boucle intérieure fait **tous** ses tours : 3 × 4, soit 12 affichages. Avec deux boucles de 1000 tours, cela fait déjà un million : gardez-le en tête.

## 8. La boucle qui ne finit jamais

```java
int i = 1;
while (i <= 3) {
    IO.println("Tour " + i);
}
```

`i` ne change jamais, donc la condition reste vraie. Le programme affiche `Tour 1` sans fin.

**Pour l'arrêter :** dans IntelliJ, cliquez sur le carré rouge. Dans le terminal, tapez `Ctrl+C`.

**Pour la corriger,** posez-vous une question : quelle ligne du bloc rendra la condition fausse ? Ici, il manque `i++;`.

### L'autre erreur classique : un tour de trop

`for (int i = 0; i <= 3; i++)` fait **quatre** tours : 0, 1, 2 et 3. En cas de doute, essayez de tête avec le premier et le dernier tour.

## 9. Voir ce qui se passe : le débogueur

**La difficulté.** Le total est faux, et le programme n'affiche aucune erreur. On ajoute alors des `IO.println` partout pour comprendre, puis il faut tous les enlever.

**Ce que le débogueur change.** Il arrête le programme où vous voulez, montre le contenu de chaque variable et avance ligne par ligne.

Essayez avec `Recettes.java`, dans IntelliJ :

1. Cliquez dans la marge, à gauche de la ligne `total += montant;`. Un point rouge apparaît : c'est un **point d'arrêt**.
2. Cliquez sur le triangle vert à côté de `main`, puis choisissez **Debug**.
3. Tapez une dépense. Le programme s'arrête sur la ligne, **avant** de l'exécuter.
4. En bas, lisez la valeur de `total`, `montant` et `maximum`.
5. Avancez d'une ligne et regardez ce qui change.

| Action | Touche |
| --- | --- |
| Avancer d'une ligne | `F8` |
| Continuer jusqu'au prochain arrêt | `F9` |

Ces touches sont celles de Windows et de Linux. Les boutons au-dessus des variables font la même chose.

Prenez l'habitude du débogueur dès maintenant. Pour comprendre une boucle, rien n'est plus efficace.

## 10. Erreurs fréquentes

| Symptôme | Cause | Solution |
| --- | --- | --- |
| Le programme ne s'arrête pas | La condition reste toujours vraie | Modifier la variable de la condition dans le bloc |
| Un tour en trop ou en moins | `<=` au lieu de `<`, ou l'inverse | Vérifier le premier et le dernier tour |
| Le bloc s'exécute une seule fois | `;` juste après `for (...)` | Le supprimer |
| `cannot find symbol` après la boucle | Variable déclarée dans la boucle | La déclarer avant |
| Le total ne contient que la dernière valeur | `=` au lieu de `+=` | Écrire `+=` |

## 11. À vous de jouer

### Exercice 1 : la table de multiplication

Demandez un nombre, puis affichez sa table de 1 à 10.

<details>
<summary>Solution</summary>

```java
void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre : "));
    for (int i = 1; i <= 10; i++) {
        IO.println(nombre + " x " + i + " = " + nombre * i);
    }
}
```

```text
Nombre : 7
7 x 1 = 7
7 x 2 = 14
7 x 3 = 21
7 x 4 = 28
7 x 5 = 35
7 x 6 = 42
7 x 7 = 49
7 x 8 = 56
7 x 9 = 63
7 x 10 = 70
```

</details>

### Exercice 2 : trois essais seulement

Reprenez le programme du mot de passe. Après trois erreurs, il affiche « Compte bloqué » et s'arrête.

<details>
<summary>Indice</summary>

Il faut compter les essais, et combiner deux conditions : le mot de passe est faux **et** il reste des essais.

</details>

<details>
<summary>Solution</summary>

```java
void main() {
    final String ATTENDU = "java25";
    int essais = 0;
    boolean trouve = false;

    while (!trouve && essais < 3) {
        String saisie = IO.readln("Mot de passe : ");
        essais++;
        trouve = saisie.equals(ATTENDU);
    }

    if (trouve) {
        IO.println("Accès autorisé");
    } else {
        IO.println("Compte bloqué");
    }
}
```

```text
Mot de passe : a
Mot de passe : b
Mot de passe : c
Compte bloqué
```

</details>

### Exercice 3 : compter les chiffres

Demandez un nombre entier positif, puis affichez combien il a de chiffres. Par exemple, 6200 en a 4.

<details>
<summary>Indice</summary>

Diviser un entier par 10 enlève son dernier chiffre : `6200 / 10` donne `620`.

</details>

<details>
<summary>Solution</summary>

```java
void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre : "));
    int chiffres = 0;
    do {
        nombre = nombre / 10;
        chiffres++;
    } while (nombre > 0);
    IO.println("Chiffres : " + chiffres);
}
```

```text
Nombre : 6200
Chiffres : 4
```

Avec `while`, le nombre 0 donnerait zéro chiffre. `do while` fait au moins un tour, et répond 1.

</details>

### Exercice 4 : la saisie de mini-budget

Demandez des dépenses jusqu'à ce que l'on tape `0`. Affichez ensuite leur nombre, le total, la plus grande, et ce qu'il reste sur un budget de 12000. Si le budget est dépassé, dites-le :

```text
Dépense, 0 pour finir : 4800
Dépense, 0 pour finir : 6200
Dépense, 0 pour finir : 1500
Dépense, 0 pour finir : 0
Nombre : 3
Total : 12500
La plus grande : 6200
Budget dépassé de 500
```

<details>
<summary>Solution</summary>

```java
void main() {
    final int BUDGET = 12000;
    int nombre = 0;
    int total = 0;
    int maximum = 0;

    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    while (montant != 0) {
        nombre++;
        total += montant;
        if (montant > maximum) {
            maximum = montant;
        }
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }

    IO.println("Nombre : " + nombre);
    IO.println("Total : " + total);
    IO.println("La plus grande : " + maximum);
    if (total > BUDGET) {
        IO.println("Budget dépassé de " + (total - BUDGET));
    } else {
        IO.println("Reste : " + (BUDGET - total));
    }
}
```

</details>

## 12. Vérifier ses acquis

1. Combien de tours fait `for (int i = 0; i < 5; i++)` ?
2. Quelle boucle s'exécute toujours au moins une fois ?
3. Quelle est la différence entre `break` et `continue` ?
4. Pourquoi déclare-t-on `total` avant la boucle ?
5. Comment arrêter une boucle sans fin dans le terminal ?

<details>
<summary>Réponses</summary>

1. Cinq : 0, 1, 2, 3 et 4.
2. `do while`, car elle vérifie la condition à la fin du tour.
3. `break` quitte la boucle, `continue` passe au tour suivant.
4. Sinon, il repartirait de zéro à chaque tour, et n'existerait plus après la boucle.
5. Avec `Ctrl+C`.

</details>

## À retenir

- Une boucle écrit une instruction une fois et l'exécute autant de fois qu'il le faut.
- `for` quand on connaît le nombre de tours, `while` quand on ne le connaît pas.
- Une ligne du bloc doit finir par rendre la condition fausse.

**Module suivant :** [tableaux et textes](../module-05/README.md). Votre programme additionne les dépenses, mais les oublie aussitôt. Il va apprendre à les garder.
