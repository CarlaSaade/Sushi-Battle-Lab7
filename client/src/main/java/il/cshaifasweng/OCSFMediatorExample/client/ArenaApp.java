package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** JavaFX entry point; the server remains a separate Java process. */
public final class ArenaApp extends Application {
    private ArenaController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(ArenaApp.class.getResource("arena.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        Scene scene = new Scene(root, 690, 605);
        stage.setTitle("Sushi Battle | OCSF + EventBus");
        stage.setMinWidth(530);
        stage.setMinHeight(420);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) controller.shutdown();
    }

    public static void main(String[] args) { launch(args); }
}
