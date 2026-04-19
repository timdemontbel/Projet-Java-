package vue_graphique.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import vue_graphique.MainApp;

/**
 * Scène affichant les statistiques du système sous forme de cartes.
 */
public class AdminStatsScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    public AdminStatsScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: #f5f5f5;");

        this.setTop(creerEnTete());
        this.setCenter(creerGrilleStats());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(0, 0, 20, 0));

        HBox ligne = new HBox(15);
        ligne.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour admin");
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            AccueilAdminScene scene = new AccueilAdminScene(controleur, mainApp);
            mainApp.changerScene(scene, 700, 600);
        });

        Label titre = new Label("📊 Statistiques");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligne.getChildren().addAll(btnRetour, titre);
        enTete.getChildren().add(ligne);
        return enTete;
    }

    private GridPane creerGrilleStats() {
        GridPane grille = new GridPane();
        grille.setHgap(20);
        grille.setVgap(20);
        grille.setAlignment(Pos.TOP_CENTER);
        grille.setPadding(new Insets(20));

        // 3 colonnes de cartes
        grille.add(carteStat("👥 Abonnés",
                controleur.getNombreAbonnes(), "#3498db"), 0, 0);
        grille.add(carteStat("🎵 Morceaux",
                controleur.getNombreMorceaux(), "#9b59b6"), 1, 0);
        grille.add(carteStat("💿 Albums",
                controleur.getNombreAlbums(), "#e67e22"), 2, 0);

        grille.add(carteStat("🎤 Artistes",
                controleur.getNombreArtistes(), "#1abc9c"), 0, 1);
        grille.add(carteStat("🎸 Groupes",
                controleur.getNombreGroupes(), "#e74c3c"), 1, 1);
        grille.add(carteStat("▶ Écoutes totales",
                controleur.getNombreTotalEcoutes(), "#27ae60"), 2, 1);

        return grille;
    }

    private VBox carteStat(String titre, int valeur, String couleur) {
        VBox carte = new VBox(8);
        carte.setAlignment(Pos.CENTER);
        carte.setPadding(new Insets(25));
        carte.setPrefSize(220, 150);
        carte.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: " + couleur + "; " +
                        "-fx-border-width: 3; " +
                        "-fx-border-radius: 10;"
        );

        Label valLabel = new Label(String.valueOf(valeur));
        valLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        valLabel.setStyle("-fx-text-fill: " + couleur + ";");

        Label titreLabel = new Label(titre);
        titreLabel.setFont(Font.font("Arial", 14));
        titreLabel.setStyle("-fx-text-fill: #2c3e50;");

        carte.getChildren().addAll(valLabel, titreLabel);
        return carte;
    }
}