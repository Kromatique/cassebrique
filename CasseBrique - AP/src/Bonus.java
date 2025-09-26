//package cassebriques;

import java.awt.*;

class Bonus {
  private int x, y, largeur, hauteur, vitesse;
  private int typeBonus;
  private Color couleur;
  private boolean actif;

  public Bonus(int x, int y, int typeBonus) {
    this.x = x;
    this.y = y;
    this.typeBonus = typeBonus;
    this.largeur = 12;
    this.hauteur = 12;
    this.vitesse = 2;
    this.actif = true;
    
    // Couleur selon le type de bonus
    switch (typeBonus) {
      case 1: // NORME
        couleur = Color.PINK;
        break;
      case 2: // RAPIDE
        couleur = Color.YELLOW;
        break;
      case 3: // PETITEBARRE
        couleur = Color.CYAN;
        break;
      case 4: // GROSSEBOULE
        couleur = Color.MAGENTA;
        break;
      case 5: // DEDOUBLE
        couleur = Color.ORANGE;
        break;
      default:
        couleur = Color.WHITE;
    }
  }

  public void deplace() {
    if (actif) {
      y += vitesse;
    }
  }

  public boolean estSorti(int hauteurEcran) {
    return y > hauteurEcran;
  }

  public boolean collision(Barre barre) {
    if (!actif) return false;
    
    return (x + largeur > barre.getX() - barre.getMiLargeur() &&
            x < barre.getX() + barre.getMiLargeur() &&
            y + hauteur > barre.getY() &&
            y < barre.getY() + barre.getHauteur());
  }

  public int getTypeBonus() {
    return typeBonus;
  }

  public boolean isActif() {
    return actif;
  }

  public void desactiver() {
    actif = false;
  }

  public void dessine(Graphics2D motif) {
    if (actif) {
      motif.setColor(couleur);
      motif.fillRect(x, y, largeur, hauteur);
      

      // Petit symbole au centre selon le type
      motif.setColor(Color.BLACK);
      motif.setFont(new Font("Arial", Font.BOLD, 8));
      String symbole = "";
      switch (typeBonus) {
        case 1: symbole = ""; break; // NORME
        case 2: symbole = ""; break; // RAPIDE
        case 3: symbole = ""; break; // PETITEBARRE
        case 4: symbole = ""; break; // GROSSEBOULE
        case 5: symbole = ""; break; // DEDOUBLE
      }
      motif.drawString(symbole, x + 4, y + 9);
    }
  }
}
