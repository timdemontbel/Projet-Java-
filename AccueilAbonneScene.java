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

public class AccueilAbonneScene extends VBox {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    public AccueilAbonneScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        String nom = controleur.getAbonneCourant().getUsername();

        Label titre = new Label("Bienvenue, " + nom + " !");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        // Boutons principaux
        Button btnCatalogue = creerBouton("📚 Consulter le catalogue", "#3498db");
        btnCatalogue.setOnAction(e -> {
            CatalogueScene scene = new CatalogueScene(controleur, mainApp);
            mainApp.changerScene(scene, 1000, 650);
        });

        Button btnPlaylists = creerBouton("🎵 Mes playlists", "#9b59b6");
        btnPlaylists.setOnAction(e -> {
            PlaylistsScene scene = new PlaylistsScene(controleur, mainApp);
            mainApp.changerScene(scene, 800, 600);
        });

        Button btnHistorique = creerBouton("🕐 Mon historique", "#f39c12");
        btnHistorique.setOnAction(e -> {
            HistoriqueScene scene = new HistoriqueScene(controleur, mainApp);
            mainApp.changerScene(scene, 700, 600);
        });

        Button btnDeconnexion = creerBouton("🚪 Se déconnecter", "#e74c3c");
        btnDeconnexion.setOnAction(e -> mainApp.afficherMenuPrincipal());

        this.getChildren().addAll(titre, btnCatalogue, btnPlaylists, btnHistorique, btnDeconnexion);
    }

    private Button creerBouton(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setPrefWidth(280);
        btn.setPrefHeight(40);
        btn.setStyle(
                "-fx-background-color: " + couleur + "; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5;"
        );
        return btn;
    }}