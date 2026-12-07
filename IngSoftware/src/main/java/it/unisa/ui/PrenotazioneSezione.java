package it.unisa.ui;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class PrenotazioneSezione extends Pane {
	//Ricerca
	@FXML private ComboBox<Aula> aula; // Valutare una classe a parte Autocomplete che estende Combobox
	@FXML private ComboBox<Docente> docenti; // Valutare autocomplete
	@FXML private TextField attivita;
	// Bottoni di ricerca
	@FXML private Button cerca;
	@FXML private Button azzera;
	// Nuova
	@FXML private Button nuova;
	// visualizzazione
	@FXML private TableView<Prenotazione> tabella; 

	public PrenotazioneSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {}
}