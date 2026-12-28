# Module 11 : sujets avancés

**Une question, un passage pas clair ?** Venez en parler dans les [Discussions](https://github.com/batobad/JavaModerne/discussions).

À la fin de ce module, vous saurez :

- appeler une fonction écrite en C depuis Java ;
- signer un document avec un algorithme conçu pour résister aux ordinateurs quantiques ;
- partager un secret, et en tirer plusieurs clés ;
- lire le contenu d'un fichier `.class` ;
- reconnaître les nouveautés encore en essai dans Java 25.

**Avant de commencer :** faites le [module 10](../module-10/README.md).

> [!NOTE]
> Ce module est une découverte. Beaucoup de développeurs n'utiliseront jamais ces API directement. En revanche, leurs bibliothèques s'en servent. Les parties sont indépendantes : choisissez celles qui vous intéressent.

Chaque exemple tient dans un seul fichier, dans [le dossier src](src/io/github/batobad/module11).

## 1. Appeler du code C (Java 22)

Des bibliothèques très utiles sont écrites en C : calcul, image, jeu vidéo, base de données. Avant Java 22, il fallait passer par JNI, et donc écrire et compiler du code C. L'API **Foreign Function & Memory** permet de tout faire en Java.

L'exemple appelle `strlen`, la fonction du C qui donne la longueur d'un texte.

**Le programme : `LongueurC.java`**

```java
package io.github.batobad.module11;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class LongueurC {

    void main() throws Throwable {
        Linker systeme = Linker.nativeLinker();
        MethodHandle strlen = systeme.downcallHandle(
                systeme.defaultLookup().findOrThrow("strlen"),
                FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));

        try (Arena memoire = Arena.ofConfined()) {
            MemorySegment texte = memoire.allocateFrom("Écrans");
            long longueur = (long) strlen.invokeExact(texte);
            IO.println("Longueur en C : " + longueur);
            IO.println("Longueur en Java : " + "Écrans".length());
        }
    }
}
```

- `Linker` relie Java au système. `defaultLookup()` cherche la fonction dans la bibliothèque standard du C.
- `FunctionDescriptor.of(...)` décrit la fonction. On donne d'abord ce qu'elle renvoie, un `long`, puis ce qu'elle reçoit, une adresse.
- `MethodHandle` est un lien vers la fonction. `invokeExact` l'appelle.
- `Arena` réserve de la mémoire en dehors de Java. À la fin du `try`, cette mémoire est libérée.
- `allocateFrom` copie le texte dans cette mémoire, au format attendu par le C.

```bash
java --enable-native-access=ALL-UNNAMED cours/module-11/src/io/github/batobad/module11/LongueurC.java
```

```text
Longueur en C : 7
Longueur en Java : 6
```

**Pourquoi 7 et 6 ?** Le C compte les octets, et `É` en occupe deux en UTF-8. Java compte ses propres unités de texte, et `É` n'en occupe qu'une.

> [!IMPORTANT]
> Une erreur dans la description de la fonction peut arrêter toute la machine Java, sans exception. L'option `--enable-native-access` dit donc clairement que vous acceptez ce risque. Sans elle, Java 25 affiche un avertissement.

Pour une grande bibliothèque, l'outil [jextract](https://github.com/openjdk/jextract) écrit ces descriptions à votre place.

## 2. Signer un document (Java 24)

Une **signature** prouve deux choses : l'auteur du document, et le fait que personne ne l'a modifié. Elle utilise deux clés :

- la **clé privée**, gardée secrète, sert à signer ;
- la **clé publique**, donnée à tous, sert à vérifier.

Un futur ordinateur quantique assez puissant pourrait casser les algorithmes actuels, comme RSA. Java 24 ajoute donc deux algorithmes dits **post-quantiques** : ML-DSA pour signer, et ML-KEM pour partager un secret.

**Le programme : `SignerFacture.java`**

```java
package io.github.batobad.module11;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;

public class SignerFacture {

    void main() throws GeneralSecurityException {
        KeyPair cles = KeyPairGenerator.getInstance("ML-DSA").generateKeyPair();
        byte[] facture = "Ordinateurs;4800".getBytes(StandardCharsets.UTF_8);
        byte[] modifiee = "Ordinateurs;9800".getBytes(StandardCharsets.UTF_8);

        byte[] signature = signer(facture, cles.getPrivate());

        IO.println("Facture d'origine valide ? " + verifier(facture, signature, cles.getPublic()));
        IO.println("Facture modifiée valide ? " + verifier(modifiee, signature, cles.getPublic()));
        IO.println("Taille de la signature : " + signature.length + " octets");
    }

    byte[] signer(byte[] donnees, PrivateKey cle) throws GeneralSecurityException {
        Signature outil = Signature.getInstance("ML-DSA");
        outil.initSign(cle);
        outil.update(donnees);
        return outil.sign();
    }

    boolean verifier(byte[] donnees, byte[] signature, PublicKey cle) throws GeneralSecurityException {
        Signature outil = Signature.getInstance("ML-DSA");
        outil.initVerify(cle);
        outil.update(donnees);
        return outil.verify(signature);
    }
}
```

```bash
java cours/module-11/src/io/github/batobad/module11/SignerFacture.java
```

```text
Facture d'origine valide ? true
Facture modifiée valide ? false
Taille de la signature : 3309 octets
```

Un seul chiffre a changé, et la signature n'est plus valide.

**Le prix à payer :** une signature ML-DSA est bien plus grande qu'une signature RSA courante, de 256 octets.

## 3. Partager un secret (Java 21 et 24)

Pour chiffrer un échange, le client et le serveur ont besoin du même secret. Ils ne peuvent pas l'envoyer en clair sur le réseau. Un **KEM** règle ce problème : le client crée un secret et le place dans une enveloppe que seul le serveur peut ouvrir.

L'API `KEM` date de Java 21, l'algorithme ML-KEM de Java 24.

**Le programme : `EchangerSecret.java`**

```java
package io.github.batobad.module11;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import javax.crypto.KEM;
import javax.crypto.SecretKey;

public class EchangerSecret {

    void main() throws GeneralSecurityException {
        // Le serveur crée ses clés et publie sa clé publique.
        KeyPair serveur = KeyPairGenerator.getInstance("ML-KEM").generateKeyPair();
        KEM outil = KEM.getInstance("ML-KEM");

        // Le client crée un secret, et son enveloppe pour le serveur.
        KEM.Encapsulated envoi = outil.newEncapsulator(serveur.getPublic()).encapsulate();
        SecretKey secretClient = envoi.key();

        // Le serveur ouvre l'enveloppe avec sa clé privée.
        SecretKey secretServeur = outil.newDecapsulator(serveur.getPrivate())
                .decapsulate(envoi.encapsulation());

        IO.println("Même secret ? " + Arrays.equals(secretClient.getEncoded(), secretServeur.getEncoded()));
    }
}
```

```bash
java cours/module-11/src/io/github/batobad/module11/EchangerSecret.java
```

```text
Même secret ? true
```

Seule l'enveloppe, `envoi.encapsulation()`, passe sur le réseau.

## 4. Tirer plusieurs clés d'un secret (Java 25)

On ne doit pas utiliser la même clé pour tout. Une fonction de **dérivation**, ou KDF, produit plusieurs clés à partir d'un seul secret. Java 25 ajoute une API pour cela.

**Le programme : `DeriverCles.java`**

```java
package io.github.batobad.module11;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.KDF;
import javax.crypto.SecretKey;
import javax.crypto.spec.HKDFParameterSpec;

public class DeriverCles {

    void main() throws GeneralSecurityException {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);

        SecretKey factures = deriver(secret, "factures");
        SecretKey salaires = deriver(secret, "salaires");

        IO.println("Taille d'une clé : " + factures.getEncoded().length + " octets");
        IO.println("Clés identiques ? " + Arrays.equals(factures.getEncoded(), salaires.getEncoded()));
    }

    SecretKey deriver(byte[] secret, String usage) throws GeneralSecurityException {
        KDF kdf = KDF.getInstance("HKDF-SHA256");
        return kdf.deriveKey("AES", HKDFParameterSpec.ofExtract()
                .addIKM(secret)
                .thenExpand(usage.getBytes(StandardCharsets.UTF_8), 32));
    }
}
```

- `addIKM(secret)` donne le secret de départ.
- `thenExpand(usage, 32)` crée une clé de 32 octets pour cet usage. Le même secret et le même usage donnent toujours la même clé.

```bash
java cours/module-11/src/io/github/batobad/module11/DeriverCles.java
```

```text
Taille d'une clé : 32 octets
Clés identiques ? false
```

> [!IMPORTANT]
> Ces exemples montrent les API. Ils ne suffisent pas à protéger une vraie application. Pour sécuriser des échanges, utilisez HTTPS. Pour stocker des mots de passe, HKDF ne convient pas : utilisez une bibliothèque faite pour cela, par exemple avec Argon2.

## 5. Lire un fichier `.class` (Java 24)

Le compilateur transforme votre code en **bytecode**, rangé dans des fichiers `.class`. Des outils comme Spring ou Hibernate lisent et écrivent ce bytecode. Ils utilisaient des bibliothèques à part, à mettre à jour à chaque version de Java. L'API **Class-File** est maintenant dans le JDK.

Le programme lit l'interface `Runnable` :

**Le programme : `LireClasse.java`**

```java
package io.github.batobad.module11;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;

public class LireClasse {

    void main() throws IOException {
        byte[] octets;
        try (InputStream source = Runnable.class.getResourceAsStream("Runnable.class")) {
            octets = source.readAllBytes();
        }

        ClassModel classe = ClassFile.of().parse(octets);
        IO.println("Nom : " + classe.thisClass().asInternalName());
        IO.println("Version : " + classe.majorVersion());
        for (MethodModel methode : classe.methods()) {
            IO.println("Méthode : " + methode.methodName().stringValue());
        }
    }
}
```

```bash
java cours/module-11/src/io/github/batobad/module11/LireClasse.java
```

```text
Nom : java/lang/Runnable
Version : 69
Méthode : run
```

Le numéro 69 correspond à Java 25. Vous l'avez peut-être déjà croisé dans une `UnsupportedClassVersionError`. Cette erreur veut dire : « cette classe a été compilée pour une version de Java plus récente que la vôtre ».

| Java | 8 | 11 | 17 | 21 | 25 |
| --- | --- | --- | --- | --- | --- |
| Version du fichier | 52 | 55 | 61 | 65 | 69 |

Pour trouver le numéro, ajoutez 44 à la version de Java.

## 6. Ce qui est encore en essai dans Java 25

Ces nouveautés ne sont pas définitives. Essayez-les, mais ne les utilisez pas en production.

| Nouveauté | Idée | État dans Java 25 |
| --- | --- | --- |
| Concurrence structurée | Gérer un groupe de tâches comme une seule. Voir le [module 6](../module-06/README.md) | 5e preview |
| Types primitifs dans les patterns | Écrire `case int n`, ou `valeur instanceof byte` | 3e preview |
| Stable Values, renommées ensuite Lazy Constants | Une valeur calculée une seule fois, au premier besoin | 1re preview |
| Vector API | Calculer sur plusieurs nombres en une instruction du processeur | 10e incubation |

Le projet **Valhalla**, qui prépare des objets plus légers appelés « objets valeur », n'est pas présent dans Java 25.

**Comment suivre la suite ?** Une nouvelle version de Java sort tous les six mois, en mars et en septembre. La liste des changements est sur [openjdk.org](https://openjdk.org/projects/jdk/).

## 7. À vous de jouer

### Exercice 1 : une autre fonction C

La fonction `toupper` du C met une lettre en majuscule. Elle reçoit un `int` et renvoie un `int`. Appelez-la avec la lettre `a`, dans une classe `MajusculeC`.

<details>
<summary>Indice</summary>

`ValueLayout.JAVA_INT` décrit un `int`. Il n'y a pas de texte à copier, donc pas besoin d'`Arena`.

</details>

<details>
<summary>Solution</summary>

```java
package io.github.batobad.module11;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class MajusculeC {

    void main() throws Throwable {
        Linker systeme = Linker.nativeLinker();
        MethodHandle toupper = systeme.downcallHandle(
                systeme.defaultLookup().findOrThrow("toupper"),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));

        int resultat = (int) toupper.invokeExact((int) 'a');
        IO.println((char) resultat);
    }
}
```

Résultat : `A`.

</details>

### Exercice 2 : signer le fichier des dépenses

Dans une classe `SignerFichier`, signez `budget-moderne/src/main/resources/depenses.csv` avec ML-DSA. Vérifiez la signature, puis changez un seul octet du tableau et vérifiez à nouveau.

<details>
<summary>Indice</summary>

`Files.readAllBytes(Path.of("..."))` lit le fichier sous forme d'octets. Changez l'octet en mémoire, pas dans le fichier.

</details>

<details>
<summary>Solution</summary>

```java
package io.github.batobad.module11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;

public class SignerFichier {

    void main() throws IOException, GeneralSecurityException {
        byte[] donnees = Files.readAllBytes(Path.of("budget-moderne/src/main/resources/depenses.csv"));
        KeyPair cles = KeyPairGenerator.getInstance("ML-DSA").generateKeyPair();

        Signature signature = Signature.getInstance("ML-DSA");
        signature.initSign(cles.getPrivate());
        signature.update(donnees);
        byte[] resultat = signature.sign();

        IO.println("Fichier d'origine : " + verifier(donnees, resultat, cles));
        donnees[0]++;
        IO.println("Fichier modifié : " + verifier(donnees, resultat, cles));
    }

    boolean verifier(byte[] donnees, byte[] signature, KeyPair cles) throws GeneralSecurityException {
        Signature outil = Signature.getInstance("ML-DSA");
        outil.initVerify(cles.getPublic());
        outil.update(donnees);
        return outil.verify(signature);
    }
}
```

Résultat : `true`, puis `false`.

</details>

### Exercice 3 : pour quelle version de Java ?

Dans une classe `VersionJava`, lisez `Application.class` dans `budget-java8/target/classes`, puis dans `budget-moderne/target/classes`. Affichez la version de Java de chacune. Lancez d'abord `mvn verify`.

<details>
<summary>Solution</summary>

```java
package io.github.batobad.module11;

import java.io.IOException;
import java.lang.classfile.ClassFile;
import java.nio.file.Path;
import java.util.List;

public class VersionJava {

    void main() throws IOException {
        for (String projet : List.of("budget-java8", "budget-moderne")) {
            Path fichier = Path.of(projet, "target/classes/io/github/batobad/budget/Application.class");
            int version = ClassFile.of().parse(fichier).majorVersion();
            IO.println(projet + " : Java " + (version - 44));
        }
    }
}
```

`budget-moderne` donne Java 25. `budget-java8` donne Java 8, ou Java 25 si vous avez changé son `pom.xml` au module 1.

</details>

## 8. Vérifier ses acquis

1. À quoi sert une `Arena` ?
2. Quelle clé sert à signer ? Laquelle sert à vérifier ?
3. Que protège ML-KEM ?
4. Que signifie `UnsupportedClassVersionError` ?
5. Peut-on utiliser une fonctionnalité en preview en production ?

<details>
<summary>Réponses</summary>

1. À réserver de la mémoire en dehors de Java, puis à la libérer au bon moment.
2. La clé privée signe, la clé publique vérifie.
3. Le partage d'un secret entre deux personnes ou deux machines.
4. La classe a été compilée pour une version de Java plus récente que celle qui la lance.
5. C'est déconseillé : elle peut changer ou disparaître dans la version suivante.

</details>

## Vous avez terminé le cours

Vous êtes parti d'une application Java 8. Vous savez maintenant l'écrire, la livrer, la mesurer et la migrer avec Java 25.

Pour la suite, appliquez une seule idée du cours à un de vos projets : un record à la place d'une classe de données, un `switch` avec des patterns, ou un thread virtuel pour des appels réseau. C'est en pratiquant sur votre propre code que vous retiendrez le mieux.

## Pour aller plus loin

- [JEP 454 : Foreign Function & Memory](https://openjdk.org/jeps/454)
- [JEP 497 : signature ML-DSA](https://openjdk.org/jeps/497)
- [JEP 496 : ML-KEM](https://openjdk.org/jeps/496)
- [JEP 510 : dérivation de clés](https://openjdk.org/jeps/510)
- [JEP 484 : Class-File API](https://openjdk.org/jeps/484)

**Retour au [sommaire du cours](../../README.md#suivre-le-cours)**
