import duarena.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Arena extends Application {
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();

        LoginView loginView = new LoginView(() -> {
            root.getChildren().setAll(new Label("Logged in to DU Arena"));
        });

        root.getChildren().add(loginView);
        stage.setScene(new Scene(root, 820, 620));
        stage.setTitle("DU Arena");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
