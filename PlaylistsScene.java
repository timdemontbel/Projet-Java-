package vue_graphique.scenes;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import javazic.model.Playlist;
import vue_graphique.MainApp;

/**
 * Scène listant les playlists de l'abonné courant avec les options
 * de création, gestion, renommage et suppression.
 */
public class PlaylistsScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    private ListView<Playlist> listePlaylists;
    private Label labelInfo;

    public PlaylistsScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
        rafraichirListe();
    }

    private void initUI() {
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // === EN-TÊTE ===
        this.setTop(creerEnTete());

        // === CENTRE : liste des playlists ===
        this.setCenter(creerCentre());

        // === BAS : boutons d'action ===
        this.setBottom(creerBoutonsAction());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(0, 0, 15, 0));

        HBox ligneTitre = new HBox(15);
        ligneTitre.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour");
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            AccueilAbonneScene accueil = new AccueilAbonneScene(controleur, mainApp);
            mainApp.changerScene(accueil, 600, 500);
        });

        Label titre = new Label("Mes Playlists");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligneTitre.getChildren().addAll(btnRetour, titre);
        enTete.getChildren().add(ligneTitre);
        return enTete;
    }

    private VBox creerCentre() {
        VBox centre = new VBox(10);
        centre.setPadding(new Insets(10));

        labelInfo = new Label();
        labelInfo.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");

        listePlaylists = new ListView<>();
        listePlaylists.setPrefHeight(350);

        // Personnaliser l'affichage : nom + nombre de morceaux
        listePlaylists.setCellFactory(lv -> new ListCell<Playlist>() {
            @Override
            protected void updateItem(Playlist p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setText(null);
                } else {
                    setText("🎵 " + p.getNom()
                            + "  (" + p.getMorceaux().size() + " morceau(x))");
                }
            }
        });

        // Double-clic pour ouvrir la playlist
        listePlaylists.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                onGerer();
            }
        });

        centre.getChildren().addAll(labelInfo, listePlaylists);
        VBox.setVgrow(listePlaylists, Priority.ALWAYS);
        return centre;
    }

    private HBox creerBoutonsAction() {
        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);
        boutons.setPadding(new Insets(15, 0, 0, 0));

        Button btnCreer = creerBoutonAction("➕ Créer", "#27ae60");
        btnCreer.setOnAction(e -> onCreer());

        Button btnGerer = creerBoutonAction("📂 Ouvrir", "#3498db");
        btnGerer.setOnAction(e -> onGerer());

        Button btnRenommer = creerBoutonAction("✏ Renommer", "#f39c12");
        btnRenommer.setOnAction(e -> onRenommer());

        Button btnSupprimer = creerBoutonAction("🗑 Supprimer", "#e74c3c");
        btnSupprimer.setOnAction(e -> onSupprimer());

        boutons.getChildren().addAll(btnCreer, btnGerer, btnRenommer, btnSupprimer);
        return boutons;
    }

    private Button creerBoutonAction(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setPrefWidth(130);
        btn.setPrefHeight(35);
        btn.setStyle(
                "-fx-background-color: " + couleur + "; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-background-radius: 5;"
        );
        return btn;
    }

    // ======================================================
    // LOGIQUE
    // ======================================================

    private void rafraichirListe() {
        listePlaylists.setItems(
                FXCollections.observableArrayList(controleur.getPlaylistsAbonne())
        );
        if (controleur.getPlaylistsAbonne().isEmpty()) {
            labelInfo.setText("Vous n'avez encore aucune playlist. Cliquez sur 'Créer' pour commencer !");
        } else {
            labelInfo.setText("Double-cliquez sur une playlist pour l'ouvrir.");
        }
    }

    private void onCreer() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Créer une playlist");
        dialog.setHeaderText(null);
        dialog.setContentText("Nom de la playlist :");
        dialog.showAndWait().ifPresent(nom -> {
            try {
                controleur.creerPlaylist(nom.trim());
                rafraichirListe();
            } catch (IllegalArgumentException ex) {
                afficherErreur(ex.getMessage());
            }
        });
    }

    private void onGerer() {
        Playlist selection = listePlaylists.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Sélectionnez d'abord une playlist.");
            return;
        }
        GestionPlaylistScene scene = new GestionPlaylistScene(controleur, mainApp, selection);
        mainApp.changerScene(scene, 1000, 650);
    }

    private void onRenommer() {
        Playlist selection = listePlaylists.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Sélectionnez d'abord une playlist.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selection.getNom());
        dialog.setTitle("Renommer la playlist");
        dialog.setHeaderText(null);
        dialog.setContentText("Nouveau nom :");
        dialog.showAndWait().ifPresent(nouveauNom -> {
            try {
                controleur.renommerPlaylist(selection, nouveauNom.trim());
                rafraichirListe();
            } catch (IllegalArgumentException ex) {
                afficherErreur(ex.getMessage());
            }
        });
    }

    private void onSupprimer() {
        Playlist selection = listePlaylists.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherErreur("Sélectionnez d'abord une playlist.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Supprimer la playlist");
        confirmation.setHeaderText(null);
        confirmation.setContentText(
                "Êtes-vous sûr de vouloir supprimer la playlist \""
                        + selection.getNom() + "\" ?"
        );
        confirmation.showAndWait().ifPresent(resultat -> {
            if (resultat == ButtonType.OK) {
                controleur.supprimerPlaylist(selection);
                rafraichirListe();
            }
        });
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}