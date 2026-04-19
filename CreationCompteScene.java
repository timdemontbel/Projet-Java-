package vue_graphique.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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

public class CreationCompteScene extends VBox {

    private final ControllerFX controleur;
    private final MainApp mainApp;

    private TextField champUser;
    private TextField champEmail;
    private PasswordField champMdp;
    private PasswordField champConfirmation;
    private Label labelErreur;

    public CreationCompteScene(ControllerFX controleur, MainApp mainApp) {
        this.controleur = controleur;
        this.mainApp = mainApp;
        initUI();
    }

    private void initUI() {
        this.setSpacing(20);
        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        Label titre = new Label("Créer un compte");
        titre.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titre.setStyle("-fx-text-fill: #2c3e50;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(15);
        form.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Nom d'utilisateur :");
        champUser = new TextField();
        champUser.setPrefWidth(250);

        Label lblEmail = new Label("Email :");
        champEmail = new TextField();
        champEmail.setPrefWidth(250);

        Label lblMdp = new Label("Mot de passe :");
        champMdp = new PasswordField();
        champMdp.setPrefWidth(250);

        Label lblConf = new Label("Confirmer mot de passe :");
        champConfirmation = new PasswordField();
        champConfirmation.setPrefWidth(250);

        form.add(lblUser, 0, 0);          form.add(champUser, 1, 0);
        form.add(lblEmail, 0, 1);         form.add(champEmail, 1, 1);
        form.add(lblMdp, 0, 2);           form.add(champMdp, 1, 2);
        form.add(lblConf, 0, 3);          form.add(champConfirmation, 1, 3);

        labelErreur = new Label();
        labelErreur.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        Button btnCreer = new Button("Créer le compte");
        btnCreer.setPrefWidth(150);
        btnCreer.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5;");
        btnCreer.setOnAction(e -> onCreation());

        Button btnRetour = new Button("Retour");
        btnRetour.setPrefWidth(150);
        btnRetour.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5;");
        btnRetour.setOnAction(e -> mainApp.afficherMenuPrincipal());

        HBox boutons = new HBox(10, btnRetour, btnCreer);
        boutons.setAlignment(Pos.CENTER);

        this.getChildren().addAll(titre, form, labelErreur, boutons);
    }

    private void onCreation() {
        String user = champUser.getText().trim();
        String email = champEmail.getText().trim();
        String mdp = champMdp.getText();
        String conf = champConfirmation.getText();

        try {
            controleur.creerCompte(user, email, mdp, conf);

            // Succès -> popup de confirmation, puis retour au menu
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Compte créé");
            alert.setHeaderText(null);
            alert.setContentText("Votre compte a été créé avec succès !\n"
                    + "Vous pouvez maintenant vous connecter.");
            alert.showAndWait();

            mainApp.afficherMenuPrincipal();
        } catch (IllegalArgumentException ex) {
            labelErreur.setText(ex.getMessage());
        }
    }
}