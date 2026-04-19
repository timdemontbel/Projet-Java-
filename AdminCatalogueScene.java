package vue_graphique.scenes;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import javazic.model.*;
import vue_graphique.MainApp;

import java.util.Optional;

public class AdminCatalogueScene extends BorderPane {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    private ListView<Morceau> listeMorceaux;
    private ListView<Album> listeAlbums;
    private ListView<Artiste> listeArtistes;
    private ListView<Groupe> listeGroupes;

    public AdminCatalogueScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
        rafraichirToutesLesListes();
    }

    private void initUI() {
        this.setPadding(new Insets(15));
        this.setStyle("-fx-background-color: #f5f5f5;");
        this.setTop(creerEnTete());
        this.setCenter(creerOnglets());
    }

    private VBox creerEnTete() {
        VBox enTete = new VBox(10);
        enTete.setPadding(new Insets(0, 0, 10, 0));

        HBox ligne = new HBox(15);
        ligne.setAlignment(Pos.CENTER_LEFT);

        Button btnRetour = new Button("← Retour admin");
        btnRetour.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-background-radius: 5;");
        btnRetour.setOnAction(e -> {
            AccueilAdminScene scene = new AccueilAdminScene(controleur, mainApp);
            mainApp.changerScene(scene, 700, 600);
        });

        Label titre = new Label("Gestion du catalogue");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        ligne.getChildren().addAll(btnRetour, titre);
        enTete.getChildren().add(ligne);
        return enTete;
    }

    private TabPane creerOnglets() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                creerOngletMorceaux(),
                creerOngletAlbums(),
                creerOngletArtistes(),
                creerOngletGroupes()
        );
        return tabs;
    }

    // ====================== MORCEAUX ======================

    private Tab creerOngletMorceaux() {
        Tab tab = new Tab("Morceaux");
        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(15));

        listeMorceaux = new ListView<>();
        listeMorceaux.setPrefHeight(400);

        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        Button btnAjouter = creerBoutonAction("+ Ajouter un morceau", "#27ae60");
        btnAjouter.setOnAction(e -> onAjouterMorceau());

        Button btnSupprimer = creerBoutonAction("Supprimer", "#e74c3c");
        btnSupprimer.setOnAction(e -> onSupprimerMorceau());

        boutons.getChildren().addAll(btnAjouter, btnSupprimer);
        contenu.getChildren().addAll(listeMorceaux, boutons);
        VBox.setVgrow(listeMorceaux, Priority.ALWAYS);
        tab.setContent(contenu);
        return tab;
    }

    private void onAjouterMorceau() {
        if (controleur.getTousLesArtistes().isEmpty() && controleur.getTousLesGroupes().isEmpty()) {
            afficherErreur("Ajoutez d'abord un artiste ou un groupe.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un morceau");
        dialog.setHeaderText("Remplissez les informations du morceau");

        ButtonType btnValider = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 10, 10, 10));

        TextField champTitre = new TextField();
        champTitre.setPromptText("Ex: Bohemian Rhapsody");
        TextField champDuree = new TextField();
        champDuree.setPromptText("Ex: 5:55 ou 355");
        TextField champGenre = new TextField();
        champGenre.setPromptText("Ex: Rock");
        TextField champAnnee = new TextField();
        champAnnee.setPromptText("Ex: 1975");

        ComboBox<MusicienBase> comboMusicien = new ComboBox<>();
        comboMusicien.getItems().addAll(controleur.getTousLesArtistes());
        comboMusicien.getItems().addAll(controleur.getTousLesGroupes());
        comboMusicien.setPrefWidth(250);

        grid.add(new Label("Titre :"), 0, 0);     grid.add(champTitre, 1, 0);
        grid.add(new Label("Durée :"), 0, 1);     grid.add(champDuree, 1, 1);
        grid.add(new Label("Genre :"), 0, 2);     grid.add(champGenre, 1, 2);
        grid.add(new Label("Année :"), 0, 3);     grid.add(champAnnee, 1, 3);
        grid.add(new Label("Musicien :"), 0, 4);  grid.add(comboMusicien, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == btnValider) {
                try {
                    String titre = champTitre.getText().trim();
                    if (titre.isEmpty()) throw new IllegalArgumentException("Titre vide.");
                    int duree = parseDuree(champDuree.getText().trim());
                    String genre = champGenre.getText().trim();
                    int annee = Integer.parseInt(champAnnee.getText().trim());
                    MusicienBase musicien = comboMusicien.getValue();
                    if (musicien == null) throw new IllegalArgumentException("Sélectionnez un musicien.");
                    controleur.ajouterMorceau(titre, duree, genre, annee, musicien);
                } catch (NumberFormatException ex) {
                    afficherErreur("L'année doit être un nombre valide.");
                } catch (IllegalArgumentException ex) {
                    afficherErreur(ex.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
        rafraichirToutesLesListes();
    }

    private int parseDuree(String s) {
        if (s.isEmpty()) return 180;
        try {
            if (s.contains(":")) {
                String[] parts = s.split(":");
                return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
            }
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 180;
        }
    }

    private void onSupprimerMorceau() {
        Morceau sel = listeMorceaux.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un morceau."); return; }
        if (confirmer("Supprimer le morceau \"" + sel.getTitre() + "\" ?")) {
            controleur.supprimerMorceau(sel);
            rafraichirToutesLesListes();
        }
    }

    // ====================== ALBUMS ======================

    private Tab creerOngletAlbums() {
        Tab tab = new Tab("Albums");
        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(15));

        listeAlbums = new ListView<>();
        listeAlbums.setPrefHeight(400);

        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        Button btnAjouter = creerBoutonAction("+ Ajouter un album", "#27ae60");
        btnAjouter.setOnAction(e -> onAjouterAlbum());

        Button btnSupprimer = creerBoutonAction("Supprimer", "#e74c3c");
        btnSupprimer.setOnAction(e -> onSupprimerAlbum());

        boutons.getChildren().addAll(btnAjouter, btnSupprimer);
        contenu.getChildren().addAll(listeAlbums, boutons);
        VBox.setVgrow(listeAlbums, Priority.ALWAYS);
        tab.setContent(contenu);
        return tab;
    }

    private void onAjouterAlbum() {
        if (controleur.getTousLesArtistes().isEmpty() && controleur.getTousLesGroupes().isEmpty()) {
            afficherErreur("Ajoutez d'abord un artiste ou un groupe.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un album");
        dialog.setHeaderText("Remplissez les informations de l'album");

        ButtonType btnValider = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 10, 10, 10));

        TextField champTitre = new TextField();
        TextField champAnnee = new TextField();

        ComboBox<MusicienBase> comboMusicien = new ComboBox<>();
        comboMusicien.getItems().addAll(controleur.getTousLesArtistes());
        comboMusicien.getItems().addAll(controleur.getTousLesGroupes());
        comboMusicien.setPrefWidth(250);

        ComboBox<String> comboType = new ComboBox<>();
        comboType.getItems().addAll("Studio", "Live", "Compilation");
        comboType.setValue("Studio");

        grid.add(new Label("Titre :"), 0, 0);     grid.add(champTitre, 1, 0);
        grid.add(new Label("Année :"), 0, 1);     grid.add(champAnnee, 1, 1);
        grid.add(new Label("Musicien :"), 0, 2);  grid.add(comboMusicien, 1, 2);
        grid.add(new Label("Type :"), 0, 3);      grid.add(comboType, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == btnValider) {
                try {
                    String titre = champTitre.getText().trim();
                    if (titre.isEmpty()) throw new IllegalArgumentException("Titre vide.");
                    int annee = Integer.parseInt(champAnnee.getText().trim());
                    MusicienBase musicien = comboMusicien.getValue();
                    if (musicien == null) throw new IllegalArgumentException("Sélectionnez un musicien.");
                    String type = comboType.getValue();
                    controleur.ajouterAlbum(titre, annee, musicien, type);
                } catch (NumberFormatException ex) {
                    afficherErreur("L'année doit être un nombre valide.");
                } catch (IllegalArgumentException ex) {
                    afficherErreur(ex.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
        rafraichirToutesLesListes();
    }

    private void onSupprimerAlbum() {
        Album sel = listeAlbums.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un album."); return; }
        if (confirmer("Supprimer l'album \"" + sel.getTitre() + "\" ?")) {
            controleur.supprimerAlbum(sel);
            rafraichirToutesLesListes();
        }
    }

    // ====================== ARTISTES ======================

    private Tab creerOngletArtistes() {
        Tab tab = new Tab("Artistes");
        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(15));

        listeArtistes = new ListView<>();
        listeArtistes.setPrefHeight(400);

        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        Button btnAjouter = creerBoutonAction("+ Ajouter un artiste", "#27ae60");
        btnAjouter.setOnAction(e -> onAjouterArtiste());

        Button btnSupprimer = creerBoutonAction("Supprimer", "#e74c3c");
        btnSupprimer.setOnAction(e -> onSupprimerArtiste());

        boutons.getChildren().addAll(btnAjouter, btnSupprimer);
        contenu.getChildren().addAll(listeArtistes, boutons);
        VBox.setVgrow(listeArtistes, Priority.ALWAYS);
        tab.setContent(contenu);
        return tab;
    }

    private void onAjouterArtiste() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un artiste");
        dialog.setHeaderText(null);

        ButtonType btnValider = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 10, 10, 10));

        TextField champPrenom = new TextField();
        TextField champNom = new TextField();
        TextArea champBio = new TextArea();
        champBio.setPrefRowCount(3);
        champBio.setPromptText("Biographie (optionnel)");

        grid.add(new Label("Prénom :"), 0, 0);      grid.add(champPrenom, 1, 0);
        grid.add(new Label("Nom :"), 0, 1);         grid.add(champNom, 1, 1);
        grid.add(new Label("Biographie :"), 0, 2);  grid.add(champBio, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == btnValider) {
                String nom = champNom.getText().trim();
                if (nom.isEmpty()) {
                    afficherErreur("Le nom est obligatoire.");
                    return null;
                }
                controleur.ajouterArtiste(champPrenom.getText().trim(), nom, champBio.getText().trim());
            }
            return null;
        });

        dialog.showAndWait();
        rafraichirToutesLesListes();
    }

    private void onSupprimerArtiste() {
        Artiste sel = listeArtistes.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un artiste."); return; }
        if (confirmer("Supprimer l'artiste " + sel.getNomComplet() + " ?")) {
            controleur.supprimerArtiste(sel);
            rafraichirToutesLesListes();
        }
    }

    // ====================== GROUPES ======================

    private Tab creerOngletGroupes() {
        Tab tab = new Tab("Groupes");
        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(15));

        listeGroupes = new ListView<>();
        listeGroupes.setPrefHeight(400);

        HBox boutons = new HBox(10);
        boutons.setAlignment(Pos.CENTER);

        Button btnAjouter = creerBoutonAction("+ Ajouter un groupe", "#27ae60");
        btnAjouter.setOnAction(e -> onAjouterGroupe());

        Button btnSupprimer = creerBoutonAction("Supprimer", "#e74c3c");
        btnSupprimer.setOnAction(e -> onSupprimerGroupe());

        boutons.getChildren().addAll(btnAjouter, btnSupprimer);
        contenu.getChildren().addAll(listeGroupes, boutons);
        VBox.setVgrow(listeGroupes, Priority.ALWAYS);
        tab.setContent(contenu);
        return tab;
    }

    private void onAjouterGroupe() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un groupe");
        dialog.setHeaderText(null);

        ButtonType btnValider = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValider, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 10, 10, 10));

        TextField champNom = new TextField();
        TextArea champBio = new TextArea();
        champBio.setPrefRowCount(3);
        champBio.setPromptText("Biographie (optionnel)");

        grid.add(new Label("Nom :"), 0, 0);         grid.add(champNom, 1, 0);
        grid.add(new Label("Biographie :"), 0, 1);  grid.add(champBio, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == btnValider) {
                String nom = champNom.getText().trim();
                if (nom.isEmpty()) {
                    afficherErreur("Le nom est obligatoire.");
                    return null;
                }
                controleur.ajouterGroupe(nom, champBio.getText().trim());
            }
            return null;
        });

        dialog.showAndWait();
        rafraichirToutesLesListes();
    }

    private void onSupprimerGroupe() {
        Groupe sel = listeGroupes.getSelectionModel().getSelectedItem();
        if (sel == null) { afficherErreur("Sélectionnez un groupe."); return; }
        if (confirmer("Supprimer le groupe \"" + sel.getNom() + "\" ?")) {
            controleur.supprimerGroupe(sel);
            rafraichirToutesLesListes();
        }
    }

    // ====================== UTILITAIRES ======================

    private void rafraichirToutesLesListes() {
        listeMorceaux.setItems(FXCollections.observableArrayList(controleur.getTousLesMorceaux()));
        listeAlbums.setItems(FXCollections.observableArrayList(controleur.getTousLesAlbums()));
        listeArtistes.setItems(FXCollections.observableArrayList(controleur.getTousLesArtistes()));
        listeGroupes.setItems(FXCollections.observableArrayList(controleur.getTousLesGroupes()));
    }

    private Button creerBoutonAction(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setPrefWidth(200);
        btn.setPrefHeight(35);
        btn.setStyle(
                "-fx-background-color: " + couleur + "; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-background-radius: 5;"
        );
        return btn;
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