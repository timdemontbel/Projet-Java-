package vue_graphique.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import vue_graphique.MainApp;

public class AccueilAdminScene extends VBox {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    public AccueilAdminScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        Label titre = new Label("🛡 Espace Administrateur");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        Label soustitre = new Label("Gérez le catalogue, les comptes et consultez les statistiques");
        soustitre.setStyle("-fx-text-fill: #7f8c8d;");

        // Boutons principaux
        Button btnCatalogue = creerBouton("🛠 Gestion du catalogue", "#3498db");
        btnCatalogue.setOnAction(e -> {
            AdminCatalogueScene scene = new AdminCatalogueScene(controleur, mainApp);
            mainApp.changerScene(scene, 900, 650);
        });

        Button btnAbonnes = creerBouton("👥 Gestion des abonnés", "#9b59b6");
        btnAbonnes.setOnAction(e -> {
            AdminAbonnesScene scene = new AdminAbonnesScene(controleur, mainApp);
            mainApp.changerScene(scene, 950, 650);
        });

        Button btnStats = creerBouton("📊 Statistiques", "#27ae60");
        btnStats.setOnAction(e -> {
            AdminStatsScene scene = new AdminStatsScene(controleur, mainApp);
            mainApp.changerScene(scene, 800, 550);
        });

        Button btnDeconnexion = creerBouton("🚪 Se déconnecter", "#e74c3c");
        btnDeconnexion.setOnAction(e -> mainApp.afficherMenuPrincipal());

        this.getChildren().addAll(
                titre, soustitre,
                btnCatalogue, btnAbonnes, btnStats, btnDeconnexion
        );
    }

    private Button creerBouton(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setPrefWidth(320);
        btn.setPrefHeight(45);
        btn.setStyle(
                "-fx-background-color: " + couleur + "; -fx-text-fill: white; " +
                        "-fx-font-size: 15px; -fx-background-radius: 5;"
        );
        return btn;
    }
}