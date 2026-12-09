package it.unisa.ui;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;

public class NavBar extends BorderPane {
	
	/** Formato della data da usare nei vari controller. */
	public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
	/** Tema attualmente selezionato. */
	private static String tema = "chiaro";
	/** StackPane contenente i livelli di navigazione. */
	private static StackPane livelli;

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
	 * Costruttore della barra di navigazione.
	 */
	public NavBar() {
		Parent shell = load(this, "NavBar.fxml");
		livelli = new StackPane(shell);
		setCenter(livelli);
		home.setOnAction(e -> show(new HomeSezione(), home));
		aule.setOnAction(e -> show(new AulaSezione(), aule));
		docenti.setOnAction(e -> show(new DocenteSezione(), docenti));
		prenotazioni.setOnAction(e -> show(new PrenotazioneSezione(), prenotazioni));
		aspetto.getItems().setAll("Chiaro", "Scuro");
		aspetto.setValue("Scuro".equalsIgnoreCase(tema) ? "Scuro" : "Chiaro");
		aspetto
			.valueProperty()
			.addListener(
				(o, a, b) -> {
				String selezionato = "Scuro".equals(b) ? "scuro" : "chiaro";
				aspetto.hide();
				Platform.runLater(
					() -> {
						tema = selezionato;
						applicaTema(getScene());
					});
				});
		sceneProperty()
			.addListener(
				(o, a, b) -> {
				if (b != null) applicaTema(b);
				});
		show(new HomeSezione(), home);
	}
	
    @FXML
	private void initialize() {}

	/**
	 * Mostra il contenuto della pagina e imposta il pulsante attivo.
	 * @param contenuto Il contenuto della pagina.
	 * @param attivo Il pulsante attivo.
	 */
	private void show(Parent contenuto, Button attivo) {
		this.contenuto.getChildren().setAll(contenuto);
		for (Button button : new Button[] {home, aule, docenti, prenotazioni}) {
			button.getStyleClass().remove("nav-active");
			if (button == attivo) button.getStyleClass().add("nav-active");
		}
	}

	/**
	 * Carica uno degli FXML esistenti collegando il relativo controller.
	 * @param controller Il controller da collegare all'FXML.
	 * @param nome Il nome del file FXML da caricare.
	 * @return Il nodo radice del FXML caricato.
	 */
	public static Parent load(Object controller, String nome) {
		FXMLLoader loader = new FXMLLoader(NavBar.class.getResource("/fxml/" + nome));
		loader.setController(controller);
		try {
			return loader.load();
		} catch (IOException ex) {
			throw new IllegalStateException("Errore nel caricamento di " + nome, ex);
		}
  	}

	/**
	 * Applica il tema alla scena.
	 * @param scene La scena a cui applicare il tema.
	 */
	private static void applicaTema(Scene scene) {
		if (scene != null)
		scene
			.getStylesheets()
			.setAll(
				NavBar.class.getResource("/css/base.css").toExternalForm(),
				NavBar.class.getResource("/css/" + tema + ".css").toExternalForm());
	}

	/**
	 * Crea una colonna per una {@link TableView} che mostra una stringa.
	 * @param column La colonna da configurare.
	 * @param valore La funzione che restituisce la stringa da mostrare.
	 * @param <T> Il tipo di oggetto nella tabella.
	 */
	public static <T> void colonna(TableColumn<T, String> column, Function<T, String> valore) {
		column.setCellValueFactory(c -> new ReadOnlyStringWrapper(valore.apply(c.getValue())));
	}
}