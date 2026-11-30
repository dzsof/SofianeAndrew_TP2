package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;

public class EcranAccueil extends VBox {

    private Button btnJouer;
    private Button btnInfos;

    // Bonus: mode avec boss de fin de niveau
    private ToggleButton btnModeBoss;

    public EcranAccueil(boolean modeBoss) {

        // Afficher le logo
        var image = new Image("/Image/logo.png");
        var imgView = new ImageView(image);

        imgView.setFitHeight(450);
        imgView.setPreserveRatio(true);

        // Personnalisation des boutons
        var boutons = new HBox(10);
        btnJouer = new Button("Jouer!");
        btnInfos = new Button("Infos");

        btnModeBoss = new ToggleButton();
        btnModeBoss.setSelected(modeBoss);
        mettreAJourTexteModeBoss();


        // Le texte change à chaque clic sur le bouton
        btnModeBoss.selectedProperty().addListener((obs, ancien, nouveau) -> mettreAJourTexteModeBoss());


        boutons.setAlignment(Pos.CENTER);
        boutons.getChildren().addAll(btnJouer, btnModeBoss, btnInfos);

        // Personnalisation du fond
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setBackground(new Background(new BackgroundFill(Color.web("#2A7FFF"), null, null)));
        getChildren().addAll(imgView, boutons);
    }

    private void mettreAJourTexteModeBoss() {
        btnModeBoss.setText(btnModeBoss.isSelected() ? "Boss de fin : OUI" : "Boss de fin : NON");
    }
    public Button getBtnJouer() {
        return btnJouer;
    }

    public Button getBtnInfos() {
        return btnInfos;
    }

    public boolean isModeBoss() {
        return btnModeBoss.isSelected();
    }
}
