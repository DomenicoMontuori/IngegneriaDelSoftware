package it.unisa.ui;

import java.net.URL;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;

/**
 * Barra di navigazione per l'applicazione
 */
public class NavBar extends BorderPane {
	/**
	 * Tema corrente (scuro o chiaro).
	 */
	private String tema = "chiaro";

	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Home
	 */
	@FXML private Button btnHome;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Aule
	 */
	@FXML private Button btnAule;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Docenti
	 */
	@FXML private Button btnDocenti;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Prenotazioni
	 */
	@FXML private Button btnPrenotazioni;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link ComboBox} di selezione del tema
	 */
	@FXML private ComboBox<String> comboTema;
	
	/**
	 * Callback per la navigazione.
	 */
	private final Consumer<String> onNavigate;

	/**
	 * Costruttore della barra di navigazione.
	 */
	public NavBar(Consumer<String> onNavigate) {
		this.onNavigate = onNavigate;
		BorderPane layout = (BorderPane) UiUtility.load(this, "NavBar.fxml");
		Node menu = layout.getLeft();
		layout.setLeft(null);
		setCenter(menu);
	}
	
	/**
	 * Inizializza la barra di navigazione.
	 */
    @FXML
	private void initialize() {
		btnHome.setOnAction(e -> seleziona("home", btnHome));
		btnAule.setOnAction(e -> seleziona("aule", btnAule));
		btnDocenti.setOnAction(e -> seleziona("docenti", btnDocenti));
		btnPrenotazioni.setOnAction(e -> seleziona("prenotazioni", btnPrenotazioni));

		UiUtility.arrotondaPopup(comboTema);
		comboTema.getItems().setAll("Chiaro", "Scuro");
		comboTema.setValue("Scuro".equalsIgnoreCase(tema) ? "Scuro" : "Chiaro");
		comboTema.valueProperty().addListener((o, vecchio, nuovo) -> {
			if (nuovo == null) return;
			String selezionato = "Scuro".equals(nuovo) ? "scuro" : "chiaro";
			comboTema.hide();
			Platform.runLater(() -> {
				tema = selezionato;
				applicaTema(getScene());
			});
		});

		sceneProperty().addListener((o, vecchio, nuovaScena) -> {
			if (nuovaScena != null) applicaTema(nuovaScena);
		});

		seleziona("home", btnHome);
	}

	/**
	 * Seleziona una sezione e aggiorna l'UI.
	 * @param sezione La sezione da selezionare.
	 * @param attivo Il pulsante da rendere attivo.
	 */
	private void seleziona(String sezione, Button attivo) {
		if (attivo.getStyleClass().contains("nav-active")) return;

		for (Button button : new Button[] {btnHome, btnAule, btnDocenti, btnPrenotazioni}) {
			button.getStyleClass().remove("nav-active");
		}
		attivo.getStyleClass().add("nav-active");
		if (onNavigate != null) {
			onNavigate.accept(sezione);
		}
	}

	/**
	 * Applica il tema alla scena.
	 * @param scene La scena a cui applicare il tema.
	 */
	private void applicaTema(Scene scene) {
        if (scene == null) return;

        URL base = NavBar.class.getResource("/css/base.css");
        URL fileTema = NavBar.class.getResource("/css/" + tema + ".css");
        if (base == null || fileTema == null) {
            throw new IllegalStateException("Fogli di stile del tema non trovati: " + tema);
        }
        scene.getStylesheets().setAll(base.toExternalForm(), fileTema.toExternalForm());
    }
}