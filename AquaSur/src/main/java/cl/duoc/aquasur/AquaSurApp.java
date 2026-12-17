package cl.duoc.aquasur;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class AquaSurApp extends Application {
    @Override public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/aquasur/vista/principal.fxml"));
        stage.setTitle("AquaSur - Gestión de servicios");
        stage.setScene(new Scene(loader.load(), 950, 650));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
