package vue_graphique.scenes;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import vue_graphique.MainApp;

public class MenuPrincipalScene extends VBox {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    public MenuPrincipalScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        Label titre = new Label("JAVAZIC");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        Label soustitre = new Label("Votre bibliothèque musicale");
        soustitre.setFont(Font.font("Arial", 16));
        soustitre.setStyle("-fx-text-fill: #7f8c8d;");

        Button btnAdmin = creerBouton("Connexion Administrateur");
        Button btnClient = creerBouton("Connexion Abonné");
        Button btnCreer = creerBouton("Créer un compte");
        Button btnVisiteur = creerBouton("Continuer en tant que visiteur");
        Button btnQuitter = creerBouton("Quitter");

        // Actions : navigation vers les scènes appropriées
        btnAdmin.setOnAction(e -> {
            ConnexionAdminScene scene = new ConnexionAdminScene(controleur, mainApp);
            mainApp.changerScene(scene, 600, 450);
        });
        btnClient.setOnAction(e -> {
            ConnexionAbonneScene scene = new ConnexionAbonneScene(controleur, mainApp);
            mainApp.changerScene(scene, 600, 450);
        });
        btnCreer.setOnAction(e -> {
            CreationCompteScene scene = new CreationCompteScene(controleur, mainApp);
            mainApp.changerScene(scene, 600, 550);
        });
        btnVisiteur.setOnAction(e -> {
            controleur.entrerModeVisiteur();
            CatalogueScene scene = new CatalogueScene(controleur, mainApp);
            mainApp.changerScene(scene, 1000, 650);
        });
        btnQuitter.setOnAction(e -> {
            controleur.sauvegarderDonnees();
            System.exit(0);
        });

        this.getChildren().addAll(
                titre, soustitre,
                btnAdmin, btnClient, btnCreer, btnVisiteur, btnQuitter
        );
    }

    private Button creerBouton(String texte) {
        Button btn = new Button(texte);
        btn.setPrefWidth(280);
        btn.setPrefHeight(40);
        btn.setStyle(
                "-fx-font-size: 14px; " +
                        "-fx-background-color: #3498db; " +
                        "-fx-text-fill: white; " +
                        "-fx-background-radius: 5;"
        );
        return btn;
    }
}