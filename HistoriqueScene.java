package vue_graphique.scenes;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import vue_graphique.MainApp;

import java.util.List;

/**
 * Scène affichant l'historique d'écoute de l'abonné courant.
 * L'historique est stocké sous forme de chaînes pré-formatées.
 */
public class HistoriqueScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    public HistoriqueScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // === EN-TÊTE ===
        this.setTop(creerEnTete());

        // === CENTRE : liste de l'historique ===
        this.setCenter(creerCentre());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(0, 0, 15, 0));

        HBox ligne = new HBox(15);
        ligne.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour");
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            AccueilAbonneScene accueil = new AccueilAbonneScene(controleur, mainApp);
            mainApp.changerScene(accueil, 600, 500);
        });

        Label titre = new Label("🕐 Historique d'écoute");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligne.getChildren().addAll(btnRetour, titre);
        enTete.getChildren().add(ligne);
        return enTete;
    }

    private VBox creerCentre() {
        VBox centre = new VBox(10);
        centre.setPadding(new Insets(10));

        List<String> historique = controleur.getHistorique();

        if (historique.isEmpty()) {
            Label vide = new Label("Votre historique d'écoute est vide.");
            vide.setStyle(
                    "-fx-text-fill: #7f8c8d; -fx-font-style: italic; " +
                            "-fx-font-size: 14px;");
            centre.setAlignment(Pos.CENTER);
            centre.getChildren().add(vide);
            return centre;
        }

        Label info = new Label(
                historique.size() + " écoute(s) — plus récente en premier"
        );
        info.setStyle("-fx-text-fill: #7f8c8d;");

        ListView<String> listeHistorique = new ListView<>();
        listeHistorique.setItems(FXCollections.observableArrayList(historique));
        listeHistorique.setPrefHeight(450);

        // Affichage avec un numéro devant chaque ligne
        listeHistorique.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    int index = getIndex() + 1;
                    setText(String.format("%3d.  %s", index, item));
                }
            }
        });

        centre.getChildren().addAll(info, listeHistorique);
        VBox.setVgrow(listeHistorique, Priority.ALWAYS);
        return centre;
    }
}