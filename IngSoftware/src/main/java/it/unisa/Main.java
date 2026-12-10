package it.unisa;

import java.io.IOException;

import it.unisa.ui.AulaSezione;
import it.unisa.ui.DocenteSezione;
import it.unisa.ui.HomeSezione;
import it.unisa.ui.NavBar;
import it.unisa.ui.PrenotazioneSezione;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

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
        BorderPane root = new BorderPane();
        StackPane areaContenuto = new StackPane();

        NavBar navBar = new NavBar(destinazione -> {
            switch (destinazione) {
                    case "home":
                        areaContenuto.getChildren().setAll(new HomeSezione());
                        break;
                    case "aule":
                        areaContenuto.getChildren().setAll(new AulaSezione());
                        break;
                    case "docenti":
                        areaContenuto.getChildren().setAll(new DocenteSezione());
                        break;
                    case "prenotazioni":
                        areaContenuto.getChildren().setAll(new PrenotazioneSezione());
                        break;
                }
        });

        root.setLeft(navBar);
        root.setCenter(areaContenuto);

        stage.setTitle("Gestore prenotazioni aule");
        stage.setScene(new Scene(root, 1300, 680));
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        stage.show();
    }
}
