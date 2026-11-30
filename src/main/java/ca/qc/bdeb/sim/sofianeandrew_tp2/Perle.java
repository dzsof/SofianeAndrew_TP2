package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

public class Perle extends ObjetDuJeu {
    private final double x;
    private final double yInitial;
    private double temps = 0;

    public Perle(double x, double y) {
        taille = new Point2D(70, 70);
        image = new Image("/Image/PerleTransfo.png");
        this.x = x;
        yInitial = Math.clamp(y - taille.getY() / 2, 20, MainJavaFx.HEIGHT - taille.getY() - 20);
        position = new Point2D(x, yInitial);
    }

    @Override
    public void update(double deltaTemps) {
        temps += deltaTemps;
        // Faire flotter la perle verticalement
        position = new Point2D(x, oscillation(20, 2, temps, yInitial));
    }
}
