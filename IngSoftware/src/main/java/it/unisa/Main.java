package it.unisa;

import it.unisa.ui.NavBar;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe main dell'aplicazione
 */
public class Main extends Application {
    /**
     * Main dell'applicazione
     * 
     * Prende come parametro una lista di argomenti {@code Sring[]} 
     * e li passa all'applicazione.
     * 
     * @param args Lista di argomenti da passare all'applicazione
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Gestore prenotazioni aule");
        stage.setScene(new Scene(new NavBar(), 1300, 680));
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        stage.show();
    }
}
