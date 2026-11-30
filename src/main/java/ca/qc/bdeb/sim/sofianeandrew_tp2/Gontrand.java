package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Gontrand extends ObjetDuJeu {
    // L'attribut "image" vient d'ObjetDuJeu : on ne le redéclare pas ici
    private final Image imageAvant;
    private final Image imageTouche;

    // Bonus animation
    private boolean etaitEnMouvement = false;
    private boolean enTransformation = false;
    private double tempsAnimation = 0;
    private Image animationActuelle;

    // Durée de la transformation
    private static final double DUREE_EVOLUTION = 15;
    private double tempsEvolution = 0;


    private static final double ACCELERATION = 1000;
    private static final double FREINAGE = 500;
    private static final double VITESSE_MAX = 300;
    private static final double DUREE_INVINCIBILITE = 2;
    private static final double DUREE_CLIGNOTEMENT = 0.25;
    public static final int VIES_MAX = 4;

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

        // Éviter les calculs si le temps écoulé est nul ou négatif
        if (deltaTemps <= 0) {
            return;
        }

        // Le temps d'invincibilité diminue à chaque image
        tempsInvincible -= deltaTemps;

        // Diminuer le temps restant de la transformation
        if (estEvolue()) {
            tempsEvolution -= deltaTemps;
        }

        // Déterminer l'accélération selon les touches appuyées
        gererTouche(deltaTemps);

        // Mettre à jour la vitesse et la position
        updatePhysique(deltaTemps);

        // Empêcher Gontrand de sortir des limites du niveau
        position = new Point2D(
                Math.clamp(position.getX(), camera.getX(), Partie.LARGEUR_NIVEAU - taille.getX()),
                Math.clamp(position.getY(), 0, MainJavaFx.HEIGHT - taille.getY()));
        // BONUS - Mettre à jour les animations
        gererAnimations(deltaTemps);
    }

    public void recommencerNiveau() {
        position = new Point2D(0, (MainJavaFx.HEIGHT - taille.getY()) / 2.0);
        velocite = Point2D.ZERO;
        acceleration = Point2D.ZERO;
    }

    public void toucher() {

        // Gontrand ne perd pas de vie lorsqu'il est invincible ou évolué
        if (tempsInvincible <= 0 && !estEvolue()) {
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

        // Affichage de Gontrand évolué
        if (estEvolue() && animationActuelle != null) {
            dessinerImage(context, camera, animationActuelle);
            return;
        }

        if (estInvincible()) {
            // Clignotement : 0.25 s visible, 0.25 s invisible
            boolean visible = (int) (tempsInvincible / DUREE_CLIGNOTEMENT) % 2 == 0;
            if (visible) {
                dessinerImage(context, camera, imageTouche);
            }
            return;
        }

        // Affichage normal de Gontrand
        Image imageActuelle = velocite.magnitude() > 0 ? imageAvant : image;
        dessinerImage(context, camera, imageActuelle);
    }

    // Bonus - Transformer Gontrand pendant 15 secondes
    public void evoluer() {
        tempsEvolution = DUREE_EVOLUTION;

        animationActuelle = new Image("/Image/GontrandTransfoAnimation.gif");
        tempsAnimation = 1.92;
        enTransformation = true;
        etaitEnMouvement = false;
    }

    //Bonus - Vérifier si Gontrand est transformé
    public boolean estEvolue() {
        return tempsEvolution > 0;
    }

    // BONUS - Gérer les transitions de Gontrand évolué
    private void gererAnimations(double deltaTemps) {

        if (!estEvolue()) {
            tempsAnimation = 0;
            animationActuelle = null;
            enTransformation = false;
            return;
        }

        boolean enMouvement = velocite.magnitude() > 1;

        // Laisser l'animation de transformation se terminer
        if (enTransformation) {
            tempsAnimation -= deltaTemps;

            if (tempsAnimation > 0) {
                return;
            }

            enTransformation = false;

            // Choisir l'animation selon le mouvement
            if (enMouvement) {
                animationActuelle = new Image("/Image/GontrandEvolueAnimationAvance.gif");
            } else {
                animationActuelle = new Image("/Image/GontrandEvolueAnimationImmobile.gif");
            }

            etaitEnMouvement = enMouvement;
            return;
        }

        // Animation lorsque Gontrand commence à avancer
        if (enMouvement && !etaitEnMouvement) {
            animationActuelle = new Image("/Image/GontrandEvolueAnimationAvance.gif");
        }

        // Animation lorsque Gontrand s'arrête
        else if (!enMouvement && etaitEnMouvement) {
            animationActuelle = new Image("/Image/GontrandEvolueAnimationImmobile.gif");
        }

        etaitEnMouvement = enMouvement;
    }
}
