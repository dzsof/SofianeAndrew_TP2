package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class EcranAccueil extends VBox {

    private Button btnJouer;
    private Button btnInfos;

    public EcranAccueil() {

        // Afficher le logo
        var image = new Image("/Image/logo.png");
        var imgView = new ImageView(image);

        imgView.setFitHeight(450);
        imgView.setPreserveRatio(true);

        // Personnalisation des boutons
        var boutons = new HBox(10);
        btnJouer = new Button("Jouer!");
        btnInfos = new Button("Infos");
        boutons.setAlignment(Pos.CENTER);
        boutons.getChildren().addAll(btnJouer, btnInfos);

        // Personnalisation du fond
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(Color.web("#2A7FFF"), null, null)));
        getChildren().addAll(imgView, boutons);
    }

    public Button getBtnJouer() {
        return btnJouer;
    }

    public Button getBtnInfos() {
        return btnInfos;
    }
}
