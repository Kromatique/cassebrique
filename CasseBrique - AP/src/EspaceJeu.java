//package cassebriques;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;

class EspaceJeu extends JPanel implements Runnable, MouseListener,
                                          MouseMotionListener {

  // Delai entre 2 déplacements
  private final int DELAI=16;

  // Constantes rattachées aux phases de jeu
  private final int ATTEND=1;
  private final int ROULE=2;
  private final int SORT=3;
  private final int GAGNE=4;

  // Constantes rattachées aux types de briques
  private final int SIMPLE=0;
  private final int NORME=1;
  private final int RAPIDE=2;
  private final int PETITEBARRE=3;  
  private final int GROSSEBOULE=4;
  private final int DEDOUBLE=5;

  // Champs d'instance
  private Thread action;
  private boolean fini;
  private int phase;
  private int delai;
  private Barre barre;
  private ArrayList<Boule> boules;
  private Mur mur;
  private int vie = 3;  // MODIFICATION: Compteur de vies initialisé à 3
  private javax.swing.Timer timer;  // AJOUT: Timer pour gérer les effets temporaires
  private javax.swing.Timer timerRapide;
  private javax.swing.Timer timerGrosseBoule;
  private javax.swing.Timer timerPetiteBarre;
  private long tempsEffetRapide = 0;
  private long tempsEffetGrosseBoule = 0;
  private long tempsEffetPetiteBarre = 0;
  private ArrayList<Bonus> bonusEnChute;



  public EspaceJeu() {

    // Création de la barre
    barre=new Barre();
    boules = new ArrayList<>();
    boules.add(new Boule());
    bonusEnChute = new ArrayList<>();

    // Délai entre 2 déplacements
    delai=DELAI;

    // phase d'attente
    phase=ATTEND;

    // Gestion des evenement liés à la souris
      addMouseMotionListener(this);
      addMouseListener(this);


  }

  public void initialiseNiveau() {

    // Arrêt du thread action s'il est en cours d'exécution.
    fini=true;
    if(action != null) {
      while(action.isAlive());
    }
    // MODIFICATION: Reset des vies au début de chaque partie
    vie = 3;
    boules.clear();
    Boule bouleInitiale = new Boule();
    bouleInitiale.setRayon(4);
    boules.add(bouleInitiale);
    barre.setMiLargeur(25);  // AJOUT: Reset de la largeur de la barre
    bonusEnChute.clear();

    // Création du mur de brique
    if (mur==null) {
      mur=new Mur();
    }
    mur.resetNiveau();
    mur.construit();
    // Première phase du jeu
    phase= ATTEND;
    delai = DELAI;

    // Lancement de l'exécution du jeu dans un thread
    action = new Thread(this);
    action.start();
  }

  // Traitement central exécuté avec une périodicité précise
  public void run() {
    fini=false;
    while (!fini) {
      // Selon la phase du jeu ...
      switch (phase) {
        // Attente de lancement de la boule
        case ATTEND:
          if (!boules.isEmpty()) {
            boules.get(0).place(barre.getX(), barre.getY() - boules.get(0).getRayon());
          }
          break;

          // La boule roule
        case ROULE:
          Iterator<Boule> iterator = boules.iterator();
          while (iterator.hasNext()) {
            Boule boule = iterator.next();
            
            // Déplacement de la boule
            boule.deplace();
            
            // Rebond sur le bord gauche ?
            if (boule.getX() < boule.getRayon()) {
              boule.chocH();
              boule.place(boule.getRayon(), boule.getY());
            }
            else {
              // Rebond sur le bord droit ?
              if (boule.getX() > getSize().width - boule.getRayon()) {
                boule.chocH();
                boule.place(getSize().width - boule.getRayon(), boule.getY());
              }
            }

            // Rebond sur le haut ?
            if (boule.getY() < boule.getRayon()) {
              boule.chocV();
              boule.place(boule.getX(), boule.getRayon());
            }
            else {
              // Rebond (ou non) sur la barre ?
              if (boule.getY() > 310 - boule.getRayon()) {
                if ((boule.getX() - boule.getRayon() < barre.getX() + barre.getMiLargeur())
                &&
                  (boule.getX() + boule.getRayon() > barre.getX() - barre.getMiLargeur())) {
                  // Rebond sur la barre
                  // Le rebond dépend de la zone de la barre touchée
                  rebondSurBarre(boule, boule.getX() - barre.getX());

                  boule.place(boule.getX(), 310-boule.getRayon());
                }
                else {
                  // Si la boule touche le fond ...
                  if (boule.getY() > 310 + barre.getHauteur() - boule.getRayon()) {
                    iterator.remove();
                  }
                }
              }
            }

            // Gestion du choc avec une brique pour cette boule
            gererChocAvecBriques(boule);
          }
          
          Iterator<Bonus> bonusIterator = bonusEnChute.iterator();
          while (bonusIterator.hasNext()) {
            Bonus bonus = bonusIterator.next();
            bonus.deplace();
            
            // Vérifier collision avec la barre
            if (bonus.collision(barre)) {
              modifJeu(bonus.getTypeBonus());
              bonusIterator.remove();
            }
            // Supprimer si sorti de l'écran
            else if (bonus.estSorti(getHeight())) {
              bonusIterator.remove();
            }
          }
          
          if (boules.isEmpty()) {
            if (vie > 1) {
              vie = vie - 1;
              phase = ATTEND;
              Boule nouvelleBoule = new Boule();
              nouvelleBoule.setRayon(4);
              boules.add(nouvelleBoule);
            } else {
              phase = SORT;
            }
          }

          // Si toutes les briques sont cassées ...
          if (mur.getNbBriques()==0) {
            // Le joueur à gagné
            phase=GAGNE;
          }
          break;

        case SORT :
          JOptionPane.showMessageDialog(this,"C'est perdu !","Casse briques",
                        JOptionPane.INFORMATION_MESSAGE);
          fini=true;
          break;

        case GAGNE :
          if (mur.niveauSuivant()) {
            JOptionPane.showMessageDialog(this,"Niveau " + mur.getNiveauActuel() + " !",
                           "Casse briques",JOptionPane.INFORMATION_MESSAGE);
            phase = ATTEND;
            boules.clear();
            Boule nouvelleBoule = new Boule();
            nouvelleBoule.setRayon(4);
            boules.add(nouvelleBoule);
            bonusEnChute.clear();
          } else {
            JOptionPane.showMessageDialog(this,"Bravo, vous avez terminé tous les niveaux !",
                           "Casse briques",JOptionPane.INFORMATION_MESSAGE);
            fini=true;
          }
          break;
      }

      // on redessine l'espace de jeu
      repaint();

      try {
        Thread.sleep(delai);
      } catch (InterruptedException e) {}
    }
  }
  
  private void gererChocAvecBriques(Boule boule) {
    // Récupération de la hauteur d'une brique
    int hauteur = mur.getHauteurBrique();
    // Récupération de la largeur d'une brique
    int largeur = mur.getLargeurBrique();
    // Si la boule se trouve dans la zone du mur de briques ...
    if (boule.getY()-boule.getRayon()<10*(hauteur+1)){
      // l1, c1 sont les coordonnées du coin supérieur gauche de la boule
      // l2, c2 sont les coordonnées du coin inférieur droit de la boule
      int l1, l2, c1, c2;
      l1=(int)((boule.getY()-boule.getRayon())/(hauteur+1));
      l2=(int)((boule.getY()+boule.getRayon())/(hauteur+1));
      c1=(int)((boule.getX()-boule.getRayon())/(largeur+1));
      c2=(int)((boule.getX()+boule.getRayon())/(largeur+1));

      // Le rebond dépend des coins (1 ou 2) en contact avec une brique
      // Coin supérieur gauche ...
      if (mur.percute(l1,c1)) {
        // et coin supérieur droit
        if (mur.percute(l1,c2)) {
          // Choc vertical
          boule.chocV();
        }
        else {
          // et coin inférieur gauche
          if (mur.percute(l2,c1)) {
            // Choc horizontal
            boule.chocH();
          }
          else {
            // Double choc
            boule.chocV();
            boule.chocH();
          }
        }
      }
      else {
        // Coin supérieur droit ...
        if (mur.percute(l1,c2)) {
          // et coin inférieur droit
          if (mur.percute(l2,c2)) {
            // Choc horizontal
            boule.chocH();
          }
          else {
            // Double choc
            boule.chocV();
            boule.chocH();
          }
        }
        else {
          // Coin inférieur gauche ...
          if (mur.percute(l2,c1)) {
            // et coin inférieur droit
            if (mur.percute(l2,c2)) {
              // Choc vertical
              boule.chocV();
            }
            else {
              // Double choc
              boule.chocV();
              boule.chocH();
            }
          }
          else {
            // Coin inférieur droit
            if (mur.percute(l2,c2)) {
              // Double choc
              boule.chocV();
              boule.chocH();
            }
          }
        }
      }
      creerBonusSiBriqueDetruite(l1, c1, mur.casse(l1,c1));
      creerBonusSiBriqueDetruite(l1, c2, mur.casse(l1,c2));
      creerBonusSiBriqueDetruite(l2, c1, mur.casse(l2,c1));
      creerBonusSiBriqueDetruite(l2, c2, mur.casse(l2,c2));
    }
  }
  
  private void creerBonusSiBriqueDetruite(int l, int c, int typeEffet) {
    if (typeEffet != SIMPLE && typeEffet != 0) {
      // Calculer la position du bonus (centre de la brique)
      int x = c * (mur.getLargeurBrique() + 1) + mur.getLargeurBrique() / 2;
      int y = l * (mur.getHauteurBrique() + 1) + mur.getHauteurBrique() / 2;
      
      // Créer le bonus avec une probabilité de 70%
      if (Math.random() < 0.7) {
        Bonus bonus = new Bonus(x, y, typeEffet);
        bonusEnChute.add(bonus);
      }
    }
  }

  void rebondSurBarre(Boule boule, int impact) {
    // Rebond sur la barre
    boule.chocV();
    // La barre est divisée en 5 parties. Chaque partie provoque un rebond différent
    // Partie extrême gauche : Augmentation de l'angle de 30 degrés
    if (impact<-(barre.getMiLargeur()*0.6))
      boule.modifAngle(30);
    else
      // Partie suivante : Augmentation de l'angle de 15 degrés
      if (impact<-(barre.getMiLargeur()*0.2))
        boule.modifAngle(15);

    // Partie extrême droite : Diminution de l'angle de 30 degrés
    if (impact>(barre.getMiLargeur()*0.6))
      boule.modifAngle(-30);
    else
      // Partie précédante : Diminution de l'angle de 15 degrés
      if (impact>(barre.getMiLargeur()*0.2))
        boule.modifAngle(-15);

    // La partie centrale de la barre provoque un rebond normal
  }


  // MODIFICATION: Gestion améliorée des effets avec timers de 30 secondes
  public void modifJeu(int action) {
    switch (action) {
      case NORME :
        // Retour aux valeurs de base
        delai = DELAI;
        for (Boule boule : boules) {
          boule.setRayon(4);
        }
        barre.setMiLargeur(25);  
        // Arrêter tous les timers
        if (timerRapide != null) timerRapide.stop();
        if (timerGrosseBoule != null) timerGrosseBoule.stop();
        if (timerPetiteBarre != null) timerPetiteBarre.stop();
        tempsEffetRapide = 0;
        tempsEffetGrosseBoule = 0;
        tempsEffetPetiteBarre = 0;
        break;

      case RAPIDE :
        // Accélération du traitement
        delai = (int)(DELAI/2);
        tempsEffetRapide = System.currentTimeMillis();
        // Timer 30 secondes pour annuler
        if (timerRapide != null) timerRapide.stop();
        timerRapide = new javax.swing.Timer(30000, e -> {
          delai = DELAI;
          tempsEffetRapide = 0;
        });
        timerRapide.setRepeats(false);
        timerRapide.start();
        break;

      case PETITEBARRE :  
        // Rétrécissement de la barre
        barre.setMiLargeur(12);
        tempsEffetPetiteBarre = System.currentTimeMillis();
        // Timer 30 secondes pour annuler
        if (timerPetiteBarre != null) timerPetiteBarre.stop();
        timerPetiteBarre = new javax.swing.Timer(30000, e -> {
          barre.setMiLargeur(25);
          tempsEffetPetiteBarre = 0;
        });
        timerPetiteBarre.setRepeats(false);
        timerPetiteBarre.start();
        break;

      case GROSSEBOULE :
        for (Boule boule : boules) {
          boule.setRayon(8);
        }
        tempsEffetGrosseBoule = System.currentTimeMillis();
        // Timer 30 secondes pour annuler
        if (timerGrosseBoule != null) timerGrosseBoule.stop();
        timerGrosseBoule = new javax.swing.Timer(30000, e -> {
          for (Boule boule : boules) {
            boule.setRayon(4);
          }
          tempsEffetGrosseBoule = 0;
        });
        timerGrosseBoule.setRepeats(false);
        timerGrosseBoule.start();
        break;
        
      case DEDOUBLE :
        if (!boules.isEmpty()) {
          ArrayList<Boule> nouvellesBoules = new ArrayList<>();
          for (Boule boule : boules) {
            // Créer une nouvelle boule avec les mêmes propriétés
            Boule nouvelleBoule = new Boule();
            nouvelleBoule.place(boule.getX(), boule.getY());
            nouvelleBoule.setRayon(boule.getRayon());
            // Donner un angle différent à la nouvelle boule
            nouvelleBoule.angleDep((int)(Math.random()*120)+30);
            nouvellesBoules.add(nouvelleBoule);
          }
          boules.addAll(nouvellesBoules);
        }
        break;

    }
  }

  void lanceBoule(int angle) {
    if (phase==ATTEND && !boules.isEmpty()) {
      phase=ROULE;
      boules.get(0).angleDep(angle);
    }
  }

  public void paintComponent(Graphics comp) {
    Graphics2D comp2D = (Graphics2D)comp;
    // Effacement de l'espace de jeu
    comp2D.setColor(getBackground());
    comp2D.fillRect(0,0,getSize().width,getSize().height);

    // Dessin de la barre
    barre.dessine(comp2D);
    for (Boule boule : boules) {
      boule.dessine(comp2D);
    }
    // Dessin du mur de brique
    // Au tout départ le mur n'existe pas
    if(mur!=null)
      mur.dessine(comp2D);
      
    for (Bonus bonus : bonusEnChute) {
      bonus.dessine(comp2D);
    }

    // MODIFICATION: Dessin amélioré du compteur de vies avec des coeurs
    comp2D.setColor(Color.RED);
    for (int i = 0; i < vie; i++) {
      // Dessiner un coeur simple pour chaque vie
      int x = 15 + i * 25;
      int y = getHeight() - 40;
      
      // Utilisation d'un gradient pour un meilleur effet visuel
      GradientPaint gradient = new GradientPaint(
              x, y, new Color(255, 120, 120),  // Rouge clair
              x, y + 14, new Color(200, 0, 0)  // Rouge foncé
      );
      comp2D.setPaint(gradient);
      
      // Les deux parties rondes du coeur
      comp2D.fillOval(x, y, 10, 9);
      comp2D.fillOval(x + 7, y, 10, 9);
      
      // La partie triangulaire du coeur
      int[] xPoints = {x + 1, x + 16, x + 8};
      int[] yPoints = {y + 7, y + 7, y + 16};
      comp2D.fillPolygon(xPoints, yPoints, 3);
      
      // Petit reflet pour donner du relief
      comp2D.setColor(new Color(255, 255, 255, 150));
      comp2D.fillOval(x + 2, y + 1, 3, 2);
      comp2D.fillOval(x + 9, y + 1, 3, 2);

      // Remettre la couleur normale pour la suite
      comp2D.setColor(Color.RED);
    }

    // AJOUT: Affichage d'un indicateur quand la barre est rétrécie
    if (barre.getMiLargeur() < 25) {
      comp2D.setColor(Color.CYAN);
      comp2D.setFont(new Font("Arial", Font.BOLD, 12));
      comp2D.drawString("Barre rétrécie!", getWidth() - 100, getHeight() - 30);
    }

    comp2D.setColor(Color.BLACK);
    comp2D.setFont(new Font("Arial", Font.BOLD, 14));
    comp2D.drawString("Niveau: " + (mur != null ? mur.getNiveauActuel() : 1), 10, 20);
    comp2D.drawString("Boules: " + boules.size(), 120, 20);
    
    // Affichage des timers d'effets actifs
    int yOffset = 40;
    comp2D.setFont(new Font("Arial", Font.PLAIN, 12));
    
    if (tempsEffetRapide > 0) {
      long tempsRestant = 30 - (System.currentTimeMillis() - tempsEffetRapide) / 1000;
      if (tempsRestant > 0) {
        comp2D.setColor(Color.YELLOW);
        comp2D.drawString("Vitesse rapide: " + tempsRestant + "s", 10, yOffset);
        yOffset += 15;
      }
    }
    
    if (tempsEffetGrosseBoule > 0) {
      long tempsRestant = 30 - (System.currentTimeMillis() - tempsEffetGrosseBoule) / 1000;
      if (tempsRestant > 0) {
        comp2D.setColor(Color.MAGENTA);
        comp2D.drawString("Grosse boule: " + tempsRestant + "s", 10, yOffset);
        yOffset += 15;
      }
    }
    
    if (tempsEffetPetiteBarre > 0) {
      long tempsRestant = 30 - (System.currentTimeMillis() - tempsEffetPetiteBarre) / 1000;
      if (tempsRestant > 0) {
        comp2D.setColor(Color.CYAN);
        comp2D.drawString("Barre rétrécie: " + tempsRestant + "s", 10, yOffset);
      }
    }
  }

  // Méthodes de l'interface MouseMotionListener
  public void mouseMoved(MouseEvent evt) {
    // Si le pointeur est trop à gauche ...
    if (evt.getX()<barre.getMiLargeur())
      // barre contre le bord gauche
      barre.setX(barre.getMiLargeur());
    else
      // Si de pointeur est trop à droite ...
      if (evt.getX()>getSize().width-barre.getMiLargeur())
        // barre contre le bord droit
        barre.setX(getSize().width-barre.getMiLargeur());
      else
        // barre centrée sur le pointeur
        barre.setX(evt.getX());
  }
  public void mouseDragged(MouseEvent evt) {}

  // Méthodes de l'interface MouseListener
  public void mouseClicked(MouseEvent evt) {
    lanceBoule((int)(Math.random()*120)+30);
  }

  public void mouseEntered(MouseEvent evt) {}
  public void mouseExited(MouseEvent evt) {}
  public void mousePressed(MouseEvent evt) {}
  public void mouseReleased(MouseEvent evt) {}
}
