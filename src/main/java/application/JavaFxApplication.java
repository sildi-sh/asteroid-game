package application;

import application.scenes.WelcomeScene;
import javafx.application.Application;
import javafx.stage.Stage;

public class JavaFxApplication extends Application {
    @Override
    public void start(Stage window){
        window.setTitle("Hello World!");
        window.setScene(WelcomeScene.create(window));
        window.show();
    }

    public static void main(String[] args) {
        launch(JavaFxApplication.class);
    }
}
