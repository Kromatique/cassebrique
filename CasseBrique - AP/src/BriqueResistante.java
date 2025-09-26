//package cassebriques;

import java.awt.*;

class BriqueResistante extends Brique {
  private final int SIMPLE=0;
  private int resistance;

  public BriqueResistante() {
    super();
    resistance=3;
    couleur=new Color(0, 100, 0);
    detruite=false;
  }

  public int choc() {
    if (!detruite) {
      resistance--;
      
      if (resistance == 2) {
        couleur = new Color(0, 150, 0);
      }
      else if (resistance == 1) {
        couleur = new Color(0, 200, 0);
      }
      else if (resistance == 0) {
      }
      else if (resistance == -1) {
        detruite = true;
      }
    }
    return SIMPLE;
  }

}
