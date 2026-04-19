package vue_graphique;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

import javazic.controller.ControllerFX;
import vue_graphique.scenes.MenuPrincipalScene;

public class MainApp extends Application {

    private ControllerFX controleur;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.controleur = new ControllerFX();

        primaryStage.setTitle("JAVAZIC");

        // Sauvegarde automatique à la fermeture (conforme au CDC)
        primaryStage.setOnCloseRequest(e -> {
            controleur.sauvegarderDonnees();
            System.out.println("Données sauvegardées. Au revoir !");
        });

        afficherMenuPrincipal();
        primaryStage.show();
    }

    public void afficherMenuPrincipal() {
        controleur.deconnecter();
        MenuPrincipalScene menu = new MenuPrincipalScene(controleur, this);
        changerScene(menu, 600, 550);
    }

    public void changerScene(Parent root, int width, int height) {
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
    }

    public ControllerFX getControleur() {
        return controleur;
    }

    public static void main(String[] args) {
        launch(args);
    }
}