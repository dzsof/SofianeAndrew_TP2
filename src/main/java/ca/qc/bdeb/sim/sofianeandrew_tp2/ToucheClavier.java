package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

public class ToucheClavier {

    // Ensemble des touches appuyées
    private static Set<KeyCode> touches = new HashSet<>();

    // Vérifier si une touche est appuyée
    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    // Modifier l'état d'une touche
    public static void setKeyPressed(KeyCode code, boolean appuie) {
        // Lorsque j'appuie sur une touche ca la rajoute dans le hashset pour ne pas avoir de doublon
        if (appuie) {
            touches.add(code);
        }
        // Lorsque je relâche la touche elle est supprimé du hashset
        else {
            touches.remove(code);
        }
    }

    // Réinitialiser les touches pour éviter des problèmes lorsqu'on lance une nouvelle partie
    public static void reset() {
        touches.clear();
    }
}