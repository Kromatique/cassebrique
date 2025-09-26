//package cassebriques;

import java.awt.*;

class BriqueGrosseBoule extends Brique {
  private final int GROSSEBOULE=4;

  public BriqueGrosseBoule() {
    super();
    couleur=Color.magenta;
  }

  public int choc() {
    super.choc();
    return GROSSEBOULE;
  }
}
