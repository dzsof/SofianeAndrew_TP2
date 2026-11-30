package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class RayonBoss {
    private static final double DUREE_AVERTISSEMENT = 0.8;
    private static final double DUREE_ACTIF = 0.4;
    private static final double PAS_VERIFICATION = 5;   // px entre deux points testés

    private final Point2D depart;
    private final Point2D arrivee;
    private double temps = 0;

    /**
     * @param depart  position du boss (sa bouche)
     * @param arrivee dernière position connue de Gontrand (son centre)
     */
    public RayonBoss(Point2D depart, Point2D arrivee) {
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public void update(double deltaTemps) {
        temps += deltaTemps;
    }

    // Seulement pendant cette période la ligne fait des dégâts
    public boolean estActif() {
        return temps >= DUREE_AVERTISSEMENT && temps < DUREE_AVERTISSEMENT + DUREE_ACTIF;
    }

    // La ligne peut être retirée de la liste
    public boolean estTermine() {
        return temps >= DUREE_AVERTISSEMENT + DUREE_ACTIF;
    }

    /**
     * Vrai si la ligne active traverse le rectangle de l'objet.
     * On teste des points tous les 5 px le long de la ligne.
     */
    public boolean touche(ObjetDuJeu cible) {
        if (!estActif()) {
            return false;
        }

        Point2D segment = arrivee.subtract(depart);
        double longueur = segment.magnitude();
        Point2D direction = longueur == 0 ? Point2D.ZERO : segment.normalize();

        for (double d = 0; d <= longueur; d += PAS_VERIFICATION) {
            if (cible.contient(depart.add(direction.multiply(d)))) {
                return true;
            }
        }
        return false;
    }

    public void draw(GraphicsContext context, Camera camera) {
        Point2D a = camera.versEcran(depart);
        Point2D b = camera.versEcran(arrivee);

        context.save();
        if (estActif()) {
            // Ligne active : épaisse et rouge, avec un centre blanc
            context.setStroke(Color.RED);
            context.setLineWidth(8);
            context.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
            context.setStroke(Color.WHITE);
            context.setLineWidth(3);
            context.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
        } else {
            // Avertissement : ligne fine et transparente
            context.setStroke(Color.rgb(255, 0, 0, 0.4));
            context.setLineWidth(2);
            context.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
        }
        context.restore();
    }
}
