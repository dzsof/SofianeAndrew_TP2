package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Gontrand extends ObjetDuJeu {

    private Image image;
    private Image imageAvant;
    private Image imageTouche;
    private int vies = 4;

    public Gontrand() {

        // Les caractéristiques de Gontrand
        taille = new Point2D(102, 90);
        position = new Point2D(0, (MainJavaFx.HEIGHT - 90) / 2.0);
        velocite = new Point2D(0, 0);
        acceleration = new Point2D(0, 0);

        // Charger les images de Gontrand, pour plus tard selon son état
        image = new Image("/Image/gontrand.png");
        imageAvant = new Image("/Image/gontrand-avant.png");
        imageTouche = new Image("/Image/gontrand-outch.png");
    }

    // Calculer l'accélération selon les touches appuyées
    private double calculAcceleration(boolean negatif, boolean positif, double vitesse, double deltaTemps) {

        if (negatif) {
            // Accélérer vers la gauche ou vers le haut
            return -1000;
        } else if (positif) {
            // Accélérer vers la droite ou vers le bas
            return 1000;
        } else if (vitesse != 0) {
            // Ralentir dans le sens opposé à la vitesse sans dépasser zéro
            return -Math.signum(vitesse) * Math.min(500, Math.abs(vitesse) / deltaTemps);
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

    @Override
    public void update(double deltaTemps) {

        // Arrêter la méthode update si le temps écoulé est nul ou négatif pour éviter un calcul mauvais de l'accélération
        if (deltaTemps <= 0) {
            return;
        }

        // Déterminer l'accélération selon les touches appuyées
        gererTouche(deltaTemps);

        // Mettre à jour la vitesse
        velocite = velocite.add(acceleration.multiply(deltaTemps));

        // Limiter la vitesse de Gontrand
        velocite = new Point2D(Math.clamp(velocite.getX(), -300, 300), Math.clamp(velocite.getY(), -300, 300));

        // Mettre à jour la position
        position = position.add(velocite.multiply(deltaTemps));

        // Limiter les coordonnées x et y de Gontrand en tenant compte de sa taille pour pas qu'il puisse sortir de l'écran
        position = new Point2D(Math.clamp(position.getX(), 0, MainJavaFx.WIDTH - taille.getX()), Math.clamp(position.getY(), 0, MainJavaFx.HEIGHT - taille.getY())
        );
    }

    @Override
    public void draw(GraphicsContext context) {

        // Choisir l'image selon la direction du déplacement
        Image imageActuelle = image;

        // Si il va veris l'avant ca change l'animation
        if (velocite.getX() > 0) {
            imageActuelle = imageAvant;
        }

        // Dessiner Gontrand
        context.drawImage(imageActuelle, position.getX(), position.getY(), taille.getX(), taille.getY());
    }
}