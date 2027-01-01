import duarena.model.User;
import duarena.ui.LoginView;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Arena extends Application {
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        showLogin(root);

        stage.setScene(new Scene(root, 820, 620));
        stage.setTitle("DU Arena");
        stage.show();
    }

    private void showLogin(StackPane root) {
        LoginView loginView = new LoginView((User user) -> {
            String welcome = user == null
                    ? "Logged in to DU Arena"
                    : "Logged in to DU Arena as " + user.getName() + " (" + user.getDepartment() + ")";

            Label welcomeLabel = new Label(welcome);
            Button signOutBtn = new Button("Sign Out");
            signOutBtn.setOnAction(e -> showLogin(root));

            VBox box = new VBox(12, welcomeLabel, signOutBtn);
            box.setAlignment(Pos.CENTER);
            root.getChildren().setAll(box);
        });
        root.getChildren().setAll(loginView);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
