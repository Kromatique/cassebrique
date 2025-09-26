
# Projet Java - Casse Briques

*BTS SIO SLAM - Projet réalisé par Julia et Florian*

## Présentation

Ce projet est une version personnalisée du casse-briques en Java.
On a ajouté plusieurs mécaniques de jeu (bonus, malus, niveaux, vies, etc.) pour enrichir le gameplay.

---

## Fonctionnalités ajoutées

### 1. Brique qui rétrécit la barre

👤 **Julia** – 2 points

Lorsqu’une brique spéciale est cassée, la barre se rétrécit pendant 30 secondes (sauf si une brique rose annule l’effet).

```java
case PETITEBARRE :  
    barre.setMiLargeur(12);
    tempsEffetPetiteBarre = System.currentTimeMillis();
    (...)
    timerPetiteBarre = new javax.swing.Timer(30000, e -> {
        barre.setMiLargeur(25);
        tempsEffetPetiteBarre = 0;
    });
    timerPetiteBarre.start();
```

---

### 2. Effets temporaires (30 secondes)

👤 **Julia** – 4 points

Les bonus comme la rapidité disparaissent automatiquement après 30 secondes.

```java
tempsEffetRapide = System.currentTimeMillis();
(...)
timerRapide = new javax.swing.Timer(30000, e -> {
    delai = DELAI;
    tempsEffetRapide = 0;
});
```

---

### 3. Brique résistante (3 coups nécessaires)

👤 **Julia** – 5 points

La couleur change à chaque coup, et la brique ne se détruit qu’au 3ème impact.

```java
class BriqueResistante extends Brique {
    private int resistance = 3;
    (...)
    public int choc() {
        resistance--;
        if (resistance == 2) couleur = new Color(0,150,0);
        else if (resistance == 1) couleur = new Color(0,200,0);
        else if (resistance == -1) detruite = true;
        return SIMPLE;
    }
}
```

---

### 4. Plusieurs niveaux de jeu

👤 **Julia** – 3 points

```java
case GAGNE :
    if (mur.niveauSuivant()) {
        JOptionPane.showMessageDialog(this,"Niveau " + mur.getNiveauActuel() + " !");
        (...)
    } else {
        JOptionPane.showMessageDialog(this,"Bravo, vous avez terminé tous les niveaux !");
        fini = true;
    }
```

---

### 5. Gestion des vies (3 vies au départ)

👤 **Florian** – 4 points

```java
vie = 3;
(...)
for (int i = 0; i < vie; i++) {
    GradientPaint gradient = new GradientPaint(...);
    comp2D.setPaint(gradient);
    (...)
}
```

---

### 6. Brique qui dédouble la boule

👤 **Florian** – 6 points

```java
class BriqueDedouble extends Brique {
    public int choc() {
        super.choc();
        return DEDOUBLE;
    }
}
(...)
case DEDOUBLE :
    for (Boule boule : boules) {
        Boule nouvelleBoule = new Boule();
        nouvelleBoule.place(boule.getX(), boule.getY());
        (...)
        nouvellesBoules.add(nouvelleBoule);
    }
    boules.addAll(nouvellesBoules);
```

---

### 7. Bonus qui tombent des briques

👤 **Florian** – 8 points

Lorsqu’une brique est cassée, un carré coloré descend. S’il est attrapé par la barre, l’effet est appliqué.


```java
class Bonus {
    private int x, y, typeBonus;
    private Color couleur;
    (...)
    public void deplace() { y += vitesse; }
    public boolean collision(Barre barre) { (...) }
    public void dessine(Graphics2D motif) {
        motif.setColor(couleur);
        motif.fillRect(x, y, largeur, hauteur);
    }
}
```

---

## Répartition des tâches

* **Julia** : briques spéciales (rétrécissement, résistance, niveaux, temps des effets).
* **Florian** : gestion des vies, bonus qui tombent, brique de dédoublement.

---

