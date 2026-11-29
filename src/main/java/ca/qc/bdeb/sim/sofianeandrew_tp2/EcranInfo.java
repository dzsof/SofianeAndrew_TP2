package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.Random;

public class EcranInfo extends VBox {

    private Button btnRetour;

    public EcranInfo() {

        // Créer le titre du jeu
        var titre = new Text("Gontrand le Flétan");
        titre.setFont(new Font(60));

        // Choisir un poisson au hasard à afficher
        Random random = new Random();
        int numero = random.nextInt(1, 6);

        // Le numero permet d'afficher un poisson différent comme il termine par un chiffre
        var image = new Image("/Image/poisson" + numero + ".png");
        var imgView = new ImageView(image);

        imgView.setFitHeight(150);
        imgView.setPreserveRatio(true);

        // Afficher les noms des membres
        var membre1 = new Label("Par Sofiane");
        var membre2 = new Label("et Andrew");
        membre1.setFont(new Font(35));
        membre2.setFont(new Font(35));

        // Créer le texte de présentation
        var texteDes = new Text("Travail remis à Nicolas Hurtubise et Raouf Babari.\tGraphismes adaptés de https://game-icons.net/ et de https://openclipart.org/.\tDéveloppé dans le cadre du cours 420-SF3-RE - Développement d'applications dans un environnement graphique, au Collège de Bois-de-Boulogne.");
        texteDes.setFont(new Font(14));
        texteDes.setWrappingWidth(720);
        // Pour que l'affichage soit plus beau
        texteDes.setTextAlignment(TextAlignment.JUSTIFY);

        // Créer le bouton de retour
        btnRetour = new Button("Retour");

        // Personnalisation du fond
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setBackground(new Background(new BackgroundFill(Color.web("#2A7FFF"), null, null)));
        getChildren().addAll(titre, imgView, membre1, membre2, texteDes, btnRetour);
    }

    public Button getBtnRetour() {
        return btnRetour;
    }
}