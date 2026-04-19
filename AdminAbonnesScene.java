package vue_graphique.scenes;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import javazic.model.Abonne;
import vue_graphique.MainApp;

import java.util.Optional;

/**
 * Scène d'administration des comptes abonnés :
 * visualisation, suspension/réactivation, suppression.
 */
public class AdminAbonnesScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    private ListView<Abonne> listeAbonnes;
    private TextArea zoneDetails;

    public AdminAbonnesScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
        rafraichirListe();
    }

    private void initUI() {
        this.setPadding(new Insets(15));
        this.setStyle("-fx-background-color: #f5f5f5;");

        this.setTop(creerEnTete());
        this.setCenter(creerContenu());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(0, 0, 10, 0));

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

        Label titre = new Label("👥 Gestion des abonnés");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligne.getChildren().addAll(btnRetour, titre);
        enTete.getChildren().add(ligne);
        return enTete;
    }

    private HBox creerContenu() {
        HBox contenu = new HBox(15);

        // Gauche : liste des abonnés
        VBox gauche = new VBox(10);
        Label titreListe = new Label("Comptes abonnés");
        titreListe.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        listeAbonnes = new ListView<>();
        listeAbonnes.setPrefHeight(450);

        listeAbonnes.setCellFactory(lv -> new ListCell<Abonne>() {
            @Override
            protected void updateItem(Abonne a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) {
                    setText(null);
                } else {
                    String status = a.isSuspendu() ? " [SUSPENDU]" : "";
                    setText("👤 " + a.getUsername() + status);
                    setStyle(a.isSuspendu() ? "-fx-text-fill: #e74c3c;" : "");
                }
            }
        });

        listeAbonnes.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, nouv) -> afficherDetails(nouv));

        gauche.getChildren().addAll(titreListe, listeAbonnes);
        gauche.setPrefWidth(350);
        VBox.setVgrow(listeAbonnes, Priority.ALWAYS);

        // Droite : détails + actions
        VBox droite = new VBox(10);

        Label titreDetails = new Label("Détails du compte");
        titreDetails.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        zoneDetails = new TextArea();
        zoneDetails.setEditable(false);
        zoneDetails.setWrapText(true);
        zoneDetails.setPrefHeight(300);
        zoneDetails.setStyle("-fx-font-family: 'Consolas', monospace;");

        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        Button btnSuspendre = new Button("⏸ Suspendre / ▶ Réactiver");
        btnSuspendre.setPrefWidth(220);
        btnSuspendre.setPrefHeight(35);
        btnSuspendre.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-background-radius: 5;");
        btnSuspendre.setOnAction(e -> onToggleSuspension());

        Button btnSupprimer = new Button("🗑 Supprimer compte");
        btnSupprimer.setPrefWidth(220);
        btnSupprimer.setPrefHeight(35);
        btnSupprimer.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-background-radius: 5;");
        btnSupprimer.setOnAction(e -> onSupprimer());

        boutons.getChildren().addAll(btnSuspendre, btnSupprimer);

        droite.getChildren().addAll(titreDetails, zoneDetails, boutons);
        droite.setPrefWidth(500);
        VBox.setVgrow(zoneDetails, Priority.ALWAYS);

        contenu.getChildren().addAll(gauche, droite);
        HBox.setHgrow(droite, Priority.ALWAYS);
        return contenu;
    }

    // ======================================================
    // LOGIQUE
    // ======================================================

    private void rafraichirListe() {
        listeAbonnes.setItems(
                FXCollections.observableArrayList(controleur.getTousLesAbonnes())
        );
        zoneDetails.clear();
    }

    private void afficherDetails(Abonne a) {
        if (a == null) {
            zoneDetails.clear();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("👤 COMPTE ABONNÉ\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        sb.append("Nom d'utilisateur : ").append(a.getUsername()).append("\n");
        sb.append("Email             : ").append(a.getEmail()).append("\n");
        sb.append("Statut            : ").append(a.isSuspendu() ? "🚫 Suspendu" : "✅ Actif").append("\n");
        sb.append("Nombre playlists  : ").append(a.getPlaylists().size()).append("\n");
        sb.append("Taille historique : ").append(a.getHistorique().size()).append(" écoute(s)\n");

        if (!a.getPlaylists().isEmpty()) {
            sb.append("\nPlaylists :\n");
            a.getPlaylists().forEach(p ->
                    sb.append("  • ").append(p.getNom())
                            .append(" (").append(p.getMorceaux().size()).append(" morceaux)\n")
            );
        }

        zoneDetails.setText(sb.toString());
    }

    private void onToggleSuspension() {
        Abonne sel = listeAbonnes.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un compte."); return; }

        if (sel.isSuspendu()) {
            controleur.reactiverAbonne(sel);
        } else {
            controleur.suspendreAbonne(sel);
        }
        rafraichirListe();
    }

    private void onSupprimer() {
        Abonne sel = listeAbonnes.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un compte."); return; }

        if (confirmer("Supprimer définitivement le compte de " + sel.getUsername()
                + " ?\n\nToutes ses playlists et son historique seront perdus.")) {
            controleur.supprimerAbonne(sel);
            rafraichirListe();
        }
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean confirmer(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> resultat = alert.showAndWait();
        return resultat.isPresent() && resultat.get() == ButtonType.OK;
    }
}