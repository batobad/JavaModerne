# Module 6 : les méthodes, et une première synthèse

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- donner un nom à un calcul et le réutiliser ;
- transmettre des valeurs à une méthode et récupérer son résultat ;
- savoir où une variable existe, et où elle n'existe plus ;
- écrire un premier programme complet, avec un menu.

**Avant de commencer :** faites le [module 5](../module-05/README.md).

## 1. Le problème de départ

On calcule le total de deux départements :

**Le fichier : `SansMethode.java`**

```java
void main() {
    int[] informatique = {4800, 1500};
    int[] commercial = {6200, 780};

    int totalInformatique = 0;
    for (int montant : informatique) {
        totalInformatique += montant;
    }

    int totalCommercial = 0;
    for (int montant : commercial) {
        totalCommercial = montant;
    }

    IO.println("Informatique : " + totalInformatique);
    IO.println("Commercial : " + totalCommercial);
}
```

```bash
java SansMethode.java
```

```text
Informatique : 6300
Commercial : 780
```

Le total du Commercial est faux : il devrait être 6980. En recopiant la boucle, on a écrit `=` au lieu de `+=`. **Un calcul recopié, c'est une occasion de plus de se tromper.** Et si l'on trouve une erreur dans une copie, il faut penser à corriger toutes les autres.

## 2. Donner un nom à un calcul : la méthode

Une **méthode** est une suite d'instructions qui a un nom. On l'écrit une fois et on l'utilise autant de fois que l'on veut :

**Le fichier : `AvecMethode.java`**

```java
int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

void main() {
    int[] informatique = {4800, 1500};
    int[] commercial = {6200, 780};

    IO.println("Informatique : " + total(informatique));
    IO.println("Commercial : " + total(commercial));
}
```

```bash
java AvecMethode.java
```

```text
Informatique : 6300
Commercial : 6980
```

Lisons la première ligne, `int total(int[] montants)` :

- **`int`** est le type du résultat ;
- **`total`** est le nom de la méthode ;
- **`int[] montants`** est ce qu'il faut lui donner pour qu'elle travaille : son **paramètre**.

**`return somme;`** termine la méthode et donne le résultat à celui qui l'a demandé.

Dans `main`, `total(informatique)` est un **appel**. Java part exécuter la méthode, puis revient avec le résultat, comme si l'on avait écrit `6300` à cet endroit.

**Ce qui change :**

| Code recopié | Méthode |
| --- | --- |
| Une correction par copie | Une seule correction |
| Il faut lire la boucle pour comprendre | Le nom `total` suffit |
| Difficile à vérifier | On peut essayer la méthode seule |

`main` est elle aussi une méthode. Java l'appelle au démarrage.

## 3. Une méthode sans résultat : `void`

Certaines méthodes agissent, mais ne donnent rien en retour. On écrit `void`, « vide », à la place du type :

**Le fichier : `Actions.java`**

```java
void saluer(String prenom) {
    IO.println("Bonjour " + prenom + " !");
}

void afficherLigne(String libelle, int montant) {
    IO.println(String.format("%-14s %6d", libelle, montant));
}

void main() {
    saluer("Awa");
    afficherLigne("Ordinateurs", 4800);
    afficherLigne("Salon", 6200);
}
```

```bash
java Actions.java
```

```text
Bonjour Awa !
Ordinateurs      4800
Salon            6200
```

`afficherLigne` a deux paramètres, séparés par une virgule. À l'appel, on donne les valeurs **dans le même ordre**.

**Afficher n'est pas retourner.** `IO.println` montre une valeur à l'écran, puis on ne peut plus s'en servir. `return` la rend au programme, qui peut la comparer, l'additionner ou l'afficher. Quand vous hésitez, retournez la valeur : celui qui appelle décidera quoi en faire.

## 4. `return` arrête la méthode

**Le fichier : `Retour.java`**

```java
String niveau(int montant) {
    if (montant >= 5000) {
        return "direction";
    }
    if (montant >= 1000) {
        return "responsable";
    }
    return "aucun";
}

void main() {
    IO.println("6200 : " + niveau(6200));
    IO.println("780 : " + niveau(780));
}
```

```bash
java Retour.java
```

```text
6200 : direction
780 : aucun
```

Dès le premier `return` rencontré, la méthode se termine. Le compilateur vérifie que **tous** les chemins donnent un résultat. Sans la dernière ligne, il afficherait `missing return statement`.

## 5. Où une variable existe-t-elle ?

Une variable existe seulement dans le bloc `{ }` où elle est déclarée. Cette zone s'appelle sa **portée**.

**Le fichier : `pannes/Portee.java`**

```java
int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

void main() {
    int[] depenses = {4800, 1500};
    total(depenses);
    IO.println(somme);
}
```

```bash
java pannes/Portee.java
```

```text
pannes/Portee.java:12: error: cannot find symbol
    IO.println(somme);
               ^
  symbol:   variable somme
  location: class Portee
1 error
error: compilation failed
```

`somme` n'existe que dans `total`. Pour récupérer sa valeur, il faut ranger le résultat : `int resultat = total(depenses);`.

C'est une bonne nouvelle. Deux méthodes peuvent avoir chacune une variable `i` ou `somme` sans jamais se gêner. Vous pouvez donc écrire une méthode sans connaître tout le reste du programme.

## 6. Que reçoit vraiment une méthode ?

**Le fichier : `CeQueRecoit.java`**

```java
void doublerNombre(int montant) {
    montant = montant * 2;
}

void doublerCases(int[] montants) {
    for (int i = 0; i < montants.length; i++) {
        montants[i] = montants[i] * 2;
    }
}

void main() {
    int montant = 100;
    doublerNombre(montant);
    IO.println("Nombre : " + montant);

    int[] montants = {100, 200};
    doublerCases(montants);
    IO.println("Tableau : " + montants[0] + " et " + montants[1]);
}
```

```bash
java CeQueRecoit.java
```

```text
Nombre : 100
Tableau : 200 et 400
```

Le nombre n'a pas changé, mais le tableau si ! Pourquoi ?

**Java donne toujours une copie de ce que contient la variable.**

- Une variable `int` contient le nombre. La méthode reçoit une copie du nombre, et la modifier ne touche pas l'original.
- Une variable tableau contient **l'adresse** du tableau, comme on l'a vu pour les textes au module 3. La méthode reçoit une copie de l'adresse, qui mène au **même** tableau.

Imaginez que vous donniez à quelqu'un l'adresse de votre maison, recopiée sur un papier. Cette personne a son propre papier, mais si elle repeint la porte, c'est bien votre porte.

**Le conseil :** une méthode qui modifie un tableau reçu surprend celui qui l'appelle. Si c'est voulu, dites-le dans son nom, comme `doublerCases`.

## 7. Plusieurs méthodes, le même nom

**Le fichier : `Surcharge.java`**

```java
int moyenne(int a, int b) {
    return (a + b) / 2;
}

double moyenne(double a, double b) {
    return (a + b) / 2;
}

double moyenne(int[] valeurs) {
    int somme = 0;
    for (int valeur : valeurs) {
        somme += valeur;
    }
    return (double) somme / valeurs.length;
}

void main() {
    int[] notes = {12, 15, 8};
    IO.println(moyenne(10, 13));
    IO.println(moyenne(10.0, 13.0));
    IO.println(moyenne(notes));
}
```

```bash
java Surcharge.java
```

```text
11
11.5
11.666666666666666
```

Cela s'appelle la **surcharge**. Java choisit la bonne méthode d'après les valeurs que vous donnez. Cela évite d'inventer `moyenneEntiers` et `moyenneTableau`. Le type du résultat ne suffit pas : ce sont les paramètres qui doivent être différents.

## 8. Une méthode en appelle une autre

**Le fichier : `Composer.java`**

```java
int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

boolean depasse(int[] montants, int budget) {
    return total(montants) > budget;
}

void main() {
    int[] commercial = {6200, 780};
    IO.println("Dépassement : " + depasse(commercial, 7000));
}
```

```bash
java Composer.java
```

```text
Dépassement : false
```

`depasse` ne refait pas le calcul : elle le demande à `total`. C'est ainsi que se construit un grand programme, avec de petites méthodes simples.

**Une bonne méthode** fait une seule chose, et son nom le dit : un verbe pour une action, comme `afficherMenu`, ou le nom du résultat, comme `total`. Si vous avez besoin de « et » pour la décrire, coupez-la en deux.

## 9. Erreurs fréquentes

| Message | Cause | Solution |
| --- | --- | --- |
| `missing return statement` | Un chemin ne donne pas de résultat | Ajouter le `return` manquant |
| `cannot find symbol` | Variable d'une autre méthode, ou nom mal écrit | La recevoir en paramètre, ou ranger le résultat |
| `method ... cannot be applied to given types` | Mauvais nombre ou mauvais type de valeurs | Comparer l'appel aux paramètres |
| `'void' type not allowed here` | On utilise le résultat d'une méthode `void` | L'appeler seule, ou lui donner un `return` |
| `unreachable statement` | Une instruction suit un `return` | La déplacer avant |

## 10. À vous de jouer

### Exercice 1 : le rectangle

Écrivez deux méthodes, `aire` et `perimetre`, qui reçoivent la largeur et la hauteur d'un rectangle. Essayez-les avec 3 et 5.

<details>
<summary>Solution</summary>

```java
int aire(int largeur, int hauteur) {
    return largeur * hauteur;
}

int perimetre(int largeur, int hauteur) {
    return 2 * (largeur + hauteur);
}

void main() {
    IO.println("Aire : " + aire(3, 5));
    IO.println("Périmètre : " + perimetre(3, 5));
}
```

```text
Aire : 15
Périmètre : 16
```

</details>

### Exercice 2 : les outils de mini-budget

Écrivez trois méthodes qui reçoivent un tableau de dépenses : `total`, `moyenne` et `maximum`. Essayez-les avec 4800, 6200, 1500, 780 et 120. Que doit faire `moyenne` avec un tableau vide ?

<details>
<summary>Solution</summary>

```java
int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

double moyenne(int[] montants) {
    if (montants.length == 0) {
        return 0;
    }
    return (double) total(montants) / montants.length;
}

int maximum(int[] montants) {
    int resultat = 0;
    for (int montant : montants) {
        if (montant > resultat) {
            resultat = montant;
        }
    }
    return resultat;
}

void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    IO.println("Total : " + total(depenses));
    IO.println("Moyenne : " + moyenne(depenses));
    IO.println("Maximum : " + maximum(depenses));
}
```

```text
Total : 13400
Moyenne : 2680.0
Maximum : 6200
```

Avec un tableau vide, on diviserait par zéro. Ici, on a choisi de répondre 0. Ce qui compte est d'y avoir pensé.

</details>

## 11. Synthèse : un programme complet

Voici de quoi réunir tout ce que vous avez appris dans les modules 1 à 6. Prenez votre temps, et construisez le programme morceau par morceau.

**Le programme demandé :** un convertisseur avec un menu. Il propose de convertir des kilomètres en miles, des degrés Celsius en Fahrenheit, ou de quitter. Après chaque réponse, il revient au menu. Il affiche à la fin le nombre de conversions faites.

- 1 kilomètre = 0.621371 mile
- Fahrenheit = Celsius × 9 / 5 + 32

```text
1. Kilomètres en miles
2. Celsius en Fahrenheit
3. Quitter
Votre choix : 1
Kilomètres : 42
Miles : 26.097582

1. Kilomètres en miles
2. Celsius en Fahrenheit
3. Quitter
Votre choix : 2
Celsius : 30
Fahrenheit : 86.0

1. Kilomètres en miles
2. Celsius en Fahrenheit
3. Quitter
Votre choix : 7
Choix inconnu

1. Kilomètres en miles
2. Celsius en Fahrenheit
3. Quitter
Votre choix : 3
Conversions faites : 2
```

**Une méthode de travail :**

1. Écrivez `afficherMenu`, et appelez-la dans `main`. Lancez.
2. Ajoutez la lecture du choix et le `switch`, avec de simples messages. Lancez.
3. Écrivez les méthodes de conversion, et essayez-les seules. Lancez.
4. Ajoutez la boucle, puis le compteur. Lancez.

Lancer le programme après chaque étape change tout : si quelque chose casse, l'erreur est dans les dernières lignes écrites.

<details>
<summary>Indice</summary>

Le menu doit s'afficher au moins une fois : quelle boucle convient ? Lisez aussi les nombres avec `Double.parseDouble`.

</details>

<details>
<summary>Solution</summary>

```java
// Des constantes, visibles par toutes les méthodes du fichier.
final double MILES_PAR_KILOMETRE = 0.621371;
final String QUITTER = "3";

void afficherMenu() {
    IO.println("1. Kilomètres en miles");
    IO.println("2. Celsius en Fahrenheit");
    IO.println("3. Quitter");
}

double enMiles(double kilometres) {
    return kilometres * MILES_PAR_KILOMETRE;
}

double enFahrenheit(double celsius) {
    return celsius * 9 / 5 + 32;
}

double lireNombre(String question) {
    return Double.parseDouble(IO.readln(question));
}

void main() {
    int conversions = 0;
    String choix;

    do {
        afficherMenu();
        choix = IO.readln("Votre choix : ");

        switch (choix) {
            case "1":
                double kilometres = lireNombre("Kilomètres : ");
                IO.println("Miles : " + enMiles(kilometres));
                conversions++;
                break;
            case "2":
                double celsius = lireNombre("Celsius : ");
                IO.println("Fahrenheit : " + enFahrenheit(celsius));
                conversions++;
                break;
            case QUITTER:
                IO.println("Conversions faites : " + conversions);
                break;
            default:
                IO.println("Choix inconnu");
                break;
        }
        IO.println();
    } while (!choix.equals(QUITTER));
}
```

- `main` se lit presque comme une phrase : les détails sont dans les méthodes.
- Les deux constantes sont écrites en dehors des méthodes, donc toutes peuvent les utiliser.
- On écrit `celsius * 9 / 5`, et non `celsius * (9 / 5)` : `9 / 5` seul donnerait 1.

**Pour aller plus loin :** transformez ce programme en calculatrice, avec les quatre opérations. Que faire quand on demande une division par zéro ?

</details>

## 12. Vérifier ses acquis

1. Quelle est la différence entre afficher et retourner ?
2. Que veut dire `void` ?
3. Une méthode peut-elle lire une variable déclarée dans `main` ?
4. Une méthode reçoit un `int` et le modifie. La variable de `main` change-t-elle ? Et une case de tableau ?
5. Peut-on avoir deux méthodes `total` dans le même fichier ?

<details>
<summary>Réponses</summary>

1. Afficher montre la valeur à l'écran. Retourner la rend au programme, qui peut s'en resservir.
2. La méthode ne donne pas de résultat.
3. Non, elle doit la recevoir en paramètre.
4. L'`int` ne change pas. La case, si.
5. Oui, si leurs paramètres sont différents.

</details>

## À retenir

- Une méthode donne un nom à un calcul, que l'on corrige à un seul endroit.
- Elle reçoit des paramètres et rend un résultat avec `return`. Ses variables n'existent que chez elle.
- On construit un programme par petites étapes, en le lançant après chacune.

**Module suivant :** [classes et objets](../module-07/README.md). Vos dépenses auront enfin leur propre type.
