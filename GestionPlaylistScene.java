package vue_graphique.scenes;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import javazic.model.Morceau;
import javazic.model.Playlist;
import vue_graphique.MainApp;

/**
 * Scène de gestion d'une playlist : voir/ajouter/retirer des morceaux.
 * Panneau gauche : morceaux de la playlist
 * Panneau droit : catalogue (morceaux disponibles à ajouter)
 */
public class GestionPlaylistScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;
    private final Playlist playlist;

    private ListView<Morceau> listeMorceauxPlaylist;
    private ListView<Morceau> listeCatalogue;
    private TextField champRecherche;
    private Label labelInfoPlaylist;

    public GestionPlaylistScene(ControllerFX controleur, MainApp mainApp, Playlist playlist) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        this.playlist = playlist;
        initUI();
        rafraichirListes();
    }

    private void initUI() {
        this.setPadding(new Insets(15));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // === EN-TÊTE ===
        this.setTop(creerEnTete());

        // === CENTRE : deux panneaux côte à côte ===
        this.setCenter(creerPanneauxPrincipaux());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(5);
        enTete.setPadding(new Insets(0, 0, 10, 0));

        HBox ligneTitre = new HBox(15);
        ligneTitre.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour aux playlists");
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            PlaylistsScene scene = new PlaylistsScene(controleur, mainApp);
            mainApp.changerScene(scene, 800, 600);
        });

        Label titre = new Label("🎵 " + playlist.getNom());
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligneTitre.getChildren().addAll(btnRetour, titre);

        labelInfoPlaylist = new Label();
        labelInfoPlaylist.setStyle("-fx-text-fill: #7f8c8d;");

        enTete.getChildren().addAll(ligneTitre, labelInfoPlaylist);
        return enTete;
    }

    private HBox creerPanneauxPrincipaux() {
        HBox panneaux = new HBox(15);
        panneaux.setPadding(new Insets(10, 0, 0, 0));

        // --- Panneau GAUCHE : morceaux de la playlist ---
        VBox gauche = new VBox(10);
        Label titreGauche = new Label("Morceaux de la playlist");
        titreGauche.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        listeMorceauxPlaylist = new ListView<>();
        listeMorceauxPlaylist.setPrefHeight(450);

        Button btnRetirer = new Button("➖ Retirer de la playlist");
        btnRetirer.setPrefWidth(250);
        btnRetirer.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetirer.setOnAction(e -> onRetirer());

        gauche.getChildren().addAll(titreGauche, listeMorceauxPlaylist, btnRetirer);
        VBox.setVgrow(listeMorceauxPlaylist, Priority.ALWAYS);

        // --- Panneau DROITE : catalogue ---
        VBox droite = new VBox(10);
        Label titreDroite = new Label("Catalogue");
        titreDroite.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        HBox ligneRecherche = new HBox(8);
        champRecherche = new TextField();
        champRecherche.setPromptText("Rechercher un morceau...");
        champRecherche.setPrefWidth(250);
        champRecherche.setOnAction(e -> rechercherCatalogue());

        Button btnRechercher = new Button("🔍");
        btnRechercher.setOnAction(e -> rechercherCatalogue());

        Button btnTout = new Button("Tout");
        btnTout.setOnAction(e -> {
            champRecherche.clear();
            listeCatalogue.setItems(
                    FXCollections.observableArrayList(controleur.getTousLesMorceaux())
            );
        });

        ligneRecherche.getChildren().addAll(champRecherche, btnRechercher, btnTout);

        listeCatalogue = new ListView<>();
        listeCatalogue.setPrefHeight(400);

        Button btnAjouter = new Button("➕ Ajouter à la playlist");
        btnAjouter.setPrefWidth(250);
        btnAjouter.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnAjouter.setOnAction(e -> onAjouter());

        droite.getChildren().addAll(titreDroite, ligneRecherche, listeCatalogue, btnAjouter);
        VBox.setVgrow(listeCatalogue, Priority.ALWAYS);

        HBox.setHgrow(gauche, Priority.ALWAYS);
        HBox.setHgrow(droite, Priority.ALWAYS);
        gauche.setPrefWidth(450);
        droite.setPrefWidth(450);

        panneaux.getChildren().addAll(gauche, droite);
        return panneaux;
    }

    // ======================================================
    // LOGIQUE
    // ======================================================

    private void rafraichirListes() {
        listeMorceauxPlaylist.setItems(
                FXCollections.observableArrayList(playlist.getMorceaux())
        );
        listeCatalogue.setItems(
                FXCollections.observableArrayList(controleur.getTousLesMorceaux())
        );
        labelInfoPlaylist.setText(
                playlist.getMorceaux().size() + " morceau(x) dans cette playlist"
        );
    }

    private void rechercherCatalogue() {
        String query = champRecherche.getText().trim();
        if (query.isEmpty()) {
            listeCatalogue.setItems(
                    FXCollections.observableArrayList(controleur.getTousLesMorceaux())
            );
        } else {
            listeCatalogue.setItems(
                    FXCollections.observableArrayList(controleur.rechercherMorceaux(query))
            );
        }
    }

    private void onAjouter() {
        Morceau selection = listeCatalogue.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherInfo("Sélectionnez d'abord un morceau dans le catalogue.");
            return;
        }
        try {
            controleur.ajouterMorceauAPlaylist(playlist, selection);
            rafraichirListes();
        } catch (IllegalArgumentException ex) {
            afficherInfo(ex.getMessage());
        }
    }

    private void onRetirer() {
        Morceau selection = listeMorceauxPlaylist.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherInfo("Sélectionnez d'abord un morceau dans la playlist.");
            return;
        }
        controleur.retirerMorceauDePlaylist(playlist, selection);
        rafraichirListes();
    }

    private void afficherInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}