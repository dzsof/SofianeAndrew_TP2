package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Random;

public class Partie {



    private Random random = new Random();
    private int niveau = 0;
    private double tempsApparition = 0;


    // Constantes du jeu
    public static final double LARGEUR_NIVEAU = 8 * MainJavaFx.WIDTH;
    private static final double DELAI_TIR = 0.5;
    private static final double DUREE_FIN_PARTIE = 3;
    private static final double LARGEUR_BARRE_VIE = 150;


    // Constantes du champ électrique
    private static final double K = 90;            // à ajuster pour que l'effet soit agréable
    private static final double CHARGE_POISSON = 900; // valeur absolue de la charge (-900 C)


    // Objets du jeu

    private Baril baril;
    private Decor decor;

    // Bonus - Objet rare pour la transformation
    private Perle perle;
    private static final double CHANCE_PERLE = 0.01;


    // État de la partie

    private TypeProjectile typeProjectile = TypeProjectile.ETOILE;
    private double tempsDepuisTir = DELAI_TIR;
    private double DUREE_AFFICHAGE_NIVEAU = 4;
    private double tempsFinPartie = 0;
    private boolean partiePerdue = false;



    // Modes activés par le clavier
    private boolean enPause = false;
    private boolean modeDebug = false;
    private boolean afficherChamp = false;


    private final Gontrand gontrand = new Gontrand();
    private final Camera camera = new Camera();
    private final ArrayList<PoissonEnnemi> poissons = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();


    // BONUS - Mode boss : un boss à vaincre à la fin de chaque niveau
    private static final double DUREE_AFFICHAGE_BOSS = 2;
    private final boolean modeBoss;
    private Boss boss;
    private double tempsAffichageBoss = 0;
    private String messageBoss = "";
    private Color couleurMessageBoss = Color.DARKRED;

    public Partie(boolean modeBoss) {
        this.modeBoss = modeBoss;
        nouveauNiveau();
    }

    private void nouveauNiveau() {
        niveau++;
        gontrand.recommencerNiveau();
        camera.reinitialiser();
        poissons.clear();
        projectiles.clear();
        baril = new Baril();
        decor = new Decor();
        tempsApparition = 0;
        // Afficher le numéro du niveau pendant 4 secondes
        DUREE_AFFICHAGE_NIVEAU = 4;

        // Nouveau niveau : le boss du niveau précédent disparaît
        boss = null;
        tempsAffichageBoss = 0;
        messageBoss = "";

        // BONUS - 1 % de chance de faire apparaître la perle
        perle = null;

        if (random.nextDouble() < CHANCE_PERLE) {
            double x = LARGEUR_NIVEAU * (0.2 + random.nextDouble() * 0.6);
            double y = random.nextDouble() * MainJavaFx.HEIGHT;

            perle = new Perle(x, y);
        }
    }

    private void creerPoissonsEnnemis() {

        int nombre = random.nextInt(5) + 1;
        double xApparition = camera.getX() + MainJavaFx.WIDTH;


        for (int i = 0; i < nombre; i++) {
            poissons.add(new PoissonEnnemi(niveau, xApparition));
        }
    }

    // Mettre à jour les déplacements de Gontrand et des poissons ennemis
    public void update(double deltaTemps) {
        if (enPause) {
            return;
        }

        // Partie perdue : on attend seulement la fin du message
        if (partiePerdue) {
            tempsFinPartie -= deltaTemps;
            return;
        }

        DUREE_AFFICHAGE_NIVEAU -= deltaTemps;
        tempsDepuisTir += deltaTemps;

        gontrand.update(deltaTemps, camera);
        camera.suivre(gontrand);

        baril.update(deltaTemps);
        // BONUS - Faire flotter la perle
        if (perle != null) {
            perle.update(deltaTemps);
        }

        updateBoss(deltaTemps);

        updatePoissons(deltaTemps);
        gererTir();
        updateProjectiles(deltaTemps);
        gererCollisions();

        if (gontrand.getVies() <= 0) {
            partiePerdue = true;
            tempsFinPartie = DUREE_FIN_PARTIE;
        } else if (gontrand.droite() >= LARGEUR_NIVEAU && niveauPeutFinir()) {
            nouveauNiveau();
        }
    }

    // Dessiner les éléments du jeu
    public void draw(GraphicsContext context) {


        // Fond bleu au hasard et algues/coraux, puis le baril
        decor.draw(context, camera);
        baril.draw(context, camera);

        // BONUS - Afficher la perle
        if (perle != null) {
            perle.draw(context, camera);
        }

        // Le boss et ses lignes (dessiné aussi une fois vaincu, pendant qu'il s'enfuit)
        if (boss != null) {
            boss.draw(context, camera);
        }


        // Dessiner chaque poisson ennemi présent dans la partie
        for (var poisson : poissons) {
            poisson.draw(context, camera);
        }
        for  (var projectile : projectiles) {
            projectile.draw(context, camera);
        }
        gontrand.draw(context, camera);


        if (afficherChamp) {
            dessinerChamp(context);
        }
        if (modeDebug) {
            dessinerDebug(context);

        }

        dessinerInterface(context);
        if (DUREE_AFFICHAGE_NIVEAU > 0) {
            dessinerMessage(context, "NIVEAU " + niveau, Color.WHITE);
        }
        if (tempsAffichageBoss > 0) {
            dessinerMessage(context, messageBoss, couleurMessageBoss);
        }
        if (partiePerdue) {
            // L'énoncé demande du rouge foncé
            dessinerMessage(context, "FIN DE PARTIE", Color.DARKRED);
        }

        if (enPause) {
            context.setFill(Color.rgb(0, 0, 0, 0.5));
            context.fillRect(0, 0, MainJavaFx.WIDTH, MainJavaFx.HEIGHT);
            dessinerMessage(context, "PAUSE", Color.WHITE);
        }
    }


    // Barre de vie et projectile actuel, en haut à gauche
    private void dessinerInterface(GraphicsContext context) {
        double x = 10;
        double y = 10;
        double hauteur = 20;
        double remplissage = LARGEUR_BARRE_VIE * gontrand.getVies() / Gontrand.VIES_MAX;

        context.setFill(Color.WHITE);
        context.fillRect(x, y, remplissage, hauteur);
        context.setStroke(Color.WHITE);
        context.setLineWidth(2);
        context.strokeRect(x, y, LARGEUR_BARRE_VIE, hauteur);

        context.drawImage(typeProjectile.getImage(), x + LARGEUR_BARRE_VIE + 15, y - 5, 30, 30);
    }
    private void dessinerDebug(GraphicsContext context) {
        // Rectangles de collision
        gontrand.drawDebug(context, camera);
        baril.drawDebug(context, camera);
        if (bossActif()) {
            boss.drawDebug(context, camera);
        }

        for (var poisson : poissons) {
            poisson.drawDebug(context, camera);
        }
        for (var projectile : projectiles) {
            projectile.drawDebug(context, camera);
        }

        // Ligne à 20 % de l'écran
        context.setStroke(Color.YELLOW);
        context.setLineWidth(1);
        double ligne = MainJavaFx.WIDTH / 5.0;
        context.strokeLine(ligne, 0, ligne, MainJavaFx.HEIGHT);

        // Infos sous la barre de vie
        double largeurGontrand = gontrand.droite() - gontrand.gauche();
        double pourcentage = gontrand.gauche() / (LARGEUR_NIVEAU - largeurGontrand) * 100;

        context.setFill(Color.WHITE);
        context.setFont(new Font(14));
        context.setTextAlign(TextAlignment.LEFT);
        context.fillText("Poissons : " + poissons.size(), 10, 50);
        context.fillText("Projectiles : " + projectiles.size(), 10, 68);
        context.fillText("Position : " + Math.round(pourcentage) + " %", 10, 86);
        if (modeBoss) {
            String etatBoss = boss == null ? "pas encore apparu"
                    : boss.getVies() + " vies, phase " + boss.getPhase();
            context.fillText("Boss : " + etatBoss, 10, 104);
        }
    }
    // Flèches du champ électrique aux 50 px, seulement dans la partie visible
    private void dessinerChamp(GraphicsContext context) {
        for (double x = 0; x < LARGEUR_NIVEAU; x += 50) {
            if (x < camera.getX() || x > camera.getX() + MainJavaFx.WIDTH) {
                continue;
            }
            for (double y = 0; y < MainJavaFx.HEIGHT; y += 50) {
                var positionMonde = new Point2D(x, y);
                var positionEcran = camera.versEcran(positionMonde);

                // Orienter le champ électrique vers les poissons chargés négativement
                Point2D champ = champElectrique(poissons, positionMonde, boss).multiply(-1);

                UtilitairesDessins.dessinerVecteurForce(positionEcran, champ, context);
            }
        }

        // Accélération des sardines (les autres projectiles ne dessinent rien)
        for (var projectile : projectiles) {
            projectile.dessinerForce(context, camera);
        }
    }


    /**
     * Champ électrique total créé par les poissons (charge négative) en un point.
     * Distance minimale de 1 px pour éviter une valeur infinie.
     */
    public static Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D point, Boss boss) {
        Point2D total = Point2D.ZERO;

        for (var poisson : poissons) {
            total = total.add(calculerChamp(poisson.centre(), point));
        }

        // Ajouter le champ électrique du boss s'il est vivant
        if (boss != null && !boss.estVaincu()) {
            total = total.add(calculerChamp(boss.centre(), point));
        }

        return total;
    }
    // Calculer le champ électrique créé par un ennemi
    private static Point2D calculerChamp(Point2D centre, Point2D point) {
        Point2D diff = point.subtract(centre);
        double distance = Math.max(diff.magnitude(), 1);
        double module = K * CHARGE_POISSON / (distance * distance);

        Point2D direction = diff.normalize();
        return direction.multiply(module);
    }


    // Gros texte centré dans l'écran
    private void dessinerMessage(GraphicsContext context, String texte, Color couleur) {
        context.save();
        context.setFill(couleur);
        context.setFont(new Font(60));
        context.setTextAlign(TextAlignment.CENTER);
        context.fillText(texte, MainJavaFx.WIDTH / 2.0, MainJavaFx.HEIGHT / 2.0);
        context.restore();
    }
    private void changerProjectileAuHasard() {
        TypeProjectile[] types = TypeProjectile.values();
        TypeProjectile nouveau;

        do {
            nouveau = types[random.nextInt(types.length)];
        } while (nouveau == typeProjectile);

        typeProjectile = nouveau;
    }


    private void updatePoissons(double deltaTemps) {
        // Intervalle entre deux groupes : 0.75 + 1/√niveau
        double intervalle = 0.75 + 1 / Math.sqrt(niveau);

        if(!bossActif()) {
            tempsApparition += deltaTemps;

            if (tempsApparition >= intervalle) {
                creerPoissonsEnnemis();
                tempsApparition -= intervalle;
            }
        }

        for (var poisson : poissons) {
            poisson.update(deltaTemps);
        }

        // Retirer les poissons sortis à gauche de la caméra et les poissons qui ne peuvent plus revenir à l'écran
        poissons.removeIf(poisson -> poisson.droite() < camera.getX()
                || poisson.bas() < 0
                || poisson.haut() > MainJavaFx.HEIGHT);
    }

    private void gererTir() {
        boolean espace = ToucheClavier.isKeyPressed(KeyCode.SPACE);

        if (espace && tempsDepuisTir >= DELAI_TIR) {
            tirer();
            tempsDepuisTir = 0;
        }
    }

    // Les projectiles partent du centre de Gontrand
    private void tirer() {
        Point2D centre = gontrand.centre();
        int nombreAvant = projectiles.size();
        switch (typeProjectile) {
            case ETOILE -> projectiles.add(new EtoileDeMer(centre));
            case HIPPOCAMPE -> {
                for (int i = 0; i < 3; i++) {
                    projectiles.add(new Hippocampe(centre));
                }
            }
            case SARDINE -> projectiles.add(new Sardine(centre));
        }
        // BONUS - Rendre les nouveaux projectiles surpuissants
        if (gontrand.estEvolue()) {
            for (int i = nombreAvant; i < projectiles.size(); i++) {
                projectiles.get(i).setSurpuissant(true);
            }
        }
    }

    private void updateProjectiles(double deltaTemps) {
        // Polymorphisme : seule la Sardine utilise la liste des poissons
        for (var projectile : projectiles) {
            projectile.update(deltaTemps, poissons,boss);
        }

        // Retirer les projectiles sortis de l'écran (mémoire)
        projectiles.removeIf(projectile -> projectile.estHorsEcran(camera));
    }

    private void gererCollisions() {

        // BONUS - Transformer Gontrand lorsqu'il touche la perle
        if (perle != null && gontrand.collision(perle)) {
            gontrand.evoluer();
            perle = null;
        }

        // Un poisson touché par un projectile disparaît, le projectile continue
        poissons.removeIf(poisson -> estAttrape(poisson));

        // BONUS - Gontrand évolué élimine les poissons au contact
        if (gontrand.estEvolue()) {
            poissons.removeIf(poisson -> gontrand.collision(poisson));
        }

        // Gontrand perd une vie (il gère lui-même son invincibilité)
        for (var poisson : poissons) {
            if (gontrand.collision(poisson)) {
                gontrand.toucher();
            }
        }

        gererCollisionsBoss();

        // Baril : change de projectile une seule fois par niveau
        if (!baril.estOuvert() && gontrand.collision(baril)) {
            baril.ouvrir();
            changerProjectileAuHasard();
        }
    }

    private boolean estAttrape(PoissonEnnemi poisson) {
        for (var projectile : projectiles) {
            if (projectile.collision(poisson)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Appelée par MainJavaFx une seule fois par appui (pas de répétition
     * quand on tient la touche), pour les touches qui basculent un mode.
     */
    public void toucheAppuyee(KeyCode code) {
        // Désactiver les commandes lorsque la partie est perdue
        if (partiePerdue) {
            return;
        }

        switch (code) {
            case P -> enPause = !enPause;
            case D -> modeDebug = !modeDebug;
            case F -> afficherChamp = !afficherChamp;
            case Q -> typeProjectile = TypeProjectile.ETOILE;
            case W -> typeProjectile = TypeProjectile.HIPPOCAMPE;
            case E -> typeProjectile = TypeProjectile.SARDINE;
            case R -> gontrand.redonnerVies();
            case T -> nouveauNiveau();
            // Bonus - La perle apparaît à une position aléatoire entre 20 % et 80 % du niveau.
            case H -> perle = new Perle(gontrand.centre().getX() + 150, gontrand.centre().getY());
            default -> {
            }
        }
    }

    /**
     * @return vrai quand le message FIN DE PARTIE a été affiché 3 secondes
     */
    public boolean estTerminee() {
        return partiePerdue && tempsFinPartie <= 0;
    }

    // ------------------------------------------------------------------
    // BONUS - Mode boss
    // ------------------------------------------------------------------

    // Sans mode boss : toujours vrai. Avec : il faut avoir vaincu le boss.
    private boolean niveauPeutFinir() {
        return !modeBoss || (boss != null && boss.estVaincu());
    }

    // Vrai tant que le boss est présent et pas encore vaincu
    private boolean bossActif() {
        return boss != null && !boss.estVaincu();
    }


    private void updateBoss(double deltaTemps) {
        tempsAffichageBoss -= deltaTemps;

        if (!modeBoss) {
            return;
        }

        // Le boss apparaît quand la caméra arrive au bout du niveau
        if (boss == null && camera.getX() >= LARGEUR_NIVEAU - MainJavaFx.WIDTH) {
            boss = new Boss(niveau);
            afficherMessageBoss("BOSS !", Color.DARKRED);
        }

        if (boss == null) {
            return;
        }

        // Le boss vise la position actuelle de Gontrand pour ses lignes
        // (une fois vaincu, il ne fait que s'enfuir)
        boss.update(deltaTemps, gontrand.centre());

        // Les poissons de ses bancs rejoignent les autres poissons du jeu
        poissons.addAll(boss.prendreNouveauxPoissons());
    }

    private void afficherMessageBoss(String message, Color couleur) {
        messageBoss = message;
        couleurMessageBoss = couleur;
        tempsAffichageBoss = DUREE_AFFICHAGE_BOSS;
    }

    private void gererCollisionsBoss() {
        if (!bossActif()) {
            return;
        }

        // BONUS - Gontrand évolué élimine le boss au contact
        if (gontrand.estEvolue() && gontrand.collision(boss)) {
            boss.oneShot();
            afficherMessageBoss("BOSS VAINCU !", Color.GOLD);
            return;
        }

        // Contrairement aux poissons, un projectile qui touche le boss disparaît
        projectiles.removeIf(projectile -> {
            if (!boss.estVaincu() && projectile.collision(boss)) {
                if (projectile.estSurpuissant()) {
                    boss.oneShot();
                } else {
                    boss.toucher();
                }
                return true;
            }
            return false;
        });

        if (boss.estVaincu()) {
            afficherMessageBoss("BOSS VAINCU !", Color.GOLD);
            return;
        }

        // Toucher le boss ou une de ses lignes actives fait perdre une vie à Gontrand
        if (gontrand.collision(boss) || boss.rayonTouche(gontrand)) {
            gontrand.toucher();
        }
    }

}