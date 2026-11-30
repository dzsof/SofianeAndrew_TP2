package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

// L'attribut "image" vient d'ObjetDuJeu : on ne le redéclare pas ici.
// Le draw() par défaut d'ObjetDuJeu dessine le poisson avec la caméra.



public class PoissonEnnemi extends ObjetDuJeu {


// L'attribut "image" vient d'ObjetDuJeu : on ne le redéclare pas ici.
    // Le draw() par défaut d'ObjetDuJeu dessine le poisson avec la caméra.

    private static final Random RANDOM = new Random();
    /**
     * Poisson normal : taille, hauteur et vitesse verticale au hasard.
     * @param xApparition bord droit de la caméra (coordonnées du monde)
     */
    public PoissonEnnemi(int niveau, double xApparition) {
        this(niveau,
                xApparition,
                RANDOM.nextDouble(MainJavaFx.HEIGHT / 5.0, MainJavaFx.HEIGHT * 4.0 / 5),
                RANDOM.nextDouble(50, 120),
                RANDOM.nextDouble(-100, 100));
    }

    /**
     * BONUS mode boss : poisson d'un banc. Taille fixe et en ligne droite
     * (vitesse verticale nulle) pour que le banc reste aligné.
     */
    public PoissonEnnemi(int niveau, double x, double y, double hauteur) {
        this(niveau, x, y, hauteur, 0);
    }

    // Constructeur commun : les deux autres l'appellent, pas de copier-coller
    private PoissonEnnemi(int niveau, double x, double y, double hauteur, double vy) {

        // Choisir une image de poisson au hasard
        int numero = RANDOM.nextInt(1, 6);
        image = new Image("/Image/poisson" + numero + ".png");

        // Calculer la largeur en conservant les proportions de l'image (120 x 104)
        double largeur = hauteur * 120 / 104;

        taille = new Point2D(largeur, hauteur);

        position = new Point2D(x, y);

        // Vitesse horizontale selon le niveau, toujours vers la gauche
        double vx = -(100 * Math.pow(niveau, 0.33) + 200);
        velocite = new Point2D(vx, vy);

        // Faire accélérer le poisson vers la gauche
        acceleration = new Point2D(-500, 0);
    }

}