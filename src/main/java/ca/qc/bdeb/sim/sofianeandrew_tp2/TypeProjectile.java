package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.scene.image.Image;

public enum TypeProjectile {
    ETOILE("/Image/etoile.png"),
    HIPPOCAMPE("/Image/hippocampe.png"),
    SARDINE("/Image/sardines.png");

    private final Image image;


    TypeProjectile( String chemin) {
        image = new Image(chemin);
    }

    public Image getImage() {
        return image;
    }


}
