//package cassebriques;

import java.awt.*;

class BriqueBouleGrosse extends Brique {
  private final int GROSSEBOULE=4;

    public BriqueBouleGrosse() {
      super();
      couleur=Color.magenta;
    }

    public int choc() {
      super.choc();
      return GROSSEBOULE;
    }

  }
