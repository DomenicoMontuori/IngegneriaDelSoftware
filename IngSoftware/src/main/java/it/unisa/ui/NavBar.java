package it.unisa.ui;

import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;

public class NavBar extends BorderPane {
	/**
	 * Tema corrente (scuro o chiaro).
	 */
	private String tema = "scuro";

	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Home
	 */
	@FXML private Button home;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Aule
	 */
	@FXML private Button aule;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Docenti
	 */
	@FXML private Button docenti;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Prenotazioni
	 */
	@FXML private Button prenotazioni;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link ChoiceBox} di selezione del tema
	 */
	@FXML private ChoiceBox<String> aspetto;

	/**
	 * [Navigazione] Bind {@link FXML} al {@link StackPane} contenente il contenuto delle pagine
	 */
	@FXML private StackPane contenuto;
	
	/**
	 * Callback per la navigazione.
	 */
	private Consumer<String> onNavigate;

	/**
	 * Costruttore della barra di navigazione.
	 */
	public NavBar(Consumer<String> onNavigate) {
		this.onNavigate = onNavigate;
		getChildren().setAll(UiUtility.load(this, "NavBar.fxml"));
	}
	
	/**
	 * Inizializza la barra di navigazione.
	 */
    @FXML
	private void initialize() {
		home.setOnAction(e -> seleziona("home", home));
		aule.setOnAction(e -> seleziona("aule", aule));
		docenti.setOnAction(e -> seleziona("docenti", docenti));
		prenotazioni.setOnAction(e -> seleziona("prenotazioni", prenotazioni));

		aspetto.getItems().setAll("Chiaro", "Scuro");
        aspetto.setValue("Scuro".equalsIgnoreCase(tema) ? "Scuro" : "Chiaro");
        aspetto.valueProperty().addListener((o, a, b) -> {
            String selezionato = "Scuro".equals(b) ? "scuro" : "chiaro";
            aspetto.hide();
            Platform.runLater(() -> {
                tema = selezionato;
                applicaTema(getScene());
            });
        });

        sceneProperty().addListener((o, a, b) -> {
            if (b != null) applicaTema(b);
        });

        seleziona("home", home);
	}

	/**
	 * Seleziona una sezione e aggiorna l'UI.
	 * @param sezione La sezione da selezionare.
	 * @param attivo Il pulsante da rendere attivo.
	 */
	private void seleziona(String sezione, Button attivo) {
		for (Button button : new Button[] {home, aule, docenti, prenotazioni}) {
			button.getStyleClass().remove("nav-active");
			if (button == attivo) button.getStyleClass().add("nav-active");
		}
		if (onNavigate != null) {
			onNavigate.accept(sezione);
		}
	}

	/**
	 * Applica il tema alla scena.
	 * @param scene La scena a cui applicare il tema.
	 */
	private void applicaTema(Scene scene) {
		if (scene != null)
		scene.getStylesheets().setAll(
			NavBar.class.getResource("/css/base.css").toExternalForm(),
			NavBar.class.getResource("/css/" + tema + ".css").toExternalForm());
	}
}