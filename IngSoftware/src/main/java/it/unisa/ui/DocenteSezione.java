package it.unisa.ui;

import javax.swing.text.TableView;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class DocenteSezione extends Pane {
	//Ricerca
	@FXML private TextField code;
	@FXML private TextField aulanome;
	@FXML private TextField capienza;
	// Bottoni di ricerca
	@FXML private Button cerca;
	@FXML private Button azzera;
	// Nuova
	@FXML private Button nuova;
	// visualizzazione
	@FXML private TableView table; 

	public DocenteSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {}
}