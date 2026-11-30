package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;

public class Boss extends ObjetDuJeu {

    // partie bonus du tp, Boss de fin pour chaque niveau

    private enum Phase { LIGNES, BANCS }

    private static final Image IMAGE = new Image("/Image/BossImage.png");
    private static final Image IMAGE_VAINCU = new Image("/Image/BossImageDefaite.png");
    private static final Random RANDOM = new Random();

    // Taille et déplacement (largeurs calculées selon les proportions des images)
    private static final double HAUTEUR = 150;
    private static final double LARGEUR = HAUTEUR * 332 / 170;          // boss.png : 331 x 168
    private static final double LARGEUR_VAINCU = HAUTEUR * 332 / 170;   // boss-vaincu.png : 360 x 210
    private static final double VITESSE_FUITE = 150;
    private static final double MARGE_DROITE = 20;
    private static final double PERIODE = 4;
    private static final double DUREE_FLASH = 0.15;

    // Attaques en ligne
    private static final int NB_LIGNES = 3;
    private static final double DELAI_LIGNES = 3;
    private static final double PREMIERE_ATTAQUE = 1.5;

    // Attaques en bancs
    private static final int NB_BANCS = 2;
    private static final double DELAI_AVANT_BANCS = 2;
    private static final double DELAI_ENTRE_BANCS = 1.5;
    private static final double HAUTEUR_POISSON_BANC = 60;
    private static final int TAILLE_TROU = 2;   // nombre de places libres dans un banc

    private final int niveau;
    private final int viesMax;
    private int vies;
    private double tempsTotal = 0;
    private double tempsFlash = 0;

    private Phase phase = Phase.LIGNES;
    private double tempsAvantAttaque = PREMIERE_ATTAQUE;
    private int nbAttaquesPhase = 0;

    private final ArrayList<RayonBoss> rayons = new ArrayList<>();
    private final ArrayList<PoissonEnnemi> nouveauxPoissons = new ArrayList<>();

    public Boss(int niveau) {
        this.niveau = niveau;
        taille = new Point2D(LARGEUR, HAUTEUR);
        image = IMAGE;

        // Plus le niveau est élevé, plus il est résistant
        viesMax = 8 + 2 * (niveau - 1);
        vies = viesMax;

        calculerPosition();
    }

    // ------------------------------------------------------------------
    // Logique
    // ------------------------------------------------------------------

    /**
     * @param positionGontrand centre de Gontrand, la cible des lignes
     */
    public void update(double deltaTemps, Point2D positionGontrand) {
        tempsFlash -= deltaTemps;

        // Vaincu : il n'attaque plus et s'enfuit vers la droite (physique du parent)
        if (estVaincu()) {
            updatePhysique(deltaTemps);
            return;
        }

        tempsTotal += deltaTemps;
        calculerPosition();

        // Les lignes déjà tracées avancent dans leur cycle, puis disparaissent
        for (var rayon : rayons) {
            rayon.update(deltaTemps);
        }
        rayons.removeIf(RayonBoss::estTermine);

        tempsAvantAttaque -= deltaTemps;
        if (tempsAvantAttaque <= 0) {
            attaquer(positionGontrand);
        }
    }

    // Une attaque selon la phase, puis on prépare la suivante
    private void attaquer(Point2D positionGontrand) {
        nbAttaquesPhase++;

        if (phase == Phase.LIGNES) {
            rayons.add(new RayonBoss(bouche(), positionGontrand));

            if (nbAttaquesPhase >= NB_LIGNES) {
                changerPhase(Phase.BANCS, DELAI_AVANT_BANCS);
            } else {
                tempsAvantAttaque = DELAI_LIGNES;
            }
        } else {
            lancerBanc();

            if (nbAttaquesPhase >= NB_BANCS) {
                changerPhase(Phase.LIGNES, DELAI_LIGNES);
            } else {
                tempsAvantAttaque = DELAI_ENTRE_BANCS;
            }
        }
    }

    private void changerPhase(Phase nouvellePhase, double delai) {
        phase = nouvellePhase;
        nbAttaquesPhase = 0;
        tempsAvantAttaque = delai;
    }

    /**
     * Une colonne de poissons sur toute la hauteur de l'écran,
     * sauf un trou placé au hasard pour que Gontrand puisse passer.
     */
    private void lancerBanc() {
        int places = (int) (MainJavaFx.HEIGHT / HAUTEUR_POISSON_BANC);
        double marge = (MainJavaFx.HEIGHT - places * HAUTEUR_POISSON_BANC) / 2;
        int debutTrou = RANDOM.nextInt(0, places - TAILLE_TROU + 1);

        double largeurPoisson = HAUTEUR_POISSON_BANC * 120 / 104;
        double x = gauche() - largeurPoisson;

        for (int i = 0; i < places; i++) {
            boolean dansLeTrou = i >= debutTrou && i < debutTrou + TAILLE_TROU;
            if (!dansLeTrou) {
                double y = marge + i * HAUTEUR_POISSON_BANC;
                nouveauxPoissons.add(new PoissonEnnemi(niveau, x, y, HAUTEUR_POISSON_BANC));
            }
        }
    }

    /**
     * Partie récupère les poissons des bancs pour les ajouter à sa liste
     * (ils se comportent ensuite comme les autres poissons).
     */
    public ArrayList<PoissonEnnemi> prendreNouveauxPoissons() {
        var poissons = new ArrayList<>(nouveauxPoissons);
        nouveauxPoissons.clear();
        return poissons;
    }

    // Vrai si une ligne active traverse Gontrand
    public boolean rayonTouche(ObjetDuJeu cible) {
        for (var rayon : rayons) {
            if (rayon.touche(cible)) {
                return true;
            }
        }
        return false;
    }

    // x fixe au bout du niveau, y en sinus (même formule que le baril)
    private void calculerPosition() {
        double x = Partie.LARGEUR_NIVEAU - LARGEUR - MARGE_DROITE;
        double demi = (MainJavaFx.HEIGHT - HAUTEUR) / 2;
        double y = oscillation(demi, PERIODE, tempsTotal, demi);
        position = new Point2D(x, y);
    }

    // Point de départ des attaques (à gauche du boss, au milieu)
    public Point2D bouche() {
        return new Point2D(gauche(), centre().getY());
    }

    // Appelée par Partie quand un projectile touche le boss
    public void toucher() {
        if (vies > 0) {
            vies--;
            tempsFlash = DUREE_FLASH;

            if (estVaincu()) {
                devenirVaincu();
            }
        }
    }

    // BONUS - Éliminer le boss en un seul coup
    public void oneShot() {
        if (!estVaincu()) {
            vies = 0;
            devenirVaincu();
        }
    }

    // Change d'image, arrête ses attaques et commence à s'enfuir
    private void devenirVaincu() {
        image = IMAGE_VAINCU;
        taille = new Point2D(LARGEUR_VAINCU, HAUTEUR);
        rayons.clear();
        velocite = new Point2D(VITESSE_FUITE, 0);
    }

    public boolean estVaincu() {
        return vies <= 0;
    }

    public int getVies() {
        return vies;
    }

    // Pour le mode débogage
    public String getPhase() {
        return phase.name();
    }

    // ------------------------------------------------------------------
    // Affichage
    // ------------------------------------------------------------------

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        // Petit clignotement quand il est touché
        if (tempsFlash <= 0) {
            super.draw(context, camera);
        }

        for (var rayon : rayons) {
            rayon.draw(context, camera);
        }

        if (!estVaincu()) {
            dessinerBarreVie(context, camera);
        }
    }

    // Barre de vie rouge au-dessus du boss
    private void dessinerBarreVie(GraphicsContext context, Camera camera) {
        Point2D ecran = camera.versEcran(position);
        double hauteurBarre = 8;
        double y = Math.max(0, ecran.getY() - hauteurBarre - 4);

        context.setFill(Color.DARKRED);
        context.fillRect(ecran.getX(), y, LARGEUR * vies / viesMax, hauteurBarre);
        context.setStroke(Color.WHITE);
        context.setLineWidth(1);
        context.strokeRect(ecran.getX(), y, LARGEUR, hauteurBarre);
    }
}
