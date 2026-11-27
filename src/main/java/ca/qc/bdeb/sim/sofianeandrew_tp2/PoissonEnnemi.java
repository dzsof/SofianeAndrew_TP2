package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.Random;

public class PoissonEnnemi extends ObjetDuJeu {

    private Image image;

    public PoissonEnnemi(int niveau) {

        var random = new Random();

        // Choisir une image de poisson au hasard
        int numero = random.nextInt(1,6);
        image = new Image("/Image/poisson" + numero + ".png");

        // Calculer la taille en conservant les proportions de l'image
        double hauteur = random.nextDouble(50, 120);
        double largeur = hauteur * 120 / 104;

        taille = new Point2D(largeur, hauteur);

        // Choisir la position verticale initiale
        double y = random.nextDouble(MainJavaFx.HEIGHT / 5.0, MainJavaFx.HEIGHT * 4.0 / 5);

        // Faire apparaître le poisson à droite de l'écran
        position = new Point2D(MainJavaFx.WIDTH, y);

        // Calculer la vitesse horizontale selon le niveau
        double vx = -(100 * Math.pow(niveau, 0.33) + 200);

        // Choisir une vitesse verticale vers le haut ou vers le bas
        double vy = random.nextDouble(-100, 100);

        velocite = new Point2D(vx, vy);

        // Faire accélérer le poisson vers la gauche
        acceleration = new Point2D(-500, 0);
    }

    @Override
    public void draw(GraphicsContext context) {

        // Dessiner le poisson ennemi
        context.drawImage(image, position.getX(), position.getY(), taille.getX(), taille.getY());
    }
}