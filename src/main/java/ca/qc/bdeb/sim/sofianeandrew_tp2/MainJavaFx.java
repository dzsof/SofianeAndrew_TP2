package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainJavaFx extends Application {

    public static final int WIDTH = 900;
    public static final int HEIGHT = 520;
    private Stage stage;
    private boolean modeBoss = false;

    @Override
    public void start(Stage stage) throws IOException {

        this.stage = stage;

        // Empêcher de changer les dimensions de la fenêtre
        stage.setResizable(false);

        stage.setTitle("Gontrand le Flétan");

        // Petit logo en haut à gauche de la fenêtre
        stage.getIcons().add(new Image("/Image/gontrand.png"));

        afficherAccueil();
        stage.show();
    }

    private void afficherAccueil() {

        var root = new EcranAccueil(modeBoss);
        var scene = new Scene(root, WIDTH, HEIGHT);

        // Gérer les boutons, lorsqu'on appuie ou lorsqu'on fait entrée pour l'un ou l'autre
        root.getBtnJouer().setOnAction(event -> {
            // Lire le mode choisi avec le bouton « Boss de fin » avant de lancer la partie
            modeBoss = root.isModeBoss();
            afficherJeu();
        });
        root.getBtnInfos().setOnAction(event -> afficherInfo());

        // Fermer avec Escape
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                stage.close();
            }
        });

        stage.setScene(scene);
    }

    private void afficherInfo() {

        var root = new EcranInfo();
        var scene = new Scene(root, WIDTH, HEIGHT);

        // Retourner à l'accueil avec le bouton Retour
        root.getBtnRetour().setOnAction(event -> afficherAccueil());

        // Retourner à l'accueil avec Escape lorsqu'on est dans le menu d'info
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                afficherAccueil();
            }
        });

        stage.setScene(scene);
    }

    private void afficherJeu() {

        // Créer la scène du jeu
        var canvas = new Canvas(WIDTH, HEIGHT);
        var root = new Pane(canvas);
        var scene = new Scene(root, WIDTH, HEIGHT);
        var context = canvas.getGraphicsContext2D();

        // Créer une nouvelle partie
        var partie = new Partie(modeBoss);

        // Évite qu'une touche reste considérée comme appuyée lorsqu'on quitte ou commence une nouvelle partie
        ToucheClavier.reset();

        // Créer l'animation du jeu
        var timer = new AnimationTimer() {

            // Temps en nanosecondes
            long dernierTemps = System.nanoTime();

            @Override
            public void handle(long temps) {

                // Calculer le temps écoulé entre deux images
                double deltaTemps = (temps - dernierTemps) * 1e-9;

                partie.update(deltaTemps);
                partie.draw(context);

                dernierTemps = temps;

                // Après les 3 secondes de FIN DE PARTIE, retour automatique à l'accueil
                if (partie.estTerminee()) {
                    stop();
                    afficherAccueil();
                }
            }
        };

        // Détecte et mémorise les touches appuyées par le joueur
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();

            if (code == KeyCode.ESCAPE) {
                timer.stop();
                ToucheClavier.reset();
                afficherAccueil();
                return;
            }

            // Premier appui seulement : évite que P, D ou F basculent plusieurs fois
            // quand on tient la touche (répétition automatique du clavier)
            if (!ToucheClavier.isKeyPressed(code)) {
                partie.toucheAppuyee(code);
            }

            // Ajoute la touche appuyée à l'ensemble des touches mémorisées
            ToucheClavier.setKeyPressed(code, true);
        });

        // Gérer les touches relâchées
        scene.setOnKeyReleased(event -> ToucheClavier.setKeyPressed(event.getCode(), false));

        stage.setScene(scene);
        timer.start();
    }

}