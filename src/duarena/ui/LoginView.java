package duarena.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.io.InputStream;

public class LoginView extends StackPane {
    private boolean registerMode = false;

    public LoginView(Runnable onLoginSuccess) {
        setStyle("-fx-background-color: #0b1120;");
        String inputStyle = "-fx-background-color: #242f46; -fx-text-fill: white; -fx-prompt-text-fill: #8492a6; -fx-background-radius: 6; -fx-padding: 10 12; -fx-font-size: 13px;";

        Label brand = new Label("DU ARENA");
        brand.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label tagline = new Label("Dhaka University Annual Sports Tracker");
        tagline.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");

        VBox leftPane = new VBox(12, brand, tagline);
        leftPane.setAlignment(Pos.CENTER);
        leftPane.setPadding(new Insets(36));
        leftPane.setPrefWidth(360);

        InputStream img = getClass().getResourceAsStream("athletes.png");
        if (img != null) {
            ImageView art = new ImageView(new Image(img));
            art.setFitWidth(280);
            art.setPreserveRatio(true);
            leftPane.getChildren().add(art);
        }

        Label heading = new Label("Login");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Student", "Dept Authority");
        roleBox.setValue("Student");
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setStyle("-fx-background-color: #242f46; -fx-background-radius: 6; -fx-padding: 4 6;");
        roleBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: white; -fx-background-color: transparent;");
            }
        });

        TextField idField = new TextField();
        idField.setPromptText("University Email / ID");
        idField.setStyle(inputStyle);

        TextField deptField = new TextField();
        deptField.setPromptText("Department (e.g., CSE)");
        deptField.setStyle(inputStyle);
        deptField.setVisible(false);
        deptField.setManaged(false);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setStyle(inputStyle);

        Hyperlink forgotLink = new Hyperlink("Forgot Password?");
        forgotLink.setStyle("-fx-text-fill: #cbd5e1; -fx-border-color: transparent; -fx-font-size: 12px;");

        Button submitBtn = new Button("Login");
        submitBtn.setStyle("-fx-background-color: #6bc6ff; -fx-text-fill: #0f172a; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 6; -fx-padding: 10 26; -fx-cursor: hand;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actionRow = new HBox(forgotLink, spacer, submitBtn);
        actionRow.setAlignment(Pos.CENTER);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 12px;");

        Hyperlink toggleLink = new Hyperlink("Don't have an Account? Sign Up");
        toggleLink.setStyle("-fx-text-fill: #6bc6ff; -fx-border-color: transparent; -fx-font-size: 12px; -fx-font-weight: bold;");

        toggleLink.setOnAction(e -> {
            registerMode = !registerMode;
            heading.setText(registerMode ? "Sign Up" : "Login");
            submitBtn.setText(registerMode ? "Sign Up" : "Login");
            toggleLink.setText(registerMode ? "Already have an Account? Login" : "Don't have an Account? Sign Up");
            deptField.setVisible(registerMode);
            deptField.setManaged(registerMode);
            forgotLink.setVisible(!registerMode);
            statusLabel.setText("");
        });

        submitBtn.setOnAction(e -> {
            if (idField.getText().isBlank() || passField.getText().isBlank()) {
                statusLabel.setText("Email/ID and password are required.");
                return;
            }
            if (registerMode && deptField.getText().isBlank()) {
                statusLabel.setText("Department is required.");
                return;
            }
            statusLabel.setText("");
            onLoginSuccess.run();
        });

        VBox rightPane = new VBox(14, heading, roleBox, idField, deptField, passField, actionRow, statusLabel, toggleLink);
        rightPane.setAlignment(Pos.CENTER);
        rightPane.setPadding(new Insets(40, 48, 40, 48));
        rightPane.setPrefWidth(360);

        HBox card = new HBox(leftPane, rightPane);
        card.setStyle("-fx-background-color: #151d30; -fx-background-radius: 14;");
        card.setEffect(new DropShadow(25, 0, 10, Color.rgb(0, 0, 0, 0.45)));
        card.setMaxSize(740, 440);

        getChildren().add(card);
    }
}
