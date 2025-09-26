//package cassebriques;

import java.awt.*;

class BriqueDedouble extends Brique{
  private final int DEDOUBLE=5;

 public BriqueDedouble() {
   super();
   couleur=Color.ORANGE;
 }

 public int choc() {
   super.choc();
   return DEDOUBLE;
 }

}
