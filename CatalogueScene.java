package vue_graphique.scenes;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import javazic.controller.ControllerFX;
import javazic.model.*;
import vue_graphique.MainApp;

import java.util.List;

/**
 * Scène principale de consultation du catalogue musical.
 * Utilisée par les visiteurs et les abonnés.
 */
public class CatalogueScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    // Composants UI
    private TextField champRecherche;
    private ComboBox<String> comboTypeRecherche;
    private ListView<Object> listeResultats;
    private TextArea zoneDetails;
    private Button btnEcouter;
    private Button btnAvis;
    private Label labelCompteurEcoutes;

    // Pour la simulation d'écoute
    private ProgressBar progressEcoute;
    private Label labelLecture;
    private Timeline timelineEcoute;

    public CatalogueScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
        chargerTousLesMorceaux();
    }

    private void initUI() {
        this.setPadding(new Insets(10));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // === EN-TÊTE : titre + navigation + recherche ===
        this.setTop(creerEnTete());

        // === GAUCHE : liste des résultats ===
        this.setLeft(creerPanneauListe());

        // === CENTRE : détails + lecture ===
        this.setCenter(creerPanneauDetails());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(10));

        // Ligne 1 : titre et bouton retour
        HBox ligneTitre = new HBox(15);
        ligneTitre.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour");
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            if (controleur.getAbonneCourant() != null) {
                // Abonné connecté → retour à son espace
                AccueilAbonneScene accueil = new AccueilAbonneScene(controleur, mainApp);
                mainApp.changerScene(accueil, 600, 500);
            } else {
                // Visiteur → retour au menu principal
                mainApp.afficherMenuPrincipal();
            }
        });

        Label titre = new Label("Catalogue musical");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligneTitre.getChildren().addAll(btnRetour, titre);

        // Ligne 2 : recherche
        HBox ligneRecherche = new HBox(10);
        ligneRecherche.setAlignment(Pos.CENTER_LEFT);

        comboTypeRecherche = new ComboBox<>();
        comboTypeRecherche.getItems().addAll(
                "Morceaux", "Albums", "Artistes", "Groupes"
        );
        comboTypeRecherche.setValue("Morceaux");
        comboTypeRecherche.setOnAction(e -> rechercher());

        champRecherche = new TextField();
        champRecherche.setPromptText("Rechercher...");
        champRecherche.setPrefWidth(300);
        champRecherche.setOnAction(e -> rechercher()); // Entrée = rechercher

        Button btnRecherche = new Button("Rechercher");
        btnRecherche.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnRecherche.setOnAction(e -> rechercher());

        Button btnTout = new Button("Tout afficher");
        btnTout.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnTout.setOnAction(e -> {
            champRecherche.clear();
            chargerTout();
        });

        ligneRecherche.getChildren().addAll(
                new Label("Type :"), comboTypeRecherche,
                champRecherche, btnRecherche, btnTout
        );

        enTete.getChildren().addAll(ligneTitre, new Separator(), ligneRecherche);
        return enTete;
    }

    private VBox creerPanneauListe() {
        VBox panneau = new VBox(5);
        panneau.setPadding(new Insets(10));
        panneau.setPrefWidth(350);

        Label titre = new Label("Résultats");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        listeResultats = new ListView<>();
        listeResultats.setPrefHeight(400);
        listeResultats.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, nouv) -> afficherDetails(nouv));

        panneau.getChildren().addAll(titre, listeResultats);
        VBox.setVgrow(listeResultats, Priority.ALWAYS);
        return panneau;
    }

    private VBox creerPanneauDetails() {
        VBox panneau = new VBox(10);
        panneau.setPadding(new Insets(10));

        Label titre = new Label("Détails");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        zoneDetails = new TextArea();
        zoneDetails.setEditable(false);
        zoneDetails.setWrapText(true);
        zoneDetails.setPrefHeight(300);
        zoneDetails.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px;");

        // Zone de lecture (visible uniquement pour un morceau)
        VBox zoneLecture = new VBox(8);
        zoneLecture.setPadding(new Insets(10));
        zoneLecture.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");

        labelLecture = new Label("Aucun morceau en lecture");
        labelLecture.setStyle("-fx-font-style: italic; -fx-text-fill: #7f8c8d;");

        progressEcoute = new ProgressBar(0);
        progressEcoute.setPrefWidth(Double.MAX_VALUE);

        btnEcouter = new Button("▶ Écouter");
        btnEcouter.setPrefWidth(150);
        btnEcouter.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-background-radius: 5;");
        btnEcouter.setOnAction(e -> onEcouter());
        btnEcouter.setDisable(true);

        btnAvis = new Button("⭐ Voir les avis");
        btnAvis.setPrefWidth(150);
        btnAvis.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-background-radius: 5;");
        btnAvis.setOnAction(e -> onVoirAvis());
        btnAvis.setDisable(true);

        // Compteur pour visiteur
        labelCompteurEcoutes = new Label();
        labelCompteurEcoutes.setStyle(
                "-fx-text-fill: #e67e22; -fx-font-weight: bold;");
        mettreAJourCompteur();

        HBox boutonsActions = new HBox(10, btnEcouter, btnAvis);
        boutonsActions.setAlignment(javafx.geometry.Pos.CENTER);

        zoneLecture.getChildren().addAll(
                labelLecture, progressEcoute, boutonsActions, labelCompteurEcoutes
        );

        panneau.getChildren().addAll(titre, zoneDetails, zoneLecture);
        VBox.setVgrow(zoneDetails, Priority.ALWAYS);
        return panneau;
    }

    // ======================================================
    // LOGIQUE : recherche et chargement
    // ======================================================

    private void chargerTousLesMorceaux() {
        comboTypeRecherche.setValue("Morceaux");
        ObservableList<Object> items = FXCollections.observableArrayList();
        items.addAll(controleur.getTousLesMorceaux());
        listeResultats.setItems(items);
    }

    private void chargerTout() {
        String type = comboTypeRecherche.getValue();
        ObservableList<Object> items = FXCollections.observableArrayList();
        switch (type) {
            case "Morceaux":  items.addAll(controleur.getTousLesMorceaux()); break;
            case "Albums":    items.addAll(controleur.getTousLesAlbums()); break;
            case "Artistes":  items.addAll(controleur.getTousLesArtistes()); break;
            case "Groupes":   items.addAll(controleur.getTousLesGroupes()); break;
        }
        listeResultats.setItems(items);
    }

    private void rechercher() {
        String query = champRecherche.getText().trim();
        String type = comboTypeRecherche.getValue();

        ObservableList<Object> items = FXCollections.observableArrayList();

        if (query.isEmpty()) {
            chargerTout();
            return;
        }

        switch (type) {
            case "Morceaux":  items.addAll(controleur.rechercherMorceaux(query)); break;
            case "Albums":    items.addAll(controleur.rechercherAlbums(query)); break;
            case "Artistes":  items.addAll(controleur.rechercherArtistes(query)); break;
            case "Groupes":   items.addAll(controleur.rechercherGroupes(query)); break;
        }

        listeResultats.setItems(items);

        if (items.isEmpty()) {
            zoneDetails.setText("Aucun résultat trouvé pour : \"" + query + "\"");
        }
    }

    // ======================================================
    // LOGIQUE : affichage des détails
    // ======================================================

    private void afficherDetails(Object selection) {
        if (selection == null) {
            zoneDetails.clear();
            btnEcouter.setDisable(true);
            btnAvis.setDisable(true);  // ← AJOUTER
            return;
        }

        StringBuilder sb = new StringBuilder();

        if (selection instanceof Morceau) {
            Morceau m = (Morceau) selection;
            sb.append("🎵 MORCEAU\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append("Titre     : ").append(m.getTitre()).append("\n");
            sb.append("Artiste   : ").append(m.getMusicien().getNom()).append("\n");
            sb.append("Durée     : ").append(m.getDureeFormatee()).append("\n");
            sb.append("Genre     : ").append(m.getGenre()).append("\n");
            sb.append("Année     : ").append(m.getAnnee()).append("\n");
            sb.append("Écoutes   : ").append(m.getNombreEcoutes()).append("\n");

            if (!m.getAlbums().isEmpty()) {
                sb.append("\nAlbums contenant ce morceau :\n");
                for (Album a : m.getAlbums()) {
                    sb.append("  • ").append(a.getTitre()).append("\n");
                }
            }

            if (!m.getAvis().isEmpty()) {
                double moyenne = m.getNoteMoyenne();
                String etoiles = "";
                int noteArrondie = (int) Math.round(moyenne);
                for (int i = 0; i < 5; i++) {
                    etoiles += (i < noteArrondie) ? "★" : "☆";
                }
                sb.append(String.format("%nNote moyenne : %s  %.1f/5  (%d avis)%n",
                        etoiles, moyenne, m.getAvis().size()));
            } else {
                sb.append("\nAucun avis pour le moment.\n");
            }

            btnEcouter.setDisable(false);
            btnAvis.setDisable(false);
        }
        else if (selection instanceof Album) {
            Album a = (Album) selection;
            sb.append("💿 ALBUM\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append("Titre     : ").append(a.getTitre()).append("\n");
            sb.append("Artiste   : ").append(a.getMusicien().getNom()).append("\n");
            sb.append("Année     : ").append(a.getAnnee()).append("\n");
            sb.append("Type      : ").append(a.getType()).append("\n");
            sb.append("Morceaux  : ").append(a.getMorceaux().size()).append("\n");

            if (!a.getMorceaux().isEmpty()) {
                sb.append("\nListe des morceaux :\n");
                int i = 1;
                for (Morceau m : a.getMorceaux()) {
                    sb.append(String.format("  %2d. %s  [%s]%n",
                            i++, m.getTitre(), m.getDureeFormatee()));
                }
            }

            btnEcouter.setDisable(true);
            btnAvis.setDisable(true);
        }
        else if (selection instanceof Artiste) {
            Artiste ar = (Artiste) selection;
            sb.append("🎤 ARTISTE\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append("Nom       : ").append(ar.getNomComplet()).append("\n");
            if (ar.getGroupe() != null) {
                sb.append("Groupe    : ").append(ar.getGroupe().getNom()).append("\n");
            }
            if (ar.getBiographie() != null && !ar.getBiographie().isEmpty()) {
                sb.append("\nBiographie :\n").append(ar.getBiographie()).append("\n");
            }
            if (!ar.getAlbums().isEmpty()) {
                sb.append("\nAlbums :\n");
                for (Album al : ar.getAlbums()) {
                    sb.append("  • ").append(al.getTitre())
                            .append(" (").append(al.getAnnee()).append(")\n");
                }
            }

            btnEcouter.setDisable(true);
        }
        else if (selection instanceof Groupe) {
            Groupe g = (Groupe) selection;
            sb.append("🎸 GROUPE\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append("Nom       : ").append(g.getNom()).append("\n");

            if (g.getBiographie() != null && !g.getBiographie().isEmpty()) {
                sb.append("\nBiographie :\n").append(g.getBiographie()).append("\n");
            }

            if (!g.getMembres().isEmpty()) {
                sb.append("\nMembres :\n");
                for (Artiste a : g.getMembres()) {
                    sb.append("  • ").append(a.getNomComplet()).append("\n");
                }
            }

            if (!g.getAlbums().isEmpty()) {
                sb.append("\nAlbums :\n");
                for (Album al : g.getAlbums()) {
                    sb.append("  • ").append(al.getTitre())
                            .append(" (").append(al.getAnnee()).append(")\n");
                }
            }

            btnEcouter.setDisable(true);
        }

        zoneDetails.setText(sb.toString());
    }

    // ======================================================
    // LOGIQUE : écoute d'un morceau
    // ======================================================

    private void onEcouter() {
        Object selection = listeResultats.getSelectionModel().getSelectedItem();
        if (!(selection instanceof Morceau)) return;

        Morceau m = (Morceau) selection;

        // Vérifier la limite visiteur
        try {
            controleur.ecouterMorceau(m);
        } catch (IllegalStateException ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Limite atteinte");
            alert.setHeaderText(null);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
            return;
        }

        lancerSimulationEcoute(m);
        mettreAJourCompteur();
    }

    private void onVoirAvis() {
        Object selection = listeResultats.getSelectionModel().getSelectedItem();
        if (!(selection instanceof Morceau)) return;

        Morceau m = (Morceau) selection;
        AvisDialog dialog = new AvisDialog(controleur, m);
        dialog.showAndWait();

        // Rafraîchir les détails (pour mettre à jour la note moyenne affichée)
        afficherDetails(m);
    }

    /** Simule la lecture avec une ProgressBar animée (durée réelle compressée). */
    private void lancerSimulationEcoute(Morceau m) {
        // Arrêter une éventuelle lecture précédente
        if (timelineEcoute != null) {
            timelineEcoute.stop();
        }

        btnEcouter.setDisable(true);
        labelLecture.setText("▶ " + m.getTitre() + " — " + m.getMusicien().getNom());
        labelLecture.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        progressEcoute.setProgress(0);

        // Simulation sur 5 secondes (au lieu de la vraie durée)
        int steps = 50;
        double increment = 1.0 / steps;
        double[] progress = {0};

        timelineEcoute = new Timeline(
                new KeyFrame(Duration.millis(100), e -> {
                    progress[0] += increment;
                    progressEcoute.setProgress(progress[0]);
                    if (progress[0] >= 1.0) {
                        terminerEcoute();
                    }
                })
        );
        timelineEcoute.setCycleCount(steps);
        timelineEcoute.play();
    }

    private void terminerEcoute() {
        if (timelineEcoute != null) timelineEcoute.stop();
        progressEcoute.setProgress(0);
        labelLecture.setText("Lecture terminée ✓");
        labelLecture.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");

        // Réactiver le bouton seulement si la sélection est toujours un morceau
        Object selection = listeResultats.getSelectionModel().getSelectedItem();
        btnEcouter.setDisable(!(selection instanceof Morceau));
    }

    private void mettreAJourCompteur() {
        // Afficher le compteur uniquement pour le visiteur
        if (!controleur.estConnecte()) {
            int restant = controleur.getEcoutesRestantesVisiteur();
            labelCompteurEcoutes.setText(
                    "⚠ Mode visiteur : " + restant + " écoute(s) restante(s) sur "
                            + ControllerFX.MAX_ECOUTES_VISITEUR);
            labelCompteurEcoutes.setVisible(true);
        } else {
            labelCompteurEcoutes.setVisible(false);
        }
    }
}