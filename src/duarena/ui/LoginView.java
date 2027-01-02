package duarena.ui;

import duarena.model.User;
import duarena.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

public class LoginView extends StackPane {
    private boolean registerMode = false;

    public LoginView(Runnable onLoginSuccess) {
        this(user -> onLoginSuccess.run());
    }

    public LoginView(Consumer<User> onLoginSuccess) {
        this(onLoginSuccess, new AuthService());
    }

    public LoginView(Consumer<User> onLoginSuccess, AuthService authService) {
        setStyle("-fx-background-color: #120e36;");
        String inputStyle = "-fx-background-color: #1c1654; -fx-text-fill: white; -fx-prompt-text-fill: #a59ec9; -fx-border-color: #493f8a; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 12; -fx-font-size: 13px;";
        String passInputStyle = inputStyle + " -fx-padding: 10 38 10 12;";

        Label brand = new Label("DU ARENA");
        brand.setStyle("-fx-text-fill: #c5ab4c; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label tagline = new Label("Dhaka University Annual Sports Tracker");
        tagline.setStyle("-fx-text-fill: #e2def5; -fx-font-size: 13px;");

        VBox leftPane = new VBox(12, brand, tagline);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(36));
        leftPane.setPrefWidth(360);

        Label heading = new Label("Sign In");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        TextField idField = new TextField();
        idField.setPromptText("University Email");
        idField.setStyle(inputStyle);

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        nameField.setStyle(inputStyle);
        nameField.setVisible(false);
        nameField.setManaged(false);

        TextField deptField = new TextField();
        deptField.setPromptText("Department");
        deptField.setStyle(inputStyle);
        deptField.setVisible(false);
        deptField.setManaged(false);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setStyle(passInputStyle);

        TextField visiblePassField = new TextField();
        visiblePassField.setPromptText("Password");
        visiblePassField.setStyle(passInputStyle);
        visiblePassField.textProperty().bindBidirectional(passField.textProperty());
        visiblePassField.setVisible(false);
        visiblePassField.setManaged(false);

        Button eyeBtn = new Button("👁");
        eyeBtn.setFocusTraversable(false);
        eyeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e2def5; -fx-font-size: 14px; -fx-padding: 0 10 0 0; -fx-cursor: hand;");
        eyeBtn.setOnAction(e -> {
            boolean show = !visiblePassField.isVisible();
            visiblePassField.setVisible(show);
            visiblePassField.setManaged(show);
            passField.setVisible(!show);
            passField.setManaged(!show);
        });

        StackPane passBox = new StackPane(passField, visiblePassField, eyeBtn);
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);

        Button submitBtn = new Button("Sign In");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setStyle("-fx-background-color: #bd3a33; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 10 26; -fx-cursor: hand;");

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #ff8a80; -fx-font-size: 12px;");

        Hyperlink toggleLink = new Hyperlink("Don't have an Account? Sign Up");
        toggleLink.setStyle("-fx-text-fill: #c5ab4c; -fx-border-color: transparent; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button guestBtn = new Button("Continue as Guest");
        guestBtn.setMaxWidth(Double.MAX_VALUE);
        guestBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e2def5; -fx-border-color: #493f8a; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 9 12; -fx-font-size: 13px; -fx-cursor: hand;");
        guestBtn.setOnAction(e -> onLoginSuccess.accept(null));

        toggleLink.setOnAction(e -> {
            registerMode = !registerMode;
            heading.setText(registerMode ? "Sign Up" : "Sign In");
            submitBtn.setText(registerMode ? "Sign Up" : "Sign In");
            toggleLink.setText(registerMode ? "Already have an Account? Sign In" : "Don't have an Account? Sign Up");
            nameField.setVisible(registerMode);
            nameField.setManaged(registerMode);
            deptField.setVisible(registerMode);
            deptField.setManaged(registerMode);
            statusLabel.setText("");
        });

        submitBtn.setOnAction(e -> {
            AuthService.AuthResult result = registerMode
                    ? authService.register(idField.getText(), nameField.getText(), deptField.getText(), passField.getText())
                    : authService.login(idField.getText(), passField.getText());

            if (!result.success()) {
                statusLabel.setText(result.message());
                return;
            }

            statusLabel.setText("");
            onLoginSuccess.accept(result.user());
        });

        VBox rightPane = new VBox(14, heading, idField, nameField, deptField, passBox, submitBtn, statusLabel, toggleLink, guestBtn);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPadding(new Insets(40, 48, 40, 48));
        rightPane.setPrefWidth(360);

        HBox card = new HBox(leftPane, rightPane);
        card.setStyle("-fx-background-color: #251e6e; -fx-border-color: #c5ab4c; -fx-border-width: 1.5; -fx-border-radius: 14; -fx-background-radius: 14;");
        card.setEffect(new DropShadow(25, 0, 10, Color.rgb(0, 0, 0, 0.5)));
        card.setMaxSize(740, 440);

        getChildren().add(card);
    }
}
