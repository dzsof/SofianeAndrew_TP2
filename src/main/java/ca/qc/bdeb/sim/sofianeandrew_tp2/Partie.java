package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Random;

public class Partie {

    private Gontrand gontrand;
    private ArrayList<PoissonEnnemi> poissons;
    private Random random = new Random();
    private int niveau = 1;
    private double tempsApparition = 0;

    public Partie() {
        gontrand = new Gontrand();
        poissons = new ArrayList<>();
    }
    private void creerPoissonsEnnemis() {

        int nombre = random.nextInt(5) + 1;

        for (int i = 0; i < nombre; i++) {
            poissons.add(new PoissonEnnemi(niveau));
        }
    }

    // Mettre à jour les déplacements de Gontrand et des poissons ennemis
    public void update(double deltaTemps) {
        gontrand.update(deltaTemps);

        // Calculer le temps entre l'apparition de deux groupes de poissons en fonction du niveau actuel
        double intervalle = 0.75 + 1 / Math.sqrt(niveau);

        // Accumuler le temps écoulé depuis la dernière apparition
        tempsApparition += deltaTemps;

        // Créer un nouveau groupe de poissons lorsque le temps entre deux apparitions est écoulé
        if (tempsApparition >= intervalle) {
            creerPoissonsEnnemis();
            tempsApparition -= intervalle;
        }

        // Mettre à jour la vitesse et la position de chaque poisson
        for (var poisson : poissons) {
            poisson.update(deltaTemps);
        }

        // Retirer les poissons qui ont entièrement dépassé le bord gauche la fenêtre
        poissons.removeIf(poisson -> poisson.position.getX() + poisson.taille.getX() < 0);
    }

    // Dessiner les éléments du jeu
    public void draw(GraphicsContext context) {

        // Dessiner le fond bleu du jeu
        context.setFill(Color.web("#2A7FFF"));
        context.fillRect(0, 0, MainJavaFx.WIDTH, MainJavaFx.HEIGHT);

        // Dessiner chaque poisson ennemi présent dans la partie
        for (var poisson : poissons) {
            poisson.draw(context);
        }
        gontrand.draw(context);
    }
}