package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Hippocampe extends Projectile {
    private static final Image IMAGE = new Image("/Image/hippocampe.png");
    private static final Random RANDOM = new Random();

    private final double amplitude;
    private final double periode;
    private final double yInitial;
    private double tempsTotal = 0;

    public Hippocampe(Point2D centreDepart) {
        super(centreDepart, 20, 36, IMAGE);
        velocite = new Point2D(500, 0);

        // Amplitude entre 30 et 60, avec un signe au hasard
        double signe = RANDOM.nextBoolean() ? 1 : -1;
        amplitude = signe * RANDOM.nextDouble(30, 60);

        // Période entre 1 et 3 secondes
        periode = RANDOM.nextDouble(1.0, 3.0);

        // Centre de Gontrand au moment du tir
        yInitial = centreDepart.getY();
    }

    @Override
    public void update(double deltaTemps) {
        // Temps total depuis la création (pas le deltaTemps)
        tempsTotal += deltaTemps;

        // Avancer en x avec la physique du parent
        super.update(deltaTemps);

        // Le y suit un sinus : on calcule le centre, puis le coin haut-gauche
        double yCentre = oscillation(amplitude, periode, tempsTotal, yInitial);
        position = new Point2D(position.getX(), yCentre - taille.getY() / 2);
    }


}
