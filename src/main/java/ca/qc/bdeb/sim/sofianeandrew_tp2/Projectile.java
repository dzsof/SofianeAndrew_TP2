package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

public abstract class Projectile extends ObjetDuJeu {
    // BONUS - Projectile lancé pendant l'évolution
    private boolean surpuissant = false;

    public void setSurpuissant(boolean surpuissant) {
        this.surpuissant = surpuissant;
    }

    public boolean estSurpuissant() {
        return surpuissant;
    }
    /**
     * @param centreDepart centre de Gontrand au moment du tir
     */
    protected Projectile(Point2D centreDepart, double largeur, double hauteur, Image imageProjectile) {
        taille = new Point2D(largeur, hauteur);

        // Le centre du projectile commence au centre de Gontrand
        position = centreDepart.subtract(taille.multiply(0.5));
        image = imageProjectile;
    }

    /**
     * Par défaut, la liste des poissons n'est pas utilisée.
     * La Sardine redéfinit cette méthode pour calculer le champ électrique.
     */
    public void update(double deltaTemps, ArrayList<PoissonEnnemi> poissons, Boss boss) {
        update(deltaTemps);
    }

    // Vrai si le projectile n'est plus visible dans la caméra
    public boolean estHorsEcran(Camera camera) {
        return droite() < camera.getX()
                || gauche() > camera.getX() + MainJavaFx.WIDTH
                || bas() < 0
                || haut() > MainJavaFx.HEIGHT;
    }

    // Débogage F : par défaut, rien à dessiner (redéfini par la Sardine)
    public void dessinerForce(GraphicsContext context, Camera camera) {
    }
}


