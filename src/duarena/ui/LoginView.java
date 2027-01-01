package duarena.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginView extends VBox {
    private boolean registerMode = false;

    public LoginView(Runnable onLoginSuccess) {
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setPadding(new Insets(30));
        setMaxWidth(340);

        Label title = new Label("DU Arena");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Student", "Dept Authority");
        roleBox.setValue("Student");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        TextField idField = new TextField();
        idField.setPromptText("University Email / ID");

        TextField deptField = new TextField();
        deptField.setPromptText("Department (e.g., CSE)");
        deptField.setVisible(false);
        deptField.setManaged(false);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #c0392b;");

        Button submitBtn = new Button("Login");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        Hyperlink toggleLink = new Hyperlink("New user? Register here");

        toggleLink.setOnAction(e -> {
            registerMode = !registerMode;
            submitBtn.setText(registerMode ? "Register" : "Login");
            toggleLink.setText(registerMode ? "Already registered? Login" : "New user? Register here");
            deptField.setVisible(registerMode);
            deptField.setManaged(registerMode);
            statusLabel.setText("");
        });

        submitBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String pass = passField.getText().trim();
            if (id.isEmpty() || pass.isEmpty()) {
                statusLabel.setText("Email/ID and password are required.");
                return;
            }
            if (registerMode && deptField.getText().trim().isEmpty()) {
                statusLabel.setText("Department is required for registration.");
                return;
            }
            statusLabel.setText("");
            onLoginSuccess.run();
        });

        getChildren().addAll(title, roleBox, idField, deptField, passField, submitBtn, toggleLink, statusLabel);
    }
}
