package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Gontrand extends ObjetDuJeu {
    // L'attribut "image" vient d'ObjetDuJeu : on ne le redéclare pas ici
    private final Image imageAvant;
    private final Image imageTouche;
    public static final int VIES_MAX = 4;

    private static final double ACCELERATION = 1000;
    private static final double FREINAGE = 500;
    private static final double VITESSE_MAX = 300;
    private static final double DUREE_INVINCIBILITE = 2;
    private static final double DUREE_CLIGNOTEMENT = 0.25;

    private int vies = VIES_MAX;
    private double tempsInvincible = 0;

    public Gontrand() {

        // Les caractéristiques de Gontrand
        taille = new Point2D(102, 90);

        // Charger les images de Gontrand, pour plus tard selon son état
        image = new Image("/Image/gontrand.png");
        imageAvant = new Image("/Image/gontrand-avant.png");
        imageTouche = new Image("/Image/gontrand-outch.png");

        recommencerNiveau();
    }

    // Calculer l'accélération selon les touches appuyées
    private double calculAcceleration(boolean negatif, boolean positif, double vitesse, double deltaTemps) {

        if (negatif) {
            // Accélérer vers la gauche ou vers le haut
            return -ACCELERATION;
        } else if (positif) {
            // Accélérer vers la droite ou vers le bas
            return ACCELERATION;
        } else if (vitesse != 0) {
            // Ralentir dans le sens opposé à la vitesse sans dépasser zéro
            return -Math.signum(vitesse) * Math.min(FREINAGE, Math.abs(vitesse) / deltaTemps);
        } else {
            // Garder une accélération nulle lorsque Gontrand est immobile
            return 0;
        }
    }

    // Gérer les touches du clavier, selon celles qu'on appuie
    private void gererTouche(double deltaTemps) {

        boolean gauche = ToucheClavier.isKeyPressed(KeyCode.LEFT);
        boolean droite = ToucheClavier.isKeyPressed(KeyCode.RIGHT);
        boolean haut = ToucheClavier.isKeyPressed(KeyCode.UP);
        boolean bas = ToucheClavier.isKeyPressed(KeyCode.DOWN);

        double ax = calculAcceleration(gauche, droite, velocite.getX(), deltaTemps);

        double ay = calculAcceleration(haut, bas, velocite.getY(), deltaTemps);

        acceleration = new Point2D(ax, ay);
    }

    public void update(double deltaTemps, Camera camera) {

        // Arrêter la méthode update si le temps écoulé est nul ou négatif pour éviter un calcul mauvais de l'accélération
        if (deltaTemps <= 0) {
            return;
        }

        // Le temps d'invincibilité diminue à chaque image
        tempsInvincible -= deltaTemps;

        // Déterminer l'accélération selon les touches appuyées
        gererTouche(deltaTemps);

        // Vitesse (limitée par limiterVitesse) puis position : physique du parent
        updatePhysique(deltaTemps);

        // Gontrand ne recule pas derrière la caméra et ne sort pas du niveau
        position = new Point2D(
                Math.clamp(position.getX(), camera.getX(), Partie.LARGEUR_NIVEAU - taille.getX()),
                Math.clamp(position.getY(), 0, MainJavaFx.HEIGHT - taille.getY()));
    }

    public void recommencerNiveau() {
        position = new Point2D(0, (MainJavaFx.HEIGHT - taille.getY()) / 2.0);
        velocite = Point2D.ZERO;
        acceleration = Point2D.ZERO;
    }

    public void toucher() {

        if (tempsInvincible <= 0) {
            vies--;
            tempsInvincible = DUREE_INVINCIBILITE;
        }
    }

    public int getVies() {
        return vies;
    }

    public void redonnerVies() {
        vies = VIES_MAX;
    }

    private boolean estInvincible() {
        return tempsInvincible > 0;
    }

    // Limiter la vitesse de Gontrand à 300 px/s sur chaque axe
    @Override
    protected Point2D limiterVitesse(Point2D vitesse) {
        return new Point2D(
                Math.clamp(vitesse.getX(), -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(vitesse.getY(), -VITESSE_MAX, VITESSE_MAX));
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        if (estInvincible()) {
            // Clignotement : 0.25 s visible, 0.25 s invisible, ...
            boolean visible = (int) (tempsInvincible / DUREE_CLIGNOTEMENT) % 2 == 0;
            if (visible) {
                dessinerImage(context, camera, imageTouche);
            }
            return;
        }

        // Cas normal : image vers l'avant s'il avance en haut comme en bas, sinon l'image de base
        Image imageActuelle = velocite.magnitude() > 0 ? imageAvant : image;
        dessinerImage(context, camera, imageActuelle);
    }
}
