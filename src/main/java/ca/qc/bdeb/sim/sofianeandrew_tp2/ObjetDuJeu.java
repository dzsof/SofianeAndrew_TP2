package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;


public abstract class ObjetDuJeu {

    // Valeurs par défaut à ZERO : un objet qui ne les change pas (ex. un projectile
    // sans accélération) ne cause pas de NullPointerException dans updatePhysique()
    protected Point2D position = Point2D.ZERO;
    protected Point2D velocite = Point2D.ZERO;
    protected Point2D acceleration = Point2D.ZERO;
    protected Point2D taille = Point2D.ZERO;
    protected Image image;

    // Mettre à jour la vitesse et la position
    protected void updatePhysique(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        velocite = limiterVitesse(velocite);
        position = position.add(velocite.multiply(deltaTemps));
    }

    protected Point2D limiterVitesse(Point2D point) {
        return point;
    }


    public double gauche() {
        return position.getX();
    }

    public double droite() {
        return position.getX() + taille.getX();
    }

    public double haut() {
        return position.getY();
    }

    public double bas() {
        return position.getY() + taille.getY();
    }

    public Point2D centre() {
        return position.add(taille.multiply(0.5));
    }

    // Mettre à jour la physique de l'objet
    public void update(double deltaTemps) {
        updatePhysique(deltaTemps);
    }

    // Vrai si le point est à l'intérieur du rectangle de collision (utilisé par RayonBoss)
    public boolean contient(Point2D point) {
        return point.getX() >= gauche() && point.getX() <= droite()
                && point.getY() >= haut() && point.getY() <= bas();
    }

    public boolean collision(ObjetDuJeu autre) {
        return !(droite() < autre.gauche() || gauche() > autre.droite()
                || bas() < autre.haut() || haut() > autre.bas());
    }

    protected static double oscillation(double amplitude, double periode, double temps, double decalage) {
        return amplitude * Math.sin(2 * Math.PI * temps / periode) + decalage;
    }

    // Dessiner l'objet
    public  void draw(GraphicsContext context, Camera camera)
    {
        dessinerImage(context, camera, image);
    }

    protected  void dessinerImage(GraphicsContext context, Camera camera, Image imageAdessiner)
    {
        if (imageAdessiner == null) { return; }

        Point2D ecran = camera.versEcran(position);
        context.drawImage(imageAdessiner , ecran.getX(), ecran.getY(),taille.getX(), taille.getY());
    }


    public void drawDebug(GraphicsContext context, Camera camera) {
        var ecran = camera.versEcran(position);
        context.setStroke(Color.YELLOW);
        context.strokeRect(ecran.getX(), ecran.getY(), taille.getX(), taille.getY());
    }

}

