package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public abstract class ObjetDuJeu {

    protected Point2D position;
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;

    // Mettre à jour la vitesse et la position
    protected void updatePhysique(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));
    }

    // Mettre à jour la physique de l'objet
    public void update(double deltaTemps) {
        updatePhysique(deltaTemps);
    }

    // Dessiner l'objet
    public abstract void draw(GraphicsContext context);
}

