//package cassebriques;

import java.awt.Graphics2D;

class Mur {
  private Brique[][] mur=new Brique[10][20];
  private int nbBriques;
  private int niveauActuel = 1;
  private int maxNiveaux = 3;


  public void construit() {
    construitNiveau(niveauActuel);
  }
  
  private void construitNiveau(int niveau) {
    // Affectaion aléatoire de briques au mur selon le niveau
    for(int l=0; l<10; l++) {
      for(int c=0; c<20; c++) {
        // Plus le niveau est élevé, plus il y a de briques spéciales
        int probabilite = (int)(Math.random()*(12 - niveau));
        
        switch (probabilite) {
          case 1 :
            mur[l][c]=new BriqueRetourNorme();
            break;
          case 2 :
            mur[l][c]=new BriqueBouleRapide();
            break;
          case 3 :
            mur[l][c]=new BriqueGrosseBoule();
            break;
          case 4 :
            mur[l][c]=new BriqueDedouble();
            break;
          case 5 :  
            mur[l][c]=new BriqueBarrePetite();
            break;
          case 6 :  
            mur[l][c]=new BriqueResistante();
            break;
          default :
            // Niveau 1: briques normales, Niveau 2+: plus de briques résistantes
            if (niveau > 1 && Math.random() < 0.3) {
              mur[l][c]=new BriqueResistante();
            } else {
              mur[l][c]=new Brique();
            }
        }
        mur[l][c].positionne(c*(mur[l][c].getLargeur()+1),
                             l*(mur[l][c].getHauteur()+1));
      }
    }
    nbBriques=200;
  }

  public boolean percute(int l, int c) {

    // Coordonnées hors du mur ?
    if (l<0 || l > 9 || c<0 || c>19) {
      // Le mur n'a pas été percuté
      return false;
    }
    else
      // Si la brique à ces coordonnées était déjà détruite ...
      if (mur[l][c].isDetruite()) {
        // Le mur n'a pas été percuté
        return false;
      }
      else {
        // Le mur est percuté
        return true;
      }
  }

  public int casse(int l, int c) {
    int consequence=0;
    // Si les coordonnées sont dans le mur (pas de coordonnées hors tableau)
    if (l>=0 && l <10 && c>=0 && c<20) {
      // Si la brique à ces coordonnées n'était pas détruite ...
      if (!mur[l][c].isDetruite()) {
        // La brique reçoit un choc (qui peut avoir une conséquence)
        consequence=mur[l][c].choc();
        // Si le choc a détruit la brique ...
        if (mur[l][c].isDetruite()) {
          // Une brique en moins, une !
          nbBriques--;
        }
      }
    }
    return consequence;
  }

  public int getNbBriques() {
    return nbBriques;
  }
  
  public boolean niveauSuivant() {
    if (niveauActuel < maxNiveaux) {
      niveauActuel++;
      construitNiveau(niveauActuel);
      return true;
    }
    return false;
  }
  
  public int getNiveauActuel() {
    return niveauActuel;
  }
  
  public void resetNiveau() {
    niveauActuel = 1;
  }

  public int getLargeurBrique() {
    return mur[0][0].getLargeur();
  }

  public int getHauteurBrique() {
    return mur[0][0].getHauteur();
  }

  public void dessine(Graphics2D support) {
    // Dessin du mur de brique
    for(int l=0;l<10;l++) {
      for (int c=0; c<20; c++) {
        // Si la brique n'est pas détruite ...
        if (!mur[l][c].isDetruite())
          // On la dessine
          mur[l][c].dessine(support);
      }
    }
  }

}
