package vue_graphique.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import javazic.model.Avis;
import javazic.model.Morceau;

import java.util.Optional;

/**
 * Popup pour consulter et gérer les avis d'un morceau.
 * - Visiteurs : consultation uniquement
 * - Abonnés : peuvent ajouter/modifier/supprimer leur avis
 */
public class AvisDialog extends Dialog<Void> {

    private final ControllerFX controleur;
    private final Morceau morceau;

    private VBox listeAvisBox;
    private ComboBox<Integer> comboNote;
    private TextArea champCommentaire;
    private Label labelNoteMoyenne;

    public AvisDialog(ControllerFX controleur, Morceau morceau) {
        this.controleur = controleur;
        this.morceau = morceau;

        setTitle("Avis sur \"" + morceau.getTitre() + "\"");
        setHeaderText("Notes et commentaires");

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setPrefSize(600, 550);

        getDialogPane().setContent(creerContenu());
        rafraichir();
    }

    private VBox creerContenu() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(10));

        // === Note moyenne ===
        labelNoteMoyenne = new Label();
        labelNoteMoyenne.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        labelNoteMoyenne.setStyle("-fx-text-fill: #f39c12;");

        // === Liste des avis existants ===
        Label titreListe = new Label("Avis des utilisateurs :");
        titreListe.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        listeAvisBox = new VBox(8);
        listeAvisBox.setPadding(new Insets(10));
        listeAvisBox.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #bdc3c7; -fx-border-radius: 5; " +
                        "-fx-background-radius: 5;"
        );

        ScrollPane scroll = new ScrollPane(listeAvisBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(220);

        root.getChildren().addAll(labelNoteMoyenne, titreListe, scroll);

        // === Formulaire d'ajout/modification (uniquement abonnés) ===
        if (controleur.getAbonneCourant() != null) {
            root.getChildren().add(new Separator());
            root.getChildren().add(creerFormulaire());
        } else {
            Label info = new Label("ℹ Connectez-vous pour laisser un avis.");
            info.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            root.getChildren().add(info);
        }

        return root;
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(10);

        Avis monAvis = morceau.getAvisDe(controleur.getAbonneCourant().getUsername());
        String titreForm = monAvis == null ? "Laisser un avis :" : "Modifier mon avis :";

        Label titre = new Label(titreForm);
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        // Note
        HBox ligneNote = new HBox(10);
        ligneNote.setAlignment(Pos.CENTER_LEFT);

        Label lblNote = new Label("Note :");
        comboNote = new ComboBox<>();
        for (int i = 1; i <= 5; i++) comboNote.getItems().add(i);
        comboNote.setValue(monAvis != null ? monAvis.getNote() : 5);

        Label lblEtoiles = new Label();
        lblEtoiles.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 16px;");
        comboNote.setOnAction(e -> lblEtoiles.setText(etoiles(comboNote.getValue())));
        lblEtoiles.setText(etoiles(comboNote.getValue()));

        ligneNote.getChildren().addAll(lblNote, comboNote, lblEtoiles);

        // Commentaire
        Label lblComm = new Label("Commentaire (optionnel) :");
        champCommentaire = new TextArea();
        champCommentaire.setPrefRowCount(2);
        champCommentaire.setWrapText(true);
        if (monAvis != null && monAvis.getCommentaire() != null) {
            champCommentaire.setText(monAvis.getCommentaire());
        }

        // Boutons
        HBox boutons = new HBox(10);

        Button btnValider = new Button(monAvis == null ? "✓ Publier l'avis" : "✓ Enregistrer");
        btnValider.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-background-radius: 5;");
        btnValider.setOnAction(e -> onValider());

        Button btnSupprimer = new Button("🗑 Supprimer mon avis");
        btnSupprimer.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-background-radius: 5;");
        btnSupprimer.setDisable(monAvis == null);
        btnSupprimer.setOnAction(e -> onSupprimer());

        boutons.getChildren().addAll(btnValider, btnSupprimer);

        form.getChildren().addAll(titre, ligneNote, lblComm, champCommentaire, boutons);
        return form;
    }

    // ======================================================
    // LOGIQUE
    // ======================================================

    private void rafraichir() {
        // Note moyenne
        if (morceau.getAvis().isEmpty()) {
            labelNoteMoyenne.setText("⚪ Aucun avis pour ce morceau");
        } else {
            double moyenne = morceau.getNoteMoyenne();
            labelNoteMoyenne.setText(String.format(
                    "%s  %.1f / 5  (%d avis)",
                    etoiles((int) Math.round(moyenne)),
                    moyenne,
                    morceau.getAvis().size()
            ));
        }

        // Liste des avis
        listeAvisBox.getChildren().clear();
        if (morceau.getAvis().isEmpty()) {
            Label vide = new Label("Soyez le premier à donner votre avis !");
            vide.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
            listeAvisBox.getChildren().add(vide);
        } else {
            for (Avis avis : morceau.getAvis()) {
                listeAvisBox.getChildren().add(creerCarteAvis(avis));
            }
        }
    }

    private VBox creerCarteAvis(Avis avis) {
        VBox carte = new VBox(4);
        carte.setPadding(new Insets(8));
        carte.setStyle(
                "-fx-background-color: #ecf0f1; " +
                        "-fx-background-radius: 5;"
        );

        HBox ligneHaut = new HBox(10);
        ligneHaut.setAlignment(Pos.CENTER_LEFT);

        Label user = new Label("👤 " + avis.getUsernameAbonne());
        user.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        Label note = new Label(etoiles(avis.getNote()) + " (" + avis.getNote() + "/5)");
        note.setStyle("-fx-text-fill: #f39c12;");

        ligneHaut.getChildren().addAll(user, note);

        carte.getChildren().add(ligneHaut);

        if (avis.getCommentaire() != null && !avis.getCommentaire().isEmpty()) {
            Label comm = new Label("« " + avis.getCommentaire() + " »");
            comm.setWrapText(true);
            comm.setStyle("-fx-text-fill: #34495e; -fx-font-style: italic;");
            carte.getChildren().add(comm);
        }

        return carte;
    }

    private void onValider() {
        try {
            int note = comboNote.getValue();
            String comm = champCommentaire.getText().trim();
            controleur.ajouterOuModifierAvis(morceau, note, comm);
            rafraichir();
            // Re-créer le formulaire pour mettre à jour le titre et l'état du bouton supprimer
            getDialogPane().setContent(creerContenu());
            rafraichir();
        } catch (IllegalArgumentException ex) {
            afficherErreur(ex.getMessage());
        }
    }

    private void onSupprimer() {
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Supprimer l'avis");
        conf.setHeaderText(null);
        conf.setContentText("Êtes-vous sûr de vouloir supprimer votre avis ?");
        Optional<ButtonType> res = conf.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            controleur.supprimerMonAvis(morceau);
            getDialogPane().setContent(creerContenu());
            rafraichir();
        }
    }

    private String etoiles(int note) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < note ? "★" : "☆");
        }
        return sb.toString();
    }

    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}