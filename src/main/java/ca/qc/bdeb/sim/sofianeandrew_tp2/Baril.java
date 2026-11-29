package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Baril extends ObjetDuJeu {

     private static final Image IMAGE_FERME = new Image("/Image/baril.png");
    private static final Image IMAGE_OUVERT = new Image("/Image/baril-ouvert.png");
    private static final double PERIODE = 3;

    private final double x;
    private double tempsTotal = 0;
    private boolean ouvert = false;

    public Baril() {
        taille = new Point2D(70, 83);
        image = IMAGE_FERME;

        // x au hasard entre 1/5 et 4/5 de la largeur du niveau, fixe pour tout le niveau
        x = new Random().nextDouble(Partie.LARGEUR_NIVEAU / 5, Partie.LARGEUR_NIVEAU * 4 / 5);
        calculerPosition();
    }

    @Override
    public void update(double deltaTemps) {
        // Temps total depuis le début du niveau (pas le deltaTemps)
        tempsTotal += deltaTemps;
        calculerPosition();
    }


    // y = (H - h)/2 * sin(2πt / periode) + (H - h)/2
    private void calculerPosition() {
        double demi = (MainJavaFx.HEIGHT - taille.getY()) / 2;
        double y = oscillation(demi, PERIODE, tempsTotal, demi);
        position = new Point2D(x, y);
    }

    public boolean estOuvert() {
        return ouvert;
    }

    public void ouvrir() {
        ouvert = true;
        image = IMAGE_OUVERT;
    }
}