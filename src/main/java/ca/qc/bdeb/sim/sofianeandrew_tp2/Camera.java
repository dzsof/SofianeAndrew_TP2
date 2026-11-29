package ca.qc.bdeb.sim.sofianeandrew_tp2;


import javafx.geometry.Point2D;

public class Camera {


        private double x = 0;
        public double getX() { return x; }

    // Début d'un niveau : la caméra revient tout à gauche
    public void reinitialiser() {
        x = 0;
    }

        public void suivre(Gontrand g) {


            x = Math.max(x, g.gauche() - MainJavaFx.WIDTH / 5.0);            // ne recule jamais
            x = Math.min(x, Partie.LARGEUR_NIVEAU - MainJavaFx.WIDTH);       // pas après la fin du niveau
        }


        public Point2D versEcran(Point2D positionMonde) {

            return positionMonde.subtract(x, 0); }

}
