package vue_graphique.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javazic.controller.ControllerFX;
import vue_graphique.MainApp;

public class ConnexionAdminScene extends VBox {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    private TextField champUser;
    private PasswordField champMdp;
    private Label labelErreur;

    public ConnexionAdminScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        Label titre = new Label("Connexion Administrateur");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        // Formulaire
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(15);
        form.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Nom d'utilisateur :");
        champUser = new TextField();
        champUser.setPrefWidth(250);

        Label lblMdp = new Label("Mot de passe :");
        champMdp = new PasswordField();
        champMdp.setPrefWidth(250);

        form.add(lblUser, 0, 0);
        form.add(champUser, 1, 0);
        form.add(lblMdp, 0, 1);
        form.add(champMdp, 1, 1);

        // Label pour afficher les erreurs
        labelErreur = new Label();
        labelErreur.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        // Boutons
        Button btnConnexion = new Button("Se connecter");
        btnConnexion.setPrefWidth(150);
        btnConnexion.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5;");
        btnConnexion.setOnAction(e -> onConnexion());

        Button btnRetour = new Button("Retour");
        btnRetour.setPrefWidth(150);
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5;");
        btnRetour.setOnAction(e -> mainApp.afficherMenuPrincipal());

        // Validation par touche Entrée
        champMdp.setOnAction(e -> onConnexion());

        HBox boutons = new HBox(10, btnRetour, btnConnexion);
        boutons.setAlignment(Pos.CENTER);

        this.getChildren().addAll(titre, form, labelErreur, boutons);
    }

    private void onConnexion() {
        String user = champUser.getText().trim();
        String mdp = champMdp.getText();

        if (user.isEmpty() || mdp.isEmpty()) {
            labelErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        if (controleur.connecterAdmin(user, mdp)) {
            // Connexion réussie -> écran admin
            AccueilAdminScene accueil = new AccueilAdminScene(controleur, mainApp);
            mainApp.changerScene(accueil, 800, 600);
        } else {
            labelErreur.setText("Identifiants administrateur incorrects.");
            champMdp.clear();
        }
    }
}