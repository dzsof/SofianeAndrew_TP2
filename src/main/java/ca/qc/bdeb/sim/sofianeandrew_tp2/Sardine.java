package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

public class Sardine extends Projectile {

    private static final Image IMAGE = new Image("/Image/sardines.png");

    private static final double CHARGE = 900;
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400;

    public Sardine(Point2D centreDepart) {
        // Vélocité initiale de zéro (valeur par défaut d'ObjetDuJeu)
        super(centreDepart, 35, 29, IMAGE);
    }

    @Override
    public void update(double deltaTemps, ArrayList<PoissonEnnemi> poissons, Boss boss) {

        // 1. Champ électrique au centre de la boîte de sardines
        // BONUS - Prendre également en compte le champ électrique du boss
        Point2D champ = Partie.champElectrique(poissons, centre(), boss);

        // 2. Force électrique, puis accélération (F = m a)
        //    champElectrique() utilise |q| des poissons (vecteurs qui s'éloignent d'eux).
        //    Comme les poissons sont négatifs, le vrai champ pointe vers eux : d'où le signe -.
        Point2D force = champ.multiply(-CHARGE);
        acceleration = force.multiply(1 / MASSE);

        // 3. Vitesse puis position (physique du parent, avec limiterVitesse)
        update(deltaTemps);

        rebondir();
    }

    // Limiter le module de la vitesse à 400 px/s, dans toutes les directions
    @Override
    protected Point2D limiterVitesse(Point2D vitesse) {
        if (vitesse.magnitude() > VITESSE_MAX) {
            return vitesse.normalize().multiply(VITESSE_MAX);
        }
        return vitesse;
    }


    // Rebondir sur le haut et le bas de l'écran
    private void rebondir() {
        if (haut() <= 0) {
            position = new Point2D(position.getX(), 0);
            velocite = new Point2D(velocite.getX(), Math.abs(velocite.getY()));
        } else if (bas() >= MainJavaFx.HEIGHT) {
            position = new Point2D(position.getX(), MainJavaFx.HEIGHT - taille.getY());
            velocite = new Point2D(velocite.getX(), -Math.abs(velocite.getY()));
        }
    }

    // Débogage F : flèche de l'accélération de la sardine
    @Override
    public void dessinerForce(GraphicsContext context, Camera camera) {
        UtilitairesDessins.dessinerVecteurForce(camera.versEcran(centre()), acceleration, context);
    }
}
