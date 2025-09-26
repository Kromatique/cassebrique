//package cassebriques;

import java.awt.*;

class BriqueBarrePetite extends Brique {
  private final int PETITEBARRE=3;

  public BriqueBarrePetite() {
    super();
    couleur=Color.cyan;
  }

  public int choc() {
    super.choc();
    return PETITEBARRE;
  }
}
