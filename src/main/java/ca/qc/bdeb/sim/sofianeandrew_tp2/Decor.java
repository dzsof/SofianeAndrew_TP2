package ca.qc.bdeb.sim.sofianeandrew_tp2;


import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;


import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class Decor {


    private static final double LARGEUR_IMAGE = 80;
    private static final double HAUTEUR_IMAGE = 119;
    private static final double DEPASSEMENT_BAS = 10;

    private static final Image[] IMAGES = new Image[6];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("/Image/decor" + (i + 1) + ".png");
        }
    }

    // Un élément de décor : sa position x dans le monde et son image
    private record ElementDecor(double x, Image image) {
    }

    private final Color couleurFond;
    private final ArrayList<ElementDecor> elements = new ArrayList<>();

    public Decor() {
        var random = new Random();

        // Couleur HSB : teinte entre 190 et 270, saturation 0.84, luminosité 1.0
        couleurFond = Color.hsb(random.nextDouble(190, 270), 0.84, 1.0);

        // Chaque image commence entre 50 et 100 px après la droite de la précédente
        double x = random.nextDouble(50, 100);
        while (x < Partie.LARGEUR_NIVEAU) {
            elements.add(new ElementDecor(x, IMAGES[random.nextInt(IMAGES.length)]));
            x += LARGEUR_IMAGE + random.nextDouble(50, 100);
        }
    }

    public void draw(GraphicsContext context, Camera camera) {

        // Fond uni
        context.setFill(couleurFond);
        context.fillRect(0, 0, MainJavaFx.WIDTH, MainJavaFx.HEIGHT);

        // Le bas de chaque image dépasse le bas de l'écran de 10 px
        double y = MainJavaFx.HEIGHT - HAUTEUR_IMAGE + DEPASSEMENT_BAS;

        for (var element : elements) {
            // Ne dessiner que les éléments visibles dans la caméra
            boolean visible = element.x() + LARGEUR_IMAGE >= camera.getX()
                    && element.x() <= camera.getX() + MainJavaFx.WIDTH;

            if (visible) {
                Point2D ecran = camera.versEcran(new Point2D(element.x(), y));
                context.drawImage(element.image(), ecran.getX(), ecran.getY(), LARGEUR_IMAGE, HAUTEUR_IMAGE);
            }
        }
    }
}
