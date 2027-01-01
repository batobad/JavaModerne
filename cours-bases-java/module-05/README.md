# Module 5 : tableaux et textes

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- ranger plusieurs valeurs dans un tableau et le parcourir ;
- éviter l'erreur la plus fréquente : lire une case qui n'existe pas ;
- découper, nettoyer et mettre en forme un texte.

**Avant de commencer :** faites le [module 4](../module-04/README.md).

## 1. Le problème de départ

Au module 4, le programme additionnait les dépenses et les oubliait aussitôt. Pour les garder, il faudrait une variable par dépense :

```java
int depense1 = 4800;
int depense2 = 6200;
int depense3 = 1500;
int depense4 = 780;
int depense5 = 120;
int total = depense1 + depense2 + depense3 + depense4 + depense5;
```

Une boucle ne peut pas passer de `depense1` à `depense2` : ce sont cinq boîtes sans aucun lien. Et pour cent dépenses, il faudrait cent noms.

## 2. Plusieurs valeurs sous un seul nom : le tableau

Un **tableau** est une rangée de cases qui portent un seul nom. Chaque case a un numéro, appelé **indice**.

**Le fichier : `Tableau.java`**

```java
void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};

    IO.println("Première : " + depenses[0]);
    IO.println("Dernière : " + depenses[4]);
    IO.println("Nombre de cases : " + depenses.length);

    depenses[4] = 150;
    IO.println("Dernière, corrigée : " + depenses[4]);
}
```

```bash
java Tableau.java
```

```text
Première : 4800
Dernière : 120
Nombre de cases : 5
Dernière, corrigée : 150
```

`int[]` se lit « tableau de `int` ». En mémoire, on peut l'imaginer ainsi :

| Indice | 0 | 1 | 2 | 3 | 4 |
| --- | --- | --- | --- | --- | --- |
| Valeur | 4800 | 6200 | 1500 | 780 | 120 |

> [!IMPORTANT]
> **Les indices commencent à 0.** Un tableau de cinq cases va de 0 à 4. La dernière case est donc toujours `depenses.length - 1`.

Toutes les cases ont le même type, et **la taille ne change plus** une fois le tableau créé.

### Parcourir avec un indice

Voilà pourquoi les développeurs font partir leur compteur de 0 :

**Le fichier : `Parcourir.java`**

```java
void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    int total = 0;

    for (int i = 0; i < depenses.length; i++) {
        IO.println("Case " + i + " : " + depenses[i]);
        total += depenses[i];
    }
    IO.println("Total : " + total);
}
```

```bash
java Parcourir.java
```

```text
Case 0 : 4800
Case 1 : 6200
Case 2 : 1500
Case 3 : 780
Case 4 : 120
Total : 13400
```

Ajoutez une sixième valeur entre les accolades : la boucle la prend en compte sans autre changement, grâce à `length`.

### Parcourir sans indice

Souvent, on veut juste les valeurs, et non leur numéro. L'indice devient alors une source d'erreurs inutile. Java propose une écriture plus sûre :

**Le fichier : `PourChaque.java`**

```java
void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    int total = 0;
    for (int montant : depenses) {
        total += montant;
    }
    IO.println("Total : " + total);
}
```

```bash
java PourChaque.java
```

```text
Total : 13400
```

On lit : « pour chaque `montant` du tableau `depenses` ». Il n'y a plus d'indice, donc plus de risque de se tromper de case.

**Sa limite :** elle ne permet ni de connaître le numéro de la case, ni de la modifier. Dans ces cas, gardez la boucle avec `i`.

### Lire une case qui n'existe pas

**Le fichier : `pannes/HorsTableau.java`**

```java
void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    IO.println(depenses[5]);
}
```

```bash
java pannes/HorsTableau.java
```

```text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
	at HorsTableau.main(HorsTableau.java:3)
```

« L'indice 5 est hors limites pour une longueur de 5. » Le compilateur n'a rien vu : l'erreur n'apparaît qu'à l'exécution. Elle vient presque toujours d'une boucle écrite avec `<=` au lieu de `<`.

## 3. Créer un tableau vide

Si l'on ne connaît pas encore les valeurs, on indique seulement le nombre de cases, avec `new` :

**Le fichier : `TableauVide.java`**

```java
void main() {
    int[] montants = new int[3];
    String[] libelles = new String[3];

    IO.println("Avant : " + montants[0] + " et " + libelles[0]);

    montants[0] = 4800;
    libelles[0] = "Ordinateurs";
    IO.println("Après : " + montants[0] + " et " + libelles[0]);
}
```

```bash
java TableauVide.java
```

```text
Avant : 0 et null
Après : 4800 et Ordinateurs
```

Java remplit les cases avec une valeur par défaut : `0` pour les nombres, `false` pour les `boolean`, et **`null`** pour les textes. `null` veut dire « rien » : la case ne contient encore aucun texte. Le module 7 y revient.

Écrire seulement `int[] montants;` ne crée **aucune case**. Cela donne un nom, c'est tout. C'est `new int[3]` qui crée les cases.

### Combien de cases sont vraiment remplies ?

Un tableau a une taille fixe. Mais on ne sait pas toujours combien de dépenses la personne va saisir. On prévoit alors un peu large, et l'on **compte** les cases remplies :

**Le fichier : `CasesRemplies.java`**

```java
void main() {
    int[] depenses = new int[100];
    int nombre = 0;

    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    while (montant != 0 && nombre < depenses.length) {
        depenses[nombre] = montant;
        nombre++;
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }

    for (int i = 0; i < nombre; i++) {
        IO.println("Dépense " + (i + 1) + " : " + depenses[i]);
    }
}
```

```bash
java CasesRemplies.java
```

```text
Dépense, 0 pour finir : 4800
Dépense, 0 pour finir : 6200
Dépense, 0 pour finir : 0
Dépense 1 : 4800
Dépense 2 : 6200
```

La seconde boucle s'arrête à `nombre`, et non à `length`. Sinon, elle afficherait 98 zéros.

Prévoir 100 cases reste un pari : la 101e dépense serait perdue. Le module 9 présente des listes qui grandissent toutes seules.

## 4. Un tableau à deux dimensions

Une grille a des lignes et des colonnes. On utilise deux indices : la ligne, puis la colonne.

**Le fichier : `DeuxDimensions.java`**

```java
void main() {
    int[][] ventes = {
        {10, 20, 30},
        {40, 50, 60}
    };

    IO.println("Ligne 1, colonne 2 : " + ventes[1][2]);

    for (int[] ligne : ventes) {
        int total = 0;
        for (int vente : ligne) {
            IO.print(vente + "  ");
            total += vente;
        }
        IO.println("= " + total);
    }
}
```

```bash
java DeuxDimensions.java
```

```text
Ligne 1, colonne 2 : 60
10  20  30  = 60
40  50  60  = 150
```

Un tableau à deux dimensions est un tableau **de tableaux** : chaque case de `ventes` contient une ligne. Java écrit `ventes[1][2]`, avec deux paires de crochets, et non `ventes[1,2]`.

## 5. Travailler avec un texte

Un `String` est lui aussi une suite de cases, avec un caractère dans chacune. Il apporte ses propres outils, appelés **méthodes**. On les écrit après un point :

**Le fichier : `Textes.java`**

```java
void main() {
    String saisie = "  Salon Java  ";
    String propre = saisie.trim();

    IO.println("[" + saisie + "]");
    IO.println("[" + propre + "]");
    IO.println("Longueur : " + propre.length());
    IO.println("Premier caractère : " + propre.charAt(0));
    IO.println("Majuscules : " + propre.toUpperCase());
    IO.println("Commence par Salon : " + propre.startsWith("Salon"));
    IO.println("Contient Python : " + propre.contains("Python"));
    IO.println("De la case 6 à la fin : " + propre.substring(6));
    IO.println("Vide : " + propre.isEmpty());
}
```

```bash
java Textes.java
```

```text
[  Salon Java  ]
[Salon Java]
Longueur : 10
Premier caractère : S
Majuscules : SALON JAVA
Commence par Salon : true
Contient Python : false
De la case 6 à la fin : Java
Vide : false
```

Ne confondez pas : un tableau a `length`, **sans** parenthèses. Un texte a `length()`, **avec** parenthèses.

### Un texte ne change jamais

**Le fichier : `TexteFixe.java`**

```java
void main() {
    String libelle = "salon";
    libelle.toUpperCase();
    IO.println(libelle);

    libelle = libelle.toUpperCase();
    IO.println(libelle);
}
```

```bash
java TexteFixe.java
```

```text
salon
SALON
```

`toUpperCase()` ne modifie pas le texte : elle en fabrique **un nouveau**. Si l'on ne range pas le résultat, il est perdu. On dit qu'un `String` est **immuable**.

Cela semble gênant, mais c'est une protection : quand vous donnez un texte à une autre partie du programme, elle ne peut pas le modifier dans votre dos.

### Découper un texte : `split`

Une dépense arrive souvent d'un fichier, sur une seule ligne : `Salon;Commercial;6200`. `split` la découpe à chaque point-virgule et donne un tableau :

**Le fichier : `Decouper.java`**

```java
void main() {
    String ligne = "Salon;Commercial;6200";
    String[] morceaux = ligne.split(";");

    String libelle = morceaux[0];
    String departement = morceaux[1];
    int montant = Integer.parseInt(morceaux[2]);

    IO.println(libelle + ", pour " + departement);
    IO.println("Avec 10 % de plus : " + (montant + montant / 10));
}
```

```bash
java Decouper.java
```

```text
Salon, pour Commercial
Avec 10 % de plus : 6820
```

**Un piège :** certains caractères ont un sens spécial pour `split`, comme `.` et `|`. Pour découper à chaque point, écrivez `split("\\.")`.

### Aligner des colonnes : `String.format`

Coller des morceaux avec `+` donne vite un affichage en zigzag. `String.format` part d'un modèle, avec des trous à remplir :

**Le fichier : `Aligner.java`**

```java
void main() {
    String[] libelles = {"Ordinateurs", "Salon", "Écrans"};
    int[] montants = {4800, 6200, 1500};

    for (int i = 0; i < libelles.length; i++) {
        IO.println(String.format("%-15s %8d", libelles[i], montants[i]));
    }
}
```

```bash
java Aligner.java
```

```text
Ordinateurs         4800
Salon               6200
Écrans              1500
```

| Trou | Veut dire |
| --- | --- |
| `%s` | Un texte |
| `%d` | Un nombre entier |
| `%.2f` | Un nombre à virgule, avec deux chiffres après la virgule |
| `%-15s` | Un texte sur 15 caractères, aligné à gauche |
| `%8d` | Un entier sur 8 caractères, aligné à droite |

### Construire un long texte : `StringBuilder`

**La difficulté.** Un `String` ne change jamais. Dans une boucle, `texte = texte + "..."` recopie donc tout le texte à chaque tour. Pour dix tours, ce n'est rien. Pour cent mille, le programme rame.

`StringBuilder` est un texte en construction, que l'on complète sans le recopier :

**Le fichier : `Construire.java`**

```java
void main() {
    String[] libelles = {"Ordinateurs", "Salon", "Écrans"};
    StringBuilder texte = new StringBuilder();

    for (String libelle : libelles) {
        texte.append("- ").append(libelle).append("\n");
    }
    IO.print(texte.toString());
}
```

```bash
java Construire.java
```

```text
- Ordinateurs
- Salon
- Écrans
```

`append` veut dire « ajouter à la fin ». `toString()` donne le `String` final. `"\n"` est un passage à la ligne. **En dehors des boucles, `+` suffit** et se lit mieux.

## 6. Erreurs fréquentes

| Message ou symptôme | Cause | Solution |
| --- | --- | --- |
| `ArrayIndexOutOfBoundsException` | Indice trop grand ou négatif | Vérifier `i < tableau.length` |
| `NullPointerException` | On utilise une case qui contient `null` | Remplir la case avant |
| La méthode semble ne rien faire | Résultat non rangé | `texte = texte.trim();` |
| `NumberFormatException: For input string: " 6200"` | Espace autour du nombre | `Integer.parseInt(texte.trim())` |
| Des zéros en trop à la fin | Boucle jusqu'à `length` | S'arrêter au nombre de cases remplies |
| `[I@...` s'affiche | On affiche le tableau lui-même | Le parcourir avec une boucle |

## 7. À vous de jouer

### Exercice 1 : la moyenne

Demandez cinq notes, rangez-les dans un tableau, puis affichez la moyenne et le nombre de notes au-dessus de la moyenne.

<details>
<summary>Indice</summary>

Il faut deux boucles. On ne peut comparer une note à la moyenne qu'une fois toutes les notes connues : c'est justement pour cela qu'il faut les garder.

</details>

<details>
<summary>Solution</summary>

```java
void main() {
    int[] notes = new int[5];
    int total = 0;
    for (int i = 0; i < notes.length; i++) {
        notes[i] = Integer.parseInt(IO.readln("Note " + (i + 1) + " : "));
        total += notes[i];
    }

    double moyenne = (double) total / notes.length;
    int auDessus = 0;
    for (int note : notes) {
        if (note > moyenne) {
            auDessus++;
        }
    }
    IO.println("Moyenne : " + moyenne);
    IO.println("Au-dessus : " + auDessus);
}
```

```text
Note 1 : 12
Note 2 : 15
Note 3 : 8
Note 4 : 14
Note 5 : 10
Moyenne : 11.8
Au-dessus : 3
```

Sans `(double)`, la division entre deux entiers donnerait 11.

</details>

### Exercice 2 : la grille

Rangez les nombres de 1 à 9 dans un tableau de trois lignes et trois colonnes, avec des boucles. Affichez la grille, puis la somme de la diagonale : 1, 5 et 9.

<details>
<summary>Solution</summary>

```java
void main() {
    int[][] grille = new int[3][3];
    int valeur = 1;
    for (int ligne = 0; ligne < 3; ligne++) {
        for (int colonne = 0; colonne < 3; colonne++) {
            grille[ligne][colonne] = valeur;
            valeur++;
        }
    }

    int diagonale = 0;
    for (int ligne = 0; ligne < 3; ligne++) {
        for (int colonne = 0; colonne < 3; colonne++) {
            IO.print(grille[ligne][colonne] + " ");
        }
        IO.println();
        diagonale += grille[ligne][ligne];
    }
    IO.println("Diagonale : " + diagonale);
}
```

```text
1 2 3 
4 5 6 
7 8 9 
Diagonale : 15
```

Sur la diagonale, la ligne et la colonne ont le même numéro.

</details>

### Exercice 3 : le tableau des dépenses

Partez de ces cinq lignes, et affichez un tableau aligné suivi du total :

```java
String[] lignes = {
    "Ordinateurs;Informatique;4800",
    "Salon;Commercial;6200",
    "Écrans;Informatique;1500",
    "Brochures;Commercial;780",
    "Forum emploi;RH;120"
};
```

```text
Ordinateurs    Informatique     4800
Salon          Commercial       6200
Écrans         Informatique     1500
Brochures      Commercial        780
Forum emploi   RH                120
Total : 13400
```

<details>
<summary>Solution</summary>

```java
void main() {
    String[] lignes = {
        "Ordinateurs;Informatique;4800",
        "Salon;Commercial;6200",
        "Écrans;Informatique;1500",
        "Brochures;Commercial;780",
        "Forum emploi;RH;120"
    };

    int total = 0;
    for (String ligne : lignes) {
        String[] morceaux = ligne.split(";");
        int montant = Integer.parseInt(morceaux[2]);
        IO.println(String.format("%-14s %-14s %6d", morceaux[0], morceaux[1], montant));
        total += montant;
    }
    IO.println("Total : " + total);
}
```

</details>

## 8. Vérifier ses acquis

1. Quel est l'indice de la dernière case d'un tableau de 8 cases ?
2. Que contiennent les cases juste après `new int[4]` ?
3. Quand faut-il garder la boucle avec `i` ?
4. Que vaut `texte` après `String texte = " oui "; texte.trim();` ?
5. Que donne `"a;b;c".split(";")` ?

<details>
<summary>Réponses</summary>

1. 7.
2. Des zéros.
3. Quand on a besoin du numéro de la case, ou quand on veut la modifier.
4. Toujours `" oui "`, car le résultat de `trim` n'a pas été rangé.
5. Un tableau de trois textes : `"a"`, `"b"` et `"c"`.

</details>

## À retenir

- Un tableau range plusieurs valeurs du même type sous un seul nom. Ses indices vont de 0 à `length - 1`.
- `for (int montant : depenses)` parcourt toutes les valeurs sans risque d'erreur d'indice.
- Un texte ne change jamais : ses méthodes en fabriquent un nouveau, qu'il faut ranger.

**Module suivant :** [les méthodes, et une première synthèse](../module-06/README.md). Vous donnerez un nom à un calcul, pour ne plus le recopier.
