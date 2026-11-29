package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


public class EtoileDeMer extends Projectile {

    private static final Image IMAGE = new Image("/Image/etoile.png");

    public EtoileDeMer(Point2D centreDepart) {
        super(centreDepart, 36, 35, IMAGE);
        velocite = new Point2D(800, 0);
    }

}
