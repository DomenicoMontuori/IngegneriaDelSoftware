package it.unisa;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Classe main dell'aplicazione
 */
public class Main extends Application {
    /**
     * Inizializzazione dell'archivio che si occupa di gestire i dati salvati nel database sqlite e di rendere questi accessibili a tutta l'applicazione
     */
    public static Archivio archivio = new Archivio("archivio.db");   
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
        Pane pane = new Pane();
        Scene scene = new Scene(pane);
        stage.setScene(scene);
        stage.setTitle("Gestore prenotazioni aule");
        stage.show();
        //
        pane.getChildren().add(new Label("Ciao"));
    }
}
